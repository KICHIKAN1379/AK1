package com.kichikan.ak1.data

/**
 * Only ring identity media may cross installations through a full ZIP restore.
 * Theme, background, shortcut, audio and other presentation preferences belong
 * to the destination installation and must remain untouched.
 */
internal object BackupSettingsPolicy {
    private val transferableKeys = setOf(
        "ring_profile_image",
        "ring_home_banner"
    )

    fun shouldRestore(key: String): Boolean = key in transferableKeys
}
