package com.rewardgaming.app.core

import android.app.Activity
import android.content.Context
import com.google.android.ump.*

class ConsentManager(private val context: Context) {
    private val consentInformation: ConsentInformation = UserMessagingPlatform.getConsentInformation(context)

    fun requestConsent(activity: Activity, onReady: () -> Unit = {}, onError: (FormError) -> Unit = {}) {
        val params = ConsentRequestParameters.Builder().setTagForUnderAgeOfConsent(false).build()
        consentInformation.requestConsentInfoUpdate(activity, params, {
            if (consentInformation.isConsentFormAvailable) {
                loadAndShowForm(activity, onReady, onError)
            } else { onReady() }
        }, { error -> onError(error) })
    }

    private fun loadAndShowForm(activity: Activity, onReady: () -> Unit, onError: (FormError) -> Unit) {
        UserMessagingPlatform.loadConsentForm(activity, { form ->
            if (consentInformation.consentStatus == ConsentInformation.ConsentStatus.REQUIRED) {
                form.show(activity) { onReady() }
            } else { onReady() }
        }, { error -> onError(error) })
    }
}
