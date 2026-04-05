package com.example.reps

import android.content.Context
import android.net.wifi.WifiManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.launch
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.SocketException

/**
 * Minimal LAN server for demo control:
 *  - UDP discovery: receives DISCOVER:HELLO123 and replies OK:SECRET456
 *  - TCP commands: receives ON / OFF on port 9999
 */
class LanControlServer(
    private val context: Context,
    private val onDiscovery: (String) -> Unit,
    private val onCommand: (String) -> Unit,
    private val onError: (String) -> Unit
) {
    companion object {
        private const val BROADCAST_PORT = 8888
        private const val TCP_PORT = 9999
        private const val PASSWORD1 = "HELLO123"
        private const val PASSWORD2 = "SECRET456"
        private const val DISCOVER_MSG = "DISCOVER:$PASSWORD1"
        private const val OK_MSG = "OK:$PASSWORD2"
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile private var running = false

    private var udpSocket: DatagramSocket? = null
    private var tcpServerSocket: ServerSocket? = null
    private var multicastLock: WifiManager.MulticastLock? = null

    fun start() {
        if (running) return
        running = true
        acquireMulticastLock()

        scope.launch { runUdpDiscoveryResponder() }
        scope.launch { runTcpCommandServer() }
    }

    fun stop() {
        running = false
        scope.coroutineContext.cancelChildren()
        try {
            udpSocket?.close()
            tcpServerSocket?.close()
        } catch (_: Exception) {
        }
        udpSocket = null
        tcpServerSocket = null
        releaseMulticastLock()
    }

    private fun runUdpDiscoveryResponder() {
        val buffer = ByteArray(1024)
        try {
            val socket = DatagramSocket(null).apply {
                reuseAddress = true
                bind(InetSocketAddress(BROADCAST_PORT))
                broadcast = true
            }
            udpSocket = socket

            while (running) {
                val packet = DatagramPacket(buffer, buffer.size)
                socket.receive(packet)
                val message = String(packet.data, 0, packet.length, Charsets.UTF_8).trim()
                if (message == DISCOVER_MSG) {
                    val responseBytes = OK_MSG.toByteArray(Charsets.UTF_8)
                    val response = DatagramPacket(
                        responseBytes,
                        responseBytes.size,
                        packet.address,
                        packet.port
                    )
                    socket.send(response)
                    onDiscovery(packet.address.hostAddress ?: "unknown")
                }
            }
        } catch (e: SocketException) {
            if (running) onError("UDP error: ${e.message}")
        } catch (e: Exception) {
            if (running) onError("UDP error: ${e.message}")
        }
    }

    private fun runTcpCommandServer() {
        try {
            val server = ServerSocket(TCP_PORT)
            tcpServerSocket = server
            while (running) {
                val client = server.accept()
                client.use { socket ->
                    val command = socket.getInputStream()
                        .bufferedReader()
                        .readText()
                        .trim()
                    if (command.isNotEmpty()) onCommand(command)
                }
            }
        } catch (e: SocketException) {
            if (running) onError("TCP error: ${e.message}")
        } catch (e: Exception) {
            if (running) onError("TCP error: ${e.message}")
        }
    }

    private fun acquireMulticastLock() {
        try {
            val wifi = context.getSystemService(Context.WIFI_SERVICE) as? WifiManager ?: return
            val lock = wifi.createMulticastLock("reps-demo-lock").apply {
                setReferenceCounted(false)
                acquire()
            }
            multicastLock = lock
        } catch (e: SecurityException) {
            onError("Multicast permission error: ${e.message}")
        } catch (e: Exception) {
            onError("Multicast lock error: ${e.message}")
        }
    }

    private fun releaseMulticastLock() {
        try {
            multicastLock?.release()
        } catch (_: Exception) {
        }
        multicastLock = null
    }
}
