// Top-level build file where you can add configuration options common to all sub-projects/modules.
buildscript {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://www.jitpack.io") } // Иногда нужно для зависимостей
    }
    dependencies {
        // Важно: подключаем плагин GreenDAO в classpath
        classpath("org.greenrobot:greendao-gradle-plugin:3.3.0")
    }
}


plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
}