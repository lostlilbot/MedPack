package com.medpack.app.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.medpack.app.R
import com.medpack.app.domain.model.UserRole

@Composable
fun RoleSelectionScreen(
    onRoleSelected: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val authState by viewModel.authState.collectAsState()
    var selectedRole by remember { mutableStateOf<UserRole?>(null) }
    var salespersonName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.select_role),
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(32.dp))

        RoleOption(
            title = stringResource(R.string.role_buyer),
            description = "Browse products, place orders, view history",
            selected = selectedRole == UserRole.BUYER,
            onClick = { selectedRole = UserRole.BUYER }
        )

        Spacer(modifier = Modifier.height(16.dp))

        RoleOption(
            title = stringResource(R.string.role_office),
            description = "Manage orders, approve/reject, track shipments",
            selected = selectedRole == UserRole.OFFICE,
            onClick = { selectedRole = UserRole.OFFICE }
        )

        Spacer(modifier = Modifier.height(16.dp))

        RoleOption(
            title = stringResource(R.string.role_admin),
            description = "Full access, manage users, products, settings",
            selected = selectedRole == UserRole.ADMIN,
            onClick = { selectedRole = UserRole.ADMIN }
        )

        if (selectedRole == UserRole.BUYER) {
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = salespersonName,
                onValueChange = { salespersonName = it },
                label = { Text(stringResource(R.string.salesperson)) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                selectedRole?.let { role ->
                    viewModel.updateUserRole(role, salespersonName)
                    onRoleSelected()
                }
            },
            enabled = selectedRole != null && (selectedRole != UserRole.BUYER || salespersonName.isNotBlank()),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(stringResource(R.string.confirm))
        }
    }
}

@Composable
private fun RoleOption(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}
