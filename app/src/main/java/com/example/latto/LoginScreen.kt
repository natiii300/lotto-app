package com.example.latto

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import java.util.concurrent.TimeUnit

enum class Language {
    ENGLISH, AMHARIC
}

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? Activity ?: run {
        Toast.makeText(context, "Error: Context is not an Activity", Toast.LENGTH_LONG).show()
        return
    }

    var currentLang by remember { mutableStateOf(Language.AMHARIC) }
    var phoneNumber by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf("") }
    var isOtpSent by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var isAgreed by remember { mutableStateOf(false) }

    val auth = FirebaseAuth.getInstance()

    // Strings
    val title = if (currentLang == Language.ENGLISH) "Latto Login" else "ላቶ መግቢያ"
    val phoneLabel = if (currentLang == Language.ENGLISH) "Phone Number" else "የስልክ ቁጥር"
    val otpLabel = if (currentLang == Language.ENGLISH) "Enter OTP" else "የተላከውን ኮድ ያስገቡ"
    val sendBtn = if (currentLang == Language.ENGLISH) "Send OTP" else "ኮድ ላክ"
    val verifyBtn = if (currentLang == Language.ENGLISH) "Verify OTP" else "አረጋግጥ"
    val privacyText = if (currentLang == Language.ENGLISH) "I agree to Privacy & Security" else "በግላዊነት እና ደህንነት ደንቦች እስማማለሁ"
    val footerText = if (currentLang == Language.ENGLISH) "Secure and Fast Lottery Platform" else "ደህንነቱ የተጠበቀ እና ፈጣን የእጣ መድረክ"
    val langBtn = if (currentLang == Language.ENGLISH) "አማርኛ" else "English"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Language Switcher at Top Right
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = {
                currentLang = if (currentLang == Language.ENGLISH) Language.AMHARIC else Language.ENGLISH
            }) {
                Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(langBtn)
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Logo
        Icon(
            imageVector = Icons.Default.AccountBalance,
            contentDescription = "Logo",
            modifier = Modifier.size(100.dp),
            tint = Color(0xFF4CAF50)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4CAF50)
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Input Fields
        OutlinedTextField(
            value = phoneNumber,
            onValueChange = { input ->
                if (input.length <= 9 && input.all { it.isDigit() }) {
                    phoneNumber = input
                }
            },
            label = { Text(phoneLabel) },
            placeholder = { Text("9xxxxxxxx") },
            prefix = { Text("+251 ") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (isOtpSent) {
            OutlinedTextField(
                value = otp,
                onValueChange = { input ->
                    if (input.length <= 6 && input.all { it.isDigit() }) {
                        otp = input
                    }
                },
                label = { Text(otpLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Privacy Checkbox
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isAgreed,
                onCheckedChange = { isAgreed = it },
                colors = CheckboxDefaults.colors(checkedColor = Color(0xFF4CAF50))
            )
            Text(
                text = privacyText,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (!isAgreed) {
                    val msg = if (currentLang == Language.ENGLISH) "Please agree to Privacy & Security" else "እባክዎን ደንቦቹን ይቀበሉ"
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    return@Button
                }

                if (!isOtpSent) {
                    if (phoneNumber.length == 9) {
                        isLoading = true
                        sendOTP(
                            phone = "+251$phoneNumber",
                            activity = activity,
                            auth = auth
                        ) { id ->
                            verificationId = id
                            isOtpSent = true
                            isLoading = false
                        }
                    } else {
                        val msg = if (currentLang == Language.ENGLISH) "Enter 9-digit number" else "ትክክለኛ 9 አሃዝ ቁጥር ያስገቡ"
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                } else {
                    if (otp.length == 6) {
                        isLoading = true
                        val credential = PhoneAuthProvider.getCredential(verificationId, otp)
                        auth.signInWithCredential(credential)
                            .addOnCompleteListener { task ->
                                isLoading = false
                                if (task.isSuccessful) {
                                    onLoginSuccess()
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Error: ${task.exception?.message}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                    } else {
                        val msg = if (currentLang == Language.ENGLISH) "Enter 6-digit OTP" else "6 አሃዝ ኮድ ያስገቡ"
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            enabled = !isLoading,
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text(if (!isOtpSent) sendBtn else verifyBtn, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.height(40.dp))

        // Footer
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Security, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = footerText,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun sendOTP(
    phone: String,
    activity: Activity,
    auth: FirebaseAuth,
    onCodeSent: (String) -> Unit
) {
    val options = PhoneAuthOptions.newBuilder(auth)
        .setPhoneNumber(phone)
        .setTimeout(60L, TimeUnit.SECONDS)
        .setActivity(activity)
        .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                auth.signInWithCredential(credential)
            }

            override fun onVerificationFailed(e: FirebaseException) {
                Toast.makeText(activity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }

            override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) {
                onCodeSent(id)
            }
        })
        .build()
    PhoneAuthProvider.verifyPhoneNumber(options)
}
