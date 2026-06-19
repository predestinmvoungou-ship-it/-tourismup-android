# TOURISMUP RCA - APPLICATION ANDROID V2
## Avec Authentification, Portefeuille & Panier d'Achat
### République Centrafricaine

---

**Version** : 2.0.0-RCA  
**Date** : Mai 2026  
**Architecture** : Kotlin + Jetpack Compose + Room + Hilt + Mapbox

---

## 📊 STATISTIQUES

| Métrique | Valeur |
|---|---|
| **Fichiers source** | 69 |
| **Taille totale** | 251.6 KB |
| **Tables Room** | 9 (User, Artisan, Circuit, Product, Guide, Booking, Order, CartItem, WalletTransaction) |
| **Screens Compose** | 17 écrans |
| **ViewModels** | 6 |
| **Repositories** | 5 |

---

## ✨ NOUVELLES FONCTIONNALITÉS V2

### 🔐 Authentification Complète
| Fonction | Détail |
|---|---|
| **Inscription** | Nom, téléphone, email, mot de passe (validation en temps réel) |
| **Connexion** | Téléphone + mot de passe, hash SHA-256 |
| **Session** | DataStore persistant, auto-login |
| **Déconnexion** | Effacement sécurisé des données session |
| **Profil** | Mise à jour nom, email, image |

### 💰 Portefeuille (Wallet)
| Fonction | Détail |
|---|---|
| **Solde** | Affichage en temps réel sur HomeScreen |
| **Recharge Orange Money** | API + fallback USSD |
| **Recharge Cash** | Via agent avec code |
| **Recharge MTN** | Prêt à intégrer |
| **Historique** | Toutes les transactions avec statut |
| **Montants rapides** | 1000, 5000, 10000, 25000 FCFA |

### 🛒 Panier & Achat
| Fonction | Détail |
|---|---|
| **Ajouter au panier** | Depuis MarketplaceScreen (1 clic) |
| **Quantité** | +/- directement dans le panier |
| **Supprimer** | Swipe ou bouton |
| **Total** | Sous-total + commission 10% |
| **Paiement** | Déduction automatique du portefeuille |
| **Vérification solde** | Avant achat, message si insuffisant |
| **Confirmation** | Dialog succès avec N° commande |

### 🔒 Sécurité & Accès
| Rôle | Accès |
|---|---|
| **Non connecté** | Explorer, voir produits/circuits, carte |
| **Connecté** | + Panier, achats, réservations, portefeuille |
| **Artisan** | + Gérer boutique, commandes (préparation) |
| **Guide** | + Gérer circuits, réservations (préparation) |
| **Admin** | + Modération, statistiques (préparation) |

---

## 📁 STRUCTURE COMPLÈTE

