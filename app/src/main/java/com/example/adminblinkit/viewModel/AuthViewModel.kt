package com.example.adminblinkit.viewModel

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.adminblinkit.Utils
import com.example.adminblinkit.models.Admins
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.concurrent.TimeUnit

class AuthViewModel : ViewModel() {
    private val _verificationId = MutableStateFlow<String?>(null)

    private val _otpSent = MutableStateFlow(false)
    val otpSent = _otpSent

    private val _isSignedInSuccessfully = MutableStateFlow(false)
    val isSignedInSuccessfully = _isSignedInSuccessfully

    private val _isACurrentUser = MutableStateFlow(false)
    val isACurrentUser = _isACurrentUser

    init {
        //  ensures the value is always emitted
        _isACurrentUser.value = Utils.getAuthInstance().currentUser != null
    }

    fun sendOTP(userNumber: String, activity: Activity) {
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {}
            override fun onVerificationFailed(e: FirebaseException) {}

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                _verificationId.value = verificationId
                _otpSent.value = true
            }
        }

        val options = PhoneAuthOptions.newBuilder(Utils.getAuthInstance())
            .setPhoneNumber("+91$userNumber")
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    fun signInWithPhoneAuthCredential(otp: String, userNumber: String, user: Admins, context: Context) {
        val credential = PhoneAuthProvider.getCredential(_verificationId.value.toString(), otp)

        // First, sign in with the OTP credential
        Utils.getAuthInstance().signInWithCredential(credential)
            .addOnCompleteListener { signInTask ->
                if (signInTask.isSuccessful) {
                    val adminUid = FirebaseAuth.getInstance().currentUser?.uid
                    if (adminUid != null) {
                        user.uid = adminUid

                        // Save the admin info
                        FirebaseDatabase.getInstance().getReference("Admins")
                            .child("AdminInfo")
                            .child(adminUid)
                            .setValue(user)

                        // Then, get and save the FCM token
                        FirebaseMessaging.getInstance().token.addOnCompleteListener { tokenTask ->
                            if (tokenTask.isSuccessful) {
                                val token = tokenTask.result
                                FirebaseDatabase.getInstance().getReference("Admins")
                                    .child("AdminInfo")
                                    .child(adminUid)
                                    .child("adminToken")
                                    .setValue(token)
                            } else {
                                Log.e("FCM", "Failed to get FCM token")
                            }
                        }

                        _isSignedInSuccessfully.value = true
                    }
                } else {
                    Log.e("Auth", "PhoneAuth sign-in failed: ${signInTask.exception?.message}")
                }
            }
    }

}
