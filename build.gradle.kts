

plugins {
    alias(libs.plugins.android.application) apply false

    // Plugin de Firebase
    id("com.google.gms.google-services") version "4.6.0" apply false
}
