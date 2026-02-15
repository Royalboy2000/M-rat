# USSD Tool PoC

This Android application serves as a security research tool to demonstrate USSD automation and UI overlay vulnerabilities.

## Features

1.  **USSD Automation**: Uses an Accessibility Service to detect USSD pop-ups (specifically looking for text like "Send Money" or "Send") and programmatically interact with them.
2.  **Overlay Injection**: Displays a system alert window (overlay) on top of other apps, mocking a "Security Verification" screen to capture user input.

## Setup Instructions

### 1. Build and Install

Build the project using Android Studio or Gradle:
```bash
./gradlew installDebug
```

### 2. Enable Permissions

For the PoC to work, you must manually enable the following permissions in Android Settings:

#### Accessibility Service
1.  Go to **Settings** -> **Accessibility**.
2.  Find **USSD Tool** (or the name of the service) in the list of downloaded apps/services.
3.  Toggle the switch to **On**.
4.  Allow the requested permissions.

#### Display over other apps (Overlay)
1.  Open the app.
2.  Click "Trigger USSD".
3.  If the permission is not granted, you will be redirected to the "Display over other apps" settings page.
4.  Find **USSD Tool** and toggle "Allow display over other apps".

### 3. Usage

1.  Open the **USSD Tool** app.
2.  Tap the **Trigger USSD (*334#)** button.
    - This initiates a USSD call.
    - If the Accessibility Service is enabled, it will attempt to automate interactions if it detects the target text.
    - The Overlay Service will also start, displaying a fake verification screen.
3.  Interact with the overlay to see logged input in `logcat` under the tag `OverlayService`.

## Disclaimer

This tool is for educational and security research purposes only. Do not use it for malicious activities.
