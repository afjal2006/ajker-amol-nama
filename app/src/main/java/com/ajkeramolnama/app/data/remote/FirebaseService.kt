package com.ajkeramolnama.app.data.remote

import android.content.Context
import android.os.Build
import com.ajkeramolnama.app.data.model.DuaCategory
import com.ajkeramolnama.app.data.model.DuaItem
import com.ajkeramolnama.app.data.model.HadithItem
import com.ajkeramolnama.app.data.model.IslamicArticle
import com.ajkeramolnama.app.data.model.RemoteAnnouncement
import com.ajkeramolnama.app.data.model.RemoteAppConfig
import com.ajkeramolnama.app.data.model.RemoteAzanAudio
import com.ajkeramolnama.app.data.model.RemoteAzanAudioUrls
import com.ajkeramolnama.app.data.model.RemoteMahfil
import com.ajkeramolnama.app.data.model.RemoteUserProfile
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.concurrent.atomic.AtomicBoolean

object FirebaseService {
    const val REALTIME_DB_URL = "https://ajker-amol-nama-67f98-default-rtdb.firebaseio.com"
    const val ADMIN_UID = "h38fzYtAwxXYqIVAdCCnnAn321j1"

    // Exact Firebase Realtime Database Paths (Aligned with firebase-database.rules.json)
    const val PATH_APP_CONFIG = "app_config"
    const val PATH_PUBLISHED_CONTENT = "published_content"
    const val PATH_DUA_CATEGORIES = "published_content/dua_categories"
    const val PATH_DUAS = "published_content/duas"
    const val PATH_HADITHS = "published_content/hadiths"
    const val PATH_ARTICLES = "published_content/articles"
    const val PATH_MAHFILS = "published_content/mahfils"
    const val PATH_AZAN_AUDIOS = "published_content/azan_audios"
    const val PATH_ANNOUNCEMENTS = "announcements"
    const val PATH_USERS = "users"
    const val TOPIC_ALL_USERS = "all_users"

    private const val PREFS_NAME = "amol_firebase_prefs"
    private const val KEY_FCM_TOKEN = "fcm_token"

    private val initialized = AtomicBoolean(false)
    private val persistenceConfigured = AtomicBoolean(false)

    val isInitialized: Boolean
        get() = initialized.get()

    val auth: FirebaseAuth
        get() = FirebaseAuth.getInstance()

    /**
     * Returns the FirebaseRealtimeDatabase instance pointed directly at
     * https://ajker-amol-nama-67f98-default-rtdb.firebaseio.com and enables
     * disk persistence strictly before any getReference() call.
     */
    val database: FirebaseDatabase
        get() = FirebaseDatabase.getInstance(REALTIME_DB_URL).also { db ->
            if (persistenceConfigured.compareAndSet(false, true)) {
                runCatching { db.setPersistenceEnabled(true) }
            }
        }

    val messaging: FirebaseMessaging
        get() = FirebaseMessaging.getInstance()

    fun initialize(context: Context): Boolean {
        val appContext = context.applicationContext
        val ok = runCatching {
            val app = FirebaseApp.initializeApp(appContext)
            app != null || FirebaseApp.getApps(appContext).isNotEmpty()
        }.getOrDefault(false)

        if (ok) {
            initialized.set(true)
            runCatching {
                val db = database
                db.getReference(PATH_APP_CONFIG).keepSynced(true)
                db.getReference(PATH_PUBLISHED_CONTENT).keepSynced(true)
                db.getReference(PATH_ANNOUNCEMENTS).keepSynced(true)
            }
            runCatching {
                messaging.subscribeToTopic(TOPIC_ALL_USERS)
            }
        }
        return ok
    }

    fun currentUser(): FirebaseUser? = runCatching { auth.currentUser }.getOrNull()

    fun observeAuthUser(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        runCatching { auth.addAuthStateListener(listener) }
            .onFailure { trySend(null) }
        awaitClose {
            runCatching { auth.removeAuthStateListener(listener) }
        }
    }

    suspend fun signInWithEmail(
        email: String,
        password: String
    ): Result<FirebaseUser?> = runCatching {
        val res = auth.signInWithEmailAndPassword(email.trim(), password).await()
        res.user
    }

