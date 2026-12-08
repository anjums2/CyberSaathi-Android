package com.cybersaathi.app
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.rememberCoroutineScope
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.runtime.DisposableEffect
import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cybersaathi.app.ui.theme.CyberSaathiTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.material3.Checkbox
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import androidx.compose.ui.res.stringResource

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Request SMS permission
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECEIVE_SMS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.RECEIVE_SMS),
                100
            )
        }

        // Request notification permission
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    101
                )
            }
        }
        setContent {
            CyberSaathiTheme {
                CyberSaathiApp()
            }
        }


    }
}
@Composable
fun CyberSaathiApp() {
    val auth = remember { FirebaseAuth.getInstance() }

    var currentUser by remember {
        mutableStateOf(auth.currentUser)
    }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }

        auth.addAuthStateListener(listener)

        onDispose {
            auth.removeAuthStateListener(listener)
        }
    }

    if (currentUser == null) {
        LoginScreen(auth)
    } else {
        CyberSaathiHome()
    }
}
@Composable
fun LoginScreen(auth: FirebaseAuth) {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var isRegistering by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val credentialManager = CredentialManager.create(context)
    val coroutineScope = rememberCoroutineScope()

    // Read Google Web Client ID outside the coroutine
    val webClientId = stringResource(R.string.default_web_client_id)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B1630))
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            "🛡️ CyberSaathi",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF42D9FF)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            "Your Digital Safety Companion",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.secondary
        )

        Text(
            if (isRegistering) "Join CyberSaathi Today"
            else "Welcome Back!",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            if (isRegistering)
                "Create an account to stay informed and protected."
            else
                "Sign in to continue your digital safety journey.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFB8C7DF)
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = {
                Text("Email", color = Color(0xFFB8C7DF))
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFF42D9FF),
                unfocusedBorderColor = Color(0xFF607A9F),
                cursorColor = Color(0xFF42D9FF)
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = {
                Text("Password", color = Color(0xFFB8C7DF))
            },
            visualTransformation = if (passwordVisible)
                androidx.compose.ui.text.input.VisualTransformation.None
            else
                PasswordVisualTransformation(),
            trailingIcon = {
                TextButton(onClick = {
                    passwordVisible = !passwordVisible
                }) {
                    Text(
                        if (passwordVisible) "Hide" else "Show",
                        color = Color(0xFF42D9FF)
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFF42D9FF),
                unfocusedBorderColor = Color(0xFF607A9F),
                cursorColor = Color(0xFF42D9FF)
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Email and Password Login
        Button(
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    message = "Please enter email and password."
                } else if (isRegistering) {
                    auth.createUserWithEmailAndPassword(
                        email.trim(),
                        password
                    ).addOnCompleteListener { task ->
                        message = if (task.isSuccessful) {
                            "Account created successfully!"
                        } else {
                            task.exception?.localizedMessage
                                ?: "Registration failed."
                        }
                    }
                } else {
                    auth.signInWithEmailAndPassword(
                        email.trim(),
                        password
                    ).addOnCompleteListener { task ->
                        message = if (task.isSuccessful) {
                            "Login successful!"
                        } else {
                            task.exception?.localizedMessage
                                ?: "Login failed."
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00B8D9),
                contentColor = Color.White
            )
        ) {
            Text(
                if (isRegistering) "Create Account" else "LOGIN",
                fontWeight = FontWeight.Bold
            )
        }

        // Google Login
        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                message = "Google button clicked!"
                coroutineScope.launch {
                    try {
                        val googleIdOption =
                            GetGoogleIdOption.Builder()
                                .setFilterByAuthorizedAccounts(false)
                                .setServerClientId(webClientId)
                                .setAutoSelectEnabled(false)
                                .build()

                        val request =
                            GetCredentialRequest.Builder()
                                .addCredentialOption(googleIdOption)
                                .build()

                        val result = credentialManager.getCredential(
                            context,
                            request
                        )

                        val credential = result.credential

                        if (
                            credential is CustomCredential &&
                            credential.type ==
                            GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                        ) {
                            val googleCredential =
                                GoogleIdTokenCredential.createFrom(
                                    credential.data
                                )

                            val firebaseCredential =
                                GoogleAuthProvider.getCredential(
                                    googleCredential.idToken,
                                    null
                                )

                            auth.signInWithCredential(firebaseCredential)
                                .addOnCompleteListener { task ->
                                    message = if (task.isSuccessful) {
                                        "Google login successful!"
                                    } else {
                                        task.exception?.localizedMessage
                                            ?: "Google login failed."
                                    }
                                }

                        } else {
                            message = "Invalid Google credential."
                        }

                    } catch (e: Exception) {
                        message = e.localizedMessage
                            ?: "Google login failed."
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = Color.DarkGray
            )
        ) {
            Text("Continue with Google")
        }

        // Forgot Password
        if (!isRegistering) {
            TextButton(
                onClick = {
                    if (email.isBlank()) {
                        message = "Please enter your email first."
                    } else {
                        auth.sendPasswordResetEmail(email.trim())
                            .addOnCompleteListener { task ->
                                message = if (task.isSuccessful) {
                                    "Password reset link sent to your email!"
                                } else {
                                    task.exception?.localizedMessage
                                        ?: "Unable to send reset email."
                                }
                            }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Forgot Password?")
            }
        }

        // Registration Toggle
        TextButton(
            onClick = {
                isRegistering = !isRegistering
                message = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (isRegistering)
                    "Already have an account? Login"
                else
                    "New user? Create an account"
            )
        }

        if (message.isNotBlank()) {
            Text(
                message,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
@Composable
fun CyberSaathiHome() {

    val context = LocalContext.current
    var urlInput by remember {
        mutableStateOf("")
    }

    var urlResult by remember {
        mutableStateOf<List<String>?>(null)
    }


    // Load saved threat history
    var history by remember {
        mutableStateOf(ThreatHistory.getHistory(context))
    }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                history = ThreatHistory.getHistory(context)
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    var protectsOtp by remember { mutableStateOf(false) }
    var checksLinks by remember { mutableStateOf(false) }
    var avoidsUnknownRewards by remember { mutableStateOf(false) }
    var usesStrongPasswords by remember { mutableStateOf(false) }
    var reportsScams by remember { mutableStateOf(false) }

    val safetyScore = listOf(
        protectsOtp,
        checksLinks,
        avoidsUnknownRewards,
        usesStrongPasswords,
        reportsScams
    ).count { it } * 20
    val totalThreats = history.length()

    var highRiskCount = 0
    var mediumRiskCount = 0

    for (index in 0 until history.length()) {
        val threat = history.optJSONObject(index) ?: continue
        val type = threat.optString("type")

        if (type.contains("SMS and URL", ignoreCase = true)) {
            highRiskCount++
        } else {
            mediumRiskCount++
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {

            Text(
                text = "CyberSaathi 🛡️",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text("Community Digital Safety Platform")

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    FirebaseAuth.getInstance().signOut()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Logout")
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {

                    Text(
                        "PROTECTION STATUS",
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Your safety dashboard is ready.")
                    Text("SMS monitoring: Permission-based")
                    Text("URL checking: Incoming SMS links")
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                "Safety Features",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            FeatureCard(
                "📩",
                "SMS Protection",
                "Identify suspicious incoming messages."
            )

            FeatureCard(
                "🔗",
                "URL Protection",
                "Check potentially unsafe links in messages."
            )

            FeatureCard(
                "⚠️",
                "Threat Alerts",
                "Receive warnings about suspicious messages and URLs."
            )

            FeatureCard(
                "🌍",
                "Community Awareness",
                "Learn how to stay digitally safe."
            )
            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    // Gmail connection will be added here
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("📧 Connect Gmail")
            }
            Button(
                onClick = {
                    val intent = Intent(
                        Intent.ACTION_DIAL,
                        Uri.fromParts("tel", "1930", null)
                    )
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("📞 Call Cybercrime Helpline 1930")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://cybercrime.gov.in/")
                    )
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("🌐 Visit Cybercrime Portal")
            }
            Text(
                "Report Cybercrime 📢",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Spacer(modifier = Modifier.height(20.dp))
            // Cyber Safety Score

            Text(
                "Your Cyber Safety Score 🛡️",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {

                    Text(
                        "Safety Awareness Level",
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        "$safetyScore / 100",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    Text("Keep learning and follow cyber safety practices.")

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = protectsOtp,
                            onCheckedChange = { protectsOtp = it }
                        )
                        Text("I never share my OTP")
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = checksLinks,
                            onCheckedChange = { checksLinks = it }
                        )
                        Text("I check links before opening them")
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = avoidsUnknownRewards,
                            onCheckedChange = { avoidsUnknownRewards = it }
                        )
                        Text("I avoid suspicious prize and reward messages")
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = usesStrongPasswords,
                            onCheckedChange = { usesStrongPasswords = it }
                        )
                        Text("I use strong and unique passwords")
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = reportsScams,
                            onCheckedChange = { reportsScams = it }
                        )
                        Text("I report suspicious messages and links")
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))


// Threat Summary Dashboard

            Text(
                "Threat Summary 📊",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Text(
                        "Total Threats",
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "$totalThreats",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        "High Risk 🔴: $highRiskCount",
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        "Medium Risk 🟠: $mediumRiskCount",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            // Community Awareness Statistics

            Text(
                "Community Awareness 📊",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {

                    Text(
                        "CyberSaathi Device Statistics",
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Suspicious events detected on this device:")

                    Text(
                        text = history.length().toString(),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Stay alert. Share cyber safety awareness with others!"
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {

                    Text(
                        "TOTAL THREATS DETECTED",
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = history.length().toString(),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )

                    Text("Suspicious events recorded on this device")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            // Community Report Section

            Text(
                "Community Reporting 🌍",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            FeatureCard(
                "📩",
                "Report Suspicious Messages",
                "Help spread awareness by reporting suspected scam messages through official cybercrime channels."
            )

            FeatureCard(
                "🔗",
                "Report Suspicious Links",
                "Avoid opening suspicious links. Report suspected online fraud through the official portal."
            )

            FeatureCard(
                "🤝",
                "Protect Your Community",
                "Share cyber safety awareness with friends, family and your community."
            )

            Spacer(modifier = Modifier.height(20.dp))
            // Manual URL Checker
            Text(
                "Manual URL Checker 🔗",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = {
                            urlInput = it
                            urlResult = null
                        },
                        label = {
                            Text("Enter website URL")
                        },
                        placeholder = {
                            Text("https://example.com")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            urlResult = if (urlInput.isNotBlank()) {
                                UrlThreatDetector.getThreatReasons(urlInput)
                            } else {
                                listOf("Please enter a URL")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Check URL")
                    }

                    urlResult?.let { reasons ->

                        Spacer(modifier = Modifier.height(12.dp))

                        if (reasons.isEmpty()) {
                            Text(
                                "No suspicious patterns detected.",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Text(
                                "⚠️ Potential Risk Detected",
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )

                            reasons.forEach { reason ->
                                Text("• $reason")
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Threat History Section
            Text(
                "Threat History",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            var showClearDialog by remember {
                mutableStateOf(false)
            }

            Button(
                onClick = {
                    showClearDialog = true
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Clear Threat History")
            }

            if (showClearDialog) {
                AlertDialog(
                    onDismissRequest = {
                        showClearDialog = false
                    },
                    title = {
                        Text("Clear Threat History?")
                    },
                    text = {
                        Text("Are you sure you want to delete all saved threat records?")
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                ThreatHistory.clearHistory(context)
                                history = ThreatHistory.getHistory(context)
                                showClearDialog = false
                            }
                        ) {
                            Text("Clear")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showClearDialog = false
                            }
                        ) {
                            Text("Cancel")
                        }
                    }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            if (history.length() == 0) {

                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No threats detected yet.",
                        modifier = Modifier.padding(16.dp)
                    )
                }

            } else {

                // Display saved threats
                for (index in history.length() - 1 downTo 0) {

                    val threat = history.optJSONObject(index)
                        ?: continue

                    val type = threat.optString("type")
                    val details = threat.optString("details")
                    val severity = when {
                        type.contains("High Risk", ignoreCase = true) -> "HIGH RISK 🔴"
                        type.contains("Medium Risk", ignoreCase = true) -> "MEDIUM RISK 🟠"
                        type.contains("Low Risk", ignoreCase = true) -> "LOW RISK 🟢"
                        else -> "MEDIUM RISK 🟠"
                    }
                    val time = threat.optLong("time")
                    var expanded by remember(index) {
                        mutableStateOf(false)
                    }

                    val formattedTime =
                        SimpleDateFormat(
                            "dd MMM yyyy, hh:mm a",
                            Locale.getDefault()
                        ).format(Date(time))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = "⚠️ $type",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Severity: $severity",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )


                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            TextButton(
                                onClick = {
                                    expanded = !expanded
                                }
                            ) {
                                Text(
                                    if (expanded) "Hide Details ▲"
                                    else "View Details ▼"
                                )
                            }

                            if (expanded) {
                                Text(
                                    text = details,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            Text(
                                text = formattedTime,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FeatureCard(
    icon: String,
    title: String,
    description: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                "$icon  $title",
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(description)
        }
    }
}