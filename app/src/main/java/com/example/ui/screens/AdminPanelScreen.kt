package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AccountStatus
import com.example.data.model.UserProfile
import com.example.ui.components.AccountStatusBadge
import com.example.ui.components.TractorBrandLogoMark
import com.example.ui.theme.AgriGreen
import com.example.ui.theme.DriverRedAccent
import com.example.ui.theme.DriverRedDeep
import com.example.ui.theme.DuePinkSurface
import com.example.ui.theme.DueRedText
import com.example.ui.theme.OwnerBorderLight
import com.example.ui.theme.OwnerScaffoldBg
import com.example.ui.theme.TextPrimaryDark
import com.example.ui.viewmodel.MainUiState

private enum class AdminStatusFilter(val label: String) {
    ALL("সব"),
    PENDING("অনুমোদনের অপেক্ষায়"),
    APPROVED("অনুমোদিত"),
    BLOCKED("ব্লক করা হয়েছে")
}

@Composable
fun AdminPanelScreen(
    uiState: MainUiState,
    onRefresh: () -> Unit,
    onToggleAllVerification: (Boolean) -> Unit,
    onApprove: (String) -> Unit,
    onBlock: (String) -> Unit,
    onUnblock: (String) -> Unit,
    onUpdateAdminCredentials: (newEmail: String, newPassword: String, confirmPassword: String, onSuccess: () -> Unit) -> Unit,
    onOpenDeveloperProfile: () -> Unit,
    onLogout: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf(AdminStatusFilter.ALL) }
    var showCredentialsDialog by remember { mutableStateOf(false) }

    val filteredAccounts = remember(uiState.adminAccounts, selectedFilter) {
        when (selectedFilter) {
            AdminStatusFilter.ALL -> uiState.adminAccounts
            AdminStatusFilter.PENDING -> uiState.adminAccounts.filter { it.statusEnum == AccountStatus.PENDING }
            AdminStatusFilter.APPROVED -> uiState.adminAccounts.filter { it.statusEnum == AccountStatus.APPROVED }
            AdminStatusFilter.BLOCKED -> uiState.adminAccounts.filter { it.statusEnum == AccountStatus.BLOCKED }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OwnerScaffoldBg)
            .navigationBarsPadding()
    ) {
        // Minimal Admin Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                TractorBrandLogoMark(size = 28.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ট্রাক বন্ধু • অ্যাডমিন",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = TextPrimaryDark,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { showCredentialsDialog = true },
                    modifier = Modifier.testTag("admin_credentials_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Key,
                        contentDescription = "অ্যাডমিন ইমেইল ও পাসওয়ার্ড সেট",
                        tint = TextPrimaryDark
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("admin_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "রিফ্রেশ",
                        tint = TextPrimaryDark
                    )
                }
                IconButton(
                    onClick = onLogout,
                    modifier = Modifier.testTag("admin_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Logout,
                        contentDescription = "লগআউট",
                        tint = DueRedText
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            // All Verification ON/OFF Toggle Card
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(
                    1.dp,
                    if (uiState.allVerificationEnabled) AgriGreen.copy(alpha = 0.5f) else OwnerBorderLight
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (uiState.allVerificationEnabled) AgriGreen.copy(alpha = 0.14f)
                                    else DriverRedDeep.copy(alpha = 0.10f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = null,
                                tint = if (uiState.allVerificationEnabled) AgriGreen else DriverRedDeep,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "অল ভেরিফিকেশন (${if (uiState.allVerificationEnabled) "চালু (ON)" else "বন্ধ (OFF)"})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = if (uiState.allVerificationEnabled) {
                                    "নতুন ড্রাইভার স্বয়ংক্রিয়ভাবে অনুমোদিত হবে"
                                } else {
                                    "নতুন অ্যাকাউন্ট অ্যাডমিন অনুমোদনের অপেক্ষায় থাকবে"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = uiState.allVerificationEnabled,
                        onCheckedChange = onToggleAllVerification,
                        enabled = !uiState.isLoading,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = AgriGreen
                        ),
                        modifier = Modifier.testTag("admin_all_verification_switch")
                    )
                }
            }

            // Developer Profile Access Card (Admin can view & upload/change photo)
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, OwnerBorderLight),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 10.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenDeveloperProfile)
                    .testTag("admin_developer_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(DriverRedDeep.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Code,
                                contentDescription = null,
                                tint = DriverRedDeep,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "ডেভেলপার (Developer)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "${uiState.developerProfile.fullName} • ছবি ও প্রোফাইল",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "ডেভেলপার প্রোফাইল খুলুন",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Status Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminStatusFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter.label) }
                    )
                }
            }

            if (!uiState.errorMessage.isNullOrBlank()) {
                Surface(
                    color = DuePinkSurface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = uiState.errorMessage,
                        style = MaterialTheme.typography.bodySmall.copy(color = DueRedText),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (uiState.isRefreshing && uiState.adminAccounts.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = DriverRedAccent)
                }
            } else if (filteredAccounts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "কোনো অ্যাকাউন্ট পাওয়া যায়নি",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredAccounts, key = { it.id }) { account ->
                        AdminAccountCard(
                            account = account,
                            isBusy = uiState.isLoading,
                            onApprove = { onApprove(account.id) },
                            onBlock = { onBlock(account.id) },
                            onUnblock = { onUnblock(account.id) }
                        )
                    }
                }
            }
        }
    }

    if (showCredentialsDialog) {
        AdminCredentialsDialog(
            currentEmail = uiState.currentUser?.email.orEmpty(),
            isBusy = uiState.isLoading,
            onDismiss = { showCredentialsDialog = false },
            onSave = { newEmail, newPass, confirmPass ->
                onUpdateAdminCredentials(newEmail, newPass, confirmPass) {
                    showCredentialsDialog = false
                }
            }
        )
    }
}

