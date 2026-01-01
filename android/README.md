# iG26 Личный кабинет Android Application

This is an Android wrapper application for the iG26 personal account web application. It allows users to access their iG26 account through a native Android app using WebView.

## Features

- Full access to iG26 personal account functionality
- WebView-based interface for the web application
- JavaScript and DOM storage enabled
- Responsive design that works on mobile devices
- Back button navigation support

## Prerequisites

- Android Studio or command-line build tools
- Android SDK with API level 21+ (Android 5.0+)
- Access to the iG26 backend server (running on http://10.0.2.2:8000 by default)

## Build Instructions

1. Clone or download this repository
2. Open the project in Android Studio or navigate to the project directory
3. Run the following command to build the APK:

```bash
./gradlew assembleDebug
```

Or for release build:

```bash
./gradlew assembleRelease
```

## Configuration

The application loads the web interface from `http://10.0.2.2:8000` by default. This address points to the host machine's localhost where the backend server is expected to run.

If you need to change the URL, modify the `webView.loadUrl()` call in `MainActivity.java`.

## Running the Application

1. Make sure the backend server is running (from the parent directory)
2. Install the APK on your Android device or emulator
3. Launch the app to access your iG26 personal account

## Troubleshooting

- If the app can't connect to the server, ensure the backend is running and accessible
- For emulator testing, the URL uses `http://10.0.2.2:8000` which maps to the host's localhost
- For physical devices, you may need to change the URL to point to your actual server IP address