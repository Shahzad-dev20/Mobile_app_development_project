# Build and install

This Android application scores approved deals on-device. It bundles the fitted Random Forest and its preprocessing, so assessment does not require the web backend or an internet connection. Assessment history is stored locally on the device and is not synchronized.

## Build the debug APK

Requirements: Node.js, Android Studio, an Android SDK, and an Android device running Android 8 or later.

From PowerShell in this folder:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
npm install
npm run android:debug
```

The APK is created at `android\app\build\outputs\apk\debug\app-debug.apk`. Copy it to an Android phone and open it to install. For USB installation with Android Debug Bridge:

```powershell
adb install -r android\app\build\outputs\apk\debug\app-debug.apk
```

## Verify or replace the model

`npm run test:model` checks the mobile inference result against three reference predictions from the checked-in scikit-learn pipeline.

If the model is retrained, replace `models\cancellation_model_pipeline.pkl` and regenerate the mobile asset from this folder:

```powershell
py -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r requirements-model-export.txt
.\.venv\Scripts\python.exe scripts\export_model.py
npm run test:model
npm run android:debug
```

The exporter requires scikit-learn 1.7.2, as pinned in `requirements-model-export.txt`. Only load pickle files from a trusted source.