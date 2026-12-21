package com.thientran.hack

import java.io.DataOutputStream

object RootHelper {
    private var gamePid = -1
    private var libBase = 0L

    fun shell(cmd: String): String {
        return try {
            val p = Runtime.getRuntime().exec("su")
            val out = DataOutputStream(p.outputStream)
            out.writeBytes(cmd + "\n")
            out.writeBytes("exit\n")
            out.flush()
            val result = p.inputStream.bufferedReader().readText()
            p.waitFor()
            result
        } catch (e: Exception) {
            ""
        }
    }

    fun findGamePid(pkg: String): Int {
        val out = shell("pidof $pkg")
        gamePid = out.trim().toIntOrNull() ?: -1
        return gamePid
    }

    fun findLibBase(lib: String): Long {
        if (gamePid <= 0) return 0L
        val out = shell("cat /proc/$gamePid/maps | grep $lib | head -n 1")
        val parts = out.trim().split("-")
        if (parts.isNotEmpty()) {
            try { libBase = parts[0].toLong(16) } catch (_: Exception) {}
        }
        return libBase
    }

    fun freezeGame() {
        if (gamePid > 0) shell("kill -STOP $gamePid")
    }

    fun unfreezeGame() {
        if (gamePid > 0) shell("kill -CONT $gamePid")
    }

    fun writeFloat(addr: Long, value: Float): Boolean {
        if (gamePid <= 0) return false
        val bits = java.lang.Float.floatToIntBits(value).toLong()
        val bytes = byteArrayOf(
            (bits and 0xFF).toByte(),
            ((bits shr 8) and 0xFF).toByte(),
            ((bits shr 16) and 0xFF).toByte(),
            ((bits shr 24) and 0xFF).toByte()
        )
        val hexSeq = bytes.joinToString("") { String.format("\\x%02x", it) }
        shell("printf '$hexSeq' | dd of=/proc/$gamePid/mem bs=1 seek=$addr count=4 2>/dev/null")
        return true
    }

    fun teleportTo(x: Float, y: Float, z: Float, offset: Long = 0x0L): Boolean {
        if (libBase == 0L) return false
        val baseAddr = libBase + offset
        writeFloat(baseAddr, x)
        writeFloat(baseAddr + 4, y)
        writeFloat(baseAddr + 8, z)
        return true
    }
}