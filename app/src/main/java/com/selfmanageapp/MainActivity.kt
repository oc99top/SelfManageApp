package com.selfmanageapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.selfmanageapp.encryption.VaultActivity
import com.selfmanageapp.meditation.MeditationActivity
import com.selfmanageapp.timer.TimerActivity
import com.selfmanageapp.timer.TimerListActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val vaultButton = findViewById<Button>(R.id.vaultButton)
        val timerButton = findViewById<Button>(R.id.timerButton)
        val timerListButton = findViewById<Button>(R.id.timerListButton)
        val meditationButton = findViewById<Button>(R.id.meditationButton)

        vaultButton.setOnClickListener {
            startActivity(Intent(this, VaultActivity::class.java))
        }

        timerButton.setOnClickListener {
            startActivity(Intent(this, TimerActivity::class.java))
        }

        timerListButton.setOnClickListener {
            startActivity(Intent(this, TimerListActivity::class.java))
        }

        meditationButton.setOnClickListener {
            startActivity(Intent(this, MeditationActivity::class.java))
        }
    }
}