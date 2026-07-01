// AGP 9+ trae soporte de Kotlin integrado (built-in): ya no se aplica
// org.jetbrains.kotlin.android por separado. https://kotl.in/gradle/agp-built-in-kotlin
plugins {
    id("com.android.application") version "9.2.1" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.10" apply false
    // KSP >= 2.3.1 agrega soporte para el "built-in Kotlin" de AGP 9
    id("com.google.devtools.ksp") version "2.3.9" apply false
    id("com.google.dagger.hilt.android") version "2.60" apply false
}
