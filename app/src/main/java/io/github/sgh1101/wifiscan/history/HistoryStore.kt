package io.github.sgh1101.wifiscan.history

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.util.Log
import io.github.sgh1101.wifiscan.core.NetworkHistory
import io.github.sgh1101.wifiscan.core.SavedNetwork
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private const val TAG = "HistoryStore"
private const val PREFS = "history"
private const val KEY_ENABLED = "enabled"
private const val KEY_DATA = "data"

/**
 * 최근 기록 저장소 (기본 꺼짐).
 * 비밀번호가 들어 있어서, 안드로이드 키스토어의 키로 암호화한 뒤 앱 전용 공간에만 저장해요.
 * 키는 이 폰 밖으로 나갈 수 없어서 백업·복사된 파일은 열 수 없어요.
 * 디스크·암호화 작업이라 메인 스레드가 아닌 곳에서 불러 주세요.
 */
class HistoryStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    var isEnabled: Boolean
        get() = prefs.getBoolean(KEY_ENABLED, false)
        set(value) {
            prefs.edit().putBoolean(KEY_ENABLED, value).apply()
        }

    fun load(): List<SavedNetwork> {
        val blob = prefs.getString(KEY_DATA, null) ?: return emptyList()
        return try {
            NetworkHistory.decode(String(HistoryCipher.decrypt(blob), Charsets.UTF_8))
        } catch (e: Exception) {
            // 키가 바뀌었거나 망가진 경우: 읽을 수 없는 기록은 지워요.
            Log.w(TAG, "기록을 읽지 못해서 지웠어요", e)
            clear()
            emptyList()
        }
    }

    fun save(history: List<SavedNetwork>) {
        if (history.isEmpty()) {
            clear()
            return
        }
        try {
            val blob = HistoryCipher.encrypt(NetworkHistory.encode(history).toByteArray(Charsets.UTF_8))
            prefs.edit().putString(KEY_DATA, blob).apply()
        } catch (e: Exception) {
            Log.w(TAG, "기록을 저장하지 못했어요", e)
        }
    }

    fun clear() {
        prefs.edit().remove(KEY_DATA).apply()
    }
}

/** 안드로이드 키스토어 AES-GCM 암호화 */
private object HistoryCipher {
    private const val KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "wifi_history"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val IV_SIZE = 12
    private const val TAG_BITS = 128

    private fun key(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build(),
        )
        return generator.generateKey()
    }

    fun encrypt(plain: ByteArray): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val iv = cipher.iv
        check(iv.size == IV_SIZE)
        return Base64.encodeToString(iv + cipher.doFinal(plain), Base64.NO_WRAP)
    }

    fun decrypt(blob: String): ByteArray {
        val bytes = Base64.decode(blob, Base64.NO_WRAP)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(TAG_BITS, bytes, 0, IV_SIZE))
        return cipher.doFinal(bytes, IV_SIZE, bytes.size - IV_SIZE)
    }
}
