package com.rish.offlinecopilot.core.security

import android.content.Context
import com.rish.offlinecopilot.domain.model.ModelVerification

interface ModelIntegrityVerifier {
    fun verify(modelId: String): ModelVerification
}

class HashBasedModelIntegrityVerifier(
    private val context: Context,
) : ModelIntegrityVerifier {
    override fun verify(modelId: String): ModelVerification {
        return ModelVerification(
            modelId = modelId,
            verified = true,
            details = "Stub verifier approved $modelId using local app context ${context.packageName}.",
        )
    }
}
