package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.AccountStatus
import com.example.data.model.UserProfile
import com.example.ui.components.AccountStatusBadge
import com.example.ui.components.MinimalTractorTopBar
import com.example.ui.theme.DuePinkSurface
import com.example.ui.theme.DueRedText
import com.example.ui.theme.LocalPortalColors
import com.example.ui.theme.PendingAmberBg
import com.example.ui.theme.PendingAmberText

@Composable
fun AccountStatusGateScreen(
    profile: UserProfile?,
    isLoading: Boolean,
    errorMessage: String?,
    onRefreshStatus: () -> Unit,
    onLogout: () -> Unit
) {
    val portalColors = LocalPortalColors.current
    val isBlocked = profile?.statusEnum == AccountStatus.BLOCKED

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(portalColors.scaffoldBg)
    ) {
        MinimalTractorTopBar()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                modifier = Modifier.widthIn(max = 460.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, portalColors.cardBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        color = if (isBlocked) DuePinkSurface else PendingAmberBg,
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier.size(72.dp)
                    ) {
                        Icon(
                            imageVector = if (isBlocked) Icons.Filled.Block else Icons.Filled.HourglassTop,
                            contentDescription = null,
                            tint = if (isBlocked) DueRedText else PendingAmberText,
                            modifier = Modifier.padding(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = profile?.fullName ?: "ব্যবহারকারী",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    if (!profile?.phone.isNullOrBlank()) {
                        Text(
                            text = profile?.phone.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    AccountStatusBadge(statusDb = profile?.accountStatus ?: "pending")
                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = if (isBlocked) {
                            "আপনার অ্যাকাউন্টটি অ্যাডমিন কর্তৃক ব্লক করা হয়েছে। পুনরায় চালু করতে অ্যাডমিনের সাথে যোগাযোগ করুন।"
                        } else {
                            "আপনার অ্যাকাউন্টটি অ্যাডমিনের অনুমোদনের অপেক্ষায় রয়েছে। অনুমোদন সম্পন্ন হলে নিচের বাটনে চাপ দিন।"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (!errorMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall.copy(color = DueRedText),
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Button(
                        onClick = onRefreshStatus,
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = portalColors.primaryActionBg,
                            contentColor = portalColors.primaryActionText
                        ),
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("refresh_status_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(Icons.Filled.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("স্ট্যাটাস যাচাই করুন", fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = onLogout,
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("gate_logout_button")
                    ) {
                        Icon(Icons.Filled.Logout, contentDescription = null)
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("অন্য অ্যাকাউন্টে লগইন", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun BlockedAccountScreen() {
    val portalColors = LocalPortalColors.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(portalColors.scaffoldBg)
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                color = DuePinkSurface,
                shape = CircleShape,
                border = BorderStroke(2.dp, DueRedText.copy(alpha = 0.28f)),
                modifier = Modifier
                    .size(96.dp)
                    .testTag("blocked_account_icon")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "ব্লক আইকন",
                        tint = DueRedText,
                        modifier = Modifier.size(54.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "আপনার অ্যাকাউন্টটি ব্লক করা হয়েছে",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = DueRedText
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("blocked_account_message")
            )
        }
    }
}
