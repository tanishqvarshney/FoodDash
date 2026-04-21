# FoodDash 🍔 — Premium Food Delivery App

FoodDash is a production-grade Android application designed with **Clean Architecture** and modern development standards. It features a complete user journey—from restaurant discovery and personalized authentication to a haptic-enriched checkout and interactive map-based order tracking.

---

## ✨ Features

- **🛍️ Seamless Shopping**: Intuitive RecyclerViews with Paging 3 for smooth, infinitely scrollable restaurant lists.
- **🔐 Secure Identity**: Persistence-backed authentication using Jetpack DataStore and Room v4.
- **🗺️ Map Intelligence**: Secure Google Maps integration for pinpoint address selection and live tracking.
- **💳 Premium Checkout**: Multi-step transaction flow with Lottie success feedback and detailed billing.
- **🎨 Stunning UI**: Premium "Midnight Blue" dark mode, Shimmer skeletons, and Glassmorphism aesthetics.
- **⚡ Reactive Architecture**: 100% Flow-based state management with MVVM.

---

## 🛠️ Tech Stack

- **Languge**: Kotlin
- **Architecture**: MVVM + Clean Architecture
- **Dependency Injection**: Hilt
- **Persistence**: Room DB (v4) + Jetpack DataStore
- **Networking**: Retrofit + AssetInterceptor (Mock API)
- **UI Components**: Material3, Navigation Component (SafeArgs), Paging 3, SwipeRefreshLayout
- **Animations**: Airbnb Lottie, Shimmer, ViewPropertyAnimator
- **Geospatial**: Google Maps SDK + Play Services Location
- **Static Analysis**: ktlint

---

## 🏗️ Architecture Diagram

```mermaid
graph TD
    UI[UI Layer / Fragments] --> VM[Presentation / ViewModels]
    VM --> UC[Domain / UseCases]
    UC --> RP[Data / Repository Interface]
    RP --> IM[Data / Repository Implementation]
    IM --> API[Remote / Retrofit]
    IM --> DB[Local / Room DB]
    IM --> DS[Local / DataStore]
```

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog+
- Java 17+
- A Google Maps API Key

### Setup Instructions
1. Clone the repository.
2. Open the file `local.properties` in your project root.
3. Add your Maps API Key:
   ```properties
   MAPS_API_KEY=YOUR_KEY_HERE
   ```
4. Build and Run!

---

## 🏁 Quality Standards
- **ktlint**: Automated code style enforcement.
- **Unit Tests**: Coverage for core VM and Repository logic.
- **Security**: Zero-leak API key management via Secrets Gradle Plugin.

---

## 📄 License
Mit License. See `LICENSE` for details.
