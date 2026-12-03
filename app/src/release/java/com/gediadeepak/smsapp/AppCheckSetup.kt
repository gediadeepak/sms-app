package com.gediadeepak.smsapp

import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory

internal object AppCheckSetup {
    const val isDevelopment = false
    const val verificationError = "This DirectMessage installation could not be verified by Play Integrity. A GitHub APK and a Play Store install may use different signing certificates. The installed certificate's SHA-256 and Firebase App Check distribution settings must match. Check the configured release channel; cloud backup and AI require verification."
    fun debugToken(context: android.content.Context): String? = null
    fun install() {
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(PlayIntegrityAppCheckProviderFactory.getInstance())
    }
}
