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
        // For SMS authentication, we might need to get credentials differently
        login = intent.getStringExtra("login") ?: ""
        password = intent.getStringExtra("password") ?: ""

        // If login and password are not provided, try to get from shared preferences
        if (login.isEmpty() || password.isEmpty()) {
            val sharedPref = getSharedPreferences("ubilling_auth", android.content.Context.MODE_PRIVATE)
            login = sharedPref.getString("login", "") ?: ""
            password = sharedPref.getString("password", "") ?: ""
        }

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
            val parsedPayments = handler.getPayments()
            payments.addAll(parsedPayments)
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
    private val payments = mutableListOf<Payment>()
    private var currentElement = ""
    private var currentId = ""
    private var currentDate = ""
    private var currentAmount = ""
    private var currentMethod = ""
    private var currentStatus = ""
    private var tempContent = ""

    override fun startElement(uri: String?, localName: String?, qName: String?, attributes: org.xml.sax.Attributes?) {
        currentElement = qName ?: ""
        if (currentElement == "payment") {
            // Initialize new payment attributes when starting a new payment element
            currentId = ""
            currentDate = ""
            currentAmount = ""
            currentMethod = ""
            currentStatus = ""
            
            // Extract attributes if they exist
            for (i in 0 until (attributes?.length ?: 0)) {
                when (attributes?.getQName(i)) {
                    "id" -> currentId = attributes?.getValue(i) ?: ""
                    "date" -> currentDate = attributes?.getValue(i) ?: ""
                    "amount" -> currentAmount = attributes?.getValue(i) ?: ""
                    "method" -> currentMethod = attributes?.getValue(i) ?: ""
                    "status" -> currentStatus = attributes?.getValue(i) ?: ""
                }
            }
        }
    }

    override fun characters(ch: CharArray?, start: Int, length: Int) {
        if (ch != null) {
            tempContent += String(ch, start, length)
        }
    }

    override fun endElement(uri: String?, localName: String?, qName: String?) {
        when (qName) {
            "id" -> currentId = tempContent.trim()
            "date" -> currentDate = tempContent.trim()
            "amount" -> currentAmount = tempContent.trim()
            "method" -> currentMethod = tempContent.trim()
            "status" -> currentStatus = tempContent.trim()
            "payment" -> {
                // Add the completed payment to the list
                payments.add(Payment(currentId, currentDate, currentAmount, currentMethod, currentStatus))
            }
        }
        tempContent = ""
    }

    fun getPayments(): List<Payment> = payments
}