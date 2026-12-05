# EXIM Risk Mobile

An Android decision-support app for reviewing cancellation risk in approved export-credit deals. The trained Random Forest and its fitted preprocessing are bundled in the app, so scoring runs entirely on the phone without the web frontend, FastAPI service, sign-in service, or an internet connection.

> This model is for academic demonstration and prioritization research. It is not an approval, rejection, cancellation, or legal decision. A qualified human must review every result.

## Features

- On-device inference using the project's checked-in 300-tree Random Forest.
- Individual assessment form for the model's 21 approval-time features: deal amount, decision date, program, term, policy, authority, country group, tenor, interest rate, authorized ownership amounts, and deal-structure indicators.
- Risk probability, 0-100 score, and Low / Moderate / Elevated / High band.
- Overview summary and recent assessment list.
- Assessment history saved locally on the device, with a clear-history action. History is not uploaded or synchronized.
- No login, API key, backend service, or network connection is required to score a deal; form values and results remain on the device.

## How Local Scoring Works

`public/model.json` contains the fitted numeric imputation and scaling parameters, categorical encoder, boolean feature configuration, and all 300 decision trees. The app maps form values through the same preprocessing steps used by the original scikit-learn pipeline, then averages the trees' positive-class probabilities. It derives the score and risk band using the backend's thresholds:

| Score | Risk band |
| --- | --- |
| 0-34 | Low |
| 35-54 | Moderate |
| 55-74 | Elevated |
| 75-100 | High |

The form uses the 21 approval-time features expected by the bundled pipeline. It does not collect cancellation outcomes or post-approval data. History is device-local and can be removed from the History tab or by clearing the app's storage.

## Project Layout

```text
Mobile Application/
	android/                 Capacitor Android project
	models/                  Trusted source scikit-learn pipeline
	public/model.json         Bundled offline model
	scripts/export_model.py  Export the trusted scikit-learn pipeline
	scripts/verify-model.mjs Compare mobile inference to reference scores
	requirements-model-export.txt
	src/MobileApp.tsx         Mobile screens and form
	src/inference.js          Offline preprocessing and tree evaluator
```

## Requirements

- Node.js and npm.
- Android Studio with Android SDK Platform 35 or newer and Android Build Tools.
- Java Development Kit supported by the installed Android Gradle Plugin. Android Studio's bundled JBR works with the project's configured Gradle wrapper.
- Android 8.0 (API 26) or newer to install and run the APK.

## Build a Debug APK (Windows / PowerShell)

Run these commands from this directory. The environment-variable paths below are the standard Android Studio installation paths on Windows; adjust `JAVA_HOME` if Android Studio is installed elsewhere.

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
npm install
npm run android:debug
```

The build command compiles the web assets, syncs them into the Android project, and builds the debug APK at:

```text
android\app\build\outputs\apk\debug\app-debug.apk
```

Copy the APK to an Android phone and open it to install. If Android Debug Bridge is available and USB debugging is enabled:

```powershell
adb install -r android\app\build\outputs\apk\debug\app-debug.apk
```

This is a debug build for testing and direct sideloading, not a Play Store release. Play Store distribution requires a separately signed release build and application listing.

## Verify the App and Model

```powershell
npm run lint
npm run build
npm run test:model
```

The model parity check compares three representative inputs (normal values, alternate categories, and missing/unknown values) against reference probabilities from the original Python pipeline.

## Refresh the Bundled Model

The trusted source pipeline is included at `models/cancellation_model_pipeline.pkl`. The exporter writes its fitted preprocessing and tree data to `public/model.json`. After replacing or retraining the pipeline, create a small Python environment and export the new model from this folder:

```powershell
py -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r requirements-model-export.txt
.\.venv\Scripts\python.exe scripts\export_model.py
npm run test:model
npm run android:debug
```

If retraining changes the model, update the reference cases in `scripts/verify-model.mjs` using predictions from the new Python artifact before expecting the parity check to pass.

Only load trusted `.pkl` files. Pickle deserialization can execute code and must not be used with untrusted model files.

## Limitations

- This mobile build currently provides individual deal scoring; it does not include the web dashboard's batch upload or portfolio-monitoring views.
- Assessment history is local to one device and is not backed up or shared between users.
- The app is a client-side academic prototype. It does not provide server-managed authentication, centralized audit logs, or protected multi-user data storage.
- Risk bands are model outputs for human review and should not be used as automatic decisions.

For detailed build troubleshooting, see [BUILDING.md](BUILDING.md).
