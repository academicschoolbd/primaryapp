package com.primaryschool.nbgps.data.model

/**
 * One class level offered by the school (Class 1 through Class 5) plus
 * the list of sections it has.
 *
 * The labels are bilingual: [name] is the canonical English value used
 * for storage / API queries; [bnLabel] is the Bangla rendering shown to
 * teachers and students.
 */
data class ClassLevel(
    val name: String,
    val bnLabel: String,
    val sections: List<String>
)

/**
 * Static, hand-curated catalog of NBGPS classes.
 *
 * Edit this list (or move it to the Google Sheet later) if the school
 * adds new sections.
 */
object SchoolCatalog {

    val classes: List<ClassLevel> = listOf(
        ClassLevel(name = "Class 1", bnLabel = "প্রথম শ্রেণি", sections = listOf("A", "B")),
        ClassLevel(name = "Class 2", bnLabel = "দ্বিতীয় শ্রেণি", sections = listOf("A", "B")),
        ClassLevel(name = "Class 3", bnLabel = "তৃতীয় শ্রেণি", sections = listOf("A", "B")),
        ClassLevel(name = "Class 4", bnLabel = "চতুর্থ শ্রেণি", sections = listOf("A", "B")),
        ClassLevel(name = "Class 5", bnLabel = "পঞ্চম শ্রেণি", sections = listOf("A", "B"))
    )

    /** All class names in canonical English form (used as Sheet keys). */
    val classNames: List<String> get() = classes.map { it.name }

    /** Look up a class by its canonical English [name]. */
    fun classByName(name: String): ClassLevel? = classes.firstOrNull { it.name == name }

    /**
     * Default subject set used by the Teacher Panel result entry form.
     *
     * NCTB primary curriculum uses these subjects across all five classes;
     * adjust per class if your school's grading sheet differs.
     */
    val defaultSubjects: List<String> = listOf(
        "Bangla",
        "English",
        "Math",
        "General Science",
        "Bangladesh & Global Studies",
        "Religion"
    )

    /** Exam term names used as a key in the Sheet. */
    val examTerms: List<String> = listOf(
        "1st Term",
        "Half Yearly",
        "Pre-Test",
        "Annual"
    )
}
