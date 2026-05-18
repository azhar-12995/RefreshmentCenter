package com.azhar.refreshmentcenter.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.azhar.refreshmentcenter.data.model.UserModel
import com.azhar.refreshmentcenter.ui.components.AppOutlinedButton
import com.azhar.refreshmentcenter.ui.components.AppPrimaryButton
import com.azhar.refreshmentcenter.ui.components.AppTextField
import com.azhar.refreshmentcenter.ui.theme.NavyDeep
import com.azhar.refreshmentcenter.ui.theme.OrangePrimary
import com.azhar.refreshmentcenter.utils.ResultState

@Composable
fun LoginScreen(
    onLoginSuccess: (UserModel) -> Unit,
    onGoToSignUp: () -> Unit,
    vm: AuthViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    LaunchedEffect(state) {
        (state as? ResultState.Success<UserModel>)?.let { onLoginSuccess(it.data); vm.reset() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeep)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(40.dp))
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(OrangePrimary),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Default.LocalCafe, null, tint = Color.White, modifier = Modifier.size(48.dp)) }
        Spacer(Modifier.height(16.dp))
        Text("Al Madina", color = Color.White, style = MaterialTheme.typography.headlineLarge)
        Text("Refreshment Center", color = OrangePrimary, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text("Fresh Shakes & Chaat at Your Doorstep",
            color = Color.White.copy(alpha = 0.7f),
            style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(40.dp))

        AppTextField(email, { email = it }, "Email", keyboardType = KeyboardType.Email)
        Spacer(Modifier.height(12.dp))
        AppTextField(password, { password = it }, "Password", isPassword = true)
        Spacer(Modifier.height(20.dp))

        val isLoading = state is ResultState.Loading
        AppPrimaryButton(
            text = "Login",
            onClick = { vm.login(email, password) },
            loading = isLoading
        )
        Spacer(Modifier.height(12.dp))
        AppOutlinedButton(text = "Sign in with Google (coming soon)", onClick = {})
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onGoToSignUp) {
            Text("Don't have an account? Sign up", color = Color.White)
        }
        (state as? ResultState.Error)?.let {
            Spacer(Modifier.height(8.dp))
            Text(it.message, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(40.dp))
    }
}

