package com.music.bitchord.auth

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.music.bitchord.data.DebugLog as Log

/**
 * Encrypted preferences that repair themselves when their keyset stops
 * matching the device's Keystore.
 *
 * An [EncryptedSharedPreferences] file carries its Tink keyset wrapped by a
 * Keystore key, and the Keystore key never leaves the device. Anything that
 * restores the file without the key (auto-backup, a device transfer) leaves a
 * keyset nothing can unwrap: every open fails with keymint's
 * `VERIFICATION_FAILED`, measured on-device on every launch, and the old
 * fallback then kept credentials in plain prefs forever. The file's contents
 * are unreadable either way, so it is deleted and recreated, and whatever the
 * plain fallback collected meanwhile is moved back in.
 *
 * General non-credential preferences may still use the legacy fallback via
 * [open]. Credential-bearing stores must use [openSecure] or
 * [openCredentialStore], which never write secrets to a plaintext file.
 */
internal object EncryptedPrefs {

    private const val TAG = "AS-MUSIC"

    /** Tink's own entry inside the prefs file; its presence is what makes a failed open a stale keyset. */
    private const val KEYSET_ENTRY = "__androidx_security_crypto_encrypted_prefs_key_keyset__"

    /** One store per file per process; every failed open was a Keystore round trip. */
    private val opened = HashMap<String, SharedPreferences>()

    @Synchronized
    fun open(context: Context, name: String, plainName: String): SharedPreferences =
        opened.getOrPut(name) { resolve(context.applicationContext, name, plainName) }

    /**
     * Encrypted-only store for secrets that must never have a plaintext
     * fallback. Returns null when the Keystore/keyset cannot initialize or
     * read; callers must fail closed rather than write a plaintext copy.
     */
    fun openSecure(context: Context, name: String, legacyPlainName: String? = null): SharedPreferences? {
        val app = context.applicationContext
        val encrypted = try {
            create(app, name)
        } catch (e: Throwable) {
            val staleKeyset = isUnverifiable(e) &&
                app.getSharedPreferences(name, Context.MODE_PRIVATE).contains(KEYSET_ENTRY)
            if (!staleKeyset) {
                Log.w(TAG, "Secure preferences unavailable for $name; refusing plaintext fallback: ${describe(e)}")
                return null
            }
            Log.w(TAG, "$name has an unverifiable keyset; recreating the encrypted store")
            app.deleteSharedPreferences(name)
            try {
                create(app, name)
            } catch (retry: Throwable) {
                Log.w(TAG, "Could not recreate secure preferences for $name: ${describe(retry)}")
                return null
            }
        }
        if (!legacyPlainName.isNullOrBlank()) moveIn(app, legacyPlainName, encrypted, name)
        return encrypted
    }

    /** Credential store that never writes secrets to disk when Keystore is unavailable. */
    @Synchronized
    fun openCredentialStore(context: Context, name: String, legacyPlainName: String): SharedPreferences =
        opened.getOrPut(name) {
            openSecure(context, name, legacyPlainName) ?: run {
                // A legacy fallback may contain credentials in clear text. If this
                // device cannot open secure storage, discard that old disk copy and
                // keep any new session in memory only.
                context.applicationContext.deleteSharedPreferences(legacyPlainName)
                MemoryOnlyPreferences()
            }
        }

    private fun resolve(context: Context, name: String, plainName: String): SharedPreferences {
        val encrypted = try {
            create(context, name)
        } catch (e: Throwable) {
            val staleKeyset = isUnverifiable(e) &&
                context.getSharedPreferences(name, Context.MODE_PRIVATE).contains(KEYSET_ENTRY)
            if (!staleKeyset) {
                Log.w(TAG, "EncryptedSharedPreferences unavailable for $name, falling back: ${describe(e)}")
                return context.getSharedPreferences(plainName, Context.MODE_PRIVATE)
            }
            Log.w(TAG, "$name's keyset no longer matches this device's Keystore (${describe(e)}); recreating it")
            context.deleteSharedPreferences(name)
            try {
                create(context, name)
            } catch (retry: Throwable) {
                Log.w(TAG, "$name could not be recreated, falling back: ${describe(retry)}")
                return context.getSharedPreferences(plainName, Context.MODE_PRIVATE)
            }
        }
        moveIn(context, plainName, encrypted, name)
        return encrypted
    }

    private fun create(context: Context, name: String): SharedPreferences =
        EncryptedSharedPreferences.create(
            context,
            name,
            MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )

