package com.example.mp4videosplitter

import android.content.res.Configuration
import org.junit.Assert.assertEquals
import org.junit.Test

class AppPreferencesTest {
    @Test fun allOptionsRoundTripThroughStorage() {
        Appearance.entries.forEach { assertEquals(it, Appearance.fromStored(it.name)) }
        AppLanguage.entries.forEach { assertEquals(it, AppLanguage.fromTag(it.tag)) }
    }

    @Test fun missingOrInvalidOptionsFollowSystem() {
        assertEquals(Appearance.SYSTEM, Appearance.fromStored(null))
        assertEquals(Appearance.SYSTEM, Appearance.fromStored("invalid"))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromTag(""))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromTag("invalid"))
        assertEquals("", AppLanguage.SYSTEM.tag)
    }

    @Test fun systemAppearanceClearsNightOverride() {
        assertEquals(Configuration.UI_MODE_NIGHT_UNDEFINED, Appearance.SYSTEM.nightMode)
        assertEquals(Configuration.UI_MODE_NIGHT_NO, Appearance.LIGHT.nightMode)
        assertEquals(Configuration.UI_MODE_NIGHT_YES, Appearance.DARK.nightMode)
    }

    @Test fun regionalVariantsMatchTheSupportedLanguages() {
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromTag("en-US"))
        assertEquals(AppLanguage.JAPANESE, AppLanguage.fromTag("ja-JP"))
        assertEquals(AppLanguage.TRADITIONAL, AppLanguage.fromTag("zh-HK"))
        assertEquals(AppLanguage.TRADITIONAL, AppLanguage.fromTag("zh-Hant"))
        assertEquals(AppLanguage.SIMPLIFIED, AppLanguage.fromTag("zh-Hans"))
        assertEquals(AppLanguage.SIMPLIFIED, AppLanguage.fromTag("zh-SG"))
    }
}
