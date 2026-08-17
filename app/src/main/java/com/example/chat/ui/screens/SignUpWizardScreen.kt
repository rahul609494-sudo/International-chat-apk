package com.example.chat.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chat.data.vm.ChatViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpWizardScreen(
    viewModel: ChatViewModel,
    onSignUpComplete: () -> Unit
) {
    // Steps: 0: Mobile Number, 1: OTP, 2: 4-digit Password, 3: Profile Name, 4: Gmail Account
    var currentStep by remember { mutableStateOf(0) }
    val totalSteps = 5

    var phoneNumber by remember { mutableStateOf("") }
    var dialCode by remember { mutableStateOf("+91") }
    var otpCode by remember { mutableStateOf("") }
    var passwordPin by remember { mutableStateOf("") }
    var profileName by remember { mutableStateOf("") }
    var gmailAccount by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isOtpSent by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (currentStep) {
                            0 -> "Mobile Number"
                            1 -> "Verify OTP"
                            2 -> "Security PIN"
                            3 -> "Profile Name"
                            4 -> "Gmail Account"
                            else -> "Sign Up"
                        },
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                },
                navigationIcon = {
                    if (currentStep > 0) {
                        IconButton(onClick = { 
                            errorMessage = null
                            currentStep-- 
                        }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color(0xFF0F172A)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF8FAFC))
            )
        },
        containerColor = Color(0xFFF8FAFC)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Progress Bar
                LinearProgressIndicator(
                    progress = { (currentStep + 1).toFloat() / totalSteps.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = Color(0xFF00A3FF),
                    trackColor = Color(0xFFE2E8F0)
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Step ${currentStep + 1} of $totalSteps",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF64748B),
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Icon header representing current step
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF00A3FF).copy(alpha = 0.2f), Color(0xFF00A3FF).copy(alpha = 0.05f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (currentStep) {
                            0 -> Icons.Default.Phone
                            1 -> Icons.Default.LockReset
                            2 -> Icons.Default.Pin
                            3 -> Icons.Default.Person
                            4 -> Icons.Default.Email
                            else -> Icons.Default.CheckCircle
                        },
                        contentDescription = null,
                        tint = Color(0xFF00A3FF),
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Title & Subtitle
                Text(
                    text = when (currentStep) {
                        0 -> "Enter your mobile number"
                        1 -> "Verify OTP code"
                        2 -> "Create 4-digit password"
                        3 -> "What's your name?"
                        4 -> "Enter your Gmail account"
                        else -> "Almost done"
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = when (currentStep) {
                        0 -> "We will send a verification code via SMS to verify your number."
                        1 -> "Enter the 4-digit OTP sent to $dialCode $phoneNumber (Hint: use 1234)"
                        2 -> "Set a 4-digit security PIN to protect your private chats."
                        3 -> "Enter your full name or profile display name."
                        4 -> "Link your Gmail account for cloud backup and notifications."
                        else -> "Review and complete your sign up."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF64748B),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Step specific input fields
                when (currentStep) {
                    0 -> {
                        // Step 1: Mobile Number
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = dialCode,
                                onValueChange = { dialCode = it },
                                modifier = Modifier.width(90.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF00A3FF),
                                    unfocusedBorderColor = Color(0xFFE2E8F0),
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    focusedTextColor = Color(0xFF0F172A),
                                    unfocusedTextColor = Color(0xFF0F172A)
                                ),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            OutlinedTextField(
                                value = phoneNumber,
                                onValueChange = { phoneNumber = it },
                                placeholder = { Text("Mobile number", color = Color(0xFF94A3B8)) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF00A3FF),
                                    unfocusedBorderColor = Color(0xFFE2E8F0),
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    focusedTextColor = Color(0xFF0F172A),
                                    unfocusedTextColor = Color(0xFF0F172A)
                                ),
                                singleLine = true
                            )
                        }
                    }
                    1 -> {
                        // Step 2: OTP
                        OutlinedTextField(
                            value = otpCode,
                            onValueChange = { if (it.length <= 4) otpCode = it },
                            placeholder = { Text("Enter 4-digit OTP (e.g. 1234)", color = Color(0xFF94A3B8)) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            visualTransformation = PasswordVisualTransformation(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF00A3FF),
                                unfocusedBorderColor = Color(0xFFE2E8F0),
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedTextColor = Color(0xFF0F172A),
                                unfocusedTextColor = Color(0xFF0F172A)
                            ),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        TextButton(onClick = { 
                            // Resend OTP action simulator
                            errorMessage = "OTP resent successfully! Use 1234"
                        }) {
                            Text("Resend OTP", color = Color(0xFF00A3FF), fontWeight = FontWeight.SemiBold)
                        }
                    }
                    2 -> {
                        // Step 3: 4-digit Password
                        OutlinedTextField(
                            value = passwordPin,
                            onValueChange = { if (it.length <= 4) passwordPin = it },
                            placeholder = { Text("Enter 4-digit password/PIN", color = Color(0xFF94A3B8)) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            visualTransformation = PasswordVisualTransformation(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF00A3FF),
                                unfocusedBorderColor = Color(0xFFE2E8F0),
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedTextColor = Color(0xFF0F172A),
                                unfocusedTextColor = Color(0xFF0F172A)
                            ),
                            singleLine = true
                        )
                    }
                    3 -> {
                        // Step 4: Profile Name
                        OutlinedTextField(
                            value = profileName,
                            onValueChange = { profileName = it },
                            placeholder = { Text("e.g. Rahul Sharma or Babli Rawat", color = Color(0xFF94A3B8)) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF00A3FF),
                                unfocusedBorderColor = Color(0xFFE2E8F0),
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedTextColor = Color(0xFF0F172A),
                                unfocusedTextColor = Color(0xFF0F172A)
                            ),
                            singleLine = true
                        )
                    }
                    4 -> {
                        // Step 5: Gmail Account
                        OutlinedTextField(
                            value = gmailAccount,
                            onValueChange = { gmailAccount = it },
                            placeholder = { Text("e.g. yourname@gmail.com", color = Color(0xFF94A3B8)) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF00A3FF),
                                unfocusedBorderColor = Color(0xFFE2E8F0),
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedTextColor = Color(0xFF0F172A),
                                unfocusedTextColor = Color(0xFF0F172A)
                            ),
                            singleLine = true
                        )
                    }
                }

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = errorMessage!!,
                        color = Color(0xFFEF4444),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Bottom Action Area
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                var showPasswordLoginDialog by remember { mutableStateOf(false) }
                var loginPhoneInput by remember { mutableStateOf("") }
                var loginPasswordInput by remember { mutableStateOf("") }
                var loginError by remember { mutableStateOf<String?>(null) }

                // Password option right above Continue
                TextButton(
                    onClick = { 
                        loginPhoneInput = ""
                        loginPasswordInput = ""
                        loginError = null
                        showPasswordLoginDialog = true 
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = Color(0xFF00A3FF),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Already have an account? Login with Password",
                        color = Color(0xFF00A3FF),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (showPasswordLoginDialog) {
                    AlertDialog(
                        onDismissRequest = { showPasswordLoginDialog = false },
                        title = {
                            Text("Login with Password", fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        },
                        text = {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Enter your mobile number and your 4-digit password. If they do not match, the app will not open.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF64748B)
                                )
                                OutlinedTextField(
                                    value = loginPhoneInput,
                                    onValueChange = { loginPhoneInput = it },
                                    placeholder = { Text("Mobile number", color = Color(0xFF94A3B8)) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF00A3FF),
                                        unfocusedBorderColor = Color(0xFFE2E8F0),
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        focusedTextColor = Color(0xFF0F172A),
                                        unfocusedTextColor = Color(0xFF0F172A)
                                    ),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = loginPasswordInput,
                                    onValueChange = { if (it.length <= 4) loginPasswordInput = it },
                                    placeholder = { Text("Enter 4-digit password", color = Color(0xFF94A3B8)) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    visualTransformation = PasswordVisualTransformation(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF00A3FF),
                                        unfocusedBorderColor = Color(0xFFE2E8F0),
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        focusedTextColor = Color(0xFF0F172A),
                                        unfocusedTextColor = Color(0xFF0F172A)
                                    ),
                                    singleLine = true
                                )
                                if (loginError != null) {
                                    Text(
                                        text = loginError!!,
                                        color = Color(0xFFEF4444),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    loginError = null
                                    if (loginPhoneInput.trim().isEmpty()) {
                                        loginError = "Please enter mobile number"
                                    } else if (loginPasswordInput.length != 4) {
                                        loginError = "Please enter 4-digit password"
                                    } else {
                                        val success = viewModel.loginWithPassword(loginPhoneInput, loginPasswordInput)
                                        if (success) {
                                            showPasswordLoginDialog = false
                                            onSignUpComplete()
                                        } else {
                                            loginError = "Incorrect mobile number or 4-digit password! Access denied."
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A3FF)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Login & Open", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showPasswordLoginDialog = false }) {
                                Text("Cancel", color = Color(0xFF64748B))
                            }
                        },
                        containerColor = Color.White,
                        shape = RoundedCornerShape(20.dp)
                    )
                }

                Button(
                    onClick = {
                        errorMessage = null
                        when (currentStep) {
                            0 -> {
                                if (phoneNumber.trim().length < 6) {
                                    errorMessage = "Please enter a valid mobile number"
                                } else {
                                    coroutineScope.launch {
                                        isLoading = true
                                        delay(600)
                                        isLoading = false
                                        currentStep++
                                    }
                                }
                            }
                            1 -> {
                                if (otpCode.length < 4) {
                                    errorMessage = "Please enter 4-digit OTP code"
                                } else {
                                    coroutineScope.launch {
                                        isLoading = true
                                        delay(600)
                                        isLoading = false
                                        currentStep++
                                    }
                                }
                            }
                            2 -> {
                                if (passwordPin.length < 4) {
                                    errorMessage = "Please enter 4-digit password PIN"
                                } else {
                                    coroutineScope.launch {
                                        isLoading = true
                                        delay(600)
                                        isLoading = false
                                        currentStep++
                                    }
                                }
                            }
                            3 -> {
                                if (profileName.trim().isEmpty()) {
                                    errorMessage = "Please enter your profile name"
                                } else {
                                    coroutineScope.launch {
                                        isLoading = true
                                        delay(600)
                                        isLoading = false
                                        currentStep++
                                    }
                                }
                            }
                            4 -> {
                                if (gmailAccount.trim().isEmpty() || !gmailAccount.contains("@")) {
                                    errorMessage = "Please enter a valid Gmail address"
                                } else {
                                    coroutineScope.launch {
                                        isLoading = true
                                        delay(800)
                                        // Complete Sign Up!
                                        val fullPhone = "$dialCode $phoneNumber"
                                        viewModel.completeSignUp(
                                            phone = fullPhone,
                                            password = passwordPin,
                                            name = profileName,
                                            email = gmailAccount
                                        )
                                        isLoading = false
                                        onSignUpComplete()
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A3FF)),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (currentStep == 4) "Sign Up" else "Continue",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            if (currentStep < 4) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
