package com.eyadmkv.eduquest

import android.app.Application
import com.eyadmkv.eduquest.core.time.AppClock
import com.eyadmkv.eduquest.core.time.SystemAppClock
import com.eyadmkv.eduquest.data.content.ContentPackValidator
import com.eyadmkv.eduquest.data.db.EduQuestDatabase
import com.eyadmkv.eduquest.data.repository.AssetPackReader
import com.eyadmkv.eduquest.data.repository.ContentRepository
import com.eyadmkv.eduquest.data.repository.PackInstaller
import com.eyadmkv.eduquest.data.repository.PreferencesRepository
import com.eyadmkv.eduquest.data.repository.ProgressRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Manual dependency container.
 *
 * The product rules ask for no unnecessary framework, and this app has one graph with a
 * handful of objects, so a hand-written container is clearer than an annotation processor.
 * Every dependency is constructor-injected, which is also what makes the repository and rule
 * tests possible without Android.
 */
class AppContainer(
    private val application: Application,
    val clock: AppClock = SystemAppClock(),
) {
    val database: EduQuestDatabase by lazy { EduQuestDatabase.create(application) }

    val validator = ContentPackValidator()

    val installer by lazy { PackInstaller(database.contentDao(), validator, clock) }

    val contentRepository by lazy { ContentRepository(database.contentDao(), installer, clock) }

    val preferencesRepository by lazy {
        PreferencesRepository(database.learnerDao(), database.progressDao(), clock)
    }

    val progressRepository by lazy {
        ProgressRepository(database.progressDao(), database.contentDao(), clock)
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _contentReady = MutableStateFlow(false)
    val contentReady: StateFlow<Boolean> = _contentReady

    /**
     * Installs the bundled demonstration pack on first launch, or replaces it when the bundled
     * version changes. A rejected pack leaves the app in a working empty state instead of
     * crashing, which is the only honest behaviour for bad content.
     */
    fun bootstrapContent() {
        if (_contentReady.value) return
        scope.launch {
            runCatching {
                val reader = AssetPackReader(application.assets)
                val source = reader.read(com.eyadmkv.eduquest.data.repository.BundledPack.ROOT)
                val manifest = source.files["manifest.json"].orEmpty()
                val version = com.eyadmkv.eduquest.data.repository.BundledPack.version(
                    kotlinx.serialization.json.Json,
                    manifest,
                )
                val needsInstall = contentRepository.bundledPackNeedsInstall(
                    bundledVersion = version,
                    packId = com.eyadmkv.eduquest.data.repository.BundledPack.PACK_ID,
                )
                if (needsInstall) {
                    contentRepository.install(source)
                }
            }
            _contentReady.value = true
        }
    }
}

class EduQuestApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.bootstrapContent()
    }
}
