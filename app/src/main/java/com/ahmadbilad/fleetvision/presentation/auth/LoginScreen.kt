package com.ahmadbilad.fleetvision.presentation.auth

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ahmadbilad.core.ui.theme.BackgroundLight
import com.ahmadbilad.core.ui.theme.PrimaryBlue
import com.ahmadbilad.core.ui.theme.TextMuted
import com.ahmadbilad.core.ui.theme.TextPrimary
import com.ahmadbilad.fleetvision.core.ui.theme.Typography
import com.ahmadbilad.fleetvision.R
import com.ahmadbilad.fleetvision.navigation.Screen
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(navController: NavController, viewModel: AuthViewModel = hiltViewModel()) {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    // State for the Forgot Password Dialog
    var showResetDialog by remember { mutableStateOf(false) }
    var resetEmail by remember { mutableStateOf("") }

    val authState by viewModel.authState.collectAsState()
    val context = LocalContext.current

    var isGoogleLoading by remember { mutableStateOf(false) }

    // --- STABLE GOOGLE SIGN IN CONFIGURATION ---
    @Suppress("DEPRECATION")
    val gso = remember {
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(context.getString(R.string.default_web_client_id)) // Reading directly from JSON
            .requestEmail()
            .build()
    }

    @Suppress("DEPRECATION")
    val googleSignInClient = remember { GoogleSignIn.getClient(context, gso) }

    val googleAuthLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isGoogleLoading = false

        if (result.resultCode == Activity.RESULT_OK) {
            @Suppress("DEPRECATION")
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                account.idToken?.let { token ->
                    viewModel.googleLogin(token)
                }
            } catch (e: ApiException) {
                Toast.makeText(context, "Google Error Code: ${e.statusCode}", Toast.LENGTH_LONG).show()
            }
        } else {
            Toast.makeText(context, "Google Sign-In Cancelled", Toast.LENGTH_SHORT).show()
        }
    }
    // -------------------------------------------

    LaunchedEffect(authState) {
        if (authState.isLoginSuccess) {
            val role = authState.userRole
            viewModel.resetState()

            if (role == "Fleet Manager") {
                navController.navigate(Screen.ManagerDashboard.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                }
            } else {
                navController.navigate(Screen.DriverDashboard.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                }
            }
        }
        // Handle Password Reset Success
        if (authState.isPasswordResetSuccess) {
            Toast.makeText(context, "Password reset link sent to your email!", Toast.LENGTH_LONG).show()
            showResetDialog = false // Close the dialog
            viewModel.resetState()
        }
        if (authState.error != null) {
            Toast.makeText(context, authState.error, Toast.LENGTH_LONG).show()
            viewModel.resetState()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(BackgroundLight).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        Text(text = "Welcome", style = Typography.headlineLarge, color = TextPrimary)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Log in to manage your fleet", style = Typography.bodyMedium, color = TextMuted)
        Spacer(modifier = Modifier.height(48.dp))

        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email Address") }, leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = "Email", tint = PrimaryBlue) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue, unfocusedBorderColor = Color.LightGray, focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent), singleLine = true)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = "Lock", tint = PrimaryBlue) }, trailingIcon = { val image = if (passwordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff; IconButton(onClick = { passwordVisible = !passwordVisible }) { Icon(imageVector = image, contentDescription = "Toggle Password", tint = TextMuted) } }, visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue, unfocusedBorderColor = Color.LightGray, focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent), singleLine = true)
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Forgot Password?",
            color = PrimaryBlue,
            style = Typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier
                .align(Alignment.End)
                .clickable {
                    resetEmail = email // Auto-fill if they already typed it!
                    showResetDialog = true
                }
                .padding(8.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { viewModel.login(email, password) },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
            shape = RoundedCornerShape(12.dp),
            enabled = !authState.isLoading && !isGoogleLoading
        ) {
            if (authState.isLoading && !isGoogleLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            else Text("Login", style = Typography.titleMedium, color = Color.White)
        }

        Spacer(modifier = Modifier.height(32.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = Color.LightGray)
            Text(text = "OR", color = TextMuted, style = Typography.labelSmall, modifier = Modifier.padding(horizontal = 16.dp))
            HorizontalDivider(modifier = Modifier.weight(1f), color = Color.LightGray)
        }
        Spacer(modifier = Modifier.height(32.dp))

        OutlinedButton(
            onClick = {
                isGoogleLoading = true
                // Force Google to forget the cached session so the picker ALWAYS opens
                googleSignInClient.signOut().addOnCompleteListener {
                    googleAuthLauncher.launch(googleSignInClient.signInIntent)
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, Color.LightGray),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
            enabled = !authState.isLoading && !isGoogleLoading
        ) {
            if (isGoogleLoading || (authState.isLoading && isGoogleLoading)) {
                CircularProgressIndicator(color = PrimaryBlue, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            } else {
                Icon(painter = painterResource(id = R.drawable.ic_google), contentDescription = "Google Logo", tint = Color.Unspecified, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text("Sign in with Google", color = TextPrimary, style = Typography.bodyLarge.copy(fontWeight = FontWeight.Medium))
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        Row(modifier = Modifier.padding(bottom = 24.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Don't have an account? ", color = TextMuted)
            Text(text = "Sign Up", color = PrimaryBlue, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { navController.navigate(Screen.Register.route) })
        }

        // --- PASSWORD RESET DIALOG ---
        if (showResetDialog) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                title = { Text("Reset Password", fontWeight = FontWeight.Bold, color = TextPrimary) },
                text = {
                    Column {
                        Text("Enter your email address and we will send you a link to reset your password.", color = TextMuted, style = Typography.bodyMedium)
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = resetEmail,
                            onValueChange = { resetEmail = it },
                            label = { Text("Email Address") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryBlue,
                                unfocusedBorderColor = Color.LightGray
                            )
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.resetPassword(resetEmail) },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        enabled = !authState.isLoading
                    ) {
                        if (authState.isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Text("Send Link")
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showResetDialog = false }, enabled = !authState.isLoading) {
                        Text("Cancel", color = TextMuted)
                    }
                }
            )
        }
    }
}