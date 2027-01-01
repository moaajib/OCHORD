package com.music.ochord.desktop.os

import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import kotlin.concurrent.thread

/**
 * Single-instance loopback lock on localhost (fixed high port). When a second
 * process launches (e.g. clicking an `ochord://` URI), it forwards the argument
 * to the running window and exits immediately.
 */
object WindowsSingleInstance {
    private const val PORT = 47232
    private var server: ServerSocket? = null

    fun acquireOrForward(arg: String?, onActivate: (String?) -> Unit): Boolean {
        val sock = runCatching { ServerSocket(PORT, 8, InetAddress.getLoopbackAddress()) }.getOrNull()
        if (sock != null) {
            server = sock
            thread(isDaemon = true, name = "ochord-single-instance") {
                while (!sock.isClosed) {
                    runCatching {
                        sock.accept().use { client ->
                            val line = BufferedReader(InputStreamReader(client.getInputStream(), Charsets.UTF_8)).readLine()
                            onActivate(line?.takeIf { it.isNotBlank() })
                        }
                    }
                }
            }
            return true
        }
        // Forward to already running instance
        runCatching {
            Socket(InetAddress.getLoopbackAddress(), PORT).use { client ->
                val out = client.getOutputStream()
                out.write(((arg ?: "ACTIVATE") + "\n").toByteArray(Charsets.UTF_8))
                out.flush()
            }
        }
        return false
    }

    fun release() {
        runCatching { server?.close() }
        server = null
    }
}
