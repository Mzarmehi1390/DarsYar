plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.mzarmehi1390.darsyar.core.database"
    compileSdk = 37
    defaultConfig { minSdk = 23 }
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

dependencies {
    // DarsYarDatabase extends RoomDatabase, so every module that opens the
    // database factory needs the Room runtime on its compile classpath.
    api(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.sqlite.framework)
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

// Room reads the existing schema file before exporting. Running the debug and
// release KSP tasks at the same time let one variant read the other's
// half-written schema JSON, so the release task waits for debug to finish.
tasks.matching { it.name == "kspReleaseKotlin" }.configureEach {
    mustRunAfter("kspDebugKotlin")
}
