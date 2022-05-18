package com.bkassistant.scannerapp.base

import com.bkassistant.scannerapp.providers.socketio.SocketIO
import com.bkassistant.scannerapp.providers.socketio.SocketIOImpl
import org.koin.dsl.module


val dataSourceModule = module {
    single<SocketIO> { SocketIOImpl() }
}
