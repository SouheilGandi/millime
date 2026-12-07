# iOS Setup — first build on a Mac

Everything that could be configured from Windows has been pre-configured. This
file lists ONLY what has to happen on the Mac (because it requires Xcode, the
iOS toolchain, or an Apple Developer account).

## 0. Prerequisites on the Mac

```bash
# Xcode 15.3+ from the App Store, then accept its license
sudo xcodebuild -license accept

# CocoaPods
sudo gem install cocoapods

# Flutter (same channel as the Windows machine — stable)
flutter doctor   # must show ✓ for Xcode
```

## 1. Install pods + run

```bash
cd millimes_17_mars_v3
flutter clean
flutter pub get

cd ios
pod repo update          # only the first time, or after CocoaPods upgrades
pod install
cd ..

flutter run -d <device-id>
```

That should be it for the first run on a simulator (no signing required).

## 2. Things only Xcode can do (one-time, 10 minutes)

Open `ios/Runner.xcworkspace` (the workspace, NOT the .xcodeproj) and:

### 2a. Bundle identifier
- Target **Runner** → **Signing & Capabilities**
- Change `Bundle Identifier` from `com.example.millimes17MarsV3` to your real
  reverse-DNS identifier (e.g. `tn.millime.app`). This must match what you
  register in App Store Connect later.

### 2b. Signing
- Select your Apple Developer team in **Signing & Capabilities** → **Team**.
- Leave **Automatically manage signing** ON for development.
- For release builds you'll create a Distribution provisioning profile in
  Apple Developer portal and switch off automatic signing.

### 2c. Add PrivacyInfo.xcprivacy to the target
A file already exists at `ios/Runner/PrivacyInfo.xcprivacy`, but Xcode needs
to be told to ship it:
- Right-click the **Runner** group in the file navigator → **Add Files to
  "Runner"...**
- Select `Runner/PrivacyInfo.xcprivacy`
- ✅ Make sure **Runner** target is checked under "Add to targets"

Without this step the file sits on disk but is not in the bundle, and the
App Store will reject the upload.

### 2d. App icons
The icon slot exists at `Runner/Assets.xcassets/AppIcon.appiconset` but only
contains placeholder PNGs. From Windows you can regenerate them via:

```bash
flutter pub run flutter_launcher_icons
```

(`flutter_launcher_icons` is already configured in `pubspec.yaml` with
`assets/images/logo5_launcher.png` as the source.) Run this on the Mac too if
the icons look wrong.

### 2e. Capabilities (only if you add these features later)
- **Push Notifications** — needed if you ever wire up real APNs/FCM.
- **Sign in with Apple** — required if/when you add OAuth.
- **Associated Domains** — for universal links.

None of these are needed today; the app uses local MQTT for notifications.

## 3. What is already done (don't redo these)

| Concern | Where | Status |
|---|---|---|
| Podfile (was missing entirely) | `ios/Podfile` | ✅ created |
| Deployment target (was 13.0, too low for ML Kit) | `ios/Runner.xcodeproj/project.pbxproj` + Podfile | ✅ bumped to 15.5 |
| Camera / mic / photos / contacts / FaceID usage strings | `ios/Runner/Info.plist` | ✅ added (French copy) |
| App Transport Security exception for cleartext dev backend | `ios/Runner/Info.plist` | ✅ added (localhost only) |
| `ITSAppUsesNonExemptEncryption=false` (skips export-compliance prompt) | `ios/Runner/Info.plist` | ✅ added |
| `permission_handler` macro whitelist (camera/photos/contacts/notifs) | `ios/Podfile` post_install | ✅ done |
| Excluded archs for Apple Silicon simulators | `ios/Podfile` post_install | ✅ done |
| Apple Privacy Manifest | `ios/Runner/PrivacyInfo.xcprivacy` | ✅ written, needs to be added to target in Xcode (§2c) |
| Supported locales (fr / en / ar) | `ios/Runner/Info.plist` → `CFBundleLocalizations` | ✅ added |

## 4. Backend / network

The current backend runs over HTTP. iOS blocks cleartext by default and the
Info.plist only whitelists `localhost`. Before submitting to App Store:

1. Move the backend to HTTPS (correct fix), OR
2. Replace the `localhost` entry under `NSExceptionDomains` with the real
   production hostname.

`NSAllowsArbitraryLoads = true` would also work but Apple now requires a
justification in review — don't do it unless you have to.

## 5. Plugins that need extra iOS attention

| Plugin | iOS specifics |
|---|---|
| `google_mlkit_*` | Adds ~30 MB to the IPA. Requires deployment target ≥ 15.5 (done). Make sure the device is iOS 15.5+. |
| `mobile_scanner` v7 | Requires iOS 15+ (done). Camera permission string in place. |
| `flutter_secure_storage` v10 | Uses Keychain. FaceID usage string in place. |
| `image_cropper` | Uses TOCropViewController; nothing extra needed. |
| `printing` | Uses AirPrint, included by iOS. |
| `webview_flutter` / `webview_flutter_plus` | Already covered by ATS rules. |
| `mqtt_client` | If you do MQTT-over-TLS, no special config. If cleartext, add the broker hostname to `NSExceptionDomains` next to `localhost`. |
| `flutter_contacts` | Contacts usage string in place. |
| `camera` | Mic usage string in place even though we don't record (the plugin probes the mic on init). |

## 6. Useful sanity checks before submitting

```bash
# Build a release IPA (unsigned is fine to validate the build itself)
flutter build ipa --release

# Inspect what's in the bundle — useful to confirm PrivacyInfo.xcprivacy
# made it in, and that no extra ML Kit permission code shipped accidentally.
unzip -l build/ios/ipa/*.ipa | grep -E '(PrivacyInfo|Info\.plist)'
```
