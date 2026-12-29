# NeatRoot Coffee (`coffee_app`)

An offline-first Android specialty coffee ordering app built with **Kotlin**, **Jetpack Compose (Material 3)**, **Room**, and **Clean Architecture + MVVM**.

> **Download:** [Latest APK (GitHub Releases)](https://github.com/PanktiGupta/coffee_app/releases/latest) · **Demos:** [Dark Theme](docs/demo/demo-dark-theme.mp4) | [Light Theme](docs/demo/demo-light-theme.mp4)

---

## Screenshots

| Welcome | Home | Explore & Filter | Detail & Customize |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/welcome.jpg" width="190" alt="Welcome" /> | <img src="docs/screenshots/home-dark.jpg" width="190" alt="Home" /> | <img src="docs/screenshots/explore-dark.jpg" width="190" alt="Explore Menu" /> | <img src="docs/screenshots/detail-dark.jpg" width="190" alt="Product Detail" /> |

| Wishlist | My Bag / Cart | Order Tracking | Profile & Theme |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/wishlist-dark.jpg" width="190" alt="Wishlist" /> | <img src="docs/screenshots/cart-dark.jpg" width="190" alt="My Bag" /> | <img src="docs/screenshots/order-details-dark.jpg" width="190" alt="Order Details" /> | <img src="docs/screenshots/profile-dark.jpg" width="190" alt="Profile" /> |

## Demo Videos

| Dark Theme Walkthrough | Light Theme Walkthrough |
| :---: | :---: |
| [Watch Dark Theme Demo](docs/demo/demo-dark-theme.mp4) | [Watch Light Theme Demo](docs/demo/demo-light-theme.mp4) |

> *Tip:* To autoplay videos inline on GitHub, edit `README.md` on GitHub and drag-and-drop both `.mp4` files into this section.

---

## Key Features

- **Menu & Search:** 26 coffees across 7 categories with case-insensitive search (name, description, category, ingredients), sorting, and time-of-day Home dashboard.
- **Drink Customization:** Size, milk, sugar level, extra espresso shot (+₹45), whipped cream (+₹35), and quantity (1–20) with live pricing and unique `customizationKey` cart deduplication.
- **Cart, Coupons & Checkout:** 5% GST, ₹40 delivery fee (free on Pick Up or orders ≥ ₹499), coupon engine (`NEAT10`, `BREW50`, `FREEDEL`), duplicate-tap guard, and atomic Room transactions (`withTransaction`).
- **Wishlist & Order Tracking:** Persistent Room favorites and step-by-step order lifecycle (`Order Placed` → `Confirmed` → `Preparing` → `Ready/Out` → `Delivered` / `Cancelled`).
- **GPS Location:** Runtime permission flow using `LocationManager` + async `Geocoder` reverse geocoding with API-level fallbacks and manual address entry.
- **Theming & Edge-to-Edge:** Persisted `System` / `Light` / `Dark` modes with dynamic status/navigation bar contrast.
- **Local Auth (Dev Mode):** Sign up, sign in, guest access, and profile editing with salted SHA-256 hashing behind a swappable `AuthRepository`.

---

## Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Language & Async** | Kotlin (`2.2.10`), Coroutines & Flow (`StateFlow`) |
| **UI & Navigation** | Jetpack Compose (Material 3, BOM `2026.02.01`), Type-Safe Navigation Compose (`2.10.2`), `kotlinx.serialization` |
| **Architecture & DI** | Clean Architecture, MVVM, UDF, Manual DI (`AppContainer`) |
| **Persistence** | Room (`2.8.5`) with KSP (`2.3.16`), `SharedPreferences` |
| **Platform & Testing** | `LocationManager`, `Geocoder`, JUnit 4 (**32 unit tests**) |
| **Build** | Gradle (KTS + Version Catalog), AGP `9.5.3`, `minSdk 24` / `targetSdk 37` |

---

## Architecture

Layered **Clean Architecture + MVVM** with unidirectional data flow:

```text
app/src/main/java/com/neatroots/coffee_app/
├── di/AppContainer.kt              # Manual DI wiring
├── navigation/                     # Type-safe Routes & NavGraph
├── domain/                         # Pure Kotlin models, repo interfaces & use cases
├── data/                           # Room DB (7 entities, 6 DAOs), LocationTracker & repos
├── ui/                             # Material 3 theme, shared components & 9 screens + ViewModels
└── screen/S/                       # Legacy screens (WelcomeScreen still active)
```

---

## Getting Started

```bash
git clone https://github.com/PanktiGupta/coffee_app.git
cd coffee_app

./gradlew :app:assembleDebug        # Build debug APK
./gradlew :app:testDebugUnitTest    # Run 32 unit tests
./gradlew :app:installDebug         # Install on device/emulator
```

---

## Testing & Roadmap

**Unit Tests (`32` across 5 classes):** `CalculateCoffeePriceUseCaseTest` (6), `CalculateCartSummaryUseCaseTest` (6), `OrderCheckoutUseCasesTest` (8), `FilterCoffeesUseCaseTest` (9), `LocalCoffeeRepositoryTest` (3).

**Planned:** Firebase Auth / REST backend swap, real payment gateway (Razorpay/Stripe), multiple saved addresses (`AddressDao`), legacy package cleanup, and Compose UI tests.
