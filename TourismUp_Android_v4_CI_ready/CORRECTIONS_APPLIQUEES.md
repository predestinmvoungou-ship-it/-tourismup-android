# TourismUp RCA — Application Android (corrigée)

Ce document liste **tous les problèmes identifiés** dans le pack original et les corrections apportées, classés par sévérité. Le code source complet est dans `app/src/main/java/com/tourismup/rca/`.

## ⚠️ Action requise avant la première compilation

**Le fichier `gradle/wrapper/gradle-wrapper.jar` (binaire) est absent** et n'a pas pu être généré dans cet environnement (pas d'accès réseau). C'est le seul élément que vous devez régénérer vous-même — toute autre correction a déjà été appliquée au code source.

**Solution en une commande**, à exécuter à la racine du projet sur une machine avec Android Studio / Gradle installé et une connexion internet :

```bash
gradle wrapper --gradle-version 8.9
```

Ou, si vous ouvrez simplement le projet dans Android Studio, celui-ci proposera automatiquement de régénérer le wrapper au premier sync — acceptez la proposition.

---

## Corrections critiques (empêchaient la compilation)

| # | Fichier | Problème | Correction |
|---|---|---|---|
| 1 | `build.gradle.kts` (racine) | Syntaxe **Groovy** dans un fichier `.kts` (guillemets simples, `id 'x'` sans parenthèses) — erreur de compilation du script de build lui-même | Réécrit en syntaxe Kotlin DSL correcte |
| 2 | `app/build.gradle.kts` | **Fichier entièrement absent.** Toute la configuration du module `:app` (dépendances, SDK, ProGuard) manquait | Créé avec les dépendances correctement déclarées en Kotlin DSL |
| 3 | `CartRepository.kt` | Construction du JSON de commande par concaténation de chaînes avec guillemets non échappés à l'intérieur d'un littéral déjà délimité par des guillemets — erreur de syntaxe Kotlin | Remplacé par `kotlinx.serialization` (cohérent avec le reste du projet) via un nouveau DTO `OrderItemDto` |
| 4 | Ressources manquantes | `@mipmap/ic_launcher`, `@xml/data_extraction_rules`, `@xml/backup_rules`, `proguard-rules.pro` référencés dans le Manifest / build.gradle mais absents du pack | Tous créés (icônes générées dans toutes les densités + adaptive icon, règles de backup, règles ProGuard) |
| 5 | `themes.xml` | `Theme.TourismUp.Splash` héritait de `Theme.TourismUp` (thème Material classique) au lieu de `Theme.SplashScreen` — plante au lancement avec `installSplashScreen()` | Corrigé pour étendre `Theme.SplashScreen`, avec `postSplashScreenTheme` ; thème connecté dans `AndroidManifest.xml` |
| 6 | `app/build.gradle.kts` | Dépendance `androidx.core:core-splashscreen` jamais déclarée alors qu'utilisée dans `MainActivity.kt` | Ajoutée |
| 7 | `gradle/wrapper/gradle-wrapper.properties` | Gradle 8.4 déclaré, incompatible avec AGP 8.5.2 (qui nécessite Gradle 8.7+) | Mis à jour vers Gradle 8.9 |

## Bugs logiques critiques (compilaient mais ne fonctionnaient pas / plantaient à l'exécution)

