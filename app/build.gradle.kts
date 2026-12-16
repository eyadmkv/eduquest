import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.time.Duration

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.roborazzi)
}

/**
 * Robolectric's Android runtime jar, resolved by Gradle instead of downloaded by the test JVM.
 *
 * Robolectric fetches `android-all-instrumented` from Maven the first time a test needs an SDK.
 * That fetch is a plain HTTP request inside the test process with no retry, and on a busy CI
 * runner it fails often enough to turn a release run red on a download: three runs tonight went
 * red that way, one of them after the tag was already cut. Gradle resolves the same artifact with
 * its own cache and retries, so the jar is a build input now, and the tests run offline against
 * the copy this configuration puts in build/robolectric-deps.
 *
 * The version is pinned to the one Robolectric 4.14.1 maps SDK 34 to. Bumping Robolectric means
 * bumping this line, and the test run says so immediately if the two disagree.
 */
val robolectricRuntimeSdk34: Configuration by configurations.creating {
    isCanBeConsumed = false
    isCanBeResolved = true
}

val robolectricRuntimeSdk35: Configuration by configurations.creating {
    isCanBeConsumed = false
    isCanBeResolved = true
}

dependencies {
    // Two configurations, not two dependencies in one: they are versions of the same module, and
    // Gradle resolves a module to a single version, so the SDK 34 jar was quietly dropped and
    // every test that pinned 34 failed on a missing file. One configuration per jar keeps both.
    robolectricRuntimeSdk34("org.robolectric:android-all-instrumented:14-robolectric-10818077-i7")
    robolectricRuntimeSdk35("org.robolectric:android-all-instrumented:15-robolectric-12650502-i7")
}

val robolectricRuntimeDir = layout.buildDirectory.dir("robolectric-deps")

val prepareRobolectricRuntime by tasks.registering(Copy::class) {
    from(robolectricRuntimeSdk34)
    from(robolectricRuntimeSdk35)
    into(robolectricRuntimeDir)
}

tasks.withType<Test>().configureEach {
    dependsOn(prepareRobolectricRuntime)
}

android {
    namespace = "com.eyadmkv.eduquest"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.eyadmkv.eduquest"
        minSdk = 30
        targetSdk = 35
        versionCode = 9
        versionName = "1.0.6"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables { useSupportLibrary = true }
    }

    // The release key is EduQuest's own key: alias eduquest, CN=Eyad Mohammed, generated for this
    // app and never committed. It is kept outside the repository and supplied by the environment.
    // The build reads it from the environment so the file and its passwords never sit in the tree;
    // with no variables set the release falls back to the debug key, which is what CI does.
    val releaseStorePath = System.getenv("EDUQUEST_KEYSTORE")
    val releaseStorePassword = System.getenv("EDUQUEST_KEYSTORE_PASSWORD")
    // No default alias on purpose: a fallback would quietly pick whichever key happened to match
    // inside a keystore, and signing with the wrong key cannot be undone for anyone who installed.
    val releaseKeyAlias = System.getenv("EDUQUEST_KEY_ALIAS")
    val releaseKeyPassword = System.getenv("EDUQUEST_KEY_PASSWORD") ?: releaseStorePassword
    val hasReleaseKey = releaseStorePath != null && releaseStorePassword != null && releaseKeyAlias != null

    if (releaseStorePath != null && releaseKeyAlias == null) {
        throw GradleException(
            "EDUQUEST_KEYSTORE is set but EDUQUEST_KEY_ALIAS is not. Name the alias explicitly: " +
                "guessing one can sign with the wrong key, which nobody who installed can undo.",
        )
    }

    signingConfigs {
        if (hasReleaseKey) {
            create("release") {
                storeFile = file(releaseStorePath!!)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            // Signed with the real key whenever one is supplied, so an install updates in place
            // instead of needing an uninstall. Without it the debug key keeps CI green, and that
            // build is not one to hand out.
            signingConfig = if (hasReleaseKey) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    // The exported schemas are the input the migration test validates against, so they have to be
    // on the test classpath as assets.
    // The migration test validates against the exported schemas, which have to reach the test as
    // assets. Robolectric reads the debug variant's assets, so they are added there and to the
    // instrumented tests; the release APK does not carry them.
    sourceSets {
        getByName("debug") { assets.srcDir("$projectDir/schemas") }
        getByName("androidTest") { assets.srcDir("$projectDir/schemas") }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all { test ->
                test.systemProperty(
                    "roborazzi.test.record",
                    providers.gradleProperty("roborazzi.record").getOrElse("true"),
                )
                test.maxHeapSize = "1g"
                // Offline, against the jar Gradle already resolved: a test can no longer fail
                // because a download did.
                test.systemProperty("robolectric.offline", "true")
                test.systemProperty(
                    "robolectric.dependency.dir",
                    robolectricRuntimeDir.get().asFile.absolutePath,
                )
                test.dependsOn(prepareRobolectricRuntime)
                // A hung test used to take the whole job's 30 minutes and leave no record of
                // which one it was. The log now names each test as it starts, and a test that
                // never finishes fails the task instead of hanging the runner.
                test.testLogging {
                    events("started", "failed")
                }
                test.timeout.set(Duration.ofMinutes(12))
            }
        }
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        freeCompilerArgs.addAll("-Xjvm-default=all")
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("room.generateKotlin", "true")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.kotlinx.serialization.json)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.androidx.room.testing)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)

    // Instrumented tests run on a real device or emulator, which is the only place the minimum
    // Android version, the asset bootstrap and the Room database are exercised for real.
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
}
