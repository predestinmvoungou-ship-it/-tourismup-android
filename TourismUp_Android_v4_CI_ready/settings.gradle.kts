import java.util.Properties
import java.io.FileInputStream
import org.gradle.authentication.http.BasicAuthentication

// Lit le token secret Mapbox (différent du token d'accès public utilisé dans le code de l'app).
// Obtenu depuis https://account.mapbox.com/access-tokens/ (scope "Downloads:Read").
// À placer dans local.properties (build local) ou en variable d'environnement
// MAPBOX_DOWNLOADS_TOKEN / en secret GitHub Actions du même nom (build CI).
val localProperties = Properties().apply {
    val localFile = File(rootDir, "local.properties")
    if (localFile.exists()) {
        load(FileInputStream(localFile))
    }
}

fun mapboxDownloadsToken(): String {
    return localProperties.getProperty("MAPBOX_DOWNLOADS_TOKEN")
        ?: System.getenv("MAPBOX_DOWNLOADS_TOKEN")
        ?: "YOUR_MAPBOX_DOWNLOADS_TOKEN"
}

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven {
            url = uri("https://api.mapbox.com/downloads/v2/releases/maven")
            authentication {
                create<BasicAuthentication>("basic")
            }
            credentials {
                username = "mapbox"
                password = mapboxDownloadsToken()
            }
        }
    }
}

rootProject.name = "TourismUp"
include(":app")
