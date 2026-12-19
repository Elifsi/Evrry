# Consumer Application — Production Readiness & Architecture Memory
**Evrry Super App Platform — Elifsi Technologies Private Limited**
*Last Updated: 2026-10-22*

> **ORIENTATION FOR ANY AI OR DEVELOPER**:  
> Read this document to understand the exact state of the Consumer mobile apps (`apps/consumer/android` and `apps/consumer/ios`), known implementation gaps, hardware/permission deficiencies, session storage requirements, UI decluttering guidelines, and external API/hosting specifications.

---

## 1. Executive Status & Architectural Reality

While the consumer applications compile cleanly and provide full visual and interactive navigation matching the mobile phone prototype (`prototype/Phone/`), they currently operate as **high-fidelity client-side simulations**:
* **Mock State Flows**: Authentication, Food ordering, Grocery inventory, City Ride matching, and Social Chat use in-memory StateFlow/ObservableObject lists and simulated timers (`delay(...)`).
* **Hardware Disconnect**: Viewfinders and microphones do not initialize hardware sensors; shutter buttons return sample Unsplash photos.
* **No Session Persistence**: Login states are held strictly in memory; killing the app logs the user out.
* **UI Clutter & Redundancy**: Screens suffer from verbose explanatory text, oversized spacing (20–28dp), duplicated settings tabs, and inlined forms that break minimalist mobile ergonomics.

---

## 2. Inventory of Mocked Subsystems vs. Production Requirements

| Subsystem | Current Mock State | Production Requirement |
| :--- | :--- | :--- |
| **Authentication** | `AuthViewModel` runs `delay(600)` with hardcoded "Rahul Sharma" and static OTP `123456`. | Call Supabase Auth (`signInWithOTP`, `verifyOTP`, `signInWithIdToken` for Google/Apple). Store session in secure device storage. |
| **Session Persistence** | Volatile in-memory `MutableStateFlow<AuthScreenState>`. Resets to `Splash` $\rightarrow$ `Idle` on app restart. | Cache refresh & access tokens in Android `EncryptedSharedPreferences` / Jetpack `DataStore` and iOS `Keychain`. Bootstrap session in `SplashScreen`. |
| **Camera & QR** | Viewfinder is a static `Color(0xFF1E293B)` box. Shutter returns an Unsplash URL. QR uses demo buttons. | Android: CameraX `PreviewView`, `ImageCapture`, ML Kit Barcode Scanning.<br>iOS: AVFoundation `AVCaptureSession`, `AVCapturePhotoOutput`. |
| **Location & GPS** | `LocationService` silently falls back to default Thamel coordinates (`27.7172, 85.3240`) if permission is missing. | Implement runtime permission flow. Acquire GPS fix via `FusedLocationProviderClient` (Android) / `CLLocationManager` (iOS). |
| **Voice Concierge (Ellie)** | Voice Orb cycles UI states without capturing microphone audio. | Runtime `RECORD_AUDIO` permission. Stream 16kHz PCM audio over WebSocket or LiveKit WebRTC to `services/ai-voice-gateway`. |
| **Food Delivery** | `FoodViewModel` filters static `FoodCatalogData.restaurants`. Order checkout writes to local `ActivityViewModel`. | Fetch stores from `public.stores` and menu items from `public.catalog_items`. Execute `place_order()` RPC on Supabase. |
| **Grocery Quick Mart** | `GroceryViewModel` loads static `GroceryCatalogData`. | Query live stock and categories from `public.catalog_items` and `public.inventory`. Real-time stock reservation locks. |
| **City Rides (Mobility)** | `RideViewModel` runs `delay(1200)` and generates fake drivers ("Bikash Tamang") and static OTP `1234`. | Call Supabase RPC `request_ride`, subscribe to `driver_locations` Realtime channel for live vehicle updates. |
| **Chat & Calling** | In-memory message list. Fake Double Ratchet. Duration timer without WebRTC media connection. | LiveKit WebRTC token connection for calls (`create-call-session`). Realtime Postgres replication for chat messages. |
| **Google Drive Backup** | Fake staged progress bar (`delay(400)` $\rightarrow$ 35%, `delay(500)` $\rightarrow$ 75%, `delay(400)` $\rightarrow$ 100%). | Real Google Drive REST API integration or remove from settings until cloud storage service is provisioned. |

