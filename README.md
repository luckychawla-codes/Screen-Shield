# Privacy Service - Screen Shield

A high-security Android service designed to protect sensitive information by preventing unauthorized screen captures and recordings.

## Features

- **Screen Capture Prevention**: Disables screenshots and screen recordings system-wide.
- **Enterprise Grade Security**: Implements Device Policy Manager (DPM) for robust policy enforcement.
- **Lightweight & Efficient**: Minimal battery consumption and background footprint.
- **Privacy Focused**: **Completely Offline.** No data collection, no storage, no transmission.
- **Copyright**: © 2026 Lucky IT Solutions.

## Legal Information

This application is built with a "Privacy First" architecture.
- **Privacy Policy**: [Read here](PRIVACY_POLICY.md)
- **Terms & Conditions**: [Read here](TERMS_AND_CONDITIONS.md)
- **Contact**: luckychawla@zohomail.in

## Installation

### Prerequisites

- Android 7.0 (API 24) or higher.
- Java 21 or higher.
- Gradle 8.7 or higher.

### Building from Source

1. Clone the repository.
2. Open the project in Android Studio.
3. Build the project using the Gradle wrapper:
   ```bash
   ./gradlew assembleRelease
   ```

## Signing

To build a signed APK for release, create a file named `keystore.properties` in the root directory (this file is ignored by Git). Add the following properties:

```properties
storeFile=keystore/keystore.p12
storePassword=your_store_password
keyAlias=your_key_alias
keyPassword=your_key_password
```

Note: The app is configured to support **PKCS12** (`.p12`) keystores. Place your keystore file in the `keystore/` directory (ignored by Git) and specify the path in `storeFile`.

## Verification

To verify that your APK is correctly signed, you can use the `apksigner` tool (found in your Android SDK build-tools):

```powershell
# Path to apksigner (example for version 34.0.0)
$apksigner = "$env:LOCALAPPDATA\Android\Sdk\build-tools\34.0.0\apksigner.bat"

# Verify the release APK
& $apksigner verify --verbose --print-certs app/build/outputs/apk/release/app-release.apk
```

## Configuration

The application requires **Device Administrator** privileges to enforce screen capture policies. Upon first launch, the app will prompt for the necessary permissions.

## License

Copyright © 2026 Lucky IT Solutions. All rights reserved.
