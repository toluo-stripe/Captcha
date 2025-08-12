package com.example.captcha

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.captcha.ui.theme.CaptchaTheme


class MainActivity : AppCompatActivity() {
    private val tokenResult = mutableStateOf<String?>(null)
    
    private val challengeLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        when (result.resultCode) {
            Activity.RESULT_OK -> {
                val token = result.data?.getStringExtra(ChallengeActivity.EXTRA_TOKEN)
                tokenResult.value = token
                Log.d("MainActivity", "Captcha token received: $token")
            }
            Activity.RESULT_CANCELED -> {
                val error = result.data?.getStringExtra(ChallengeActivity.EXTRA_ERROR)
                Log.e("MainActivity", "Captcha failed: $error")
            }
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CaptchaTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(
                        modifier = Modifier.padding(innerPadding),
                        token = tokenResult.value,
                        onStartChallenge = { startChallengeActivity() }
                    )
                }
            }
        }
    }
    
    private fun startChallengeActivity() {
        val intent = Intent(this, ChallengeActivity::class.java)
        challengeLauncher.launch(intent)
    }
}

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    token: String?,
    onStartChallenge: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Captcha Challenge App")
        Button(
            onClick = onStartChallenge,
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("Start Captcha Challenge")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Captcha Token: $token",
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    CaptchaTheme {
        MainScreen(token = null, onStartChallenge = {})
    }
}