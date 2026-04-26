package com.selfmanageapp.timer

import android.content.Context
import android.os.CountDownTimer
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.util.*

class TimerManager(private val context: Context) {
    private val timerFile = File(context.filesDir, "timers.json")
    private val gson = Gson()
    private var timers = mutableListOf<TimerTask>()

    init {
        loadTimers()
    }

    fun addTimerTask(task: TimerTask) {
        timers.add(task)
        saveTimers()
    }

    fun getTimerTasks(): List<TimerTask> {
        return timers
    }

    fun removeTimerTask(id: String) {
        timers.removeIf { it.id == id }
        saveTimers()
    }

    fun updateTimerTask(task: TimerTask) {
        val index = timers.indexOfFirst { it.id == task.id }
        if (index != -1) {
            timers[index] = task
            saveTimers()
        }
    }

    fun checkTimerExpired(): List<TimerTask> {
        val currentTime = System.currentTimeMillis()
        return timers.filter { it.unlockTime <= currentTime }
    }

    private fun loadTimers() {
        if (timerFile.exists()) {
            val json = timerFile.readText()
            val type = object : TypeToken<MutableList<TimerTask>>() {}.type
            timers = gson.fromJson(json, type) ?: mutableListOf()
        }
    }

    private fun saveTimers() {
        val json = gson.toJson(timers)
        timerFile.writeText(json)
    }

    data class TimerTask(
        val id: String = UUID.randomUUID().toString(),
        val content: String,
        val isImage: Boolean,
        val imagePath: String? = null,
        val unlockTime: Long,
        val password: String
    )
}