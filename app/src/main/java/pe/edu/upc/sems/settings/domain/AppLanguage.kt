package pe.edu.upc.sems.settings.domain

import java.util.Locale

/**
 * Idiomas de la app. El espanol es el predeterminado porque los usuarios son comercios peruanos y en las
 * entrevistas de validacion la interfaz en ingles fue una barrera (H-02); el ingles queda como alternativa.
 */
enum class AppLanguage(val tag: String) {
    ENGLISH("en"),
    SPANISH("es"),
    ;

    val locale: Locale get() = Locale.forLanguageTag(tag)

    companion object {
        val DEFAULT = SPANISH

        fun fromTag(tag: String?): AppLanguage = entries.firstOrNull { it.tag == tag } ?: DEFAULT
    }
}

/** What language the user chose. It lives on the phone only: the backend has no such setting. */
interface LanguageStore {
    fun get(): AppLanguage

    fun set(language: AppLanguage)
}
