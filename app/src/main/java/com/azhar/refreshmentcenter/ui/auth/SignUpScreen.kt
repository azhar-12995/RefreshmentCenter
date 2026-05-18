package com.azhar.refreshmentcenter.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.azhar.refreshmentcenter.data.model.UserModel
import com.azhar.refreshmentcenter.ui.components.AppPrimaryButton
import com.azhar.refreshmentcenter.ui.components.AppTextField
import com.azhar.refreshmentcenter.ui.theme.NavyDeep
import com.azhar.refreshmentcenter.ui.theme.OrangePrimary
import com.azhar.refreshmentcenter.utils.ResultState

@Composable
fun SignUpScreen(
    onSignUpSuccess: (UserModel) -> Unit,
    onBack: () -> Unit,
    vm: AuthViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    LaunchedEffect(state) {
        (state as? ResultState.Success<UserModel>)?.let { onSignUpSuccess(it.data); vm.reset() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeep)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        Text("Create Account", color = Color.White, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(4.dp))
        Text("Quick & free — start ordering in seconds.",
            color = Color.White.copy(alpha = 0.7f))
        Spacer(Modifier.height(24.dp))
        AppTextField(name, { name = it }, "Full name")
        Spacer(Modifier.height(12.dp))
        AppTextField(email, { email = it }, "Email", keyboardType = KeyboardType.Email)
        Spacer(Modifier.height(12.dp))
        AppTextField(phone, { phone = it }, "Phone", keyboardType = KeyboardType.Phone)
        Spacer(Modifier.height(12.dp))
        AppTextField(address, { address = it }, "Delivery Address", minLines = 2, singleLine = false)
        Spacer(Modifier.height(12.dp))
        AppTextField(password, { password = it }, "Password (6+ chars)", isPassword = true)
        Spacer(Modifier.height(24.dp))
        AppPrimaryButton(
            text = "Sign Up",
            onClick = { vm.signUp(name, email, password, phone, address) },
            loading = state is ResultState.Loading
        )
        TextButton(onClick = onBack) { Text("Already have an account? Login", color = OrangePrimary) }
        (state as? ResultState.Error)?.let {
            Text(it.message, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(24.dp))
    }
}
