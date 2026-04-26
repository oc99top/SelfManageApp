package com.selfmanageapp.timer

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.selfmanageapp.R

class TimerUnlockActivity : AppCompatActivity() {
    private lateinit var timerManager: TimerManager
    private lateinit var passwordEditText: EditText
    private lateinit var unlockButton: Button
    private lateinit var contentTextView: TextView
    private lateinit var imageView: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_timer_unlock)

        val taskId = intent.getStringExtra("taskId") ?: ""
        timerManager = TimerManager(this)
        passwordEditText = findViewById(R.id.passwordEditText)
        unlockButton = findViewById(R.id.unlockButton)
        contentTextView = findViewById(R.id.contentTextView)
        imageView = findViewById(R.id.imageView)

        unlockButton.setOnClickListener {
            val password = passwordEditText.text.toString()
            val task = timerManager.getTimerTasks().find { it.id == taskId }
            if (task != null && task.password == password) {
                if (task.isImage) {
                    contentTextView.visibility = android.view.View.GONE
                    imageView.visibility = android.view.View.VISIBLE
                    imageView.setImageURI(android.net.Uri.parse(task.imagePath))
                } else {
                    contentTextView.visibility = android.view.View.VISIBLE
                    imageView.visibility = android.view.View.GONE
                    contentTextView.text = task.content
                }
                Toast.makeText(this, "解锁成功", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "密码错误", Toast.LENGTH_SHORT).show()
            }
        }
    }
}