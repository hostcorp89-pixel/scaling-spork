package com.ubilling.app

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.ubilling.app.api.UserData

class AccountDetailsActivity : AppCompatActivity() {

    private lateinit var textLogin: TextView
    private lateinit var textRealName: TextView
    private lateinit var textBalance: TextView
    private lateinit var textAccountState: TextView
    private lateinit var textTariff: TextView
    private lateinit var textTraffic: TextView
    private lateinit var textContract: TextView
    private lateinit var textEmail: TextView
    private lateinit var textPhone: TextView
    private lateinit var textMobile: TextView
    private lateinit var textAddress: TextView
    private lateinit var textCredit: TextView
    private lateinit var textCreditExpire: TextView
    private lateinit var textAccountExpire: TextView
    private lateinit var textCurrency: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_account_details)

        initViews()
        loadAccountData()
    }

    private fun initViews() {
        textLogin = findViewById(R.id.text_login)
        textRealName = findViewById(R.id.text_realname)
        textBalance = findViewById(R.id.text_balance)
        textAccountState = findViewById(R.id.text_account_state)
        textTariff = findViewById(R.id.text_tariff)
        textTraffic = findViewById(R.id.text_traffic)
        textContract = findViewById(R.id.text_contract)
        textEmail = findViewById(R.id.text_email)
        textPhone = findViewById(R.id.text_phone)
        textMobile = findViewById(R.id.text_mobile)
        textAddress = findViewById(R.id.text_address)
        textCredit = findViewById(R.id.text_credit)
        textCreditExpire = findViewById(R.id.text_credit_expire)
        textAccountExpire = findViewById(R.id.text_account_expire)
        textCurrency = findViewById(R.id.text_currency)
    }

    private fun loadAccountData() {
        // Получаем данные из intent или из локального хранилища
        // Для примера используем тестовые данные
        val userData = intent.getParcelableExtra<UserData>("user_data")
        
        if (userData != null) {
            updateUIWithUserData(userData)
        }
    }

    private fun updateUIWithUserData(userData: UserData) {
        textLogin.text = "Логин: ${userData.login}"
        textRealName.text = "ФИО: ${userData.realName}"
        textBalance.text = "Баланс: ${userData.cash} ${userData.currency}"
        textAccountState.text = "Статус аккаунта: ${userData.accountState}"
        textTariff.text = "Тариф: ${userData.tariff}"
        textTraffic.text = "Трафик: ${userData.trafficTotal}"
        textContract.text = "Договор: ${userData.contract}"
        textEmail.text = "Email: ${userData.email}"
        textPhone.text = "Телефон: ${userData.phone}"
        textMobile.text = "Мобильный: ${userData.mobile}"
        textAddress.text = "Адрес: ${userData.address}"
        textCredit.text = "Кредит: ${userData.credit} ${userData.currency}"
        textCreditExpire.text = "Кредит до: ${userData.creditExpire}"
        textAccountExpire.text = "Аккаунт до: ${userData.accountExpire}"
        textCurrency.text = "Валюта: ${userData.currency}"
    }
}