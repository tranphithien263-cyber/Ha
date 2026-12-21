package com.thientran.hack

import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor
import java.io.FileInputStream
import java.io.FileOutputStream
import kotlin.concurrent.thread

class ThienTranVpnService : VpnService() {
    private var vpnInterface: ParcelFileDescriptor? = null
    private var running = false

    companion object {
        @Volatile var ghostLag = false
        @Volatile var lagDelayMs = 500L
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (vpnInterface != null) return START_STICKY

        val builder = Builder()
        builder.setSession("THIEN TRAN")
        builder.addAddress("10.0.0.2", 32)
        builder.addRoute("0.0.0.0", 0)
        builder.setBlocking(true)
        try { builder.addAllowedApplication("com.dts.freefireth") } catch (_: Exception) {}
        try { builder.addAllowedApplication("com.garena.ffvn") } catch (_: Exception) {}

        vpnInterface = builder.establish() ?: return START_STICKY
        running = true

        thread {
            try {
                val input = FileInputStream(vpnInterface!!.fileDescriptor)
                val output = FileOutputStream(vpnInterface!!.fileDescriptor)
                val buffer = ByteArray(65535)
                while (running) {
                    val len = input.read(buffer)
                    if (len > 0) {
                        if (ghostLag) Thread.sleep(lagDelayMs)
                        output.write(buffer, 0, len)
                    }
                }
            } catch (_: Exception) {}
        }

        return START_STICKY
    }

    override fun onDestroy() {
        running = false
        vpnInterface?.close()
        vpnInterface = null
        super.onDestroy()
    }
}