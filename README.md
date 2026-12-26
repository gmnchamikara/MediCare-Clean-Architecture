# MediCare - Online Pharmacy & Healthcare Platform (Sri Lanka)

MediCare is a production-grade, multi-module Android application built following **Clean Architecture**, **MVVM**, **Modular Architecture**, and **Domain-Driven Design (DDD)** principles. It provides an online pharmacy and healthcare service platform tailored for Sri Lankan users.

---

## 🏗️ Architectural Overview

The project is structured as a multi-module Gradle project enforcing strict dependency rules and separation of concerns:

```
MediCare/
├── app/                  # Application container, Navigation graph, theme, and entry point
├── core/
│   ├── model/            # Rich Domain Entities & Value Objects (DDD)
│   ├── domain/           # Repository interfaces and Use Cases (Business Logic)
│   └── data/             # Repository implementations & data sources
└── feature/
    ├── auth/             # Authentication feature (Login, Register, Profile, Addresses)
    ├── shop/             # Catalog, Product Details, Cart, Checkout, Orders & Tracking
    ├── prescription/     # Prescription upload and doctor verification management
    └── support/          # Health articles, FAQs, and customer support tickets
```

### Key Architectural Pillars:
1. **Clean Architecture**: Clear boundaries between `:core:domain`, `:core:data`, and `:feature:*` modules ensuring inward dependency flow.
2. **MVVM (Model-View-ViewModel)**: Jetpack Compose UI observing reactive `StateFlow` streams exposed by ViewModels utilizing Domain Use Cases.
3. **Modular Architecture**: Feature-driven multi-module Gradle project setup (`:feature:auth`, `:feature:shop`, `:feature:prescription`, `:feature:support`) maximizing build speed, modularity, and encapsulation.
4. **Domain-Driven Design (DDD)**: Rich domain models (`User`, `Product`, `Order`, `Prescription`) encapsulating business validation rules and state invariants.

---

## 📱 Key Features & User Flows

- **Authentication & Profiles**: Secure login and registration with email/phone, guest mode, profile management, and saved delivery addresses.
- **Product Catalog & Search**: Browse medicines, vitamins, medical equipment, skincare, and personal care items with real-time search and category filtering.
- **Cart & Checkout**: Interactive shopping cart with subtotal calculation, dynamic delivery fee (free delivery over Rs. 5000), Cash on Delivery (COD), and online card payment options.
- **Prescription Upload & Verification**: Upload prescription photos for restricted medicines and track verification status (Pending, Approved, Rejected).
- **Order Tracking**: Order history list with status badges (`ORDER_PLACED`, `PROCESSING`, `DISPATCHED`, `DELIVERED`, `CANCELLED`), estimated delivery dates, and cancellation support.
- **Health & Customer Support**: Health & wellness articles, FAQs, and support ticket submission.

---

## 🛠️ Tech Stack & Libraries

- **Language**: Kotlin 2.2+
- **UI Toolkit**: Jetpack Compose & Material 3 (Dynamic Color, Cards, Filters, Navigation Bars)
- **Architecture Components**: ViewModel, StateFlow, Coroutines, Navigation Compose
- **Build System**: Gradle Kotlin DSL (`build.gradle.kts`), Multi-Module setup, Android Gradle Plugin (AGP) 9.x

---

## 🚀 Getting Started

1. Clone or open the project in **Android Studio**.
2. Run a Gradle Sync to resolve all multi-module dependencies.
3. Build and run the `:app` module on an Android emulator or physical device (API 24+).
