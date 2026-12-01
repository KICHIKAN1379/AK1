package com.kichikan.ak1.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupSettingsPolicyTest {
    @Test
    fun onlyRingIdentityMediaCanBeRestoredAcrossInstalls() {
        assertTrue(BackupSettingsPolicy.shouldRestore("ring_profile_image"))
        assertTrue(BackupSettingsPolicy.shouldRestore("ring_home_banner"))

        assertFalse(BackupSettingsPolicy.shouldRestore("theme"))
        assertFalse(BackupSettingsPolicy.shouldRestore("theme_mode"))
        assertFalse(BackupSettingsPolicy.shouldRestore("background"))
        assertFalse(BackupSettingsPolicy.shouldRestore("home_shortcuts"))
        assertFalse(BackupSettingsPolicy.shouldRestore("music_enabled"))
        assertFalse(BackupSettingsPolicy.shouldRestore("custom_music_uri"))
    }
}
