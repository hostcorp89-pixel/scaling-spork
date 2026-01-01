package com.ubilling.app

import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ubilling.app.api.UbillingApi
import org.json.JSONObject
import org.xml.sax.InputSource
import java.io.StringReader
import javax.xml.parsers.SAXParserFactory

data class Payment(
    val id: String,
    val date: String,
    val amount: String,
    val method: String,
    val status: String
)

class PaymentAdapter(private val payments: List<Payment>) : RecyclerView.Adapter<PaymentAdapter.PaymentViewHolder>() {
    class PaymentViewHolder(val view: android.view.View) : RecyclerView.ViewHolder(view) {
        val idText: TextView = view.findViewById(R.id.payment_id)
        val dateText: TextView = view.findViewById(R.id.payment_date)
        val amountText: TextView = view.findViewById(R.id.payment_amount)
        val methodText: TextView = view.findViewById(R.id.payment_method)
        val statusText: TextView = view.findViewById(R.id.payment_status)
    }

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): PaymentViewHolder {
        val view = android.view.LayoutInflater.from(parent.context)
            .inflate(R.layout.item_payment, parent, false)
        return PaymentViewHolder(view)
    }

    override fun onBindViewHolder(holder: PaymentViewHolder, position: Int) {
        val payment = payments[position]
        holder.idText.text = "ID: ${payment.id}"
        holder.dateText.text = "Дата: ${payment.date}"
        holder.amountText.text = "Сумма: ${payment.amount}"
        holder.methodText.text = "Метод: ${payment.method}"
        holder.statusText.text = "Статус: ${payment.status}"
    }

    override fun getItemCount() = payments.size
}

class PaymentsHistoryActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var ubillingApi: UbillingApi
    private var login: String = ""
    private var password: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payments_history)

        recyclerView = findViewById(R.id.recycler_view_payments)
        progressBar = findViewById(R.id.progress_bar_payments)

        ubillingApi = UbillingApi()

        // Get login and password from intent or shared preferences
        login = intent.getStringExtra("login") ?: ""
        password = intent.getStringExtra("password") ?: ""

        if (login.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Ошибка аутентификации", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadPaymentsHistory()
    }

    private fun loadPaymentsHistory() {
        showLoading(true)

        Thread {
            try {
                val paymentsXml = ubillingApi.getUserPayments(login, password)
                
                runOnUiThread {
                    showLoading(false)
                    if (paymentsXml != null) {
                        val payments = parsePaymentsXml(paymentsXml)
                        setupRecyclerView(payments)
                    } else {
                        Toast.makeText(this, "Не удалось загрузить историю платежей", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    showLoading(false)
                    Toast.makeText(this, "Ошибка загрузки данных", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun parsePaymentsXml(xmlString: String): List<Payment> {
        val payments = mutableListOf<Payment>()
        
        try {
            val factory = SAXParserFactory.newInstance()
            factory.isNamespaceAware = false
            val parser = factory.newSAXParser()
            val xmlReader = parser.xmlReader
            val handler = PaymentSaxHandler()
            xmlReader.contentHandler = handler
            xmlReader.parse(InputSource(StringReader(xmlString)))
            
            // Extract payments from the parsed data
            val paymentNodes = handler.getParsedData().getElementsByTagName("payment")
            for (i in 0 until paymentNodes.length) {
                val paymentNode = paymentNodes.item(i)
                val attributes = paymentNode.attributes
                
                val id = attributes.getNamedItem("id")?.nodeValue ?: ""
                val date = attributes.getNamedItem("date")?.nodeValue ?: ""
                val amount = attributes.getNamedItem("amount")?.nodeValue ?: ""
                val method = attributes.getNamedItem("method")?.nodeValue ?: ""
                val status = attributes.getNamedItem("status")?.nodeValue ?: ""
                
                payments.add(Payment(id, date, amount, method, status))
            }
        } catch (e: Exception) {
            Log.e("PaymentsHistory", "Error parsing payments XML: ${e.message}")
            
            // Fallback: try parsing as JSON if XML parsing fails
            try {
                val json = JSONObject(xmlString)
                if (json.has("payments")) {
                    val paymentsArray = json.getJSONArray("payments")
                    for (i in 0 until paymentsArray.length()) {
                        val payment = paymentsArray.getJSONObject(i)
                        payments.add(
                            Payment(
                                payment.optString("id", ""),
                                payment.optString("date", ""),
                                payment.optString("amount", ""),
                                payment.optString("method", ""),
                                payment.optString("status", "")
                            )
                        )
                    }
                }
            } catch (jsonEx: Exception) {
                Log.e("PaymentsHistory", "Error parsing payments as JSON: ${jsonEx.message}")
            }
        }
        
        return payments
    }

    private fun setupRecyclerView(payments: List<Payment>) {
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = PaymentAdapter(payments)
    }

    private fun showLoading(show: Boolean) {
        if (show) {
            recyclerView.visibility = android.view.View.GONE
            progressBar.visibility = android.view.View.VISIBLE
        } else {
            recyclerView.visibility = android.view.View.VISIBLE
            progressBar.visibility = android.view.View.GONE
        }
    }
}

class PaymentSaxHandler : org.xml.sax.helpers.DefaultHandler() {
    private val parsedData = mutableListOf<String>()
    private var currentElement = ""
    private var currentContent = ""

    override fun startElement(uri: String?, localName: String?, qName: String?, attributes: org.xml.sax.Attributes?) {
        currentElement = qName
    }

    override fun characters(ch: CharArray?, start: Int, length: Int) {
        currentContent += String(ch!!, start, length)
    }

    override fun endElement(uri: String?, localName: String?, qName: String?) {
        if (currentElement == "payment") {
            parsedData.add(currentContent)
        }
        currentContent = ""
    }

    fun getParsedData(): org.w3c.dom.Document {
        // This is a simplified implementation - in a real app you'd want to properly implement this
        return org.w3c.dom.Document() // Placeholder
    }
}