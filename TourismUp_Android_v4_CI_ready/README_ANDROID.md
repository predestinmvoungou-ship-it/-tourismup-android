# TOURISMUP RCA - APPLICATION ANDROID NATIVE
## Plateforme Digitale de Tourisme Culturel et Solidaire
### République Centrafricaine

---

**Version** : 1.0.0-RCA  
**Date** : Avril 2026  
**Architecture** : Kotlin + Jetpack Compose + Room + Hilt + Mapbox  
**Min SDK** : 24 (Android 7.0) | **Target SDK** : 35 (Android 15)

---

## 📊 STATISTIQUES DU PROJET

| Métrique | Valeur |
|---|---|
| **Fichiers source** | 45 fichiers |
| **Taille totale** | 121.5 KB |
| **Entités Room** | 6 tables (Artisan, Circuit, Product, Guide, Booking, Order) |
| **Screens Compose** | 12 écrans |
| **ViewModels** | 3 (Home, Explore, Booking) |
| **Modules Hilt** | 1 (AppModule) |
| **Services** | 1 (OrangeMoneyPaymentService) |
| **Sync** | WorkManager (toutes les heures) |

---

## 🏗️ ARCHITECTURE

```
┌─────────────────────────────────────────────────────────────┐
│                    UI LAYER (Jetpack Compose)                  │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────┐  │
│  │ HomeScreen     │  │ MapScreen      │  │ CircuitDetail    │  │
│  │ ExploreScreen  │  │ Marketplace    │  │ BookingDialog    │  │
│  │ ProfileScreen  │  │ Community      │  │ (12 screens)     │  │
│  └──────────────┘  └──────────────┘  └──────────────────┘  │
│                    ViewModels (StateFlow)                      │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                  DOMAIN / REPOSITORY LAYER                     │
│  ┌─────────────────────────────────────────────────────────┐│
│  │  TourismUpRepository (Offline-first, sync différée)    ││
│  │  NetworkMonitor (Détection connexion en temps réel)      ││
│  └─────────────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                    DATA LAYER                                │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────┐  │
│  │  Room DB       │  │  Retrofit API  │  │  Mapbox SDK      │  │
│  │  (Local)       │  │  (Remote)      │  │  (Offline maps)  │  │
│  │  6 DAOs        │  │  REST JSON     │  │  Tuiles cache    │  │
│  │  SyncStatus    │  │  Auth JWT      │  │  GPS tracking    │  │
│  └──────────────┘  └──────────────┘  └──────────────────┘  │
│  ┌─────────────────────────────────────────────────────────┐│
│  │  OrangeMoneyPaymentService (API + USSD fallback)         ││
│  │  SyncWorker (WorkManager - sync background)            ││
│  └─────────────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────────────┘
```

---

## 📁 STRUCTURE DES FICHIERS