    /**
     * Moves what an earlier fallback wrote into the encrypted store, then
     * deletes the plain file.
     *
     * Plain values win over encrypted ones: while the fallback was in use it
     * was the only store being written. The plain file is deleted only after
     * every value reads back from the encrypted store, so a failure part-way
     * leaves it as the source of truth and the next launch tries again.
     */
    private fun moveIn(context: Context, plainName: String, encrypted: SharedPreferences, name: String) {
        val entries = context.getSharedPreferences(plainName, Context.MODE_PRIVATE).all
        if (entries.isEmpty()) return
        val edit = encrypted.edit()
        for ((key, value) in entries) {
            when (value) {
                is String -> edit.putString(key, value)
                is Boolean -> edit.putBoolean(key, value)
                is Int -> edit.putInt(key, value)
                is Long -> edit.putLong(key, value)
                is Float -> edit.putFloat(key, value)
                is Set<*> -> edit.putStringSet(key, value.filterIsInstance<String>().toSet())
            }
        }
        if (!edit.commit()) {
            Log.w(TAG, "could not write $plainName into $name; keeping the plain copy")
            return
        }
        val stored = encrypted.all
        val unmatched = entries.keys.filter { stored[it] != entries[it] }
        if (unmatched.isNotEmpty()) {
            Log.w(TAG, "${unmatched.size} of ${entries.size} entries from $plainName did not read back; keeping the plain copy")
            return
        }
        context.deleteSharedPreferences(plainName)
        Log.d(TAG, "moved ${entries.size} entries from $plainName into $name")
    }

    /**
     * Whether [e] says the stored keyset failed verification, which no retry
     * can change, as opposed to a Keystore that is merely unavailable.
     */
    private fun isUnverifiable(e: Throwable): Boolean = causes(e).any {
        it is javax.crypto.AEADBadTagException ||
            it.javaClass.name.endsWith("InvalidProtocolBufferException") ||
            // android.security.KeyStoreException is API 33+; matched by name so older devices never load it.
            (it.javaClass.name == "android.security.KeyStoreException" &&
                it.message.orEmpty().contains("VERIFICATION_FAILED", ignoreCase = true))
    }

    private fun describe(e: Throwable): String =
        causes(e).joinToString(" <- ") { "${it.javaClass.name}: ${it.message}" }

    private fun causes(e: Throwable): List<Throwable> =
        generateSequence(e) { it.cause?.takeIf { cause -> cause !== it } }.take(8).toList()

    /** In-process-only fallback: credentials are lost on process exit, never written in plaintext. */
    private class MemoryOnlyPreferences : SharedPreferences {
        private val values = LinkedHashMap<String, Any>()
        private val listeners = LinkedHashSet<SharedPreferences.OnSharedPreferenceChangeListener>()
        @Synchronized override fun getAll(): Map<String, *> = HashMap(values)
        @Synchronized override fun getString(key: String, defValue: String?): String? = values[key] as? String ?: defValue
        @Synchronized override fun getStringSet(key: String, defValues: Set<String>?): Set<String>? =
            (values[key] as? Set<*>)?.filterIsInstance<String>()?.toSet() ?: defValues
        @Synchronized override fun getInt(key: String, defValue: Int): Int = values[key] as? Int ?: defValue
        @Synchronized override fun getLong(key: String, defValue: Long): Long = values[key] as? Long ?: defValue
        @Synchronized override fun getFloat(key: String, defValue: Float): Float = values[key] as? Float ?: defValue
        @Synchronized override fun getBoolean(key: String, defValue: Boolean): Boolean = values[key] as? Boolean ?: defValue
        @Synchronized override fun contains(key: String): Boolean = values.containsKey(key)
        override fun edit(): SharedPreferences.Editor = MemoryEditor()
        @Synchronized override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) { listeners.add(listener) }
        @Synchronized override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) { listeners.remove(listener) }

        private inner class MemoryEditor : SharedPreferences.Editor {
            private val changes = LinkedHashMap<String, Any?>()
            private var clearAll = false
            override fun putString(key: String, value: String?): SharedPreferences.Editor = apply { changes[key] = value }
            override fun putStringSet(key: String, values: Set<String>?): SharedPreferences.Editor = apply { changes[key] = values?.toSet() }
            override fun putInt(key: String, value: Int): SharedPreferences.Editor = apply { changes[key] = value }
            override fun putLong(key: String, value: Long): SharedPreferences.Editor = apply { changes[key] = value }
            override fun putFloat(key: String, value: Float): SharedPreferences.Editor = apply { changes[key] = value }
            override fun putBoolean(key: String, value: Boolean): SharedPreferences.Editor = apply { changes[key] = value }
            override fun remove(key: String): SharedPreferences.Editor = apply { changes[key] = null }
            override fun clear(): SharedPreferences.Editor = apply { clearAll = true }
            override fun commit(): Boolean { apply(); return true }
            override fun apply() {
                val changed = LinkedHashSet<String>()
                synchronized(this@MemoryOnlyPreferences) {
                    if (clearAll) { changed.addAll(values.keys); values.clear() }
                    for ((key, value) in changes) {
                        if (value == null) { if (values.remove(key) != null) changed.add(key) }
                        else { values[key] = value; changed.add(key) }
                    }
                    val snapshot = listeners.toList()
                    changed.forEach { key -> snapshot.forEach { it.onSharedPreferenceChanged(this@MemoryOnlyPreferences, key) } }
                }
            }
        }
    }

}