    suspend fun registerWithEmail(
        context: Context,
        email: String,
        password: String,
        displayName: String,
        languageCode: String,
        appVersion: String
    ): Result<FirebaseUser?> = runCatching {
        val cleanEmail = email.trim()
        val cleanName = displayName.trim()
        val res = auth.createUserWithEmailAndPassword(cleanEmail, password).await()
        val user = res.user ?: error("ব্যবহারকারী তৈরি করা যায়নি")
        val resolvedName = cleanName.ifBlank { cleanEmail.substringBefore("@") }
        runCatching {
            val profileReq = UserProfileChangeRequest.Builder()
                .setDisplayName(resolvedName)
                .build()
            user.updateProfile(profileReq).await()
        }
        updateUserProfile(
            context = context,
            displayName = resolvedName,
            languageCode = languageCode,
            appVersion = appVersion
        ).getOrThrow()
        user
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> = runCatching {
        auth.sendPasswordResetEmail(email.trim()).await()
        Unit
    }

    fun signOut() {
        runCatching { auth.signOut() }
    }

    suspend fun getFcmToken(): Result<String> = runCatching {
        messaging.token.await()
    }

    fun cacheFcmToken(context: Context, token: String) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_FCM_TOKEN, token)
            .apply()
    }

    fun getCachedFcmToken(context: Context): String? {
        return context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_FCM_TOKEN, null)
    }

    /**
     * Rules-compliant User Profile update using updateChildren() ONLY on safe user child fields:
     * uid, email, displayName, deviceModel, sdkInt, language, appVersion, fcmToken, updatedAtMillis.
     *
     * Security Rules lock /users/$uid parent .write and protect isBlocked, isActive, and role
     * exclusively for the verified Admin UID (h38fzYtAwxXYqIVAdCCnnAn321j1), so this method
     * NEVER sends isBlocked, isActive, or role from the client.
     */
    suspend fun updateUserProfile(
        context: Context,
        displayName: String? = null,
        languageCode: String,
        appVersion: String
    ): Result<Unit> = runCatching {
        val user = currentUser() ?: throw IllegalStateException("ব্যবহারকারী লগইন অবস্থায় নেই")
        val uid = user.uid
        val sanitizedLang = when (languageCode.lowercase()) {
            "bn", "en", "ar" -> languageCode.lowercase()
            else -> "bn"
        }
        val token = getCachedFcmToken(context)
            ?: getFcmToken().getOrNull()?.also { cacheFcmToken(context, it) }

        val cleanDisplayName = displayName?.trim()?.takeIf { it.isNotBlank() }?.take(100)
        if (cleanDisplayName != null && cleanDisplayName != user.displayName) {
            runCatching {
                val req = UserProfileChangeRequest.Builder()
                    .setDisplayName(cleanDisplayName)
                    .build()
                user.updateProfile(req).await()
            }
        }

        val updates = mutableMapOf<String, Any>(
            "uid" to uid,
            "deviceModel" to "${Build.MANUFACTURER} ${Build.MODEL}".trim().take(120),
            "sdkInt" to Build.VERSION.SDK_INT,
            "language" to sanitizedLang,
            "appVersion" to appVersion.take(40),
            "updatedAtMillis" to System.currentTimeMillis()
        )
        user.email?.takeIf { it.isNotBlank() }?.let { updates["email"] = it.take(150) }
        val resolvedName = cleanDisplayName
            ?: user.displayName?.trim()?.takeIf { it.isNotBlank() }?.take(100)
        resolvedName?.let { updates["displayName"] = it }
        token?.takeIf { it.isNotBlank() }?.let { updates["fcmToken"] = it.take(512) }

        database.getReference("$PATH_USERS/$uid")
            .updateChildren(updates)
            .await()
        Unit
    }

    /**
     * Updates ONLY /users/{uid}/fcmToken and /users/{uid}/updatedAtMillis when signed in.
     */
    suspend fun updateUserFcmToken(token: String): Result<Unit> = runCatching {
        val uid = currentUser()?.uid ?: return@runCatching Unit
        val cleanToken = token.trim().take(512)
        if (cleanToken.isEmpty()) return@runCatching Unit
        val updates = mapOf<String, Any>(
            "fcmToken" to cleanToken,
            "updatedAtMillis" to System.currentTimeMillis()
        )
        database.getReference("$PATH_USERS/$uid")
            .updateChildren(updates)
            .await()
        Unit
    }

    fun updateUserFcmTokenNonBlocking(token: String) {
        val uid = currentUser()?.uid ?: return
        val cleanToken = token.trim().take(512)
        if (cleanToken.isEmpty()) return
        runCatching {
            val updates = mapOf<String, Any>(
                "fcmToken" to cleanToken,
                "updatedAtMillis" to System.currentTimeMillis()
            )
            database.getReference("$PATH_USERS/$uid").updateChildren(updates)
        }
    }

    fun observeOwnUserProfile(uid: String): Flow<RemoteUserProfile?> = callbackFlow {
        val ref = database.getReference("$PATH_USERS/$uid")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) {
                    trySend(null)
                    return
                }
                val profile = RemoteUserProfile(
                    uid = snapshot.str("uid", uid),
                    email = snapshot.str("email"),
                    displayName = snapshot.str("displayName"),
                    deviceModel = snapshot.str("deviceModel"),
                    sdkInt = snapshot.int("sdkInt", 0),
                    language = snapshot.str("language", "bn"),
                    appVersion = snapshot.str("appVersion", "1.1.0"),
                    fcmToken = snapshot.str("fcmToken"),
                    isActive = snapshot.bool("isActive", true),
                    isBlocked = snapshot.bool("isBlocked", false),
                    role = snapshot.str("role", "USER"),
                    updatedAtMillis = snapshot.long("updatedAtMillis", 0L)
                )
                trySend(profile)
            }

            override fun onCancelled(error: DatabaseError) {
                trySend(null)
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    fun observeAppConfig(): Flow<RemoteAppConfig?> = callbackFlow {
        val ref = database.getReference(PATH_APP_CONFIG)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) {
                    trySend(null)
                    return
                }
                val azanSnap = snapshot.child("azanAudioUrls")
                val cfg = RemoteAppConfig(
                    appNameBn = snapshot.str("appNameBn", "আজকের আমল নামা"),
                    logoUrl = snapshot.str("logoUrl"),
                    bannerTitle = snapshot.str("bannerTitle"),
                    bannerMessage = snapshot.str("bannerMessage"),
                    showBanner = snapshot.bool("showBanner", false),
                    maintenanceMode = snapshot.bool("maintenanceMode", false),
                    maintenanceMessage = snapshot.str("maintenanceMessage"),
                    minVersionCode = snapshot.int("minVersionCode", 1),
                    azanAudioUrls = RemoteAzanAudioUrls(
                        makkahUrl = azanSnap.str("makkahUrl"),
                        madinahUrl = azanSnap.str("madinahUrl"),
                        shortUrl = azanSnap.str("shortUrl")
                    ),
                    updatedAt = snapshot.long("updatedAt", 0L)
                )
                trySend(cfg)
            }

            override fun onCancelled(error: DatabaseError) {
                trySend(null)
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    fun observePublishedDuaCategories(): Flow<List<DuaCategory>> = callbackFlow {
        val ref = database.getReference(PATH_DUA_CATEGORIES)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { child ->
                    if (!child.bool("isActive", true)) return@mapNotNull null
                    val id = child.str("id", child.key ?: "")
                    val titleBn = child.str("titleBn")
                    if (id.isBlank() || titleBn.isBlank()) return@mapNotNull null
                    DuaCategory(
                        id = id,
                        titleBn = titleBn,
                        titleEn = child.str("titleEn", titleBn),
                        titleAr = child.str("titleAr")
                    )
                }
                trySend(list)
            }

            override fun onCancelled(error: DatabaseError) {
                trySend(emptyList())
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    fun observePublishedDuas(): Flow<List<DuaItem>> = callbackFlow {
        val ref = database.getReference(PATH_DUAS)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { child ->
                    if (!child.bool("isActive", true)) return@mapNotNull null
                    val id = child.str("id", child.key ?: "")
                    val categoryId = child.str("categoryId")
                    val titleBn = child.str("titleBn")
                    val arabic = child.str("arabic")
                    if (id.isBlank() || categoryId.isBlank() || titleBn.isBlank() || arabic.isBlank()) {
                        return@mapNotNull null
                    }
                    DuaItem(
                        id = id,
                        categoryId = categoryId,
                        titleBn = titleBn,
                        titleEn = child.str("titleEn", titleBn),
                        arabic = arabic,
                        bengaliPronunciation = child.str("bengaliPronunciation"),
                        bengaliMeaning = child.str("bengaliMeaning"),
                        englishMeaning = child.str("englishMeaning"),
                        reference = child.str("reference")
                    )
                }
                trySend(list)
            }

            override fun onCancelled(error: DatabaseError) {
                trySend(emptyList())
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    fun observePublishedHadiths(): Flow<List<HadithItem>> = callbackFlow {
        val ref = database.getReference(PATH_HADITHS)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { child ->
                    if (!child.bool("isActive", true)) return@mapNotNull null
                    val id = child.str("id", child.key ?: "")
                    val titleBn = child.str("titleBn")
                    val arabic = child.str("arabic")
                    val bengaliText = child.str("bengaliText")
                    if (id.isBlank() || titleBn.isBlank() || arabic.isBlank() || bengaliText.isBlank()) {
                        return@mapNotNull null
                    }
                    HadithItem(
                        id = id,
                        titleBn = titleBn,
                        arabic = arabic,
                        bengaliText = bengaliText,
                        englishText = child.str("englishText"),
                        source = child.str("source")
                    )
                }
                trySend(list)
            }

            override fun onCancelled(error: DatabaseError) {
                trySend(emptyList())
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    fun observePublishedArticles(): Flow<List<IslamicArticle>> = callbackFlow {
        val ref = database.getReference(PATH_ARTICLES)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { child ->
                    if (!child.bool("isActive", true)) return@mapNotNull null
                    val id = child.str("id", child.key ?: "")
                    val titleBn = child.str("titleBn")
                    val bodyBn = child.str("bodyBn")
                    if (id.isBlank() || titleBn.isBlank() || bodyBn.isBlank()) {
                        return@mapNotNull null
                    }
                    IslamicArticle(
                        id = id,
                        categoryBn = child.str("categoryBn", "ইসলামিক"),
                        titleBn = titleBn,
                        summaryBn = child.str("summaryBn", bodyBn.take(120)),
                        bodyBn = bodyBn,
                        readMinutes = child.int("readMinutes", 3).coerceAtLeast(1)
                    )
                }
                trySend(list)
            }

            override fun onCancelled(error: DatabaseError) {
                trySend(emptyList())
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    fun observePublishedMahfils(): Flow<List<RemoteMahfil>> = callbackFlow {
        val ref = database.getReference(PATH_MAHFILS)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { child ->
                    if (!child.bool("isActive", true)) return@mapNotNull null
                    val id = child.str("id", child.key ?: "")
                    val titleBn = child.str("titleBn")
                    if (id.isBlank() || titleBn.isBlank()) return@mapNotNull null
                    RemoteMahfil(
                        id = id,
                        titleBn = titleBn,
                        speakerBn = child.str("speakerBn"),
                        locationBn = child.str("locationBn"),
                        scheduleText = child.str("scheduleText"),
                        streamUrl = child.str("streamUrl"),
                        isActive = true,
                        updatedAt = child.long("updatedAt", 0L)
                    )
                }.sortedByDescending { it.updatedAt }
                trySend(list)
            }

            override fun onCancelled(error: DatabaseError) {
                trySend(emptyList())
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    fun observePublishedAzanAudios(): Flow<List<RemoteAzanAudio>> = callbackFlow {
        val ref = database.getReference(PATH_AZAN_AUDIOS)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { child ->
                    if (!child.bool("isActive", true)) return@mapNotNull null
                    val id = child.str("id", child.key ?: "")
                    val titleBn = child.str("titleBn")
                    if (id.isBlank() || titleBn.isBlank()) return@mapNotNull null
                    RemoteAzanAudio(
                        id = id,
                        titleBn = titleBn,
                        audioUrl = child.str("audioUrl"),
                        reciterBn = child.str("reciterBn"),
                        isActive = true,
                        updatedAt = child.long("updatedAt", 0L)
                    )
                }
                trySend(list)
            }

            override fun onCancelled(error: DatabaseError) {
                trySend(emptyList())
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    fun observeAnnouncements(): Flow<List<RemoteAnnouncement>> = callbackFlow {
        val ref = database.getReference(PATH_ANNOUNCEMENTS)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { child ->
                    if (!child.bool("isActive", true)) return@mapNotNull null
                    val id = child.str("id", child.key ?: "")
                    val title = child.str("title")
                    val body = child.str("body")
                    if (id.isBlank() || title.isBlank() || body.isBlank()) return@mapNotNull null
                    RemoteAnnouncement(
                        id = id,
                        title = title,
                        body = body,
                        priority = child.str("priority", "NORMAL"),
                        isActive = true,
                        createdAt = child.long("createdAt", 0L)
                    )
                }.sortedByDescending { it.createdAt }
                trySend(list)
            }

            override fun onCancelled(error: DatabaseError) {
                trySend(emptyList())
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    private fun DataSnapshot.str(key: String, default: String = ""): String {
        val raw = child(key).value ?: return default
        return raw.toString()
    }

    private fun DataSnapshot.bool(key: String, default: Boolean): Boolean {
        val raw = child(key).value ?: return default
        return when (raw) {
            is Boolean -> raw
            is String -> raw.equals("true", ignoreCase = true)
            is Number -> raw.toLong() != 0L
            else -> default
        }
    }

    private fun DataSnapshot.int(key: String, default: Int): Int {
        val raw = child(key).value ?: return default
        return when (raw) {
            is Number -> raw.toInt()
            is String -> raw.toIntOrNull() ?: default
            else -> default
        }
    }

    private fun DataSnapshot.long(key: String, default: Long): Long {
        val raw = child(key).value ?: return default
        return when (raw) {
            is Number -> raw.toLong()
            is String -> raw.toLongOrNull() ?: default
            else -> default
        }
    }
}
