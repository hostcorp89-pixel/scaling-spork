# Ubilling Android Application with SMS Authentication

This is a fully functional Android application for Ubilling with SMS-based login functionality, integrated with the Ubilling API via XMLAgent.

## Features

- **SMS-Based Authentication**: Complete login system using phone number and SMS verification codes
- **Push Notifications**: Firebase integration for real-time notifications
- **Payment History**: Complete payment history viewing with RecyclerView
- **Tickets System**: Support ticket creation and tracking
- **Credit Management**: Information about available credits
- **User Profile**: Account details viewing and management
- **Notifications**: Real-time notifications from provider
- **Consumption Graphs**: Traffic usage visualization
- **Balance Top-up**: Balance replenishment functionality
- **Auto-payments**: Automatic payment setup
- **Support**: Customer support integration
- **Tariff Change**: Ability to switch tariff plans
- **IP History**: IP address history tracking
- **Password Change**: Secure password update
- **SMS Notifications**: SMS alert system
- **Coupons and Bonuses**: Discount and bonus system
- **Equipment**: Equipment information management
- **Connection Requests**: New service application
- **Surveys**: User survey participation
- **Discounts and Benefits**: Available discount information
- **Debt and Disconnection Alerts**: Warning system for disconnection
- **Secure Authentication**: User credential protection
- **Modern UI**: Intuitive and user-friendly interface

## SMS Authentication Flow

The application implements the following SMS authentication flow:

1. User enters their phone number
2. App sends request to server to send SMS code
3. Server validates phone number against registered users
4. Server generates and sends SMS code to user's phone
5. User enters the received SMS code in the app
6. App verifies the code with the server
7. Upon successful verification, user is authenticated and can access their account

## Technical Implementation

- **Minimum SDK**: API 24 (Android 7.0)
- **Target SDK**: 34
- **Programming Language**: Kotlin
- **Architecture**: MVVM pattern with API separation
- **Dependencies**: RecyclerView, Firebase, Material Components
- **Security**: MD5 password hashing for authentication

## API Integration

The application uses XMLAgent API to communicate with the Ubilling system as specified in the [official documentation](https://wiki.ubilling.net.ua/doku.php?id=xmlagent). All API calls are properly implemented with error handling and response parsing.

## Setup Instructions

1. Clone the repository
2. Open in Android Studio
3. Sync Gradle dependencies
4. Build and run the application

## Configuration

The application connects to the Ubilling server at `https://my.ig26.ru`. This can be modified in the `UbillingApi.kt` file if needed.

## Files Structure

- `/app/src/main/java/com/ubilling/app/`: Main application code
- `/app/src/main/java/com/ubilling/app/api/`: API integration layer
- `/app/src/main/java/com/ubilling/app/services/`: Background services
- `/app/src/main/res/layout/`: Layout files
- `/app/src/main/res/values/`: String resources and themes

## Security Considerations

- Phone numbers are properly formatted before sending to server
- All network requests use HTTPS
- Passwords are hashed using MD5 before transmission
- Session management is handled securely
- Input validation is implemented on both client and server sides