package com.example.captcha

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.hcaptcha.sdk.HCaptcha
import com.hcaptcha.sdk.HCaptchaConfig
import com.hcaptcha.sdk.HCaptchaError
import com.hcaptcha.sdk.HCaptchaSize
import kotlinx.coroutines.launch

class ChallengeActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_TOKEN = "token"
        const val EXTRA_ERROR = "error"
    }
    
    private val hCaptcha = HCaptcha.getClient(this)
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
            ) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.Center)
                )
            }
        }
        
        lifecycleScope.launch {
            setupCaptcha()
        }
    }
    
    private fun setupCaptcha() {
        hCaptcha.addOnSuccessListener { result ->
            hCaptcha.reset()
            Log.d("ChallengeActivity", "Token received: ${result.tokenResult}")
            val resultIntent = Intent().apply {
                putExtra(EXTRA_TOKEN, result.tokenResult)
            }
            setResult(Activity.RESULT_OK, resultIntent)
            finish()
        }.addOnFailureListener { exception ->
            hCaptcha.reset()
            Log.e("ChallengeActivity", "Captcha failed: ${exception.message}")
            val resultIntent = Intent().apply {
                putExtra(EXTRA_ERROR, exception.message)
            }
            setResult(Activity.RESULT_CANCELED, resultIntent)
            finish()
        }
        
        val config = HCaptchaConfig.builder()
            .siteKey("SITE_KEY_HERE")
            .size(HCaptchaSize.INVISIBLE)
            .rqdata(null)
            .loading(false)
            .hideDialog(true)
            .disableHardwareAcceleration(true)
            .retryPredicate { _, exception -> exception.hCaptchaError == HCaptchaError.SESSION_TIMEOUT }
            .build()
        
        hCaptcha.setup(config).verifyWithHCaptcha()
    }

    override fun onDestroy() {
        hCaptcha.reset()
        super.onDestroy()
    }
}