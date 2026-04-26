package com.selfmanageapp.encryption

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.selfmanageapp.R

class VaultFileActivity : AppCompatActivity() {
    private lateinit var encryptionManager: EncryptionManager
    private lateinit var vaultName: String
    private lateinit var addFileButton: Button
    private lateinit var fileListLayout: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vault_file)

        vaultName = intent.getStringExtra("vaultName") ?: ""
        encryptionManager = EncryptionManager(this)
        addFileButton = findViewById(R.id.addFileButton)
        fileListLayout = findViewById(R.id.fileListLayout)

        addFileButton.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "*/*"
            startActivityForResult(intent, 1)
        }

        refreshFileList()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1 && resultCode == RESULT_OK) {
            data?.data?.let { uri ->
                val fileName = uri.lastPathSegment ?: ""
                val file = contentResolver.openInputStream(uri)?.use {inputStream ->
                    val tempFile = filesDir.resolve(fileName)
                    tempFile.outputStream().use {outputStream ->
                        inputStream.copyTo(outputStream)
                    }
                    tempFile
                }
                file?.let {
                    encryptionManager.addFileToVault(vaultName, it, fileName)
                    Toast.makeText(this, "文件添加成功", Toast.LENGTH_SHORT).show()
                    refreshFileList()
                }
            }
        }
    }

    private fun refreshFileList() {
        fileListLayout.removeAllViews()
        val vaultDir = filesDir.resolve("vault_$vaultName")
        vaultDir.listFiles()?.forEach { file ->
            val fileButton = Button(this)
            fileButton.text = file.name
            fileButton.setOnClickListener {
                val decryptedFile = encryptionManager.getFileFromVault(vaultName, file.name)
                decryptedFile?.let {tempFile ->
                    val intent = Intent(Intent.ACTION_VIEW)
                    intent.setDataAndType(Uri.fromFile(tempFile), "*/*")
                    startActivity(intent)
                }
            }
            fileListLayout.addView(fileButton)
        }
    }
}