| # | Fichier | Problème | Impact | Correction |
|---|---|---|---|---|
| 8 | `AuthRepository.kt` | `getCurrentUser()` faisait `.map { it[USER_ID_KEY] }.map { it }.toString()` — appelle `.toString()` sur l'**objet Flow lui-même**, pas sur sa valeur émise | La session n'était **jamais restaurée** au redémarrage de l'application : l'utilisateur semblait toujours déconnecté | Remplacé par `.first()` pour lire la vraie valeur émise |
| 9 | `AuthRepository.kt` | `NetworkMonitor(context)` instancié manuellement à chaque appel au lieu d'être injecté | Fuite de callback réseau (jamais désinscrit) à chaque inscription/connexion ; contourne le `@Singleton` | `NetworkMonitor` maintenant injecté via le constructeur Hilt |
| 10 | `WalletRepository.kt` | `confirmDeposit()` faisait `.collect{}` sur un `Flow` Room (qui observe la base en continu et ne se termine jamais) à l'intérieur d'une fonction `suspend` | **Gel permanent** de la coroutine appelante dès qu'un dépôt est confirmé (écran de paiement bloqué indéfiniment) | Requête directe `getById()` ajoutée au DAO ; plus de `collect` sur un flux infini |
| 11 | `CartRepository.kt` | `updateQuantity()` cherchait l'article dans `getUserCart("")` (panier d'un utilisateur à l'ID vide, qui n'existe jamais) | La modification de quantité dans le panier **ne fonctionnait jamais** | Requête directe `getById()` ajoutée au DAO ; retourne `Result<Unit>` au lieu d'une entité vide trompeuse en cas de suppression |
| 12 | `HomeViewModel.kt` | `loadHomeData()` enchaînait 5 appels `.collectLatest{}` **séquentiellement** dans une seule coroutine ; le premier ne se termine jamais (flux Room) | Seuls les artisans s'affichaient sur l'écran d'accueil — circuits, produits, guides, stats et rafraîchissement réseau **ne s'exécutaient jamais**, sans aucune erreur visible | Chaque flux collecté dans sa propre coroutine (`viewModelScope.launch` séparé), comme le fait déjà correctement `CartViewModel` |
| 13 | `ExploreViewModel.kt` | `performSearch()` imbriquait 3 `.collectLatest{}` les uns dans les autres | Fonctionnait mais réabonnait inutilement les flux internes à chaque émission externe — source de scintillement et de comportements de course | Remplacé par `combine()` des trois flux, pattern standard et efficace |
| 14 | `OrangeMoneyPaymentService.kt` | Le code USSD était passé dans `Uri.encode()` avant d'être inséré dans une URI `tel:` | `#` et `*` étaient encodés en `%23`/`%2A`, ce qui **casse le code USSD** une fois composé (le composeur attend les caractères littéraux) | Suppression de l'encodage — les caractères `#`/`*` n'ont pas besoin d'être encodés dans ce contexte |
| 15 | `MapScreen.kt` | `location.color.value.toInt()` — `Color.value` est un `ULong` (encodage 64 bits), `.toInt()` tronque la valeur au lieu de produire un ARGB valide | Couleurs de marqueurs sur la carte Mapbox potentiellement incorrectes/aléatoires | Remplacé par `.toArgb()`, la conversion correcte vers le format `Int` ARGB attendu |

## Vérifications effectuées (aucun problème trouvé)

Ces points ont été audités spécifiquement et confirmés corrects — mentionnés ici pour transparence sur l'étendue de la revue :

- **Toutes les requêtes DAO appelées depuis les repositories** correspondent à une méthode réellement définie (vérification croisée automatisée, 0 appel fantôme restant)
- **Tous les appels de repository depuis les ViewModels** correspondent à une méthode réellement définie
- **`FilterChipDefaults.filterChipBorder(... borderColor = ...)`** dans `MapScreen.kt` : signature vérifiée correcte pour Material3 (le paramètre `borderColor` existe bien)
- **`Style.MAPBOX_STREETS` / `Style.OUTDOORS`** dans `MapScreen.kt` : constantes toujours valides en Mapbox SDK v11 (confirmé par la documentation officielle de migration Mapbox)
- **Toutes les entités Room, DAOs, TypeConverters** : cohérents entre eux, aucune table ou colonne orpheline
- **Injection Hilt** : toutes les dépendances des repositories/services (`TourismUpDatabase`, `TourismUpApiService`, `NetworkMonitor`, `OrangeMoneyPaymentService`) sont fournies soit via `AppModule`, soit via constructeur `@Inject`
- **Accolades et parenthèses** : équilibrées dans les 40 fichiers Kotlin du projet (vérification automatisée)

## Limites de cette revue

Cet environnement de correction **n'a pas d'accès réseau** et ne dispose pas de Gradle/Android SDK/`kotlinc` installés. Toutes les corrections ci-dessus sont basées sur une revue statique rigoureuse (lecture exhaustive de chaque fichier, vérification croisée automatisée des signatures de méthodes, vérification des API externes via documentation officielle quand un doute existait). **Une compilation réelle via `./gradlew assembleDebug` reste nécessaire pour confirmer qu'aucune erreur résiduelle ne subsiste** (par exemple, une éventuelle incompatibilité de version entre une bibliothèque tierce et le SDK 35 qui ne serait détectable qu'à la résolution des dépendances Gradle).

## Prochaines étapes recommandées

1. Régénérer le wrapper Gradle (voir encadré en haut de ce document)
2. Créer un fichier `local.properties` à la racine avec vos vraies clés (`MAPBOX_ACCESS_TOKEN`, `ORANGE_MONEY_MERCHANT_KEY`) — voir les commentaires dans `gradle.properties`
3. Lancer `./gradlew assembleDebug` pour une première compilation
4. Si des erreurs de résolution de dépendances apparaissent (versions de bibliothèques tierces), elles seront désormais des erreurs Gradle normales et explicites — bien plus simples à diagnostiquer que les erreurs de syntaxe qui empêchaient toute tentative de build auparavant
5. Les écrans stub (`ProfileScreen`, `BookingsScreen`, `OrdersScreen`, `CommunityScreen`, `ExploreScreen`, `CircuitsScreen`, `ArtisanDetailScreen`, `GuideDetailScreen`, `ProductDetailScreen`) affichent actuellement un texte "En développement" — ils sont fonctionnels (l'app ne plante pas) mais restent à développer
