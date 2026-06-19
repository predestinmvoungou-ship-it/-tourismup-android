// Fichier de build racine — déclare les plugins utilisés par les sous-modules
// sans les appliquer ici (apply false), conformément aux conventions Gradle Kotlin DSL.
//
// CORRECTION : la version précédente de ce fichier utilisait une syntaxe Groovy
// (guillemets simples, `id 'x.y.z'` sans parenthèses) dans un fichier .kts,
// ce qui provoque une erreur de compilation immédiate du script de build.
// Toute la configuration de l'application a été déplacée vers app/build.gradle.kts
// (absent du pack original).

plugins {
    id("com.android.application") version "8.5.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.24" apply false
    id("com.google.devtools.ksp") version "1.9.24-1.0.20" apply false
    id("com.google.dagger.hilt.android") version "2.51.1" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "1.9.24" apply false
}
