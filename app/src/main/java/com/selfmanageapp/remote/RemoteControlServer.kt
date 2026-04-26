package com.selfmanageapp.remote

import android.content.Context
import android.content.Intent
import com.selfmanageapp.meditation.MeditationLockActivity
import com.selfmanageapp.meditation.MeditationManager
import fi.iki.elonen.NanoHTTPD
import java.io.IOException

class RemoteControlServer(private val context: Context, port: Int) : NanoHTTPD(port) {
    private val meditationManager = MeditationManager(context)

    override fun serve(session: IHTTPSession): Response {
        val uri = session.uri
        val method = session.method
        val params = session.parms

        // 验证密码
        val password = params["password"]
        if (password != meditationManager.getSettings().remotePassword) {
            return newFixedLengthResponse(Response.Status.UNAUTHORIZED, "text/plain", "密码错误")
        }

        when (uri) {
            "/start" -> {
                val duration = params["duration"]?.toIntOrNull() ?: 10
                val password = params["meditationPassword"] ?: ""
                val backgroundImagePath = params["backgroundImagePath"]

                val intent = Intent(context, MeditationLockActivity::class.java)
                intent.putExtra("duration", duration)
                intent.putExtra("password", password)
                intent.putExtra("backgroundImagePath", backgroundImagePath)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)

                return newFixedLengthResponse(Response.Status.OK, "text/plain", "冥想已开始")
            }
            "/stop" -> {
                // 发送广播停止冥想
                val intent = Intent("com.selfmanageapp.meditation.STOP")
                context.sendBroadcast(intent)
                return newFixedLengthResponse(Response.Status.OK, "text/plain", "冥想已停止")
            }
            "/status" -> {
                val settings = meditationManager.getSettings()
                val status = "冥想设置:\n" +
                        "时长: ${settings.duration}分钟\n" +
                        "是否开放端口: ${settings.isOpenPort}\n" +
                        "端口: ${settings.port}\n"
                return newFixedLengthResponse(Response.Status.OK, "text/plain", status)
            }
            else -> {
                return newFixedLengthResponse(Response.Status.NOT_FOUND, "text/plain", "404 Not Found")
            }
        }
    }

    fun startServer() {
        try {
            start()
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    fun stopServer() {
        stop()
    }
}