---

## 3. UI, Spacing & Text Decluttering Directives

The UI currently has text density and spacing issues that make screens look cluttered and bloated rather than clean and modern.

### A. General Typography & Spacing Rules
1. **Paddings**: Reduce horizontal screen padding from `20dp`/`24dp` to a consistent `16dp`. Tighten vertical spacing between cards from `18dp` to `10–12dp`.
2. **Text Trim**: Remove wordy explanatory subtitles and disclaimers. Use short, punchy labels (e.g. "Rides" instead of "City Rides (EV & Moto) Bike, Auto & Cab across Kathmandu").
3. **Card Elevation & Borders**: Replace heavy borders (`border(1.dp, Color(0xFFBFDBFE))`) with clean, subtle neutral borders (`#E2E8F0` / `0.5dp`) or borderless elevated cards (`shadowElevation = 1.dp`).

### B. Screen-Specific Cleanups

#### 1. Home Agent Screen (`HomeAgentScreen.kt` / `HomeAgentView.swift`)
* Center voice orb should have tighter vertical bounds so chat suggestions and composer remain accessible on compact screens (e.g. 5.8"–6.1" displays).
* Remove redundant helper descriptions in the side drawer.

#### 2. Explore Screen (`ExploreScreen.kt` / `ExploreView.swift`)
* Header subtitle *"Rides · Food · Groceries — and more coming soon across Nepal."* should be removed or shortened to *"What are you looking for?"*.
* Compact vertical cards: Reduce height of City Rides, Food, and Grocery tiles by 25%. Eliminate verbose paragraph descriptions inside service cards.

#### 3. App Settings Screen (`SettingsScreen.kt` / `SettingsView.swift`)
* **PURGE THE 4 TABS**: Remove `"Profile"`, `"Vouchers"`, `"Backup"`, and `"Support"` tabs. These duplicate dedicated screens.
* **REPURPOSE AS TRUE APP SETTINGS**:
  1. **Appearance**: Dark Mode, Light Mode, System Default.
  2. **Notifications**: Push alerts, Order updates, Promotional offers.
  3. **Voice Concierge**: Default model (Ellie Mini / Pro), voice rate, auto-speak.
  4. **Permissions Center**: Real-time status of Camera, Mic, Location, Notifications with deep-link to OS settings.
  5. **Storage & Cache**: Real disk cache size counter + "Clear Cache" button.
  6. **Sound & Haptics**: Toggle in-app sound effects and haptic vibration feedback.

#### 4. Profile Screen (`ProfileScreen.kt` / `ProfileView.swift`)
* Eliminate redundant banner links.
* Consolidate Vouchers and Loyalty into a single clean section.
* Move Chat Backup out of Profile/Settings and place it strictly inside Privacy & Security.

#### 5. Privacy & Security (`PrivacySecurityScreen.kt` / `PrivacySecurityView.swift`)
* **Change Password**: Remove the inlined 3-field text form. Replace with a clean navigation row: `Change Password  >` which opens a focused modal sheet.
* **Account Deletion**: Consolidate account deletion exclusively into this screen under a clean Danger Zone card. Purge duplicate deletion dialogs from `ProfileScreen` and `SettingsScreen`.
* Remove verbose legalistic disclaimers from the top of the screen.

---

## 4. Hardware & Permissions Architecture

### A. Missing Runtime Permission Launchers
Every native screen accessing hardware must declare a permission launcher before initiating the flow:

```kotlin
// Android Jetpack Compose Pattern
val cameraPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
) { isGranted ->
    if (isGranted) {
        // Initialize CameraX PreviewView
    } else {
        // Show polite educational dialog or fallback
    }
}
```

```swift
// iOS SwiftUI Pattern
AVCaptureDevice.requestAccess(for: .video) { granted in
    DispatchQueue.main.async {
        if granted { self.setupCaptureSession() }
    }
}
```

