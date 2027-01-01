package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.AssetCategory
import com.example.data.model.FriendEntry
import com.example.data.model.Holding
import com.example.data.model.LeaderboardEntry
import com.example.data.model.LeagueTier
import com.example.data.model.TradeRecord
import com.example.data.model.TradeSide
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

class MintQuestRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    fun todayIsoDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Calendar.getInstance().time)
    }

    private fun yesterdayIsoDate(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    private fun generateFriendCode(uid: String): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val hash = abs(uid.hashCode())
        val sb = StringBuilder("MQ")
        var n = hash
        repeat(4) {
            sb.append(alphabet[n % alphabet.length])
            n /= alphabet.length
            if (n == 0) n = abs((uid + it).hashCode())
        }
        return sb.toString()
    }

    // --- Real-time Streams ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        if (userId.isBlank()) return@flow
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error -> logAndRethrowFlowError(error, OperationType.GET, path, userId) }
        )
    }

    fun observeHoldings(userId: String): Flow<List<Holding>> = flow {
        if (userId.isBlank()) return@flow
        val path = "users/$userId/holdings"
        emitAll(
            db.collection("users").document(userId).collection("holdings")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Holding::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error -> logAndRethrowFlowError(error, OperationType.LIST, path, userId) }
        )
    }

    fun observeTrades(userId: String): Flow<List<TradeRecord>> = flow {
        if (userId.isBlank()) return@flow
        val path = "users/$userId/trades"
        emitAll(
            db.collection("users").document(userId).collection("trades")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TradeRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error -> logAndRethrowFlowError(error, OperationType.LIST, path, userId) }
        )
    }

    fun observeFriends(userId: String): Flow<List<FriendEntry>> = flow {
        if (userId.isBlank()) return@flow
        val path = "users/$userId/friends"
        emitAll(
            db.collection("users").document(userId).collection("friends")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FriendEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error -> logAndRethrowFlowError(error, OperationType.LIST, path, userId) }
        )
    }

    private fun logAndRethrowFlowError(
        error: Throwable,
        op: OperationType,
        path: String,
        expectedUid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw error
    }

    // --- Profile Bootstrapping ---

    suspend fun ensureUserProfile(): Result<UserProfile> {
        var docPath = "users/unknown"
        return try {
            val user = auth.currentUser
                ?: throw IllegalStateException("Please sign in with Google to continue.")
            val uid = user.uid
            docPath = "users/$uid"
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )!!
                // Ensure leaderboard card stays present
                syncLeaderboardCard(existing, 0.0, ensureOnlyIfMissing = true)
                return Result.success(existing)
            }

            val rawName = user.displayName?.trim().takeUnless { it.isNullOrBlank() } ?: "Mint Learner"
            val safeName = rawName.take(60)
            val safeEmail = user.email?.trim()?.take(120).takeUnless { it.isNullOrBlank() }
            val friendCode = generateFriendCode(uid)

            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "displayName" to safeName,
                "avatarId" to "bird_sky",
                "email" to safeEmail,
                "friendCode" to friendCode,
                "league" to LeagueTier.BRONZE.wireValue,
                "totalXp" to 0L,
                "weeklyXp" to 0L,
                "dailyXp" to 0L,
                "dailyGoalXp" to 50L,
                "streakCount" to 0L,
                "streakFreezeCount" to 1L,
                "lastActiveDate" to "",
                "lastDailyQuizDate" to "",
                "completedLessonIds" to emptyList<String>(),
                "virtualCashUsd" to 10_000.0,
                "startingCashUsd" to 10_000.0,
                "marketDay" to 1L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            userRef.set(payload).await()

            val created = UserProfile(
                id = uid,
                userId = uid,
                displayName = safeName,
                avatarId = "bird_sky",
                email = safeEmail,
                friendCode = friendCode,
                league = LeagueTier.BRONZE.wireValue,
                totalXp = 0L,
                weeklyXp = 0L,
                dailyXp = 0L,
                dailyGoalXp = 50L,
                streakCount = 0L,
                streakFreezeCount = 1L,
                lastActiveDate = "",
                lastDailyQuizDate = "",
                completedLessonIds = emptyList(),
                virtualCashUsd = 10_000.0,
                startingCashUsd = 10_000.0,
                marketDay = 1L
            )
            syncLeaderboardCard(created, 0.0, ensureOnlyIfMissing = false)
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- Gamification: Lessons, Daily Quiz & Streaks ---

    suspend fun recordSessionCompletion(
        profile: UserProfile,
        lessonId: String,
        xpEarned: Long,
        isDailyQuiz: Boolean,
        portfolioReturnPercent: Double
    ): Result<Long> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val path = "users/$uid"
        return try {
            val today = todayIsoDate()
            val yesterday = yesterdayIsoDate()

            val newStreak: Long
            var newFreezes = profile.streakFreezeCount
            when (profile.lastActiveDate) {
                today -> newStreak = profile.streakCount.coerceAtLeast(1L)
                yesterday -> newStreak = profile.streakCount + 1L
                "" -> newStreak = 1L
                else -> {
                    if (newFreezes > 0L) {
                        newFreezes -= 1L
                        newStreak = (profile.streakCount + 1L).coerceAtLeast(1L)
                    } else {
                        newStreak = 1L
                    }
                }
            }

            val updatedDailyXp = if (profile.lastActiveDate == today) profile.dailyXp + xpEarned else xpEarned
            val updatedTotalXp = (profile.totalXp + xpEarned).coerceAtMost(10_000_000L)
            val updatedWeeklyXp = (profile.weeklyXp + xpEarned).coerceAtMost(1_000_000L)
            val newLeague = LeagueTier.forTotalXp(updatedTotalXp).wireValue

            val updatedLessons = if (!isDailyQuiz && !profile.completedLessonIds.contains(lessonId)) {
                (profile.completedLessonIds + lessonId).take(100)
            } else {
                profile.completedLessonIds.take(100)
            }

            val updatedDailyQuizDate = if (isDailyQuiz) today else profile.lastDailyQuizDate

            val updateMap = mapOf(
                "totalXp" to updatedTotalXp,
                "weeklyXp" to updatedWeeklyXp,
                "dailyXp" to updatedDailyXp.coerceAtMost(100_000L),
                "league" to newLeague,
                "streakCount" to newStreak.coerceAtMost(10_000L),
                "streakFreezeCount" to newFreezes.coerceIn(0L, 10L),
                "lastActiveDate" to today,
                "lastDailyQuizDate" to updatedDailyQuizDate,
                "completedLessonIds" to updatedLessons,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).update(updateMap).await()

            val syncedProfile = profile.copy(
                totalXp = updatedTotalXp,
                weeklyXp = updatedWeeklyXp,
                league = newLeague,
                streakCount = newStreak
            )
            syncLeaderboardCard(syncedProfile, portfolioReturnPercent, ensureOnlyIfMissing = false)
            Result.success(newStreak)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDisplayProfile(
        profile: UserProfile,
        newName: String,
        newAvatarId: String,
        portfolioReturnPercent: Double
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val cleanName = newName.trim().take(60)
        if (cleanName.isEmpty()) {
            return Result.failure(IllegalArgumentException("Display name cannot be empty."))
        }
        val cleanAvatar = newAvatarId.trim().take(32).ifEmpty { "bird_sky" }
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "avatarId" to cleanAvatar,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            syncLeaderboardCard(
                profile.copy(displayName = cleanName, avatarId = cleanAvatar),
                portfolioReturnPercent,
                ensureOnlyIfMissing = false
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Simulated Trading & Portfolio ---

    suspend fun executeBuy(
        profile: UserProfile,
        symbol: String,
        category: AssetCategory,
        existingHolding: Holding?,
        unitPriceUsd: Double,
        spendUsd: Double,
        projectedReturnPercent: Double
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        if (spendUsd <= 0.0 || unitPriceUsd <= 0.0) {
            return Result.failure(IllegalArgumentException("Enter a valid positive amount."))
        }
        if (spendUsd > profile.virtualCashUsd + 0.001) {
            return Result.failure(IllegalArgumentException("Insufficient virtual cash."))
        }
        val buyQty = spendUsd / unitPriceUsd
        if (buyQty <= 0.0) {
            return Result.failure(IllegalArgumentException("Order size is too small."))
        }

        val path = "users/$uid/holdings/$symbol"
        return try {
            val batch = db.batch()
            val userRef = db.collection("users").document(uid)
            val holdingRef = userRef.collection("holdings").document(symbol)
            val tradeRef = userRef.collection("trades").document()

            val newCash = (profile.virtualCashUsd - spendUsd).coerceAtLeast(0.0)
            batch.update(
                userRef,
                mapOf(
                    "virtualCashUsd" to newCash,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            if (existingHolding == null) {
                batch.set(
                    holdingRef,
                    mapOf(
                        "userId" to uid,
                        "symbol" to symbol,
                        "category" to category.wireValue,
                        "quantity" to buyQty,
                        "avgCostUsd" to unitPriceUsd,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                val totalQty = existingHolding.quantity + buyQty
                val weightedAvg = ((existingHolding.quantity * existingHolding.avgCostUsd) + spendUsd) / totalQty
                batch.update(
                    holdingRef,
                    mapOf(
                        "quantity" to totalQty,
                        "avgCostUsd" to weightedAvg,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.set(
                tradeRef,
                mapOf(
                    "userId" to uid,
                    "symbol" to symbol,
                    "side" to TradeSide.BUY.wireValue,
                    "category" to category.wireValue,
                    "quantity" to buyQty,
                    "unitPriceUsd" to unitPriceUsd,
                    "totalUsd" to spendUsd,
                    "realizedPnlUsd" to 0.0,
                    "marketDay" to profile.marketDay,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )

            batch.commit().await()
            syncLeaderboardCard(profile, projectedReturnPercent, ensureOnlyIfMissing = false)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun executeSell(
        profile: UserProfile,
        symbol: String,
        category: AssetCategory,
        existingHolding: Holding,
        unitPriceUsd: Double,
        sellUsd: Double,
        sellAll: Boolean,
        projectedReturnPercent: Double
    ): Result<Double> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        if (existingHolding.quantity <= 0.0 || unitPriceUsd <= 0.0) {
            return Result.failure(IllegalArgumentException("No position available to sell."))
        }
        val maxUsd = existingHolding.quantity * unitPriceUsd
        val effectiveUsd = if (sellAll) maxUsd else sellUsd.coerceAtMost(maxUsd)
        if (effectiveUsd <= 0.01) {
            return Result.failure(IllegalArgumentException("Enter a valid sell amount."))
        }
        val sellQty = if (sellAll || effectiveUsd >= maxUsd * 0.999) {
            existingHolding.quantity
        } else {
            effectiveUsd / unitPriceUsd
        }
        val remainingQty = (existingHolding.quantity - sellQty).coerceAtLeast(0.0)
        val realizedPnl = (unitPriceUsd - existingHolding.avgCostUsd) * sellQty

        val path = "users/$uid/holdings/$symbol"
        return try {
            val batch = db.batch()
            val userRef = db.collection("users").document(uid)
            val holdingRef = userRef.collection("holdings").document(symbol)
            val tradeRef = userRef.collection("trades").document()

            val newCash = (profile.virtualCashUsd + effectiveUsd).coerceAtMost(1_000_000_000.0)
            batch.update(
                userRef,
                mapOf(
                    "virtualCashUsd" to newCash,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            if (remainingQty <= 0.0000001) {
                batch.delete(holdingRef)
            } else {
                batch.update(
                    holdingRef,
                    mapOf(
                        "quantity" to remainingQty,
                        "avgCostUsd" to existingHolding.avgCostUsd,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.set(
                tradeRef,
                mapOf(
                    "userId" to uid,
                    "symbol" to symbol,
                    "side" to TradeSide.SELL.wireValue,
                    "category" to category.wireValue,
                    "quantity" to sellQty,
                    "unitPriceUsd" to unitPriceUsd,
                    "totalUsd" to effectiveUsd,
                    "realizedPnlUsd" to realizedPnl,
                    "marketDay" to profile.marketDay,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )

            batch.commit().await()
            syncLeaderboardCard(profile, projectedReturnPercent, ensureOnlyIfMissing = false)
            Result.success(realizedPnl)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun advanceMarketDay(
        profile: UserProfile,
        newMarketDay: Long,
        newReturnPercent: Double
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "marketDay" to newMarketDay.coerceIn(1L, 100_000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            syncLeaderboardCard(profile, newReturnPercent, ensureOnlyIfMissing = false)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun resetPortfolio(profile: UserProfile): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val path = "users/$uid"
        return try {
            val userRef = db.collection("users").document(uid)
            val holdingsSnap = userRef.collection("holdings").get().await()
            val tradesSnap = userRef.collection("trades").get().await()

            val batch = db.batch()
            holdingsSnap.documents.forEach { batch.delete(it.reference) }
            tradesSnap.documents.forEach { batch.delete(it.reference) }
            batch.update(
                userRef,
                mapOf(
                    "virtualCashUsd" to profile.startingCashUsd,
                    "marketDay" to 1L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            syncLeaderboardCard(profile, 0.0, ensureOnlyIfMissing = false)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Leaderboards & Friends ---

    suspend fun syncLeaderboardCard(
        profile: UserProfile,
        portfolioReturnPercent: Double,
        ensureOnlyIfMissing: Boolean
    ) {
        val uid = auth.currentUser?.uid ?: return
        val path = "leaderboards/$uid"
        try {
            val docRef = db.collection("leaderboards").document(uid)
            val clampedReturn = portfolioReturnPercent.coerceIn(-100.0, 100_000.0)
            if (ensureOnlyIfMissing) {
                val existing = docRef.get().await()
                if (existing.exists()) return
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to profile.displayName.take(60),
                        "avatarId" to profile.avatarId.take(32),
                        "friendCode" to profile.friendCode.take(12),
                        "league" to profile.league,
                        "visibility" to "league",
                        "totalXp" to profile.totalXp.coerceIn(0L, 10_000_000L),
                        "weeklyXp" to profile.weeklyXp.coerceIn(0L, 1_000_000L),
                        "streakCount" to profile.streakCount.coerceIn(0L, 10_000L),
                        "portfolioReturnPercent" to clampedReturn,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val snap = docRef.get().await()
                if (!snap.exists()) {
                    docRef.set(
                        mapOf(
                            "userId" to uid,
                            "displayName" to profile.displayName.take(60),
                            "avatarId" to profile.avatarId.take(32),
                            "friendCode" to profile.friendCode.take(12),
                            "league" to profile.league,
                            "visibility" to "league",
                            "totalXp" to profile.totalXp.coerceIn(0L, 10_000_000L),
                            "weeklyXp" to profile.weeklyXp.coerceIn(0L, 1_000_000L),
                            "streakCount" to profile.streakCount.coerceIn(0L, 10_000L),
                            "portfolioReturnPercent" to clampedReturn,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    docRef.update(
                        mapOf(
                            "displayName" to profile.displayName.take(60),
                            "avatarId" to profile.avatarId.take(32),
                            "league" to profile.league,
                            "totalXp" to profile.totalXp.coerceIn(0L, 10_000_000L),
                            "weeklyXp" to profile.weeklyXp.coerceIn(0L, 1_000_000L),
                            "streakCount" to profile.streakCount.coerceIn(0L, 10_000L),
                            "portfolioReturnPercent" to clampedReturn,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
        }
    }

    suspend fun fetchLeagueLeaderboard(tier: LeagueTier): Result<List<LeaderboardEntry>> {
        val path = "leaderboards"
        return try {
            requireUserId()
            // Matches security rule: allow list: if isSignedIn() && resource.data.visibility == 'league';
            val snap = db.collection("leaderboards")
                .whereEqualTo("visibility", "league")
                .whereEqualTo("league", tier.wireValue)
                .limit(50)
                .get()
                .await()
            val entries = snap.toObjects(
                LeaderboardEntry::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            Result.success(entries)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun lookupFriendByCode(code: String): Result<LeaderboardEntry?> {
        val clean = code.trim().uppercase(Locale.US)
        if (clean.length < 4 || clean.length > 12) {
            return Result.failure(IllegalArgumentException("Enter a valid 6-character friend code."))
        }
        val path = "leaderboards"
        return try {
            requireUserId()
            val snap = db.collection("leaderboards")
                .whereEqualTo("visibility", "league")
                .whereEqualTo("friendCode", clean)
                .limit(1)
                .get()
                .await()
            val match = snap.toObjects(
                LeaderboardEntry::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).firstOrNull()
            Result.success(match)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun fetchFriendLeaderboardEntries(friendUids: List<String>): Result<List<LeaderboardEntry>> {
        val path = "leaderboards"
        return try {
            val myUid = requireUserId()
            val unique = (friendUids + myUid).distinct().take(30)
            val entries = mutableListOf<LeaderboardEntry>()
            for (uid in unique) {
                val snap = db.collection("leaderboards").document(uid).get().await()
                if (snap.exists()) {
                    snap.toObject(
                        LeaderboardEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.let { entries.add(it) }
                }
            }
            Result.success(entries)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun addFriend(entry: LeaderboardEntry): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val friendUid = entry.userId.ifBlank { entry.id }
        if (friendUid.isBlank() || friendUid == uid) {
            return Result.failure(IllegalArgumentException("You cannot add yourself as a friend."))
        }
        val path = "users/$uid/friends/$friendUid"
        return try {
            db.collection("users").document(uid)
                .collection("friends").document(friendUid)
                .set(
                    mapOf(
                        "userId" to uid,
                        "friendUid" to friendUid,
                        "displayName" to entry.displayName.take(60),
                        "friendCode" to entry.friendCode.take(12),
                        "avatarId" to entry.avatarId.take(32),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeFriend(friendUid: String): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val path = "users/$uid/friends/$friendUid"
        return try {
            db.collection("users").document(uid)
                .collection("friends").document(friendUid)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