@Composable
private fun AdminCredentialsDialog(
    currentEmail: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (newEmail: String, newPassword: String, confirmPassword: String) -> Unit
) {
    var newEmail by remember(currentEmail) { mutableStateOf(currentEmail) }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "অ্যাডমিন আইডি ও পাসওয়ার্ড সেট",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "নিরাপদভাবে অ্যাডমিন লগইন আইডি (বা ইমেইল) এবং পাসওয়ার্ড পরিবর্তন করুন।",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = newEmail,
                    onValueChange = { newEmail = it },
                    label = { Text("অ্যাডমিন আইডি / ইমেইল") },
                    leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_set_email_input")
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("নতুন পাসওয়ার্ড (ঐচ্ছিক)") },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = null
                            )
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_set_password_input")
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("পাসওয়ার্ড নিশ্চিত করুন") },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_confirm_password_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(newEmail, newPassword, confirmPassword) },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = DriverRedDeep),
                modifier = Modifier.testTag("admin_save_credentials_button")
            ) {
                Text("সংরক্ষণ করুন", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

@Composable
private fun AdminAccountCard(
    account: UserProfile,
    isBusy: Boolean,
    onApprove: () -> Unit,
    onBlock: () -> Unit,
    onUnblock: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, OwnerBorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_account_card_${account.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = account.fullName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Phone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = account.phone ?: "নম্বর নেই",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }

                AccountStatusBadge(statusDb = account.accountStatus)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (account.statusEnum) {
                    AccountStatus.PENDING -> {
                        Button(
                            onClick = onApprove,
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = AgriGreen),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_approve_${account.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("অ্যাকাউন্ট অনুমোদন", fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = onBlock,
                            enabled = !isBusy,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = DueRedText),
                            border = BorderStroke(1.dp, DueRedText.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_block_${account.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Block,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("অ্যাকাউন্ট ব্লক", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    AccountStatus.APPROVED -> {
                        OutlinedButton(
                            onClick = onBlock,
                            enabled = !isBusy,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = DueRedText),
                            border = BorderStroke(1.dp, DueRedText.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_block_${account.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Block,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("অ্যাকাউন্ট ব্লক", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    AccountStatus.BLOCKED -> {
                        Button(
                            onClick = onUnblock,
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = AgriGreen),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_unblock_${account.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LockOpen,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("অ্যাকাউন্ট আনব্লক", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
