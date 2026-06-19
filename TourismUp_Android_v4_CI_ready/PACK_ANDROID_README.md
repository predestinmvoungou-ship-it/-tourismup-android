# TOURISMUP - PACK ANDROID V2 COMPLET
## Authentification + Portefeuille + Panier d'Achat

---

## 📦 Contenu du Pack

### 🏗️ Architecture (45+ fichiers Kotlin)
- **9 tables Room** : User, CartItem, WalletTransaction, Artisan, Circuit, Product, Guide, Booking, Order
- **6 ViewModels** : Auth, Cart, Wallet, Home, Explore, Booking
- **5 Repositories** : Auth, Cart, Wallet, TourismUp, NetworkMonitor
- **17 Screens** : 8 complets + 9 placeholders
- **Paiement Orange Money** : API + fallback USSD

### ✅ Screens Complets (100%)
| Écran | Fonctionnalités |
|---|---|
| **HomeScreen** | Hero, catégories, stats, circuits vedettes, marketplace preview, wallet preview, cart badge |
| **LoginScreen** | Connexion avec validation, mot de passe masqué, accès invité |
| **RegisterScreen** | Inscription complète (nom, téléphone, email, mot de passe), validation temps réel |
| **MarketplaceScreen** | Grille produits 2 colonnes, filtres catégories, ajout panier 1 clic, badge panier |
| **CartScreen** | Liste articles, quantité +/-, suppression, total + commission 10%, paiement wallet, vérification solde |
| **WalletScreen** | Solde temps réel, recharge Orange Money/Cash/MTN, montants rapides, historique transactions |
| **MapScreen** | Carte Mapbox Bangui/Boali, filtres catégories, GPS, offline indicator |
| **CircuitDetailScreen** | Description, inclusions, guide, impact solidaire, dialog réservation complète |

### 🔄 Placeholders (à compléter)
ExploreScreen, CircuitsScreen, ProductDetailScreen, ArtisanDetailScreen, GuideDetailScreen, BookingsScreen, OrdersScreen, ProfileScreen, CommunityScreen

---

## 🚀 Compilation

### Prérequis
- Android Studio Hedgehog+ 
- JDK 17
- Token Mapbox gratuit (account.mapbox.com)

### Étapes rapides
```bash
# 1. Remplacer YOUR_MAPBOX_TOKEN dans app/build.gradle.kts
# 2. Ouvrir dans Android Studio
# 3. File → Sync Project with Gradle Files
# 4. Build → Build Bundle(s) / APK(s) → Build APK(s)
# 5. APK dans : app/build/outputs/apk/debug/app-debug.apk
```

### Alternative : GitHub Actions
Uploader sur GitHub → Build automatique dans l'onglet Actions

---

## 💰 Budget finalisation
- **Placeholders (9 screens)** : 1 500 - 2 500$ (2-3 semaines)
- **Backend API** : 2 000 - 3 000$ (si nécessaire)
- **Tests terrain Bangui** : 500$ (déplacements, artisans pilotes)

---

TourismUp RCA - Mai 2026
