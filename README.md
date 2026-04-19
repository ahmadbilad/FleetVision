# 🚚 FleetVision

An enterprise-grade Fleet Management and Real-Time Vehicle Tracking application built with modern Android development standards.

## 🛠 Tech Stack
* **UI:** Jetpack Compose, Material Design 3
* **Language:** Kotlin
* **Architecture:** Clean Architecture + MVVM (Model-View-ViewModel)
* **Asynchronous Programming:** Coroutines & StateFlow
* **Dependency Injection:** Dagger Hilt
* **Backend & Auth:** Firebase Authentication (RBAC, Email/Password, Google Sign-In)
* **Mapping & Location:** Google Maps SDK, FusedLocationProvider (Upcoming)

## 🚀 Development Roadmap (Sprint Status)

- [x] **Sprint 0:** Architecture & Design System Setup
- [x] **Sprint 1:** Splash & Horizontal Pager Onboarding
- [x] **Sprint 2:** Identity & Access (Role-Based Auth & Google Sign-In)
- [ ] **Sprint 3:** Core Engine (Live Google Maps & Foreground Location Services)
- [ ] **Sprint 4:** Vehicle Management & Offline Support (Room Database)
- [ ] **Sprint 5:** Geofencing & Push Notifications (FCM)
- [ ] **Sprint 6:** Trip History & Final Polish

## 💡 Key Features Implemented
* **Role-Based Access Control (RBAC):** Distinct routing and UI experiences for 'Fleet Managers' vs. 'Drivers'.
* **Secure Authentication:** Intercepts overlapping OAuth and standard email accounts to prevent duplicate profiles.
* **Unidirectional Data Flow (UDF):** Robust UI state management ensuring zero race conditions during network calls.