package com.eyadmkv.eduquest.domain.model

/**
 * What the app owes a learner about the content in front of them.
 *
 * A pack that ships as a demonstration, or one nobody has reviewed, has to say so where the
 * content is studied and not only in a settings list. This is the single place that decides which
 * of the two applies, so every screen answers the question the same way.
 */
enum class PackMarking {
    /** Sample content: written to show the app, not to teach a syllabus. */
    DEMO,

    /** Real content that has not been through review. */
    UNREVIEWED,

    /** Reviewed. Nothing to say. */
    REVIEWED,
    ;

    val saysSomething: Boolean get() = this != REVIEWED

    companion object {
        fun of(pack: ContentPack): PackMarking = when {
            pack.isSample -> DEMO
            pack.reviewStatus != ReviewStatus.APPROVED -> UNREVIEWED
            else -> REVIEWED
        }
    }
}
