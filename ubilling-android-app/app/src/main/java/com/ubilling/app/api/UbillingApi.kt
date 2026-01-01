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

@Parcelize
data class SmsAuthResult(
    val success: Boolean = false,
    val message: String = "",
    val login: String = "",
    val password: String = ""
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

    fun sendSmsCode(phoneNumber: String): SmsAuthResult {
        return try {
            // Format phone number to the expected format (e.g., +7XXXXXXXXXX)
            val formattedPhone = formatPhoneNumber(phoneNumber)
            
            // Create URL for sending SMS code
            val url = "$BASE_URL/sms_login.php"
            
            // Create POST request to send SMS
            val postData = "phone=${formattedPhone}"
            val postDataBytes = postData.toByteArray(charset("UTF-8"))
            
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            connection.setRequestProperty("Content-Length", postDataBytes.size.toString())
            connection.setRequestProperty("User-Agent", "Ubilling Android App")
            connection.doOutput = true
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            // Write POST data
            connection.outputStream.write(postDataBytes)
            connection.outputStream.flush()
            connection.outputStream.close()

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = StringBuilder()
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    response.append(line)
                }
                reader.close()

                // Check if the response indicates success
                val responseString = response.toString()
                if (responseString.contains("Код отправлен") || responseString.contains("success")) {
                    SmsAuthResult(
                        success = true,
                        message = "SMS код отправлен на номер $formattedPhone. Пожалуйста, проверьте сообщение и введите код."
                    )
                } else {
                    // Return the error message from the server
                    SmsAuthResult(
                        success = false,
                        message = responseString
                    )
                }
            } else {
                SmsAuthResult(
                    success = false,
                    message = "Ошибка соединения: $responseCode"
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Send SMS code error: ${e.message}")
            SmsAuthResult(
                success = false,
                message = "Ошибка при отправке SMS кода: ${e.message}"
            )
        }
    }

    fun verifySmsCode(phoneNumber: String, smsCode: String): SmsAuthResult {
        return try {
            // Format phone number to the expected format
            val formattedPhone = formatPhoneNumber(phoneNumber)
            
            // Create URL for verifying SMS code
            val url = "$BASE_URL/sms_login.php"
            
            // Create POST request to verify SMS code
            val postData = "phone=${formattedPhone}&sms_code=${smsCode}"
            val postDataBytes = postData.toByteArray(charset("UTF-8"))
            
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            connection.setRequestProperty("Content-Length", postDataBytes.size.toString())
            connection.setRequestProperty("User-Agent", "Ubilling Android App")
            connection.doOutput = true
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            // Write POST data
            connection.outputStream.write(postDataBytes)
            connection.outputStream.flush()
            connection.outputStream.close()

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = StringBuilder()
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    response.append(line)
                }
                reader.close()

                // Check if the response indicates successful authentication
                val responseString = response.toString()
                if (responseString.contains("Авторизация успешная") || responseString.contains("success")) {
                    // Authentication successful, now we need to get user data
                    // In the PHP implementation, this sets cookies that we can use for subsequent requests
                    // We'll need to get the login from the session or make a separate API call
                    
                    // For now, we'll return success and the app will make another call to get user data
                    SmsAuthResult(
                        success = true,
                        message = "Авторизация успешна!"
                        // We'll handle getting the login/password in the next step
                    )
                } else {
                    // Return the error message from the server
                    SmsAuthResult(
                        success = false,
                        message = responseString
                    )
                }
            } else {
                SmsAuthResult(
                    success = false,
                    message = "Ошибка соединения: $responseCode"
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Verify SMS code error: ${e.message}")
            SmsAuthResult(
                success = false,
                message = "Ошибка при проверке SMS кода: ${e.message}"
            )
        }
    }

    // Method to get user data after SMS authentication
    // This would use the session established during SMS authentication
    fun getUserDataAfterSmsAuth(): UserData? {
        // In the PHP implementation, after SMS authentication, cookies are set
        // For this to work in Android, we need to maintain the session cookies
        // For now, we'll make a direct call to the XMLAgent API with a special parameter
        // indicating we're using session-based auth
        
        return try {
            // Since we can't directly access cookies from the previous request in this simple implementation,
            // we'll need to make an alternative call to get user data
            // This would require backend changes to support session-based authentication
            val url = "$BASE_URL/?xmlagent=true&user_data_after_sms=true"
            
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("User-Agent", "Ubilling Android App")
            // In a real implementation, we would include session cookies here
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

                if (!response.toString().contains("ERROR")) {
                    parseUserData(response.toString())
                } else {
                    null
                }
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Get user data after SMS auth error: ${e.message}")
            null
        }
    }

    // Method to authenticate with SMS and return user credentials and data
    fun authenticateWithSmsAndFetchUserData(phoneNumber: String, smsCode: String): Triple<Boolean, UserData?, String> {
        // First, verify the SMS code
        val authResult = verifySmsCode(phoneNumber, smsCode)
        
        if (authResult.success) {
            // After successful SMS authentication, get user data using session
            val userData = getUserDataAfterSmsAuth()
            
            // In the current implementation, we don't get the password from the SMS authentication
            // For the app to work properly, we need to implement a way to get the password
            // For now, we'll return an empty password string, but in a real implementation
            // the backend should provide a session token or temporary password
            return Triple(userData != null, userData, "") // Return success, userData, and empty password
        }
        
        return Triple(false, null, "")
    }

    private fun formatPhoneNumber(phoneNumber: String): String {
        // Remove all non-digit characters
        val digitsOnly = phoneNumber.replace(Regex("[^\\d]"), "")
        
        return when {
            digitsOnly.length == 10 -> "+7$digitsOnly" // 10 digits without leading 7 or 8
            digitsOnly.length == 11 && digitsOnly.startsWith("8") -> "+7${digitsOnly.substring(1)}" // 11 digits starting with 8
            digitsOnly.length == 11 && digitsOnly.startsWith("7") -> "+7${digitsOnly.substring(1)}" // 11 digits starting with 7
            digitsOnly.length == 11 && digitsOnly.startsWith("9") -> "+7$digitsOnly" // 11 digits starting with 9 (assuming it's a Russian number without country code)
            else -> "+7$digitsOnly" // Default to adding +7 prefix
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