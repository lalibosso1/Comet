package br.com.concierge.viagens.authentication

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private val Context.store by preferencesDataStore(name = "concierge-session")

interface SessionRepository {
    val token: Flow<String>
    val name: Flow<String>

    suspend fun save(
        token: String,
        name: String,
    )

    suspend fun clear()
}

class SessionStore(private val context: Context) : SessionRepository {
    private val tokenKey = stringPreferencesKey("access_token")
    private val nameKey = stringPreferencesKey("display_name")
    private val vault = context.getSharedPreferences("concierge-token-vault", Context.MODE_PRIVATE)
    override val token: Flow<String> = flow { emit(readToken()) }
    override val name: Flow<String> = context.store.data.map { it[nameKey].orEmpty() }

    override suspend fun save(
        token: String,
        name: String,
    ) {
        vault.edit().putString("ciphertext", encrypt(token)).apply()
        context.store.edit {
            it.remove(tokenKey)
            it[nameKey] = name
        }
    }

    override suspend fun clear() {
        vault.edit().clear().apply()
        context.store.edit {
            it.remove(tokenKey)
            it.remove(nameKey)
        }
    }

    fun readToken(): String =
        runCatching {
            val blob = Base64.decode(vault.getString("ciphertext", null), Base64.NO_WRAP)
            val iv = blob.copyOfRange(0, 12)
            val payload = blob.copyOfRange(12, blob.size)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(payload), Charsets.UTF_8)
        }.getOrDefault("")

    private fun encrypt(value: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val packed = cipher.iv + cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(packed, Base64.NO_WRAP)
    }

    private fun key(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getKey("concierge-session-key", null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                "concierge-session-key",
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            ).setBlockModes(
                KeyProperties.BLOCK_MODE_GCM,
            ).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setKeySize(256).build(),
        )
        return generator.generateKey()
    }
}
