package io.github.praynikita.veil.e2ee

import io.github.praynikita.veil.RemoteSideContext
import io.github.praynikita.veil.bridge.e2ee.E2eeInterface
import io.github.praynikita.veil.bridge.e2ee.EncryptionResult
import io.github.praynikita.veil.core.util.EvictingMap
import io.github.praynikita.veil.security.KeystoreAesGcm
import org.bouncycastle.pqc.crypto.crystals.kyber.*
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec


class E2EEImplementation (
    private val context: RemoteSideContext
) : E2eeInterface.Stub() {
    companion object {
        private const val WRAP_ALIAS = "veil_e2ee_friend_keys"
        private const val ENCRYPTED_PREFIX = "v2:"
        private const val GCM_IV_SIZE = 12
        private const val GCM_TAG_BITS = 128
        private const val LEGACY_CBC_IV_SIZE = 16
        private const val KEY_SIZE = 32
    }

    private val kyberDefaultParameters = KyberParameters.kyber1024
    private val secureRandom = SecureRandom()

    private val e2eeFolder by lazy { File(context.androidContext.filesDir, "e2ee").also {
        if (!it.exists()) it.mkdirs()
    }}
    private val pairingFolder by lazy { File(context.androidContext.cacheDir, "e2ee-pairing").also {
        if (!it.exists()) it.mkdirs()
        else {
            it.deleteRecursively()
            it.mkdirs()
        }
    } }

    private val sharedSecretKeyCache = EvictingMap<String, ByteArray?>(100)

    fun storeSharedSecretKey(friendId: String, key: ByteArray) {
        val encodedKey = android.util.Base64.encodeToString(key, android.util.Base64.NO_WRAP)
        val wrapped = ENCRYPTED_PREFIX + KeystoreAesGcm.encrypt(WRAP_ALIAS, encodedKey)
        File(e2eeFolder, "$friendId.key").writeText(wrapped, Charsets.UTF_8)
        sharedSecretKeyCache[friendId] = key
    }

    fun getSharedSecretKey(friendId: String): ByteArray? {
        return sharedSecretKeyCache.getOrPut(friendId) {
            runCatching {
                val file = File(e2eeFolder, "$friendId.key")
                if (!file.exists()) return@runCatching null
                val raw = file.readBytes()
                if (raw.size == KEY_SIZE) {
                    runCatching { storeSharedSecretKey(friendId, raw) }
                    return@runCatching raw
                }
                val text = String(raw, Charsets.UTF_8)
                if (!text.startsWith(ENCRYPTED_PREFIX)) return@runCatching null
                val decrypted = KeystoreAesGcm.decrypt(WRAP_ALIAS, text.removePrefix(ENCRYPTED_PREFIX))
                    ?: return@runCatching null
                android.util.Base64.decode(decrypted, android.util.Base64.NO_WRAP)
                    .takeIf { it.size == KEY_SIZE }
            }.onFailure {
                context.log.warn("Failed to read shared secret key: ${it.message}")
            }.getOrNull()
        }
    }

    fun deleteSharedSecretKey(friendId: String) {
        File(e2eeFolder, "$friendId.key").delete()
    }

    override fun createKeyExchange(friendId: String): ByteArray? {
        val keyPairGenerator = KyberKeyPairGenerator()
        keyPairGenerator.init(
            KyberKeyGenerationParameters(secureRandom, kyberDefaultParameters)
        )
        val keyPair = keyPairGenerator.generateKeyPair()
        val publicKey = keyPair.public as KyberPublicKeyParameters
        val privateKey = keyPair.private as KyberPrivateKeyParameters
        runCatching {
            File(pairingFolder, "$friendId.private").writeBytes(privateKey.encoded)
            File(pairingFolder, "$friendId.public").writeBytes(publicKey.encoded)
        }.onFailure {
            context.log.error("Failed to write private key to file", it)
            return null
        }
        return publicKey.encoded
    }

    override fun acceptPairingRequest(friendId: String, publicKey: ByteArray): ByteArray? {
        val kemGen = KyberKEMGenerator(secureRandom)
        val encapsulatedSecret = runCatching {
            kemGen.generateEncapsulated(
                KyberPublicKeyParameters(
                    kyberDefaultParameters,
                    publicKey
                )
            )
        }.onFailure {
            context.log.error("Failed to generate encapsulated secret", it)
            return null
        }.getOrThrow()

        runCatching {
            storeSharedSecretKey(friendId, encapsulatedSecret.secret)
        }.onFailure {
            context.log.error("Failed to store shared secret key", it)
            return null
        }
        return encapsulatedSecret.encapsulation
    }

    override fun acceptPairingResponse(friendId: String, encapsulatedSecret: ByteArray): Boolean {
        val privateKey = runCatching {
            val secretKey = File(pairingFolder, "$friendId.private").readBytes()
            object: KyberPrivateKeyParameters(kyberDefaultParameters, null, null, null, null, null) {
                override fun getEncoded() = secretKey
            }
        }.onFailure {
            context.log.error("Failed to read private key from file", it)
            return false
        }.getOrThrow()

        val kemExtractor = KyberKEMExtractor(privateKey)
        val sharedSecret = runCatching {
            kemExtractor.extractSecret(encapsulatedSecret)
        }.onFailure {
            context.log.error("Failed to extract shared secret", it)
            return false
        }.getOrThrow()

        runCatching {
            storeSharedSecretKey(friendId, sharedSecret)
            deletePairingKeys(friendId)
        }.onFailure {
            context.log.error("Failed to store shared secret key", it)
            return false
        }

        return true
    }

    private fun deletePairingKeys(friendId: String) {
        runCatching { File(pairingFolder, "$friendId.private").delete() }
        runCatching { File(pairingFolder, "$friendId.public").delete() }
    }

    override fun friendKeyExists(friendId: String): Boolean {
        return File(e2eeFolder, "$friendId.key").exists()
    }

    override fun getSecretFingerprint(friendId: String): String? {
        val sharedSecretKey = getSharedSecretKey(friendId) ?: return null

        return MessageDigest.getInstance("SHA-256")
            .digest(sharedSecretKey)
            .joinToString("") { "%02x".format(it) }
            .chunked(5)
            .joinToString(" ")
    }

    override fun encryptMessage(friendId: String, message: ByteArray): EncryptionResult? {
        val encryptionKey = getSharedSecretKey(friendId) ?: return null

        return runCatching {
            val iv = ByteArray(GCM_IV_SIZE).apply { secureRandom.nextBytes(this) }
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(encryptionKey, "AES"), GCMParameterSpec(GCM_TAG_BITS, iv))
            EncryptionResult().apply {
                this.iv = iv
                this.ciphertext = cipher.doFinal(message)
            }
        }.onFailure {
            context.log.error("Failed to encrypt message for $friendId", it)
        }.getOrNull()
    }

    override fun decryptMessage(friendId: String, message: ByteArray, iv: ByteArray): ByteArray? {
        val encryptionKey = getSharedSecretKey(friendId) ?: return null

        if (iv.size == GCM_IV_SIZE) {
            runCatching {
                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(encryptionKey, "AES"), GCMParameterSpec(GCM_TAG_BITS, iv))
                return cipher.doFinal(message)
            }.onFailure {
                context.log.warn("Failed to decrypt message for $friendId: ${it.message}")
            }
            return null
        }

        if (iv.size == LEGACY_CBC_IV_SIZE) {
            return runCatching {
                val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
                cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(encryptionKey, "AES"), IvParameterSpec(iv))
                cipher.doFinal(message)
            }.onFailure {
                context.log.warn("Failed to decrypt legacy message for $friendId: ${it.message}")
                null
            }.getOrNull()
        }

        context.log.warn("Failed to decrypt message for $friendId: unsupported IV length ${iv.size}")
        return null
    }
}
