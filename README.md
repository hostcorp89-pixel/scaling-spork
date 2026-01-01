# iG26 Personal Account Web Application

This is a web application that allows iG26 subscribers to work with their personal account through the official XMLAgent API. The application provides a user-friendly interface to access account information, make payments, and manage various account features.

## Features

- **Authentication**: Secure login using iG26 credentials
- **Profile Management**: View personal information, account number, balance, and connection status
- **Payment History**: View payment history and transaction details
- **Announcements**: View public announcements and mark them as read
- **Support Tickets**: View support tickets and responses
- **Credit Management**: Check credit eligibility and request temporary credit
- **Card Payments**: Add funds using payment cards
- **OpayZ Integration**: Online payment options

## Architecture

The application consists of two main parts:

### Backend (FastAPI)
- Proxies all requests to XMLAgent API
- Parses XML responses and converts to JSON
- Manages user sessions
- Handles authentication and security

### Frontend (React)
- Responsive user interface
- Tab-based navigation
- Secure communication with backend
- Session management

## Requirements

- Python 3.8+
- Node.js 16+
- npm or yarn

## Installation

### Backend Setup

1. Navigate to the backend directory:
```bash
cd /workspace/backend
```

2. Install Python dependencies:
```bash
pip install -r requirements.txt
```

3. Run the backend server:
```bash
python main.py
```

The backend will start on `http://localhost:8000`.

### Frontend Setup

1. Navigate to the frontend directory:
```bash
cd /workspace/frontend
```

2. Install JavaScript dependencies:
```bash
npm install
```

3. Start the development server:
```bash
npm run dev
```

The frontend will start on `http://localhost:3000`.

## API Endpoints

The backend provides the following endpoints:

- `POST /api/login` - Authenticate user
- `GET /api/profile` - Get user profile
- `GET /api/payments` - Get payment history
- `GET /api/announcements` - Get announcements
- `POST /api/announcements/read-all` - Mark all announcements as read
- `GET /api/tickets` - Get support tickets
- `GET /api/opayz` - Get available payment methods
- `GET /api/agent-assigned` - Get agent assigned data
- `GET /api/ukv` - Get UKV data
- `GET /api/credit/check` - Check credit eligibility
- `POST /api/credit/request` - Request credit
- `POST /api/paycard` - Pay with card
- `GET /api/health` - Health check

## Security

- User credentials are not stored
- Sessions are short-lived (1 hour)
- All API requests are proxied through the backend
- HTTPS is required for production

## Android Application

The project also includes an Android application that wraps the web interface using WebView. This allows users to access their iG26 account through a native Android app.

### Android App Features

- Full access to iG26 personal account functionality
- WebView-based interface for the web application
- JavaScript and DOM storage enabled
- Responsive design that works on mobile devices
- Back button navigation support

### Building the Android App

1. Navigate to the android directory: `cd android`
2. Run the build script: `./build_apk.sh`
3. The APK will be created at `app/build/outputs/apk/debug/app-debug.apk`

### Running the Android App

1. Make sure the backend server is running (from the parent directory)
2. Install the APK on your Android device or emulator
3. Launch the app to access your iG26 personal account

## Usage

1. Start both backend and frontend servers
2. Navigate to `http://localhost:3000`
3. Enter your iG26 login credentials
4. Access your account information and features

## Development

The application is built with:

- **Backend**: FastAPI, Python
- **Frontend**: React, Tailwind CSS, Vite
- **API**: XMLAgent API proxy
- **Authentication**: Bearer token with session management

## License

This project is licensed under the MIT License.