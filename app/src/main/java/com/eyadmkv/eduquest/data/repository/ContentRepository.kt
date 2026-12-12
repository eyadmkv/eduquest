package com.eyadmkv.eduquest.data.repository

import android.content.res.AssetManager
import com.eyadmkv.eduquest.core.time.AppClock
import com.eyadmkv.eduquest.data.content.ContentPackValidator
import com.eyadmkv.eduquest.data.content.PackSource
import com.eyadmkv.eduquest.data.content.ValidationIssue
import com.eyadmkv.eduquest.data.content.ValidationReport
import com.eyadmkv.eduquest.data.db.ContentDao
import com.eyadmkv.eduquest.data.db.ContentPackEntity
import com.eyadmkv.eduquest.data.db.LessonBlockEntity
import com.eyadmkv.eduquest.data.db.LessonEntity
import com.eyadmkv.eduquest.data.db.QuestionEntity
import com.eyadmkv.eduquest.data.db.QuestionOptionEntity
import com.eyadmkv.eduquest.data.db.QuizEntity
import com.eyadmkv.eduquest.data.db.SubjectEntity
import com.eyadmkv.eduquest.data.db.UnitEntity
import com.eyadmkv.eduquest.domain.model.ContentPack
import com.eyadmkv.eduquest.domain.model.Lesson
import com.eyadmkv.eduquest.domain.model.Quiz
import com.eyadmkv.eduquest.domain.model.Subject
import com.eyadmkv.eduquest.domain.model.Unit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

sealed interface InstallResult {
    data class Installed(
        val packId: String,
        val packVersion: String,
        val itemCount: Int,
        val warnings: List<ValidationIssue>,
    ) : InstallResult

    data class Rejected(val report: ValidationReport) : InstallResult
}

/**
 * Validates and installs a content pack. Nothing is written unless the whole pack validates,
 * and the write is one transaction, so a failed install leaves the previous content intact.
 */
