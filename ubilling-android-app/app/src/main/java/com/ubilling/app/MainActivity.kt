package com.ubilling.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.ubilling.app.api.UbillingApi
import com.ubilling.app.api.UserData

class MainActivity : AppCompatActivity() {

    private lateinit var loginInput: TextInputEditText
    private lateinit var passwordInput: TextInputEditText
    private lateinit var loginButton: Button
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
        loginInput = findViewById(R.id.login_input)
        passwordInput = findViewById(R.id.password_input)
        loginButton = findViewById(R.id.login_button)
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
        loginButton.setOnClickListener {
            performLogin()
        }

        logoutButton.setOnClickListener {
            performLogout()
        }
        
        paymentsButton.setOnClickListener {
            if (isLoggedIn) {
                val intent = Intent(this, PaymentsHistoryActivity::class.java)
                intent.putExtra("login", loginInput.text.toString())
                intent.putExtra("password", passwordInput.text.toString())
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

    private fun performLogin() {
        val login = loginInput.text.toString().trim()
        val password = passwordInput.text.toString().trim()

        if (login.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Пожалуйста, введите логин и пароль", Toast.LENGTH_SHORT).show()
            return
        }

        // Show progress bar
        showLoading(true)

        // Perform login in background thread
        Thread {
            try {
                val isAuthenticated = ubillingApi.authenticateUser(login, password)
                
                runOnUiThread {
                    showLoading(false)
                    if (isAuthenticated) {
                        loadUserData(login, password)
                        showMainContent()
                    } else {
                        Toast.makeText(this, getString(R.string.error_login), Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    showLoading(false)
                    Toast.makeText(this, getString(R.string.error_network), Toast.LENGTH_SHORT).show()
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
        loginInput.text?.clear()
        passwordInput.text?.clear()
        isLoggedIn = false
        currentUserData = null
    }

    private fun showLoading(show: Boolean) {
        if (show) {
            progressBar.visibility = View.VISIBLE
            loginButton.isEnabled = false
        } else {
            progressBar.visibility = View.GONE
            loginButton.isEnabled = true
        }
    }
}