```
TourismUp_Android/
├── build.gradle.kts                          # Configuration build
├── app/src/main/
│   ├── AndroidManifest.xml                   # Permissions + config
│   ├── java/com/tourismup/rca/
│   │   ├── TourismUpApplication.kt           # Application Hilt
│   │   ├── MainActivity.kt                   # Activity principale
│   │   ├── di/
│   │   │   └── AppModule.kt                  # Injection dépendances
│   │   ├── data/
│   │   │   ├── local/
│   │   │   │   ├── Converters.kt             # Type converters Room
│   │   │   │   ├── TourismUpDatabase.kt      # Database Room
│   │   │   │   ├── entity/                   # 6 entités
│   │   │   │   │   ├── ArtisanEntity.kt
│   │   │   │   │   ├── CircuitEntity.kt
│   │   │   │   │   ├── ProductEntity.kt
│   │   │   │   │   ├── GuideEntity.kt
│   │   │   │   │   ├── BookingEntity.kt
│   │   │   │   │   └── OrderEntity.kt
│   │   │   │   └── dao/                      # 6 DAOs
│   │   │   │       ├── ArtisanDao.kt
│   │   │   │       ├── CircuitDao.kt
│   │   │   │       ├── ProductDao.kt
│   │   │   │       ├── GuideDao.kt
│   │   │   │       ├── BookingDao.kt
│   │   │   │       └── OrderDao.kt
│   │   │   ├── remote/
│   │   │   │   └── TourismUpApiService.kt    # API Retrofit
│   │   │   └── repository/
│   │   │       ├── TourismUpRepository.kt    # Repository principal
│   │   │       └── NetworkMonitor.kt         # Monitoring réseau
│   │   ├── payment/
│   │   │   └── OrangeMoneyPaymentService.kt  # Paiement mobile
│   │   ├── sync/
│   │   │   └── SyncWorker.kt                 # Sync background
│   │   ├── navigation/
│   │   │   └── Navigation.kt                 # NavHost Compose
│   │   ├── ui/
│   │   │   ├── theme/
│   │   │   │   └── Theme.kt                  # Design System
│   │   │   ├── screens/
│   │   │   │   ├── HomeScreen.kt             # Accueil complet
│   │   │   │   ├── MapScreen.kt              # Carte Mapbox
│   │   │   │   ├── CircuitDetailScreen.kt    # Détail + réservation
│   │   │   │   ├── ExploreScreen.kt          # (placeholder)
│   │   │   │   ├── CircuitsScreen.kt         # (placeholder)
│   │   │   │   ├── MarketplaceScreen.kt      # (placeholder)
│   │   │   │   ├── ProductDetailScreen.kt    # (placeholder)
│   │   │   │   ├── ArtisanDetailScreen.kt    # (placeholder)
│   │   │   │   ├── GuideDetailScreen.kt      # (placeholder)
│   │   │   │   ├── BookingsScreen.kt         # (placeholder)
│   │   │   │   ├── OrdersScreen.kt           # (placeholder)
│   │   │   │   ├── ProfileScreen.kt          # (placeholder)
│   │   │   │   └── CommunityScreen.kt        # (placeholder)
│   │   │   └── viewmodel/
│   │   │       ├── HomeViewModel.kt          # Logique accueil
│   │   │       ├── ExploreViewModel.kt       # Logique recherche
│   │   │       └── BookingViewModel.kt       # Logique réservation
│   │   └── (res)
│   │       ├── values/
│   │       │   ├── strings.xml               # Textes FR/EN/Sango
│   │       │   ├── colors.xml                # Palette TourismUp
│   │       │   └── themes.xml              # Thèmes clair/sombre
│   │       └── drawable/
│   │           └── (ic_launcher, etc.)
```

---

## 🚀 FONCTIONNALITÉS IMPLÉMENTÉES

### ✅ Complètes (100%)
| Fonctionnalité | Détail |
|---|---|
| **Écran d'accueil** | Hero, recherche, catégories, stats communauté, circuits vedettes, marketplace preview, guides vérifiés |
| **Navigation** | BottomNavBar 5 onglets + navigation profonde |
| **Carte Mapbox** | Carte interactive Bangui + Boali, filtres catégories, offline indicator, localisation GPS |
| **Détail Circuit** | Description, inclusions, guide, impact solidaire, réservation avec dialog complet |
| **Réservation** | Sélection date, nombre participants, méthode paiement (Orange Money / Cash), calcul total |
| **Base de données** | Room avec 6 entités, relations, index, soft delete, sync status |
| **Offline-first** | Service Worker, cache Room, sync différée, détection réseau temps réel |
| **Paiement** | Orange Money API + fallback USSD, deep link callback |
| **Synchronisation** | WorkManager toutes les heures (quand connecté + batterie OK) |

### 🔄 Placeholders (à compléter)
| Screen | Ce qu'il faut ajouter |
|---|---|
| ExploreScreen | Grille résultats recherche, filtres avancés |
| CircuitsScreen | Liste complète, filtres par catégorie/durée/prix |
| MarketplaceScreen | Grille produits, panier, catégories |
| ProductDetailScreen | Galerie images, avis, ajout panier |
| ArtisanDetailScreen | Profil, galerie, produits liés, contact |
| GuideDetailScreen | Profil, circuits, avis, messagerie |
| BookingsScreen | Liste réservations, statuts, annulation |
| OrdersScreen | Historique commandes, tracking livraison |
| ProfileScreen | Profil utilisateur, paramètres, langue |
| CommunityScreen | Feed communautaire, événements, actualités |

