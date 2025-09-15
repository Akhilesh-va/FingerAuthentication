package com.example.fingerauth

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Space
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.fingerauth.ui.theme.FingerAuthTheme
import java.util.concurrent.Executor

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val biometricManager  = BiometricManager.from(this)
        setContent {
            FingerAuthTheme {
                Surface(modifier = Modifier.fillMaxSize() ,
                    color = MaterialTheme.colorScheme.background) {
                    FingerprintLoginScreen(canAuthnticate = biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS ,
                        onAuthSuccess = {startActivity(Intent(this, Homescreen::class.java))
                        finish()})
                }

            }
        }
    }
}

@Composable
fun FingerprintLoginScreen(canAuthnticate : Boolean , onAuthSuccess:()-> Unit) {
    val context = LocalContext.current
    val activity= context as FragmentActivity
    val executor : Executor = ContextCompat.getMainExecutor(context)

    val biometricPrompt = remember {
        BiometricPrompt(activity , executor , object : BiometricPrompt.AuthenticationCallback(){
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                Toast.makeText(context ,"Fingerprint Matched , Login Successful" , Toast.LENGTH_SHORT).show()
                onAuthSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                Toast.makeText(context ,"Error : $errString" , Toast.LENGTH_SHORT).show()

            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                Toast.makeText(context ,"Fingerprint Not Matched , Login Failed" , Toast.LENGTH_SHORT).show()

            }
        })
    }
    val promptInfo = remember {
        BiometricPrompt.PromptInfo.Builder()
            .setTitle("Fingerprint Authentication")
            .setSubtitle("Use fingerprint to access the app")
            .setNegativeButtonText("Cancel")
            .build()



    }
    Column(modifier = Modifier.fillMaxSize().padding(24.dp) ,
        verticalArrangement = Arrangement.Center ,
        horizontalAlignment = Alignment.CenterHorizontally)
    {
        Image(
            painter = painterResource(id = R.drawable.baseline_fingerprint_24),"",
            modifier = Modifier.size(100.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {
            if(canAuthnticate){
                biometricPrompt.authenticate(promptInfo)
            }
            else{
                Toast.makeText(context ,"Fingerprint Authentication is not available" , Toast.LENGTH_SHORT).show()
            }

        }){
            Text(text = "Login With Fingerprint")

        }
    }

    
}

