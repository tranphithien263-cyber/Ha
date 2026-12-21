package com.thientran.hack

import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        val vpnBtn: Button = findViewById(R.id.vpnBtn)
        val overlayBtn: Button = findViewById(R.id.overlayBtn)

        vpnBtn.setOnClickListener {
            val intent = VpnService.prepare(this)
            if (intent != null) startActivityForResult(intent, 1)
            else startVpn()
        }

        overlayBtn.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))
                Toast.makeText(this, "Cấp quyền Overlay cho THIÊN TRẦN", Toast.LENGTH_LONG).show()
            } else {
                startService(Intent(this, OverlayService::class.java))
                Toast.makeText(this, "Đã bật nút Overlay", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun startVpn() {
        startService(Intent(this, ThienTranVpnService::class.java))
        statusText.text = "VPN đã bật — THIÊN TRẦN sẵn sàng"
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1 && resultCode == RESULT_OK) startVpn()
    }
}
