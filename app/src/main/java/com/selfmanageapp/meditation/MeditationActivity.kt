package com.selfmanageapp.meditation

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Switch
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.selfmanageapp.R
import com.selfmanageapp.remote.RemoteControlServer

class MeditationActivity : AppCompatActivity() {
    private lateinit var meditationManager: MeditationManager
    private lateinit var passwordEditText: EditText
    private lateinit var durationEditText: EditText
    private lateinit var addBackgroundButton: Button
    private lateinit var imageView: ImageView
    private lateinit var openPortSwitch: Switch
    private lateinit var portEditText: EditText
    private lateinit var remotePasswordEditText: EditText
    private lateinit var startMeditationButton: Button
    private var remoteControlServer: RemoteControlServer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_meditation)

        meditationManager = MeditationManager(this)
        val settings = meditationManager.getSettings()

        passwordEditText = findViewById(R.id.passwordEditText)
        durationEditText = findViewById(R.id.durationEditText)
        addBackgroundButton = findViewById(R.id.addBackgroundButton)
        imageView = findViewById(R.id.imageView)
        openPortSwitch = findViewById(R.id.openPortSwitch)
        portEditText = findViewById(R.id.portEditText)
        remotePasswordEditText = findViewById(R.id.remotePasswordEditText)
        startMeditationButton = findViewById(R.id.startMeditationButton)

        passwordEditText.setText(settings.password)
        durationEditText.setText(settings.duration.toString())
        settings.backgroundImagePath?.let {
            imageView.setImageURI(Uri.parse(it))
        }
        openPortSwitch.isChecked = settings.isOpenPort
        portEditText.setText(settings.port.toString())
        remotePasswordEditText.setText(settings.remotePassword)

        addBackgroundButton.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "image/*"
            startActivityForResult(intent, 1)
        }

        openPortSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                startRemoteControlServer()
            } else {
                stopRemoteControlServer()
            }
        }

        startMeditationButton.setOnClickListener {
            saveSettings()
            startMeditation()
        }

        // 如果设置为开放端口，启动服务器
        if (settings.isOpenPort) {
            startRemoteControlServer()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1 && resultCode == RESULT_OK) {
            data?.data?.let { uri ->
                imageView.setImageURI(uri)
                val settings = meditationManager.getSettings()
                settings.backgroundImagePath = uri.toString()
                meditationManager.saveSettings(settings)
            }
        }
    }

    private fun saveSettings() {
        val settings = meditationManager.getSettings()
        settings.password = passwordEditText.text.toString()
        settings.duration = durationEditText.text.toString().toIntOrNull() ?: 10
        settings.isOpenPort = openPortSwitch.isChecked
        settings.port = portEditText.text.toString().toIntOrNull() ?: 8080
        settings.remotePassword = remotePasswordEditText.text.toString()
        meditationManager.saveSettings(settings)
    }

    private fun startMeditation() {
        val settings = meditationManager.getSettings()
        if (settings.password.isEmpty()) {
            Toast.makeText(this, "请设置冥想密码", Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(this, MeditationLockActivity::class.java)
        intent.putExtra("duration", settings.duration)
        intent.putExtra("password", settings.password)
        intent.putExtra("backgroundImagePath", settings.backgroundImagePath)
        startActivity(intent)
    }

    private fun startRemoteControlServer() {
        val settings = meditationManager.getSettings()
        if (settings.remotePassword.isEmpty()) {
            Toast.makeText(this, "请设置远程控制密码", Toast.LENGTH_SHORT).show()
            openPortSwitch.isChecked = false
            return
        }

        remoteControlServer = RemoteControlServer(this, settings.port)
        remoteControlServer?.startServer()
        Toast.makeText(this, "远程控制服务器已启动，端口: ${settings.port}", Toast.LENGTH_SHORT).show()
    }

    private fun stopRemoteControlServer() {
        remoteControlServer?.stopServer()
        remoteControlServer = null
        Toast.makeText(this, "远程控制服务器已停止", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopRemoteControlServer()
    }
}