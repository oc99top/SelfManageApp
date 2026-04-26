package com.selfmanageapp.timer

import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.selfmanageapp.R

class TimerListActivity : AppCompatActivity() {
    private lateinit var timerManager: TimerManager
    private lateinit var timerListLayout: LinearLayout
    private val timers = mutableMapOf<String, CountDownTimer>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_timer_list)

        timerManager = TimerManager(this)
        timerListLayout = findViewById(R.id.timerListLayout)

        refreshTimerList()
    }

    private fun refreshTimerList() {
        timerListLayout.removeAllViews()
        val timerTasks = timerManager.getTimerTasks()

        timerTasks.forEach { task ->
            val currentTime = System.currentTimeMillis()
            val timeLeft = task.unlockTime - currentTime

            val taskView = layoutInflater.inflate(R.layout.timer_task_item, null)
            val contentTextView = taskView.findViewById<TextView>(R.id.contentTextView)
            val timeLeftTextView = taskView.findViewById<TextView>(R.id.timeLeftTextView)
            val unlockButton = taskView.findViewById<Button>(R.id.unlockButton)

            contentTextView.text = task.content

            if (timeLeft <= 0) {
                timeLeftTextView.text = "已解锁"
                unlockButton.text = "查看"
            } else {
                startCountDownTimer(task.id, timeLeft, timeLeftTextView)
                unlockButton.text = "提前解锁"
            }

            unlockButton.setOnClickListener {
                val intent = android.content.Intent(this, TimerUnlockActivity::class.java)
                intent.putExtra("taskId", task.id)
                startActivity(intent)
            }

            timerListLayout.addView(taskView)
        }
    }

    private fun startCountDownTimer(taskId: String, timeLeft: Long, textView: TextView) {
        timers[taskId]?.cancel()
        timers[taskId] = object : CountDownTimer(timeLeft, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val hours = millisUntilFinished / (1000 * 60 * 60)
                val minutes = (millisUntilFinished % (1000 * 60 * 60)) / (1000 * 60)
                val seconds = (millisUntilFinished % (1000 * 60)) / 1000
                textView.text = "剩余: ${hours}h ${minutes}m ${seconds}s"
            }

            override fun onFinish() {
                textView.text = "已解锁"
            }
        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        timers.values.forEach { it.cancel() }
    }
}