package com.selfmanageapp.meditation

import android.app.admin.DevicePolicyManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.os.CountDownTimer
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.selfmanageapp.R
import java.text.SimpleDateFormat
import java.util.*

class MeditationLockActivity : AppCompatActivity() {
    private lateinit var countdownTimer: CountDownTimer
    private lateinit var timeTextView: TextView
    private lateinit var countdownTextView: TextView
    private lateinit var passwordEditText: EditText
    private lateinit var unlockButton: View
    private lateinit var imageView: ImageView
    private var password: String = ""
    private var duration: Int = 10
    private lateinit var devicePolicyManager: DevicePolicyManager
    private lateinit var componentName: ComponentName

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_meditation_lock)

        // 设置全屏和防止屏幕关闭
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        // 初始化设备管理器
        devicePolicyManager = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        componentName = ComponentName(this, DeviceAdminReceiver::class.java)

        timeTextView = findViewById(R.id.timeTextView)
        countdownTextView = findViewById(R.id.countdownTextView)
        passwordEditText = findViewById(R.id.passwordEditText)
        unlockButton = findViewById(R.id.unlockButton)
        imageView = findViewById(R.id.imageView)

        // 获取参数
        duration = intent.getIntExtra("duration", 10)
        password = intent.getStringExtra("password") ?: ""
        val backgroundImagePath = intent.getStringExtra("backgroundImagePath")

        // 设置背景
        if (backgroundImagePath != null) {
            imageView.setImageURI(android.net.Uri.parse(backgroundImagePath))
        } else {
            imageView.visibility = View.GONE
        }

        // 开始倒计时
        startCountdown()

        // 更新当前时间
        updateCurrentTime()

        // 解锁按钮点击事件
        unlockButton.setOnClickListener {
            val inputPassword = passwordEditText.text.toString()
            if (inputPassword == password) {
                finish()
            } else {
                Toast.makeText(this, "密码错误", Toast.LENGTH_SHORT).show()
            }
        }

        // 注册时间更新广播
        registerReceiver(timeUpdateReceiver, IntentFilter(Intent.ACTION_TIME_TICK))
        // 注册远程控制广播
        registerReceiver(remoteControlReceiver, IntentFilter("com.selfmanageapp.meditation.STOP"))
    }

    private fun startCountdown() {
        val totalTime = duration * 60 * 1000L
        countdownTimer = object : CountDownTimer(totalTime, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = millisUntilFinished / (1000 * 60)
                val seconds = (millisUntilFinished % (1000 * 60)) / 1000
                countdownTextView.text = "冥想剩余: ${minutes}m ${seconds}s"
            }

            override fun onFinish() {
                countdownTextView.text = "冥想结束"
                finish()
            }
        }.start()
    }

    private fun updateCurrentTime() {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val currentTime = sdf.format(Date())
        timeTextView.text = currentTime
    }

    private val timeUpdateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_TIME_TICK) {
                updateCurrentTime()
            }
        }
    }

    private val remoteControlReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == "com.selfmanageapp.meditation.STOP") {
                finish()
            }
        }
    }

    // 禁用返回按钮
    override fun onBackPressed() {
        // 不执行任何操作
    }

    // 禁用Home键和最近任务键
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_HOME, KeyEvent.KEYCODE_APP_SWITCH -> true
            else -> super.onKeyDown(keyCode, event)
        }
    }

    // 监控系统广播，防止用户通过其他方式退出
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) {
            // 当失去焦点时，重新获取焦点
            val intent = Intent(this, MeditationLockActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            intent.putExtra("duration", duration)
            intent.putExtra("password", password)
            intent.putExtra("backgroundImagePath", intent.getStringExtra("backgroundImagePath"))
            startActivity(intent)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        countdownTimer.cancel()
        unregisterReceiver(timeUpdateReceiver)
        unregisterReceiver(remoteControlReceiver)
    }
}