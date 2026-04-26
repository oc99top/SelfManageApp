package com.selfmanageapp.timer

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.selfmanageapp.R
import java.util.*

class TimerActivity : AppCompatActivity() {
    private lateinit var timerManager: TimerManager
    private lateinit var contentEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var dateButton: Button
    private lateinit var timeButton: Button
    private lateinit var addImageButton: Button
    private lateinit var imageView: ImageView
    private lateinit var saveButton: Button
    private var selectedDate: Calendar = Calendar.getInstance()
    private var imageUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_timer)

        timerManager = TimerManager(this)
        contentEditText = findViewById(R.id.contentEditText)
        passwordEditText = findViewById(R.id.passwordEditText)
        dateButton = findViewById(R.id.dateButton)
        timeButton = findViewById(R.id.timeButton)
        addImageButton = findViewById(R.id.addImageButton)
        imageView = findViewById(R.id.imageView)
        saveButton = findViewById(R.id.saveButton)

        updateDateButton()
        updateTimeButton()

        dateButton.setOnClickListener {
            showDatePicker()
        }

        timeButton.setOnClickListener {
            showTimePicker()
        }

        addImageButton.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "image/*"
            startActivityForResult(intent, 1)
        }

        saveButton.setOnClickListener {
            saveTimerTask()
        }
    }

    private fun showDatePicker() {
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                selectedDate.set(Calendar.YEAR, year)
                selectedDate.set(Calendar.MONTH, month)
                selectedDate.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                updateDateButton()
            },
            selectedDate.get(Calendar.YEAR),
            selectedDate.get(Calendar.MONTH),
            selectedDate.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker() {
        TimePickerDialog(
            this,
            { _, hourOfDay, minute ->
                selectedDate.set(Calendar.HOUR_OF_DAY, hourOfDay)
                selectedDate.set(Calendar.MINUTE, minute)
                updateTimeButton()
            },
            selectedDate.get(Calendar.HOUR_OF_DAY),
            selectedDate.get(Calendar.MINUTE),
            true
        ).show()
    }

    private fun updateDateButton() {
        val date = "${selectedDate.get(Calendar.YEAR)}-${selectedDate.get(Calendar.MONTH) + 1}-${selectedDate.get(Calendar.DAY_OF_MONTH)}"
        dateButton.text = date
    }

    private fun updateTimeButton() {
        val time = "${selectedDate.get(Calendar.HOUR_OF_DAY)}:${selectedDate.get(Calendar.MINUTE)}"
        timeButton.text = time
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1 && resultCode == RESULT_OK) {
            data?.data?.let { uri ->
                imageUri = uri
                imageView.setImageURI(uri)
            }
        }
    }

    private fun saveTimerTask() {
        val content = contentEditText.text.toString()
        val password = passwordEditText.text.toString()
        val unlockTime = selectedDate.timeInMillis

        if (content.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "请填写内容和密码", Toast.LENGTH_SHORT).show()
            return
        }

        val timerTask = TimerManager.TimerTask(
            content = content,
            isImage = imageUri != null,
            imagePath = imageUri?.toString(),
            unlockTime = unlockTime,
            password = password
        )

        timerManager.addTimerTask(timerTask)
        Toast.makeText(this, "定时任务创建成功", Toast.LENGTH_SHORT).show()
        finish()
    }
}