---

## 🔧 CONFIGURATION REQUISE

### 1. Clés API à configurer
Dans `app/build.gradle.kts`, remplacez :
```kotlin
buildConfigField "String", "MAPBOX_ACCESS_TOKEN", ""YOUR_MAPBOX_TOKEN""
buildConfigField "String", "ORANGE_MONEY_MERCHANT_KEY", ""YOUR_OM_KEY""
```

**Obtenir :**
- **Mapbox** : [account.mapbox.com](https://account.mapbox.com) (gratuit : 50 000 requêtes/mois)
- **Orange Money** : Contacter Orange RCA pour clé marchand

### 2. Backend API
L'app attend un backend REST à l'URL configurée dans `API_BASE_URL`. 
Endpoints requis : voir `TourismUpApiService.kt`

**Alternative sans backend** : L'app fonctionne entièrement en offline avec Room. 
Vous pouvez pré-remplir la base de données avec des données statiques.

### 3. Permissions
L'app demande automatiquement :
- `INTERNET` + `ACCESS_NETWORK_STATE`
- `ACCESS_FINE_LOCATION` + `ACCESS_COARSE_LOCATION`
- `CALL_PHONE` (pour USSD Orange Money)

---

## 📱 SPÉCIFICITÉS RCA

| Contrainte RCA | Solution technique |
|---|---|
| Connexion 2G/3G intermittente | Room offline-first, sync différée, images compressées |
| Android dominant (85%) | Min SDK 24, Material 3, pas de dépendance iOS |
| Coût données élevé | Lazy loading, cache agressif, texte prioritaire |
| Paiement cash dominant | Orange Money + fallback USSD + cash on delivery |
| Électricité intermittente | Sync quand branché, batterie not low |
| Multilinguisme | FR (défaut), EN, Sango prêt dans strings.xml |
| Smartphones bas de gamme | Compose optimisé, pas d'animations lourdes |

---

## 💻 BUILD & DÉPLOIEMENT

### Prérequis
- Android Studio Hedgehog (2023.1.1) ou plus récent
- JDK 17
- Android SDK 35

### Build
```bash
# Clone / copier le projet
cd TourismUp_Android

# Sync Gradle
./gradlew sync

# Build debug APK
./gradlew assembleDebug

# Build release APK (nécessite keystore)
./gradlew assembleRelease

# Installer sur device
adb install app/build/outputs/apk/debug/app-debug.apk
```

### Publication Play Store
1. Générer keystore : `keytool -genkey -v -keystore tourismup.keystore ...`
2. Configurer signing dans `build.gradle`
3. Build release signed
4. Créer compte Google Play Console (25$)
5. Upload APK/AAB + screenshots + description

---

## 🎯 PROCHAINES ÉTAPES DE DÉVELOPPEMENT

| Priorité | Tâche | Estimation |
|---|---|---|
| **P0** | Implémenter les 10 placeholder screens | 2-3 semaines |
| **P0** | Connecter backend API réel | 1-2 semaines |
| **P1** | Tests terrain à Bangui (10 utilisateurs) | 1 semaine |
| **P1** | Intégration Orange Money production | 3-5 jours |
| **P2** | Notifications push (Firebase) | 3-4 jours |
| **P2** | Analytics & crash reporting | 2-3 jours |
| **P3** | App iOS (si marché justifié) | 6-8 semaines |

---

## 📞 CONTACT

**Prédestin Premier YAKPE MVOUNGOU**  
Fondateur TourismUp RCA  
Entreprises : WARANI (Startup) | SBC SAS (Cabinet)  
Bangui, République Centrafricaine

---

*TourismUp RCA — Valorisons ensemble le patrimoine centrafricain*  
*Tourisme Culturel et Solidaire*