### B. Required Runtime Permissions
1. **Camera**: `android.permission.CAMERA` / `NSCameraUsageDescription` (Camera viewfinder, QR scanning, profile photo capture).
2. **Microphone**: `android.permission.RECORD_AUDIO` / `NSMicrophoneUsageDescription` (Voice Concierge, Voice Notes in chat, WebRTC calling).
3. **Location**: `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION` / `NSLocationWhenInUseUsageDescription` (Current location pin, driver pickup, delivery destination).
4. **Notifications**: `android.permission.POST_NOTIFICATIONS` (Android 13+ runtime push notification prompt).
5. **Biometrics**: Android `BiometricPrompt` and iOS `LAContext` evaluation for "My Locker" vault and app lock.

---

## 5. Google Sign-In Architecture & Setup

### A. Google Cloud Console Configuration
1. **OAuth 2.0 Client ID (Web Application)**:
   * Generates `CLIENT_ID` and `CLIENT_SECRET`.
   * Add Supabase callback URL: `https://<project-ref>.supabase.co/auth/v1/callback`.
   * Enter these credentials in Supabase Dashboard $\rightarrow$ **Authentication** $\rightarrow$ **Providers** $\rightarrow$ **Google** (Toggle Enabled).
2. **OAuth 2.0 Client ID (Android)**:
   * Package name: `com.elifsi.evrry.consumer`.
   * SHA-1 Signing Certificate Fingerprint (Debug keystore + Release keystore).
3. **OAuth 2.0 Client ID (iOS)**:
   * Bundle Identifier: `com.elifsi.evrry.consumer`.
   * Add Reversed Client ID to `CFBundleURLSchemes` in `Info.plist`.

### B. Android Native Integration
* Add Google Credential Manager dependencies:
  ```kotlin
  implementation("androidx.credentials:credentials:1.3.0")
  implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
  implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
  ```
* On Google button tap:
  1. Build `GetGoogleIdOption` using Web Client ID.
  2. Invoke `credentialManager.getCredential(...)`.
  3. Extract `GoogleIdTokenCredential.idToken`.
  4. Authenticate with Supabase:
     ```kotlin
     supabase.auth.signInWith(IDToken) {
         provider = Google
         idToken = googleIdToken
     }
     ```
  5. Save session tokens in `EncryptedSharedPreferences`.
  6. Check if `public.profiles.phone` is verified; if not, show mobile binding sheet.

---

## 6. Docker & Self-Hosting Configuration Mapping

All docker compose and hosting files are consolidated across these repository paths:

| File Path | Purpose & Contained Services |
| :--- | :--- |
| [`docker-compose.yml`](file:///home/rahul/codes/Evrry/docker-compose.yml) | Root local & staging services: Redis (6379), OSRM (5000), Ollama (11434), LiveKit (7880), AI Voice Gateway (8000), Notification Worker. |
| [`.env.example`](file:///home/rahul/codes/Evrry/.env.example) | Master reference for all 24+ environment secrets (Supabase, WhatsApp, SMS, Payments, FCM, LiveKit). |
| [`deploy/oci/setup-server.sh`](file:///home/rahul/codes/Evrry/deploy/oci/setup-server.sh) | 1-click bash script for Ubuntu 24.04: installs Docker, Compose, 4GB Swap, and configures UFW/iptables (Ports 22, 80, 443). |
| [`deploy/oci/run-migrations.sh`](file:///home/rahul/codes/Evrry/deploy/oci/run-migrations.sh) | Applies all 23 database migrations into PostgreSQL. |
| [`scripts/sync-secrets.sh`](file:///home/rahul/codes/Evrry/scripts/sync-secrets.sh) | 1-click script to push `.env.local` secrets into Supabase Edge Functions. |
| [`scripts/dev-live.sh`](file:///home/rahul/codes/Evrry/scripts/dev-live.sh) | Live development runner with `scrcpy` device mirroring and auto-install for Consumer and Partner APKs. |

### Domain Routing Architecture (Traefik / Nginx)
* `api.evrry.com` $\rightarrow$ Port `54321` (Supabase Kong / Edge Runtime)
* `auth.evrry.com` $\rightarrow$ Port `9999` (GoTrue Auth)
* `realtime.evrry.com` $\rightarrow$ Port `4000` (Supabase Realtime)
* `routing.evrry.com` $\rightarrow$ Port `5000` (OSRM Nepal Backend)
* `rtc.evrry.com` $\rightarrow$ Port `7880` (LiveKit WebRTC Signaling)
* `voice.evrry.com` $\rightarrow$ Port `8000` (AI Voice Gateway)