```
TourismUp_Android/
├── build.gradle.kts                    # Dépendances (Mapbox, Room, Hilt, etc.)
├── settings.gradle.kts                 # Configuration projet
├── gradle.properties                   # Propriétés Gradle
├── gradlew                             # Script build Linux/Mac
├── gradle/wrapper/gradle-wrapper.properties
├── .github/workflows/build.yml         # Build automatique GitHub
├── GUIDE_COMPILATION_APK.md            # ⭐ GUIDE PAS À PAS
│
├── app/src/main/
│   ├── AndroidManifest.xml             # Permissions + deep links
│   │
│   ├── java/com/tourismup/rca/
│   │   ├── TourismUpApplication.kt     # App Hilt + WorkManager
│   │   ├── MainActivity.kt             # Activity principale
│   │   │
│   │   ├── di/
│   │   │   └── AppModule.kt            # Injection dépendances
│   │   │
│   │   ├── data/
│   │   │   ├── local/
│   │   │   │   ├── Converters.kt       # Type converters (9 enums)
│   │   │   │   ├── TourismUpDatabase.kt # Room v2 (9 tables)
│   │   │   │   ├── entity/
│   │   │   │   │   ├── UserEntity.kt          ⭐ NOUVEAU
│   │   │   │   │   ├── CartItemEntity.kt      ⭐ NOUVEAU
│   │   │   │   │   ├── WalletTransactionEntity.kt ⭐ NOUVEAU
│   │   │   │   │   ├── ArtisanEntity.kt
│   │   │   │   │   ├── CircuitEntity.kt
│   │   │   │   │   ├── ProductEntity.kt
│   │   │   │   │   ├── GuideEntity.kt
│   │   │   │   │   ├── BookingEntity.kt
│   │   │   │   │   └── OrderEntity.kt
│   │   │   │   └── dao/
│   │   │   │       ├── UserDao.kt             ⭐ NOUVEAU
│   │   │   │       ├── CartItemDao.kt         ⭐ NOUVEAU
│   │   │   │       ├── WalletTransactionDao.kt ⭐ NOUVEAU
│   │   │   │       ├── ArtisanDao.kt
│   │   │   │       ├── CircuitDao.kt
│   │   │   │       ├── ProductDao.kt
│   │   │   │       ├── GuideDao.kt
│   │   │   │       ├── BookingDao.kt
│   │   │   │       └── OrderDao.kt
│   │   │   │
│   │   │   ├── remote/
│   │   │   │   └── TourismUpApiService.kt     # API REST complète
│   │   │   │
│   │   │   └── repository/
│   │   │       ├── AuthRepository.kt          ⭐ NOUVEAU
│   │   │       ├── CartRepository.kt          ⭐ NOUVEAU
│   │   │       ├── WalletRepository.kt        ⭐ NOUVEAU
│   │   │       ├── TourismUpRepository.kt
│   │   │       └── NetworkMonitor.kt
│   │   │
│   │   ├── payment/
│   │   │   └── OrangeMoneyPaymentService.kt   # Paiement mobile
│   │   │
│   │   ├── sync/
│   │   │   └── SyncWorker.kt                  # Sync background
│   │   │
│   │   ├── navigation/
│   │   │   └── Navigation.kt                  # 17 routes
│   │   │
│   │   ├── ui/
│   │   │   ├── theme/
│   │   │   │   └── Theme.kt                   # Design System
│   │   │   │
│   │   │   ├── screens/
│   │   │   │   ├── HomeScreen.kt              # + Wallet preview, auth state
│   │   │   │   ├── LoginScreen.kt             ⭐ NOUVEAU
│   │   │   │   ├── RegisterScreen.kt          ⭐ NOUVEAU
│   │   │   │   ├── MarketplaceScreen.kt       # + Ajout panier
│   │   │   │   ├── CartScreen.kt              ⭐ NOUVEAU
│   │   │   │   ├── WalletScreen.kt            ⭐ NOUVEAU
│   │   │   │   ├── MapScreen.kt
│   │   │   │   ├── CircuitDetailScreen.kt
│   │   │   │   ├── ExploreScreen.kt
│   │   │   │   ├── CircuitsScreen.kt
│   │   │   │   ├── ProductDetailScreen.kt
│   │   │   │   ├── ArtisanDetailScreen.kt
│   │   │   │   ├── GuideDetailScreen.kt
│   │   │   │   ├── BookingsScreen.kt
│   │   │   │   ├── OrdersScreen.kt
│   │   │   │   ├── ProfileScreen.kt
│   │   │   │   └── CommunityScreen.kt
│   │   │   │
│   │   │   └── viewmodel/
│   │   │       ├── AuthViewModel.kt           ⭐ NOUVEAU
│   │   │       ├── CartViewModel.kt           ⭐ NOUVEAU
│   │   │       ├── WalletViewModel.kt         ⭐ NOUVEAU
│   │   │       ├── HomeViewModel.kt
│   │   │       ├── ExploreViewModel.kt
│   │   │       └── BookingViewModel.kt
│   │
│   └── res/
│       ├── values/
│       │   ├── strings.xml              # Textes FR
│       │   ├── colors.xml               # Palette TourismUp
│       │   └── themes.xml             # Thèmes clair/sombre
│       └── drawable/
```

---

## 🚀 FLOW UTILISATEUR

### Visiteur (non connecté)
```
Accueil → Explorer produits → Cliquer "Ajouter au panier"
→ Dialog "Connexion requise" → Aller à Login
```

### Nouveau client
```
Login → "S'inscrire" → Formulaire → Auto-login → Accueil
→ Marketplace → Ajouter au panier → Panier → Payer
→ "Solde insuffisant" → Recharger portefeuille → Orange Money
→ Confirmation → Retour panier → Payer → Succès
```

### Client existant
```
Login → Accueil (solde visible) → Marketplace → Ajouter panier
→ Panier → Payer (déduction auto) → Commande confirmée
```

---

## 🔧 COMPILATION

Voir `GUIDE_COMPILATION_APK.md` pour le guide complet.

**Résumé rapide :**
```bash
# 1. Remplacer YOUR_MAPBOX_TOKEN dans app/build.gradle.kts
# 2. Ouvrir dans Android Studio
# 3. Sync Gradle
# 4. Build → Build APK
# 5. Installer sur Android
```

---

*TourismUp RCA — Avril-Mai 2026*
