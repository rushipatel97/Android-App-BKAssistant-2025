package com.bkassistant.scannerapp.providers.socketio

import android.util.Log
import com.github.nkzawa.emitter.Emitter
import com.github.nkzawa.socketio.client.IO
import com.github.nkzawa.socketio.client.Socket
import org.json.JSONException
import java.net.URI

class SocketIOImpl : SocketIO {
    private var socket: Socket? = null

    override fun connect() {
        println("CallProcess->ConnectttSocket")

        try {
            socket = IO.socket(
                URI("https://www.bkquestionnaire.com:3000"), IO.Options().apply {
                }
            )


        } catch (e: Exception) {
            Log.e("SocketERROR", "dfk${e.message}")
            e.printStackTrace()
        }
        setupSocketListeners()
        socket?.connect()


    }

    override fun isConnected(): Boolean {
        return if (socket?.connected() != null) {
            socket?.connected()!!
        } else {
            false
        }
    }

    override fun disconnect() {
        socket?.disconnect()
        socket?.close()
        socket = null
    }

    override fun listenOn(key: String, value: Emitter.Listener) {
        socket?.on(key, value)

    }

    override fun listenOff(key: String) {
        socket?.off(key)
    }

    override fun <T> emitMessage(key: String, value: T, onResult: (key: String, value: T) -> Unit) {
        try {
            socket?.emit(key, value)
        } catch (e: JSONException) {
            println("CallProcess->EmitMessage${e.message}")
            e.printStackTrace()
        }

    }

    private fun setupSocketListeners() {
        listenOn(
            Socket.EVENT_CONNECT
        ) { args ->
            Log.d("EVENT CONNECTED", isConnected().toString())
        }

        listenOn(
            Socket.EVENT_CONNECT_ERROR
        ) { args -> Log.d("EVENT CONNECT ERROR", args[0].toString()) }


    }
}