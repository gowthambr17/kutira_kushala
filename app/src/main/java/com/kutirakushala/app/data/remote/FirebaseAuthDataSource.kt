package com.kutirakushala.app.data.remote

import android.app.Activity
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class FirebaseAuthDataSource @Inject constructor(
    private val auth: FirebaseAuth?,
) {
    suspend fun signInOrCreateWithEmail(email: String, password: String) = try {
        auth?.signInWithEmailAndPassword(email, password)?.await()
    } catch (_: Exception) {
        auth?.createUserWithEmailAndPassword(email, password)?.await()
    }

    suspend fun requestPhoneOtp(phone: String, activity: Activity?): Result<String> {
        if (activity == null) return Result.failure(IllegalArgumentException("Activity is required for phone auth"))
        val safeAuth = auth ?: return Result.failure(IllegalStateException("Firebase Auth is not configured"))
        return suspendCancellableCoroutine { continuation ->
            val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    safeAuth.signInWithCredential(credential)
                    if (continuation.isActive) continuation.resume(Result.success("instant_verification"))
                }

                override fun onVerificationFailed(p0: FirebaseException) {
                    if (continuation.isActive) continuation.resume(Result.failure(p0))
                }

                override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                    if (continuation.isActive) continuation.resume(Result.success(verificationId))
                }
            }
            val options = PhoneAuthOptions.newBuilder(safeAuth)
                .setPhoneNumber(phone)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(activity)
                .setCallbacks(callbacks)
                .build()
            PhoneAuthProvider.verifyPhoneNumber(options)
        }
    }

    suspend fun verifyPhoneOtp(verificationId: String, code: String) {
        val safeAuth = auth ?: return
        val credential = PhoneAuthProvider.getCredential(verificationId, code)
        safeAuth.signInWithCredential(credential).await()
    }

    suspend fun signOut() {
        auth?.signOut()
    }
}
