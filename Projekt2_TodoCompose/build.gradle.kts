// AGP 9 ma wbudowaną obsługę Kotlin w projektach Android.
// Do Compose dokładamy osobną wtyczkę kompilatora zgodną z wersją Kotlin.
plugins {
    id("com.android.application") version "9.4.0" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.20" apply false
}
