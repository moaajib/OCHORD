package com.music.ochord.desktop.os

import com.music.ochord.desktop.settings.DesktopSettingsStore
import com.sun.jna.platform.win32.Crypt32Util
import java.io.File
import java.security.MessageDigest

/**
 * Encrypts sensitive desktop tokens (Connect pairing keys, cookies, addon URLs)
 * using Windows DPAPI (`CryptProtectData` / `CryptUnprotectData`), scoped to
 * the current Windows user account under `%APPDATA%\OCHORD\vault\`.
 */
class CredentialVault(
    private val dir: File = File(DesktopSettingsStore.appDataDir(), "vault"),
    private val useDpapi: Boolean = System.getProperty("os.name").contains("Windows", ignoreCase = true),
) {
    init {
        dir.mkdirs()
    }

    fun putSecret(name: String, secret: String) {
        putBytes(name, secret.toByteArray(Charsets.UTF_8))
    }

    fun getSecret(name: String): String? = getBytes(name)?.toString(Charsets.UTF_8)

    fun putBytes(name: String, bytes: ByteArray) {
        val file = fileFor(name)
        val payload = if (useDpapi) {
            runCatching { Crypt32Util.cryptProtectData(bytes) }.getOrElse { bytes }
        } else {
            bytes
        }
        val tmp = File(dir, "${file.name}.tmp")
        tmp.writeBytes(payload)
        if (!tmp.renameTo(file)) {
            file.writeBytes(payload)
            tmp.delete()
        }
    }

    fun getBytes(name: String): ByteArray? {
        val file = fileFor(name)
        if (!file.isFile) return null
        val raw = runCatching { file.readBytes() }.getOrNull() ?: return null
        return if (useDpapi) {
            runCatching { Crypt32Util.cryptUnprotectData(raw) }.getOrNull()
        } else {
            raw
        }
    }

    fun remove(name: String) {
        runCatching { fileFor(name).delete() }
    }

    fun listKeys(): List<String> =
        dir.listFiles()?.filter { it.isFile && it.extension == "bin" }?.map { it.nameWithoutExtension }.orEmpty()

    private fun fileFor(name: String): File {
        val safe = name.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val hash = MessageDigest.getInstance("SHA-256")
            .digest(name.toByteArray(Charsets.UTF_8))
            .take(4)
            .joinToString("") { "%02x".format(it) }
        return File(dir, "${safe.take(48)}-$hash.bin")
    }
}
