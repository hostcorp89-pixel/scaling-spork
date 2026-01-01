package com.ubilling.app.api

import android.util.Log
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class UserData(
    val login: String = "",
    val realName: String = "",
    val cash: String = "",
    val accountState: String = "",
    val tariff: String = "",
    val trafficTotal: String = "",
    val contract: String = "",
    val email: String = "",
    val phone: String = "",
    val mobile: String = "",
    val address: String = "",
    val credit: String = "",
    val creditExpire: String = "",
    val accountExpire: String = "",
    val currency: String = ""
) : Parcelable

class UbillingApi {
    companion object {
        private const val TAG = "UbillingApi"
        private const val BASE_URL = "https://my.ig26.ru"
    }

    fun authenticateUser(login: String, password: String): Boolean {
        return try {
            val passwordHash = md5Hash(password)
            val url = "$BASE_URL/?xmlagent=true&uberlogin=$login&uberpassword=$passwordHash"
            
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("User-Agent", "Ubilling Android App")
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = StringBuilder()
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    response.append(line)
                }
                reader.close()

                !response.toString().contains("ERROR_WRONG_UBERAUTH")
            } else {
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Authentication error: ${e.message}")
            false
        }
    }

    fun getUserData(login: String, password: String): UserData? {
        return try {
            val passwordHash = md5Hash(password)
            val url = "$BASE_URL/?xmlagent=true&uberlogin=$login&uberpassword=$passwordHash"
            
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("User-Agent", "Ubilling Android App")
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = StringBuilder()
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    response.append(line)
                }
                reader.close()

                if (!response.toString().contains("ERROR_WRONG_UBERAUTH")) {
                    parseUserData(response.toString())
                } else {
                    null
                }
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Get user data error: ${e.message}")
            null
        }
    }

    fun getUserPayments(login: String, password: String): String? {
        return try {
            val passwordHash = md5Hash(password)
            val url = "$BASE_URL/?xmlagent=true&payments=true&uberlogin=$login&uberpassword=$passwordHash"
            
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("User-Agent", "Ubilling Android App")
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = StringBuilder()
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    response.append(line)
                }
                reader.close()

                if (!response.toString().contains("ERROR_WRONG_UBERAUTH")) {
                    response.toString()
                } else {
                    null
                }
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Get user payments error: ${e.message}")
            null
        }
    }
    
    fun getUserTickets(login: String, password: String): String? {
        return try {
            val passwordHash = md5Hash(password)
            val url = "$BASE_URL/?xmlagent=true&tickets=true&uberlogin=$login&uberpassword=$passwordHash"
            
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("User-Agent", "Ubilling Android App")
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = StringBuilder()
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    response.append(line)
                }
                reader.close()

                if (!response.toString().contains("ERROR_WRONG_UBERAUTH")) {
                    response.toString()
                } else {
                    null
                }
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Get user tickets error: ${e.message}")
            null
        }
    }
    
    fun getTariffList(login: String, password: String): String? {
        return try {
            val passwordHash = md5Hash(password)
            val url = "$BASE_URL/?xmlagent=true&tariffs=true&uberlogin=$login&uberpassword=$passwordHash"
            
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("User-Agent", "Ubilling Android App")
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = StringBuilder()
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    response.append(line)
                }
                reader.close()

                if (!response.toString().contains("ERROR_WRONG_UBERAUTH")) {
                    response.toString()
                } else {
                    null
                }
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Get tariff list error: ${e.message}")
            null
        }
    }
    
    fun changeTariff(login: String, password: String, tariffId: String): Boolean {
        return try {
            val passwordHash = md5Hash(password)
            val url = "$BASE_URL/?xmlagent=true&changetariff=true&tariffid=$tariffId&uberlogin=$login&uberpassword=$passwordHash"
            
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("User-Agent", "Ubilling Android App")
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = StringBuilder()
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    response.append(line)
                }
                reader.close()

                !response.toString().contains("ERROR")
            } else {
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Change tariff error: ${e.message}")
            false
        }
    }
    
    fun getConsumptionGraph(login: String, password: String): String? {
        return try {
            val passwordHash = md5Hash(password)
            val url = "$BASE_URL/?xmlagent=true&consumption=true&uberlogin=$login&uberpassword=$passwordHash"
            
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("User-Agent", "Ubilling Android App")
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = StringBuilder()
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    response.append(line)
                }
                reader.close()

                if (!response.toString().contains("ERROR_WRONG_UBERAUTH")) {
                    response.toString()
                } else {
                    null
                }
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Get consumption graph error: ${e.message}")
            null
        }
    }
    
    fun makePayment(login: String, password: String, amount: String): Boolean {
        return try {
            val passwordHash = md5Hash(password)
            val url = "$BASE_URL/?xmlagent=true&makepayment=true&amount=$amount&uberlogin=$login&uberpassword=$passwordHash"
            
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("User-Agent", "Ubilling Android App")
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = StringBuilder()
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    response.append(line)
                }
                reader.close()

                !response.toString().contains("ERROR")
            } else {
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Make payment error: ${e.message}")
            false
        }
    }
    
    fun getUserNotifications(login: String, password: String): String? {
        return try {
            val passwordHash = md5Hash(password)
            val url = "$BASE_URL/?xmlagent=true&notifications=true&uberlogin=$login&uberpassword=$passwordHash"
            
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("User-Agent", "Ubilling Android App")
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = StringBuilder()
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    response.append(line)
                }
                reader.close()

                if (!response.toString().contains("ERROR_WRONG_UBERAUTH")) {
                    response.toString()
                } else {
                    null
                }
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Get user notifications error: ${e.message}")
            null
        }
    }

    private fun parseUserData(xmlResponse: String): UserData {
        val userData = UserData()
        
        // Create a mutable map to store the parsed data
        val dataMap = mutableMapOf<String, String>()
        
        // Define the fields we want to extract
        val fields = listOf(
            "login", "realname", "cash", "accountstate", "tariff", 
            "trafftotal", "contract", "email", "phone", "mobile", 
            "address", "credit", "creditexpire", "accountexpire", "currency"
        )
        
        for (field in fields) {
            val startTag = "<$field>"
            val endTag = "</$field>"
            val startIndex = xmlResponse.indexOf(startTag)
            val endIndex = xmlResponse.indexOf(endTag)
            
            if (startIndex != -1 && endIndex != -1) {
                val value = xmlResponse.substring(startIndex + startTag.length, endIndex)
                dataMap[field] = value
            }
        }

        return UserData(
            login = dataMap["login"] ?: "",
            realName = dataMap["realname"] ?: "",
            cash = dataMap["cash"] ?: "",
            accountState = dataMap["accountstate"] ?: "",
            tariff = dataMap["tariff"] ?: "",
            trafficTotal = dataMap["trafftotal"] ?: "",
            contract = dataMap["contract"] ?: "",
            email = dataMap["email"] ?: "",
            phone = dataMap["phone"] ?: "",
            mobile = dataMap["mobile"] ?: "",
            address = dataMap["address"] ?: "",
            credit = dataMap["credit"] ?: "",
            creditExpire = dataMap["creditexpire"] ?: "",
            accountExpire = dataMap["accountexpire"] ?: "",
            currency = dataMap["currency"] ?: ""
        )
    }

    private fun md5Hash(input: String): String {
        val md = MessageDigest.getInstance("MD5")
        val digest = md.digest(input.toByteArray())
        val sb = StringBuilder()
        for (b in digest) {
            sb.append(String.format("%02x", b))
        }
        return sb.toString()
    }
}