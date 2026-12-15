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
    /**
     * A database to use instead of the app's own file. Tests pass an in-memory one so a view
     * model can be exercised against real repositories without touching the device's data.
     */
    databaseOverride: EduQuestDatabase? = null,
) {
    val database: EduQuestDatabase by lazy { databaseOverride ?: EduQuestDatabase.create(application) }

    /** App-private storage, where imported packs keep their images. */
    val filesDir: java.io.File get() = application.filesDir

    val validator = ContentPackValidator()

    val installer by lazy { PackInstaller(database.contentDao(), validator, clock, filesDir) }

    val contentRepository by lazy { ContentRepository(database.contentDao(), installer, clock) }

    val preferencesRepository by lazy {
        PreferencesRepository(database.learnerDao(), database.progressDao(), clock)
    }

    val progressRepository by lazy {
        ProgressRepository(database.progressDao(), database.contentDao(), clock)
    }

    /** The name and picture on the About card. Not learning data, so not in the database. */
    val profileStore by lazy { com.eyadmkv.eduquest.data.profile.ProfileStore(application) }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _contentReady = MutableStateFlow(false)
    val contentReady: StateFlow<Boolean> = _contentReady

    /**
     * Installs the bundled demonstration pack on first launch, or replaces it when the bundled
     * version changes. A rejected pack leaves the app in a working empty state instead of
     * crashing, which is the only honest behaviour for bad content.
     */
    private val BOOTSTRAP_TAG = "EduQuestBootstrap"

    fun bootstrapContent() {
        if (_contentReady.value) return
        scope.launch {
            val reader = AssetPackReader(application.assets)
            val roots = runCatching {
                com.eyadmkv.eduquest.data.repository.BundledPack.roots(application.assets)
            }.getOrDefault(listOf(com.eyadmkv.eduquest.data.repository.BundledPack.ROOT))

            roots.forEach { root ->
                // Each pack stands on its own: validation is per pack and installation is
                // all-or-nothing per pack, so one rejected pack must not stop the others. The
                // failure is logged rather than swallowed.
                runCatching {
                    val source = reader.read(root)
                    val manifest = source.files["manifest.json"].orEmpty()
                    val packId = com.eyadmkv.eduquest.data.repository.BundledPack.packId(
                        kotlinx.serialization.json.Json,
                        manifest,
                    )
                    val version = com.eyadmkv.eduquest.data.repository.BundledPack.version(
                        kotlinx.serialization.json.Json,
                        manifest,
                    )
                    if (packId.isEmpty()) error("manifest at $root has no packId")
                    if (contentRepository.bundledPackNeedsInstall(bundledVersion = version, packId = packId)) {
                        contentRepository.install(source)
                    }
                }.onFailure { failure ->
                    android.util.Log.w(BOOTSTRAP_TAG, "bundled pack at $root was not installed", failure)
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
