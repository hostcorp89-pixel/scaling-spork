package com.ubilling.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.ubilling.app.api.UbillingApi
import com.ubilling.app.api.UserData

class MainActivity : AppCompatActivity() {

    private lateinit var phoneInput: TextInputEditText
    private lateinit var smsCodeInput: TextInputEditText
    private lateinit var sendCodeButton: Button
    private lateinit var verifyCodeButton: Button
    private lateinit var phoneInputLayout: TextInputLayout
    private lateinit var smsCodeInputLayout: TextInputLayout
    private lateinit var logoutButton: Button
    private lateinit var paymentsButton: Button
    private lateinit var ticketsButton: Button
    private lateinit var profileButton: Button
    private lateinit var changeTariffButton: Button
    private lateinit var loginLayout: LinearLayout
    private lateinit var mainContent: LinearLayout
    private lateinit var progressBar: ProgressBar
    private lateinit var balanceText: TextView
    private lateinit var accountStatusText: TextView
    private lateinit var tariffText: TextView
    private lateinit var trafficText: TextView
    private lateinit var contractText: TextView

    private var isLoggedIn = false
    private val ubillingApi = UbillingApi()
    private var currentUserData: UserData? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupClickListeners()
    }

    private fun initViews() {
        phoneInput = findViewById(R.id.phone_input)
        smsCodeInput = findViewById(R.id.sms_code_input)
        sendCodeButton = findViewById(R.id.send_code_button)
        verifyCodeButton = findViewById(R.id.verify_code_button)
        phoneInputLayout = findViewById(R.id.phone_input_layout)
        smsCodeInputLayout = findViewById(R.id.sms_code_input_layout)
        logoutButton = findViewById(R.id.logout_button)
        paymentsButton = findViewById(R.id.payments_button)
        ticketsButton = findViewById(R.id.tickets_button)
        profileButton = findViewById(R.id.profile_button)
        changeTariffButton = findViewById(R.id.change_tariff_button)
        loginLayout = findViewById(R.id.login_layout)
        mainContent = findViewById(R.id.main_content)
        progressBar = findViewById(R.id.progress_bar)
        balanceText = findViewById(R.id.balance_text)
        accountStatusText = findViewById(R.id.account_status_text)
        tariffText = findViewById(R.id.tariff_text)
        trafficText = findViewById(R.id.traffic_text)
        contractText = findViewById(R.id.contract_text)
        
        // Make balance text clickable to view full account details
        balanceText.setOnClickListener {
            if (currentUserData != null) {
                val intent = Intent(this, AccountDetailsActivity::class.java)
                intent.putExtra("user_data", currentUserData)
                startActivity(intent)
            }
        }
    }

    private fun setupClickListeners() {
        sendCodeButton.setOnClickListener {
            sendSmsCode()
        }

        verifyCodeButton.setOnClickListener {
            verifySmsCode()
        }

        logoutButton.setOnClickListener {
            performLogout()
        }
        
        paymentsButton.setOnClickListener {
            if (isLoggedIn) {
                val intent = Intent(this, PaymentsHistoryActivity::class.java)
                // Pass the login from the current user data
                val login = currentUserData?.login ?: ""
                // Get password from shared preferences if available
                val sharedPref = getSharedPreferences("ubilling_auth", android.content.Context.MODE_PRIVATE)
                val password = sharedPref.getString("password", "") ?: ""
                
                intent.putExtra("login", login)
                intent.putExtra("password", password)
                startActivity(intent)
            }
        }
        
        ticketsButton.setOnClickListener {
            if (isLoggedIn) {
                Toast.makeText(this, "Функция тикетов в разработке", Toast.LENGTH_SHORT).show()
            }
        }
        
        profileButton.setOnClickListener {
            if (isLoggedIn) {
                val intent = Intent(this, AccountDetailsActivity::class.java)
                intent.putExtra("user_data", currentUserData)
                startActivity(intent)
            }
        }
        
        changeTariffButton.setOnClickListener {
            if (isLoggedIn) {
                Toast.makeText(this, "Функция смены тарифа в разработке", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun sendSmsCode() {
        val phoneNumber = phoneInput.text.toString().trim()

        if (phoneNumber.isEmpty()) {
            Toast.makeText(this, "Пожалуйста, введите номер телефона", Toast.LENGTH_SHORT).show()
            return
        }

        // Show progress bar
        showLoading(true)

        // Perform sending SMS code in background thread
        Thread {
            try {
                val result = ubillingApi.sendSmsCode(phoneNumber)
                
                runOnUiThread {
                    showLoading(false)
                    if (result.success) {
                        Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                        
                        // Show the SMS code input field and verify button
                        smsCodeInputLayout.visibility = View.VISIBLE
                        verifyCodeButton.visibility = View.VISIBLE
                        
                        // Hide the phone input and send code button
                        phoneInputLayout.visibility = View.GONE
                        sendCodeButton.visibility = View.GONE
                    } else {
                        Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    showLoading(false)
                    Toast.makeText(this, "Ошибка при отправке SMS: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun verifySmsCode() {
        val phoneNumber = phoneInput.text.toString().trim()
        val smsCode = smsCodeInput.text.toString().trim()

        if (smsCode.isEmpty()) {
            Toast.makeText(this, "Пожалуйста, введите SMS код", Toast.LENGTH_SHORT).show()
            return
        }

        // Show progress bar
        showLoading(true)

        // Perform verification in background thread
        Thread {
            try {
                // Use the new method that handles both authentication and user data fetching
                val (success, userData, password) = ubillingApi.authenticateWithSmsAndFetchUserData(phoneNumber, smsCode)
                
                runOnUiThread {
                    showLoading(false)
                    if (success && userData != null) {
                        // Login successful - store user data and show main content
                        currentUserData = userData
                        
                        // Store login and password in shared preferences for other activities
                        val sharedPref = getSharedPreferences("ubilling_auth", android.content.Context.MODE_PRIVATE)
                        with(sharedPref.edit()) {
                            putString("login", userData.login)
                            putString("password", password) // This might be empty in current implementation
                            apply()
                        }
                        
                        updateUIWithUserData(userData)
                        showMainContent()
                    } else {
                        Toast.makeText(this, "Ошибка авторизации. Проверьте SMS код.", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    showLoading(false)
                    Toast.makeText(this, "Ошибка при проверке SMS кода: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun loadUserData(login: String, password: String) {
        Thread {
            try {
                val userData = ubillingApi.getUserData(login, password)
                
                runOnUiThread {
                    if (userData != null) {
                        currentUserData = userData
                        updateUIWithUserData(userData)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }.start()
    }

    private fun updateUIWithUserData(userData: UserData) {
        balanceText.text = "${getString(R.string.balance_label)} ${userData.cash} ${userData.currency}"
        accountStatusText.text = "${getString(R.string.account_status)} ${userData.accountState}"
        tariffText.text = "${getString(R.string.tariff_label)} ${userData.tariff}"
        trafficText.text = "${getString(R.string.traffic_label)} ${userData.trafficTotal}"
        contractText.text = "${getString(R.string.contract_label)} ${userData.contract}"
    }

    private fun showMainContent() {
        loginLayout.visibility = View.GONE
        mainContent.visibility = View.VISIBLE
        paymentsButton.visibility = View.VISIBLE
        ticketsButton.visibility = View.VISIBLE
        profileButton.visibility = View.VISIBLE
        changeTariffButton.visibility = View.VISIBLE
        logoutButton.visibility = View.VISIBLE
        isLoggedIn = true
    }

    private fun performLogout() {
        loginLayout.visibility = View.VISIBLE
        mainContent.visibility = View.GONE
        
        // Reset UI for SMS login flow
        phoneInput.text?.clear()
        smsCodeInput.text?.clear()
        smsCodeInputLayout.visibility = View.GONE
        verifyCodeButton.visibility = View.GONE
        phoneInputLayout.visibility = View.VISIBLE
        sendCodeButton.visibility = View.VISIBLE
        
        // Clear stored credentials
        val sharedPref = getSharedPreferences("ubilling_auth", android.content.Context.MODE_PRIVATE)
        with(sharedPref.edit()) {
            remove("login")
            remove("password")
            apply()
        }
        
        isLoggedIn = false
        currentUserData = null
    }

    private fun showLoading(show: Boolean) {
        if (show) {
            progressBar.visibility = View.VISIBLE
        } else {
            progressBar.visibility = View.GONE
        }
    }
}