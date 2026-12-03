# Stwapy Native Android Application

> **Operated by:** Stwapy Technologies Pvt LTD  
> **Platform:** Android 7.0+ (API 24 - 34)  
> **Language:** 100% Kotlin  
> **UI Toolkit:** Jetpack Compose + Material 3  
> **Networking:** Retrofit 2 + OkHttp 3 + Coroutines  

---

## 1. Overview

The Stwapy Native Android application is designed for college and university students across India (initial launch: Odisha's 30 districts and top campuses including KIIT, OUTR, IIT Bhubaneswar, NIT Rourkela, VSSUT, and SCB Medical).

### Key Features
- **Campus Marketplace Feed**: Dynamic browsing with category chips (Textbooks, Mini Drafters, Calculators, Electronics, Hostel Goods) and real-time campus filtering.
- **Verified Student Badges**: Visual trust indicators displaying verified college badges for peer transactions.
- **Product Details & In-App Chat**: Interactive listing screens with full product specifications, seller contact details, and instant buyer-seller messaging.
- **Post Campus Listing**: Photo upload, category selection, condition grading, campus tagging, and price setting.
- **Student Profile & Verification**: College ID submission workflow for moderator review.
- **Authentication**: JWT token storage, student registration, and instant role switching.

---

## 2. Kotlin Project Architecture

```
android-app/
├── app/
│   ├── build.gradle.kts         # App-level dependencies (Compose, Material 3, Retrofit, Coil)
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── java/com/stwapy/app/
│           │   ├── MainActivity.kt           # Root activity hosting Compose NavHost
│           │   ├── StwapyApplication.kt      # Application initialization & config
│           │   ├── data/
│           │   │   ├── api/
│           │   │   │   ├── ApiClient.kt      # Retrofit singleton with OkHttp logging
│           │   │   │   └── StwapyApiService.kt # REST endpoints (@GET, @POST, @PUT)
│           │   │   └── model/
│           │   │       └── Models.kt         # Kotlin data classes matching @stwapy/api-contracts
│           │   └── ui/
│           │       ├── navigation/
│           │       │   └── Screen.kt         # Sealed routes (Home, ListingDetail, CreateListing, Chat, Profile, Login)
│           │       ├── screens/
│           │       │   ├── HomeScreen.kt
│           │       │   ├── ListingDetailScreen.kt
│           │       │   ├── CreateListingScreen.kt
│           │       │   ├── ChatScreen.kt
│           │       │   ├── ProfileScreen.kt
│           │       │   └── LoginScreen.kt
│           │       └── theme/
│           │           ├── Color.kt          # Stwapy brand palette (Indigo, Emerald, Slate)
│           │           ├── Theme.kt          # Material 3 dynamic color scheme
│           │           └── Type.kt           # Typography tokens
│           └── res/                          # Vector drawables, mipmaps, strings, colors
├── build.gradle.kts             # Top-level Gradle plugins
├── settings.gradle.kts          # Gradle dependency repositories & project naming
└── README.md
```

---

## 3. How to Open and Run in Android Studio

1. Open **Android Studio** (Hedgehog 2023.1.1 or later recommended).
2. Select **Open an Existing Project** and navigate to `android-app/`.
3. Let Gradle sync project dependencies automatically.
4. Set the backend target:
   - For **Android Emulator**: Uses `http://10.0.2.2:4000/api/v1/` (pre-configured in `build.gradle.kts`).
   - For **Physical Android Device**: Update `BASE_URL` in `app/build.gradle.kts` to your machine's local IP address (e.g., `http://192.168.1.100:4000/api/v1/`).
5. Click **Run 'app'** or press `Shift + F10` to deploy to your emulator or connected device.
