package com.mathmvp.riazi_yar.core

/**
 * How the child is addressed. «هانا» is the mascot, so it is never used as a stand-in for a
 * missing student name; a neutral «دوست من» is used instead.
 */
object StudentNames {
    const val NEUTRAL = "دوست من"

    /** Name older builds stored in the default profile when no name had been entered. */
    const val LEGACY_DEFAULT = "هانا"

    /** Id of the profile created automatically on first launch (data.DEFAULT_PROFILE_ID). */
    private const val DEFAULT_PROFILE_ID = "profile_hana_default"

    fun isNeutral(name: String?): Boolean = name.isNullOrBlank() || name.trim() == NEUTRAL

    /**
     * The name to show for a profile. A blank name, or the legacy placeholder «هانا» still stored
     * in the auto-created default profile, becomes «دوست من».
     */
    fun display(rawName: String?, profileId: String? = null): String {
        val clean = rawName?.trim().orEmpty()
        return when {
            clean.isEmpty() -> NEUTRAL
            profileId == DEFAULT_PROFILE_ID && clean == LEGACY_DEFAULT -> NEUTRAL
            else -> clean
        }
    }

    /** «علی جان» for a real name, but just «دوست من» (no «جان»/«عزیز») for the neutral one. */
    fun withHonorific(name: String, honorific: String): String =
        if (isNeutral(name)) NEUTRAL else "${name.trim()} $honorific"
}
