# MediCare Online Pharmacy and Healthcare Service - Implementation Plan

We will develop a fully functional, production-ready Android mobile application for **MediCare** following **Clean Architecture**, **MVVM**, **Modular Architecture (DDD)** principles, and **Jetpack Compose**.

## User Review Required

> [!IMPORTANT]
> The app will implement all 8 development stages specified in the case study:
> 1. Authentication & Profiles (Phone/Email login, registration, profile, addresses)
> 2. Product Browsing & Catalog (Categories, search, filtering, stock info, favorites)
> 3. Shopping Cart & Order Management (Add/remove items, quantity adjustment, subtotal/total calculations)
> 4. Prescription Upload & Verification (Camera/gallery simulation, status workflow: Pending, Approved, Rejected)
> 5. Checkout, Delivery & Payment (Home delivery vs pickup, address selection, COD / simulated online payment, unique order ID)
> 6. Order Tracking & Notifications (Order history, status flow: Placed -> Verification -> Processing -> Dispatched -> Delivered, cancellation)
> 7. Healthcare Info, Promotions & Support (Wellness articles, FAQ, seasonal promotions, customer support, feedback/ratings)
> 8. Integration, Navigation & UI Polish (Full bottom navigation, Material 3 theme, robust reactive ViewModels with Flow)

## Proposed Changes

### Dependencies (`app/build.gradle.kts`)
- Add Navigation Compose, Lifecycle ViewModel Compose, Material Icons Extended, Kotlin Coroutines.

### Architecture & Package Structure (Clean Architecture + DDD)
- `com.mad.medicare.domain`: Entities, Value Objects, Repository Interfaces, Use Cases.
- `com.mad.medicare.data`: Repository Implementations, Local Data Sources (InMemory/Flow-backed stateful storage representing Database & Network).
- `com.mad.medicare.presentation`: ViewModels, Jetpack Compose UI Screens, Navigation graph, Theme.

### Detailed Components
- **Domain**:
  - Models: `User`, `Product`, `Category`, `CartItem`, `Prescription`, `Order`, `Address`, `HealthArticle`, `FaqItem`, `Promotion`
  - Use Cases for Auth, Catalog, Cart, Prescription, Checkout, Orders, Support.
- **Data**:
  - `MediCareRepositoryImpl` providing reactive StateFlow data sources for all 8 stages with mock data (Sri Lankan context: LKR currency, local addresses in Colombo/Kandy, medicines, vitamins, medical equipment, skincare, personal care).
- **Presentation (MVVM & Compose)**:
  - Navigation Root (`MediCareNavGraph`) with Bottom Bar (`Home`, `Catalog`, `Cart`, `Orders`, `Profile`)
  - Auth Screens: `WelcomeScreen`, `LoginScreen`, `RegisterScreen`, `ForgotPasswordScreen`
  - Main App Screens: `HomeScreen` (banners, categories, featured products, articles), `CatalogScreen` (search, category filter), `ProductDetailScreen`, `CartScreen`, `PrescriptionUploadScreen`, `CheckoutScreen`, `OrderHistoryScreen`, `OrderDetailScreen`, `TrackingScreen`, `ArticlesScreen`, `FaqScreen`, `SupportScreen`, `ProfileScreen`.

## Verification Plan

### Automated Tests
- Unit tests for ViewModels and Use Cases.
- Instrumented UI tests.

### Manual Verification
- Build and run app on emulator/device, verify end-to-end flow across all 8 stages.