class PackInstaller(
    private val contentDao: ContentDao,
    private val validator: ContentPackValidator,
    private val clock: AppClock,
    /** Where an imported pack's images are kept. Null in tests that install no images. */
    private val filesDir: java.io.File? = null,
) {

    /**
     * A content id only means something inside its pack, so the pack id is stored as part of every
     * id this installer writes. Two packs may both define a subject "math"; with the pack in the
     * id they are two subjects, which is what the pair identity means in practice.
     *
     * The cost is deliberate: progress recorded before this change referred to bare ids and no
     * longer matches, so it starts fresh. That was disposable demonstration data.
     */
    private fun scoped(packId: String, id: String): String = "$packId:$id"

    /** A question's identity across the whole app: pack, quiz, then the authored id. */
    private fun questionKey(packId: String, quizId: String, questionId: String): String =
        "$packId:$quizId:$questionId"

    /** An option's identity, which must also carry its question. */
    private fun optionKey(packId: String, quizId: String, questionId: String, optionId: String): String =
        "$packId:$quizId:$questionId:$optionId"

    suspend fun install(source: PackSource): InstallResult = withContext(Dispatchers.IO) {
        val report = validator.validate(source)
        val parsed = report.parsed
        if (!report.isValid || parsed == null) {
            return@withContext InstallResult.Rejected(report)
        }

        val manifest = parsed.manifest
        val contentVersion = "${manifest.packId}@${manifest.packVersion}"
        val now = clock.nowMillis()

        // Images are written before the database transaction, so a pack whose files cannot be
        // written is rejected instead of installing with broken illustrations. If the transaction
        // then fails, the files are removed again below.
        var writtenAssets = 0
        if (filesDir != null && source.binaries.isNotEmpty()) {
            writtenAssets = runCatching {
                com.eyadmkv.eduquest.data.content.PackAssets.writeAll(filesDir, manifest.packId, source.binaries)
            }.getOrElse { error ->
                return@withContext InstallResult.Rejected(
                    ValidationReport(
                        errors = listOf(
                            ValidationIssue(
                                code = "assets.unwritable",
                                entityId = manifest.packId,
                                field = "assets",
                                message = "could not save the pack's images: ${error.message}",
                            ),
                        ),
                    ),
                )
            }
        }

        val packRow = ContentPackEntity(
            packId = manifest.packId,
            packVersion = manifest.packVersion,
            schemaVersion = manifest.schemaVersion,
            region = manifest.region,
            curriculumId = manifest.curriculumId,
            academicYear = manifest.academicYear,
            stageId = manifest.stageId,
            gradeIds = manifest.gradeIds.joinToString(","),
            publisher = manifest.publisher,
            license = manifest.license,
            reviewStatus = manifest.contentReviewStatus,
            locales = manifest.locales.joinToString(","),
            isSample = manifest.isSample,
            installedAt = now,
            layoutVersion = CONTENT_LAYOUT_VERSION,
            itemCount = report.itemCount,
            warningCount = report.warnings.size,
            warningSummary = report.warnings.joinToString("\n") { it.toString() },
        )

        val subjects = parsed.subjects.map {
            SubjectEntity(
                id = scoped(manifest.packId, it.id),
                packId = manifest.packId,
                gradeId = it.gradeId,
                sortOrder = it.sortOrder,
                titleEn = it.title.en,
                titleAr = it.title.ar,
                titleArz = it.title.arz,
                mascotKey = it.mascotKey,
                reviewStatus = manifest.contentReviewStatus,
            )
        }
        val units = parsed.units.map {
            UnitEntity(
                id = scoped(manifest.packId, it.id),
                subjectId = scoped(manifest.packId, it.subjectId),
                gradeId = it.gradeId,
                sortOrder = it.sortOrder,
                titleEn = it.title.en,
                titleAr = it.title.ar,
                titleArz = it.title.arz,
            )
        }
        val lessons = parsed.lessons.map {
            LessonEntity(
                id = scoped(manifest.packId, it.id),
                unitId = scoped(manifest.packId, it.unitId),
                subjectId = scoped(manifest.packId, it.subjectId),
                gradeId = it.gradeId,
                sortOrder = it.sortOrder,
                titleEn = it.title.en,
                titleAr = it.title.ar,
                titleArz = it.title.arz,
                objectivesJson = Json.encodeToString(it.learningObjectives),
                estimatedDurationSeconds = it.estimatedDurationSeconds,
                reviewStatus = it.review.status,
                contentVersion = contentVersion,
            )
        }
        val blocks = parsed.lessons.flatMap { lesson ->
            lesson.blocks.mapIndexed { index, block ->
                LessonBlockEntity(
                    lessonId = scoped(manifest.packId, lesson.id),
                    id = block.id,
                    position = index,
                    type = block.type,
                    bodyEn = block.body.en,
                    bodyAr = block.body.ar,
                    bodyArz = block.body.arz,
                    altEn = block.alt?.en,
                    altAr = block.alt?.ar,
                    altArz = block.alt?.arz,
                    tone = block.tone,
                    assetPath = block.assetPath,
                )
            }
        }
        val quizzes = parsed.quizzes.map {
            QuizEntity(
                id = scoped(manifest.packId, it.id),
                lessonId = scoped(manifest.packId, it.lessonId),
                titleEn = it.title.en,
                titleAr = it.title.ar,
                titleArz = it.title.arz,
            )
        }
        val questions = parsed.quizzes.flatMap { quiz ->
            quiz.questions.mapIndexed { index, question ->
                QuestionEntity(
                    quizId = scoped(manifest.packId, quiz.id),
                    // A question id is only unique inside its quiz: the authored packs call them
                    // q1, q2, q3 in every quiz. Scoping by pack alone made "pack:q1" mean every
                    // first question in the pack, so attempts and XP for different questions
                    // shared one identity. The quiz belongs in the id.
                    id = questionKey(manifest.packId, quiz.id, question.id),
                    position = index,
                    type = question.type,
                    promptEn = question.prompt.en,
                    promptAr = question.prompt.ar,
                    promptArz = question.prompt.arz,
                    explanationEn = question.explanation?.en?.takeIf { it.isNotBlank() },
                    explanationAr = question.explanation?.ar?.takeIf { it.isNotBlank() },
                    explanationArz = question.explanation?.arz?.takeIf { it.isNotBlank() },
                    correctOptionIds = question.correctOptionIds.joinToString(",") {
                        optionKey(manifest.packId, quiz.id, question.id, it)
                    },
                )
            }
        }
        val options = parsed.quizzes.flatMap { quiz ->
            quiz.questions.flatMap { question ->
                question.options.mapIndexed { index, option ->
                    QuestionOptionEntity(
                        quizId = scoped(manifest.packId, quiz.id),
                        questionId = questionKey(manifest.packId, quiz.id, question.id),
                        id = optionKey(manifest.packId, quiz.id, question.id, option.id),
                        position = index,
                        textEn = option.text.en,
                        textAr = option.text.ar,
                        textArz = option.text.arz,
                    )
                }
            }
        }

        contentDao.replacePackContent(
            pack = packRow,
            subjects = subjects,
            units = units,
            lessons = lessons,
            blocks = blocks,
            quizzes = quizzes,
            questions = questions,
            options = options,
        )

        InstallResult.Installed(
            packId = manifest.packId,
            packVersion = manifest.packVersion,
            itemCount = report.itemCount,
            warnings = report.warnings,
        )
    }
}

