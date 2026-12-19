package com.example.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.permissions.PermissionKind
import com.example.permissions.PermissionStatus
import com.example.ui.theme.IosBlue
import com.example.ui.theme.IosGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupWizardSheet(
    permissions: List<PermissionStatus>,
    onRequestPermission: (PermissionKind) -> Unit,
    onContinueToHome: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val nextPending = permissions.firstOrNull { !it.granted }
    val allGranted = nextPending == null

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (allGranted) "You're All Set" else "Guided Setup Wizard",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = if (allGranted) {
                        "Every required Android permission is active. Your iOS experience is ready."
                    } else {
                        "Grant each step below so gestures, overlays, notifications, and controls work smoothly."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            permissions.forEach { status ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (status.kind == nextPending?.kind) {
                                IosBlue.copy(alpha = 0.12f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            }
                        )
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    status.granted -> IosGreen
                                    status.kind == nextPending?.kind -> IosBlue
                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (status.granted) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Granted",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Text(
                                text = "${status.kind.stepNumber}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = status.kind.title,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (status.granted) "Granted" else "Pending",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (status.granted) IosGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (!status.granted) {
                        TextButton(
                            onClick = { onRequestPermission(status.kind) },
                            modifier = Modifier.testTag("wizard_grant_${status.kind.id}")
                        ) {
                            Text("Grant", color = IosBlue, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (nextPending != null) {
                Button(
                    onClick = { onRequestPermission(nextPending.kind) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IosBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("wizard_next_step_button")
                ) {
                    Text(
                        text = "Step ${nextPending.kind.stepNumber}: Enable ${nextPending.kind.title}",
                        fontWeight = FontWeight.SemiBold
                    )
                }
                TextButton(
                    onClick = onContinueToHome,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Continue to Home Screen for now")
                }
            } else {
                Button(
                    onClick = onContinueToHome,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IosGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("wizard_finish_button")
                ) {
                    Text("Launch iPhone Home Screen", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
