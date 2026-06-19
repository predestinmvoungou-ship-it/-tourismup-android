# GUIDE COMPLET : Compiler TourismUp APK avec Android Studio

---

## 📋 PRÉREQUIS

### Matériel
- Ordinateur Windows, Mac ou Linux
- 8 GB RAM minimum (16 GB recommandé)
- 10 GB d'espace disque disponible
- Connexion internet stable

### Logiciels à installer

#### Étape 1 : Java JDK 17
**Windows/Mac :**
1. Télécharger : https://adoptium.net/temurin/releases/?version=17
2. Installer le fichier .msi (Windows) ou .pkg (Mac)
3. Vérifier dans terminal/cmd : `java -version` → doit afficher "17"

**Linux (Ubuntu/Debian) :**
```bash
sudo apt update
sudo apt install openjdk-17-jdk
java -version
```

#### Étape 2 : Android Studio
1. Télécharger : https://developer.android.com/studio
2. Installer (suivre l'assistant, tout laisser par défaut)
3. Au premier lancement, laisser Android Studio télécharger les SDK automatiquement
4. IMPORTANT : Quand il demande le type d'installation, choisir **"Standard"**

---

## 🚀 ÉTAPES DE COMPILATION

### ÉTAPE 1 : Préparer le projet (5 min)

1. **Créer un dossier** sur votre bureau : `TourismUp_Project`

2. **Copier TOUS les fichiers** que je vous ai générés dans ce dossier :
   - Le dossier `app/` complet
   - Le fichier `build.gradle.kts` (à la racine)
   - Le dossier `.github/workflows/`
   - Le dossier `gradle/wrapper/` (créez-le)

3. **Créer la structure du wrapper Gradle :**
   ```
   TourismUp_Project/
   ├── gradle/
   │   └── wrapper/
   │       ├── gradle-wrapper.jar
   │       └── gradle-wrapper.properties
   ├── gradlew
   ├── gradlew.bat
   ├── settings.gradle.kts
   ├── gradle.properties
   ├── build.gradle.kts
   └── app/
       └── ... (tout le reste)
   ```

4. **Télécharger gradle-wrapper.jar :**
   - Allez sur : https://raw.githubusercontent.com/gradle/gradle/v8.4.0/gradle/wrapper/gradle-wrapper.jar
   - Enregistrez le fichier dans `gradle/wrapper/gradle-wrapper.jar`

### ÉTAPE 2 : Configurer Mapbox (3 min)

1. **Créer un compte gratuit** sur https://account.mapbox.com
2. **Copier votre token** (ça ressemble à : `pk.eyJ1Ijoi...`)
3. **Ouvrir** `app/build.gradle.kts` dans un éditeur de texte
4. **Remplacer** la ligne :
   ```kotlin
   buildConfigField "String", "MAPBOX_ACCESS_TOKEN", ""YOUR_MAPBOX_TOKEN""
   ```
   Par :
   ```kotlin
   buildConfigField "String", "MAPBOX_ACCESS_TOKEN", ""pk.votre_token_ici""
   ```

### ÉTAPE 3 : Ouvrir dans Android Studio (2 min)

1. **Lancer Android Studio**
2. **Cliquer** "Open" (pas "New Project")
3. **Sélectionner** le dossier `TourismUp_Project/`
4. **Attendre** que Android Studio indexe les fichiers (2-3 min)
5. **Si une popup** "Gradle files have changed" apparaît → cliquer **"Sync Now"**

### ÉTAPE 4 : Résoudre les erreurs courantes (si besoin)

**Erreur : "Could not find com.mapbox.maps:android:11.22.1"**
→ Solution : Dans `settings.gradle.kts`, vérifier que la ligne maven Mapbox est présente :
```kotlin
maven { url = uri("https://api.mapbox.com/downloads/v2/releases/maven") }
```

**Erreur : "Kotlin version mismatch"**
→ Solution : Dans `build.gradle.kts`, vérifier :
```kotlin
kotlinCompilerExtensionVersion '1.5.10'
```

**Erreur : "Hilt compiler not found"**
→ Solution : Vérifier que les lignes ksp sont présentes dans `build.gradle.kts`

### ÉTAPE 5 : Build l'APK (5-10 min)

**Méthode 1 : Via Android Studio (recommandé)**
1. Dans le menu : `Build → Build Bundle(s) / APK(s) → Build APK(s)`
2. Attendre la compilation (barre de progression en bas)
3. Quand c'est fini, une popup apparaît : cliquer **"locate"**
4. Le fichier APK est dans :
   ```
   app/build/outputs/apk/debug/app-debug.apk
   ```

**Méthode 2 : Via ligne de commande**
1. Ouvrir un terminal dans Android Studio (bouton en bas)
2. Taper :
   ```bash
   ./gradlew assembleDebug
   ```
3. Attendre (5-10 min la première fois)
4. L'APK est généré au même emplacement

### ÉTAPE 6 : Installer sur smartphone (3 min)

**Méthode 1 : USB (plus fiable)**
1. Activer **"Options développeur"** sur le téléphone :
   - Paramètres → À propos du téléphone → Cliquer 7 fois sur "Numéro de build"
2. Activer **"Débogage USB"** dans Options développeur
3. Brancher le téléphone en USB
4. Dans Android Studio : `Run → Run 'app'`
5. Choisir votre téléphone dans la liste
6. L'app s'installe et se lance automatiquement

**Méthode 2 : Transfert fichier**
1. Copier `app-debug.apk` sur le téléphone (WhatsApp, email, USB, Bluetooth)
2. Sur le téléphone, ouvrir le fichier APK
3. Si message "Sources inconnues" :
   - Paramètres → Sécurité → Activer "Sources inconnues"
   - Ou Paramètres → Applications → Autoriser l'installateur
4. Installer → Ouvrir

---

## 🎯 VÉRIFICATION

L'application doit afficher :
- ✅ Écran d'accueil avec "Découvrez la Centrafrique Authentique"
- ✅ Carte avec Bangui et Boali
- ✅ Circuits "Solidaires"
- ✅ Marketplace artisanale
- ✅ Bottom navigation bar

---

## 🆘 SI ÇA NE MARCHE PAS

### Problème : Build trop long / freeze
→ Dans `gradle.properties`, augmenter la mémoire :
```properties
org.gradle.jvmargs=-Xmx4096m -Dfile.encoding=UTF-8
```

### Problème : "Out of memory"
→ Fermer Chrome et autres applications
→ Redémarrer Android Studio
→ Réessayer

### Problème : Erreur "SDK not found"
→ Dans Android Studio : `Tools → SDK Manager`
→ Vérifier que "Android API 35" est installé
→ Si non, cocher et cliquer "Apply"

### Problème : Toujours bloqué
→ Utiliser la méthode GitHub Actions (Option A) :
   1. Créer un compte sur github.com
   2. Créer un nouveau repository
   3. Uploader tous les fichiers
   4. Le build se lance automatiquement
   5. Télécharger l'APK dans l'onglet "Actions"

---

## 📞 CONTACT EN CAS DE BLOCAGE

Si vous êtes bloqué après avoir suivi ce guide :
1. Prenez une capture d'écran de l'erreur
2. Notez le message exact
3. Contactez un développeur Android sur Upwork/Freelancer avec ce guide

---

*Guide préparé pour TourismUp RCA - Avril 2026*
