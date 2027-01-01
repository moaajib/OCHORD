package com.music.ochord.data.discord

import android.app.Activity
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import com.discord.socialsdk.DiscordSocialSdkInit
import com.music.ochord.OchordApplication
import com.music.ochord.data.settings.AppSettings
import kotlinx.coroutines.flow.MutableStateFlow
import java.lang.ref.WeakReference

internal object SocialSdk {
    val connection = MutableStateFlow("")
    val note = MutableStateFlow("")
    val busy = MutableStateFlow(false)
    private val handler = Handler(Looper.getMainLooper())
    private var activity = WeakReference<Activity>(null)
    private val store get() = OchordApplication.authStore
    private var active = false
    private var deadline = 0L
    private external fun start(local: Boolean, saved: ByteArray)
    private external fun send(fields: Array<ByteArray>, start: Long, end: Long, details: Boolean, type: Int)
    private external fun poll(): ByteArray?
    private external fun clear()
    private external fun stop(revoke: Boolean)
    private external fun release()

    fun attach(host: Activity) {
        activity = WeakReference(host)
        if (active) runCatching { DiscordSocialSdkInit.setEngineActivity(host) }
        else if (!store.discordGrant.isNullOrBlank()) connect(store.discordGrant == LOCAL, true)
    }

    private const val LOCAL = "local-sdk"
    fun connect(local: Boolean, restore: Boolean = false) {
        val host = activity.get() ?: return
        if (active || busy.value) return
        if (local && runCatching { host.packageManager.getApplicationInfo("com.discord", 0) }.isFailure) {
            note.value = "Install and sign in to Discord, or use Connect with Discord."
            return
        }
        runCatching {
            handler.removeCallbacks(drain)
            DiscordSocialSdkInit.setEngineActivity(host)
            System.loadLibrary("ochord_discord")
            busy.value = true
            note.value = "Connecting to Discord…"
            deadline = SystemClock.elapsedRealtime() + if (restore) 45000 else 180000
            active = true
            start(local, if (restore && !local) store.discordGrant.orEmpty().encodeToByteArray() else byteArrayOf())
            handler.post(pump)
        }.onFailure { fail() }
    }

    private val pump = object : Runnable {
        override fun run() {
            if (!active) return
            runCatching {
                val event = poll()?.decodeToString().orEmpty()
                when {
                    event.startsWith("refresh:") -> store.discordGrant = event.substringAfter(':')
                    event == "local" || event.startsWith("ready:") -> {
                        val local = event == "local"
                        if (local) store.discordGrant = LOCAL
                        val user = if (local) "" else event.substringAfter(':')
                        AppSettings.setDiscordAccount(user, if (local) "Discord on this device" else user, null)
                        connection.value = if (local) LOCAL else "oauth"
                        busy.value = false
                        note.value = if (local) "Uses the account signed in to the Discord app." else "Authorized by Discord"
                    }
                    event == "published" -> note.value = "Listening activity sent to Discord."
                    event == "rejected" -> note.value = "Discord could not show this track. Check your connection and Discord sign-in."
                    event == "failed" -> fail()
                }
                if (busy.value && SystemClock.elapsedRealtime() > deadline) fail()
            }.onFailure { fail() }
            if (active) handler.postDelayed(this, if (busy.value) 50L else 500L)
        }
    }
    private val drain = object : Runnable {
        override fun run() {
            if (active) return
            runCatching {
                poll()
                if (SystemClock.elapsedRealtime() < deadline) handler.postDelayed(this, 100)
                else release()
            }
        }
    }

    private fun fail() {
        shutdown(false)
        note.value = "Discord connection unavailable or cancelled. Tap to try again."
    }
    fun disconnect() {
        shutdown(true)
        store.discordGrant = null
        AppSettings.clearDiscordAccount()
        AppSettings.setDiscordRpcEnabled(false)
        note.value = ""
    }
    private fun shutdown(revoke: Boolean) {
        connection.value = ""
        busy.value = false
        if (!active) return
        active = false
        handler.removeCallbacks(pump)
        runCatching { stop(revoke) }
        deadline = SystemClock.elapsedRealtime() + 2500
        handler.post(drain)
    }

    fun publish(fields: List<String>, start: Long, end: Long, details: Boolean, type: Int) {
        if (active && connection.value.isNotBlank() && AppSettings.discordRpcEnabled.value &&
            !com.music.ochord.data.stats.PrivateListening.active.value) {
            send(fields.map { it.encodeToByteArray() }.toTypedArray(), start, end, details, type)
        }
    }
    fun clearCard() {
        if (active) {
            clear()
            note.value = ""
        }
    }
}