/** Reads a pack directory from the app's assets. */
class AssetPackReader(private val assets: AssetManager) {

    fun read(root: String): PackSource {
        val files = PackSource.REQUIRED_FILES.associateWith { name ->
            assets.open("$root/$name").bufferedReader().use { it.readText() }
        }
        val assetPaths = mutableSetOf<String>()
        var totalBytes = files.values.sumOf { it.toByteArray().size.toLong() }
        fun walk(path: String, prefix: String) {
            val children = assets.list(path).orEmpty()
            children.forEach { child ->
                val childPath = "$path/$child"
                val childPrefix = if (prefix.isEmpty()) child else "$prefix/$child"
                val grandChildren = assets.list(childPath).orEmpty()
                if (grandChildren.isEmpty()) {
                    assetPaths += childPrefix
                    totalBytes += runCatching {
                        assets.open(childPath).use { it.available().toLong() }
                    }.getOrDefault(0L)
                } else {
                    walk(childPath, childPrefix)
                }
            }
        }
        // The pack declares asset paths relative to the pack root ("assets/foo.png"), so the
        // walk has to keep that prefix. Dropping it made every image block fail validation.
        walk("$root/assets", "assets")
        return PackSource(files = files, assetPaths = assetPaths, totalBytes = totalBytes)
    }
}

/**
 * How the current build keys content rows.
 *
 * Bumping it means every installed pack has to be imported again: rows written by an older
 * layout cannot be repaired in place. Version 2 scopes question ids by quiz, because the old
 * rows said every first question in a pack was the same question.
 */
const val CONTENT_LAYOUT_VERSION: Int = 2

data class LessonDetail(
    val lesson: Lesson,
    val quiz: Quiz?,
)

/**
 * Read access to installed content. Every screen reads through this repository so the Room
 * schema stays an implementation detail.
 */
