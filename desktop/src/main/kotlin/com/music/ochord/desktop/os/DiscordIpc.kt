package com.music.ochord.desktop.os

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Native Windows named-pipe Discord Rich Presence client (`\\.\pipe\discord-ipc-0`..`9`)
 * using OCHORD's registered Discord Application ID (`1587537499729821788`).
 */
class DiscordIpc(
    private val clientId: String = "1587537499729821788",
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var pipe: RandomAccessFile? = null
    private var connected = false
    private val pid = ProcessHandle.current().pid()

    fun updatePresence(title: String?, artist: String?, album: String?, playing: Boolean, durationMs: Long, positionMs: Long) {
        scope.launch {
            if (title.isNullOrBlank()) {
                clear()
                return@launch
            }
            if (!ensureConnected()) return@launch
            val nowSec = System.currentTimeMillis() / 1000L
            val startSec = nowSec - (positionMs.coerceAtLeast(0L) / 1000L)
            val endSec = if (durationMs > 0L) startSec + (durationMs / 1000L) else null
            val payload = buildJsonObject {
                put("cmd", "SET_ACTIVITY")
                put("nonce", System.nanoTime().toString())
                putJsonObject("args") {
                    put("pid", pid)
                    putJsonObject("activity") {
                        put("type", 2) // Listening
                        put("details", title.take(128))
                        put("state", artist?.ifBlank { "OCHORD" }?.take(128) ?: "OCHORD")
                        if (playing && endSec != null && endSec > startSec) {
                            putJsonObject("timestamps") {
                                put("start", startSec)
                                put("end", endSec)
                            }
                        }
                        if (!album.isNullOrBlank()) {
                            putJsonObject("assets") {
                                put("large_text", album.take(128))
                            }
                        }
                    }
                }
            }.toString()
            writeFrame(1, payload)
        }
    }

    fun clear() {
        if (!connected) return
        val payload = buildJsonObject {
            put("cmd", "SET_ACTIVITY")
            put("nonce", System.nanoTime().toString())
            putJsonObject("args") {
                put("pid", pid)
            }
        }.toString()
        runCatching { writeFrame(1, payload) }.onFailure { close() }
    }

    private fun ensureConnected(): Boolean {
        if (connected && pipe != null) return true
        for (i in 0..9) {
            val candidate = runCatching { RandomAccessFile("""\\.\pipe\discord-ipc-$i""", "rw") }.getOrNull() ?: continue
            val handshake = buildJsonObject {
                put("v", 1)
                put("client_id", clientId)
            }.toString()
            val ok = runCatching {
                pipe = candidate
                writeFrame(0, handshake)
                true
            }.getOrElse {
                runCatching { candidate.close() }
                pipe = null
                false
            }
            if (ok) {
                connected = true
                return true
            }
        }
        return false
    }

    private fun writeFrame(opcode: Int, json: String) {
        val raf = pipe ?: return
        val bytes = json.toByteArray(Charsets.UTF_8)
        val buf = ByteBuffer.allocate(8 + bytes.size).order(ByteOrder.LITTLE_ENDIAN)
        buf.putInt(opcode)
        buf.putInt(bytes.size)
        buf.put(bytes)
        raf.write(buf.array())
    }

    fun close() {
        connected = false
        runCatching { pipe?.close() }
        pipe = null
    }

    fun shutdown() {
        clear()
        close()
        scope.cancel()
    }
}
