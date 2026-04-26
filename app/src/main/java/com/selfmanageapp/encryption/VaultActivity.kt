package com.selfmanageapp.encryption

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.selfmanageapp.R

class VaultActivity : AppCompatActivity() {
    private lateinit var encryptionManager: EncryptionManager
    private lateinit var vaultNameEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var createVaultButton: Button
    private lateinit var openVaultButton: Button
    private lateinit var vaultListLayout: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vault)

        encryptionManager = EncryptionManager(this)
        vaultNameEditText = findViewById(R.id.vaultNameEditText)
        passwordEditText = findViewById(R.id.passwordEditText)
        createVaultButton = findViewById(R.id.createVaultButton)
        openVaultButton = findViewById(R.id.openVaultButton)
        vaultListLayout = findViewById(R.id.vaultListLayout)

        createVaultButton.setOnClickListener {
            val vaultName = vaultNameEditText.text.toString()
            val password = passwordEditText.text.toString()
            if (vaultName.isNotEmpty() && password.isNotEmpty()) {
                encryptionManager.createVault(vaultName, password)
                Toast.makeText(this, "加密箱创建成功", Toast.LENGTH_SHORT).show()
                refreshVaultList()
            }
        }

        openVaultButton.setOnClickListener {
            val vaultName = vaultNameEditText.text.toString()
            val password = passwordEditText.text.toString()
            if (vaultName.isNotEmpty() && password.isNotEmpty()) {
                if (encryptionManager.openVault(vaultName, password)) {
                    Toast.makeText(this, "加密箱打开成功", Toast.LENGTH_SHORT).show()
                    // 打开文件管理界面
                    val intent = Intent(this, VaultFileActivity::class.java)
                    intent.putExtra("vaultName", vaultName)
                    startActivity(intent)
                } else {
                    Toast.makeText(this, "密码错误或加密箱不存在", Toast.LENGTH_SHORT).show()
                }
            }
        }

        refreshVaultList()
    }

    private fun refreshVaultList() {
        vaultListLayout.removeAllViews()
        val files = filesDir.listFiles { _, name -> name.startsWith("vault_") && name.endsWith(".json") }
        files?.forEach { file ->
            val vaultName = file.name.substring(6, file.name.length - 5)
            val vaultButton = Button(this)
            vaultButton.text = vaultName
            vaultButton.setOnClickListener {
                vaultNameEditText.setText(vaultName)
            }
            vaultListLayout.addView(vaultButton)
        }
    }
}