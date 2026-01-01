# API-методы Ubilling Android-приложения

## Обзор

Приложение использует Ubilling XMLAgent API для взаимодействия с биллинговой системой. Все запросы выполняются через HTTP-запросы к серверу Ubilling с использованием XMLAgent интерфейса.

## Базовый URL

```
https://my.ig26.ru
```

## Методы аутентификации

### 1. Отправка SMS-кода
```
POST /sms_login.php
Content-Type: application/x-www-form-urlencoded

phone={formatted_phone_number}
```

**Параметры:**
- `phone` - отформатированный номер телефона в формате +7XXXXXXXXXX

**Возвращаемое значение:**
- `SmsAuthResult` с информацией об успешной отправке кода

### 2. Проверка SMS-кода
```
POST /sms_login.php
Content-Type: application/x-www-form-urlencoded

phone={formatted_phone_number}&sms_code={sms_code}
```

**Параметры:**
- `phone` - отформатированный номер телефона
- `sms_code` - введенный пользователем SMS-код

**Возвращаемое значение:**
- `SmsAuthResult` с результатом проверки кода

### 3. Аутентификация по логину/паролю
```
GET /?xmlagent=true&uberlogin={login}&uberpassword={md5_password}
```

**Параметры:**
- `login` - логин пользователя
- `password` - MD5-хэш пароля пользователя

**Возвращаемое значение:**
- Boolean результат аутентификации

## Методы получения данных

### 1. Получение данных пользователя
```
GET /?xmlagent=true&uberlogin={login}&uberpassword={md5_password}
```

**Параметры:**
- `login` - логин пользователя
- `password` - MD5-хэш пароля пользователя

**Возвращаемое значение:**
- XML-ответ с информацией об аккаунте, который парсится в `UserData`

**Структура возвращаемых данных:**
```xml
<login>логин</login>
<realname>ФИО</realname>
<cash>баланс</cash>
<accountstate>статус аккаунта</accountstate>
<tariff>текущий тариф</tariff>
<trafftotal>потребленный трафик</trafftotal>
<contract>номер договора</contract>
<email>email</email>
<phone>телефон</phone>
<mobile>мобильный телефон</mobile>
<address>адрес</address>
<credit>кредит</credit>
<creditexpire>дата окончания кредита</creditexpire>
<accountexpire>дата окончания аккаунта</accountexpire>
<currency>валюта</currency>
```

### 2. Получение истории платежей
```
GET /?xmlagent=true&payments=true&uberlogin={login}&uberpassword={md5_password}
```

**Параметры:**
- `login` - логин пользователя
- `password` - MD5-хэш пароля пользователя

**Возвращаемое значение:**
- XML-ответ с историей платежей

**Структура возвращаемых данных:**
```xml
<payment id="ID" date="Дата" amount="Сумма" method="Метод" status="Статус">
    <id>ID</id>
    <date>Дата</date>
    <amount>Сумма</amount>
    <method>Метод</method>
    <status>Статус</status>
</payment>
```

### 3. Получение тикетов
```
GET /?xmlagent=true&tickets=true&uberlogin={login}&uberpassword={md5_password}
```

**Параметры:**
- `login` - логин пользователя
- `password` - MD5-хэш пароля пользователя

**Возвращаемое значение:**
- XML-ответ со списком тикетов

### 4. Получение списка тарифов
```
GET /?xmlagent=true&tariffs=true&uberlogin={login}&uberpassword={md5_password}
```

**Параметры:**
- `login` - логин пользователя
- `password` - MD5-хэш пароля пользователя

**Возвращаемое значение:**
- XML-ответ со списком доступных тарифов

### 5. Смена тарифа
```
GET /?xmlagent=true&changetariff=true&tariffid={tariff_id}&uberlogin={login}&uberpassword={md5_password}
```

**Параметры:**
- `tariffid` - ID нового тарифа
- `login` - логин пользователя
- `password` - MD5-хэш пароля пользователя

**Возвращаемое значение:**
- Boolean результат операции

### 6. Получение графиков потребления
```
GET /?xmlagent=true&consumption=true&uberlogin={login}&uberpassword={md5_password}
```

**Параметры:**
- `login` - логин пользователя
- `password` - MD5-хэш пароля пользователя

**Возвращаемое значение:**
- XML-ответ с данными о потреблении

### 7. Оплата услуг
```
GET /?xmlagent=true&makepayment=true&amount={amount}&uberlogin={login}&uberpassword={md5_password}
```

**Параметры:**
- `amount` - сумма оплаты
- `login` - логин пользователя
- `password` - MD5-хэш пароля пользователя

**Возвращаемое значение:**
- Boolean результат операции

### 8. Получение уведомлений
```
GET /?xmlagent=true&notifications=true&uberlogin={login}&uberpassword={md5_password}
```

**Параметры:**
- `login` - логин пользователя
- `password` - MD5-хэш пароля пользователя

**Возвращаемое значение:**
- XML-ответ с уведомлениями

## Форматирование номера телефона

Все номера телефонов форматируются следующим образом:
- 10 цифр → +7XXXXXXXXXX
- 11 цифр, начинающихся с 8 → +7XXXXXXXXXX
- 11 цифр, начинающихся с 7 → +7XXXXXXXXXX
- 11 цифр, начинающихся с 9 → +7XXXXXXXXXX
- Все остальные → +7 + цифры

## Хэширование паролей

Пароли хэшируются с использованием MD5 алгоритма для совместимости с XMLAgent:
```kotlin
private fun md5Hash(input: String): String {
    val md = MessageDigest.getInstance("MD5")
    val digest = md.digest(input.toByteArray())
    val sb = StringBuilder()
    for (b in digest) {
        sb.append(String.format("%02x", b))
    }
    return sb.toString()
}
```

## Обработка ошибок

Каждый API-метод включает обработку следующих типов ошибок:
- Сетевые ошибки (таймауты, отсутствие соединения)
- Ошибки аутентификации (неправильный логин/пароль)
- Ошибки сервера (некорректные ответы)
- Ошибки парсинга (некорректный формат данных)

## Безопасность

- Все пароли передаются в MD5-хэшированном виде
- Проверка подлинности при каждом обращении к API
- Использование HTTPS для всех запросов
- Хранение данных авторизации в защищенных SharedPreferences