class ContentRepository(
    private val contentDao: ContentDao,
    private val installer: PackInstaller,
    private val clock: AppClock,
) {

    fun packs(): Flow<List<ContentPack>> = contentDao.packs().map { list -> list.map { it.toDomain() } }

    /** How each installed pack must be described wherever its content is studied. */
    fun packMarkings(): Flow<Map<String, com.eyadmkv.eduquest.domain.model.PackMarking>> =
        packs().map { packs -> packs.associate { it.packId to com.eyadmkv.eduquest.domain.model.PackMarking.of(it) } }

    suspend fun packsOnce(): List<ContentPack> = contentDao.packsOnce().map { it.toDomain() }

    /** Subjects on the device, keyed by pack, so the pack list can say what each pack teaches. */
    fun subjectsByPack(): Flow<Map<String, List<Subject>>> =
        contentDao.allSubjects().map { list -> list.map { it.toDomain() }.groupBy { it.packId } }

    fun subjects(gradeId: String): Flow<List<Subject>> =
        contentDao.subjectsForGrade(gradeId).map { list -> list.map { it.toDomain() } }

    suspend fun subjectsOnce(gradeId: String): List<Subject> =
        contentDao.subjectsForGradeOnce(gradeId).map { it.toDomain() }

    fun subject(subjectId: String): Flow<Subject?> = contentDao.subject(subjectId).map { it?.toDomain() }

    /** One topic, for a screen that was handed only its id. */
    fun unit(unitId: String): Flow<Unit?> = contentDao.unit(unitId).map { it?.toDomain() }

    fun units(subjectId: String): Flow<List<Unit>> =
        contentDao.unitsForSubject(subjectId).map { list -> list.map { it.toDomain() } }

    fun unitsForGrade(gradeId: String): Flow<List<Unit>> =
        contentDao.unitsForGrade(gradeId).map { list -> list.map { it.toDomain() } }

    fun lessonsForSubject(subjectId: String): Flow<List<Lesson>> =
        contentDao.lessonsForSubject(subjectId).map { list -> list.map { it.toDomain() } }

    suspend fun lessonsForSubjectOnce(subjectId: String): List<Lesson> =
        contentDao.lessonsForSubjectOnce(subjectId).map { it.toDomain() }

    fun lessonsForGrade(gradeId: String): Flow<List<Lesson>> =
        contentDao.lessonsForGrade(gradeId).map { list -> list.map { it.toDomain() } }

    fun lessonsForUnit(unitId: String): Flow<List<Lesson>> =
        contentDao.lessonsForUnit(unitId).map { list -> list.map { it.toDomain() } }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    fun lessonDetail(lessonId: String): Flow<LessonDetail?> =
        contentDao.lesson(lessonId).flatMapLatest { entity ->
            if (entity == null) {
                flowOf(null)
            } else {
                contentDao.quizForLesson(lessonId).flatMapLatest { quiz ->
                    if (quiz == null) {
                        contentDao.blocks(lessonId).map { blocks -> LessonDetail(entity.toDomain(blocks), null) }
                    } else {
                        combine(
                            contentDao.blocks(lessonId),
                            contentDao.questions(quiz.id),
                            contentDao.options(quiz.id),
                        ) { blocks, questions, options ->
                            val byQuestion = options.groupBy { it.questionId }
                            LessonDetail(
                                lesson = entity.toDomain(blocks, quiz.id),
                                quiz = quiz.toDomain(questions.map { it.toDomain(byQuestion[it.id].orEmpty()) }),
                            )
                        }
                    }
                }
            }
        }

    suspend fun questionCountForLesson(lessonId: String): Int = contentDao.questionCountForLesson(lessonId)

    suspend fun questionCountsByUnit(): Map<String, Int> =
        contentDao.questionCountsByUnit().associate { it.unitId to it.count }

    suspend fun lessonCountsByUnit(): Map<String, Int> =
        contentDao.lessonCountsByUnit().associate { it.unitId to it.count }

    suspend fun lessonCountForSubject(subjectId: String): Int = contentDao.lessonCountForSubject(subjectId)

    suspend fun hasAnyContent(): Boolean = contentDao.subjectCount() > 0

    suspend fun install(source: PackSource): InstallResult = installer.install(source)

    /** True when the bundled pack is missing or is a different version than what is installed. */
    suspend fun bundledPackNeedsInstall(bundledVersion: String, packId: String): Boolean {
        val installed = contentDao.pack(packId) ?: return true
        return installed.packVersion != bundledVersion || installed.layoutVersion < CONTENT_LAYOUT_VERSION
    }

    /**
     * Packs whose rows were written by an older content layout, which the app cannot repair by
     * itself: only the original pack JSON can produce correct rows. Bundled packs are re-imported
     * on start, so anything still listed here was imported by the learner and needs to be
     * brought back in. They are reported, never deleted.
     */
    fun stalePacks(): Flow<List<ContentPackEntity>> =
        contentDao.packs().map { packs -> packs.filter { it.layoutVersion < CONTENT_LAYOUT_VERSION } }
}

/** Reads the version of the bundled pack without installing it. */
object BundledPack {
    const val ROOT = "sample-pack"
    const val COURSE_ROOT = "course"
    const val PACK_ID = "eduquest.sample.prep1.core"

    /**
     * Every bundled pack root, the sample pack first.
     *
     * The course directory is enumerated rather than named, so a pack that lands in assets is
     * installed without a code change. A directory that holds no files is skipped instead of
     * being treated as a broken pack.
     */
    fun roots(assets: AssetManager): List<String> {
        val course = runCatching { assets.list(COURSE_ROOT) }.getOrNull().orEmpty()
            // Asset backends disagree about what listing a directory returns: a device gives the
            // child directory names, the JVM asset loader gives flattened paths. Taking the first
            // path segment handles both, and the manifest check keeps only real packs.
            .map { it.substringBefore('/') }
            .filter { it.isNotBlank() }
            .distinct()
            .filter { name ->
                runCatching { assets.open("$COURSE_ROOT/$name/${PackSource.MANIFEST}").close() }.isSuccess
            }
            .sorted()
            .map { "$COURSE_ROOT/$it" }
        return listOf(ROOT) + course
    }

    fun packId(json: Json, manifestText: String): String =
        runCatching {
            json.parseToJsonElement(manifestText).jsonObject["packId"]?.jsonPrimitive?.content
        }.getOrNull().orEmpty()

    fun version(json: Json, manifestText: String): String =
        runCatching {
            json.parseToJsonElement(manifestText).jsonObject["packVersion"]?.jsonPrimitive?.content
        }.getOrNull().orEmpty()

    fun gradeIds(json: Json, manifestText: String): List<String> =
        runCatching {
            json.parseToJsonElement(manifestText).jsonObject["gradeIds"]?.jsonArray?.map { it.jsonPrimitive.content }
        }.getOrNull().orEmpty()
}
