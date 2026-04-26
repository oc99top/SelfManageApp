package com.selfmanageapp.encryption

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.IvParameterSpec

class EncryptionManager(private val context: Context) {
    private val keyStore = KeyStore.getInstance("AndroidKeyStore").apply {
        load(null)
    }

    fun createVault(vaultName: String, password: String) {
        val vaultFile = File(context.filesDir, "vault_$vaultName.json")
        val vaultData = VaultData(vaultName, password.hashCode())
        val encryptedData = encryptData(vaultData.toString().toByteArray(), vaultName)
        vaultFile.writeBytes(encryptedData)
    }

    fun openVault(vaultName: String, password: String): Boolean {
        val vaultFile = File(context.filesDir, "vault_$vaultName.json")
        if (!vaultFile.exists()) return false

        val encryptedData = vaultFile.readBytes()
        val decryptedData = decryptData(encryptedData, vaultName)
        val vaultData = VaultData.fromString(String(decryptedData))
        return vaultData.passwordHash == password.hashCode()
    }

    fun addFileToVault(vaultName: String, file: File, fileName: String) {
        val vaultDir = File(context.filesDir, "vault_$vaultName")
        if (!vaultDir.exists()) {
            vaultDir.mkdirs()
        }

        val encryptedFile = File(vaultDir, fileName)
        val fileData = file.readBytes()
        val encryptedData = encryptData(fileData, vaultName)
        encryptedFile.writeBytes(encryptedData)
    }

    fun getFileFromVault(vaultName: String, fileName: String): File? {
        val vaultDir = File(context.filesDir, "vault_$vaultName")
        val encryptedFile = File(vaultDir, fileName)
        if (!encryptedFile.exists()) return null

        val encryptedData = encryptedFile.readBytes()
        val decryptedData = decryptData(encryptedData, vaultName)
        val tempFile = File(context.cacheDir, fileName)
        tempFile.writeBytes(decryptedData)
        return tempFile
    }

    private fun getSecretKey(alias: String): SecretKey {
        if (!keyStore.containsAlias(alias)) {
            val keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                "AndroidKeyStore"
            )
            val spec = KeyGenParameterSpec.Builder(
                alias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_CBC)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_PKCS7)
                .setUserAuthenticationRequired(false)
                .build()
            keyGenerator.init(spec)
            keyGenerator.generateKey()
        }
        return keyStore.getKey(alias, null) as SecretKey
    }

    private fun encryptData(data: ByteArray, alias: String): ByteArray {
        val cipher = Cipher.getInstance("AES/CBC/PKCS7Padding")
        cipher.init(Cipher.ENCRYPT_MODE, getSecretKey(alias))
        val iv = cipher.iv
        val encryptedData = cipher.doFinal(data)
        return iv + encryptedData
    }

    private fun decryptData(data: ByteArray, alias: String): ByteArray {
        val iv = data.copyOfRange(0, 16)
        val encryptedData = data.copyOfRange(16, data.size)
        val cipher = Cipher.getInstance("AES/CBC/PKCS7Padding")
        cipher.init(Cipher.DECRYPT_MODE, getSecretKey(alias), IvParameterSpec(iv))
        return cipher.doFinal(encryptedData)
    }

    data class VaultData(val name: String, val passwordHash: Int) {
        override fun toString(): String {
            return "$name:$passwordHash"
        }

        companion object {
            fun fromString(data: String): VaultData {
                val parts = data.split(":")
                return VaultData(parts[0], parts[1].toInt())
            }
        }
    }
}