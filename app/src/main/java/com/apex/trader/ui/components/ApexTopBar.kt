package com.apex.trader.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apex.trader.ui.theme.*
import com.apex.trader.util.Language
import com.apex.trader.util.L10n

/**
 * Top app bar matching the Apex Trader design —
 * user avatar on left, "Apex Trader" in green center, notification bell on right.
 *
 * Uses WindowInsets.statusBars so content doesn't overlap the system status bar
 * when enableEdgeToEdge() is used.
 */
@Composable
fun ApexTopBar(
    modifier: Modifier = Modifier,
    userName: String? = null,
    showBackButton: Boolean = false,
    onLogoutClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onBackClick: () -> Unit = {},
) {
    val l10n = L10n.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = ApexSlate950,
        tonalElevation = 0.dp,
    ) {
        Column {
            // Status bar spacer — pushes content below the system status bar
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 8.dp),
            ) {
                // Left side — Logout or Back Button
                Row(
                    modifier = Modifier.align(Alignment.CenterStart),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showBackButton) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = ApexOnSurface,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    } else {
                        IconButton(
                            onClick = onLogoutClick,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(MaterialTheme.shapes.extraLarge)
                                    .background(ApexSurfaceVariant),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                    contentDescription = "Logout",
                                    tint = ApexError,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }

                // Center — Brand Name
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Apex Trader",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.05).sp,
                            fontSize = 18.sp
                        ),
                        color = ApexGreenContainer,
                        maxLines = 1,
                    )
                    if (userName != null) {
                        Text(
                            text = userName,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                            ),
                            color = ApexOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }

                // Right — Language Toggle
                Row(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Language Toggle
                    TextButton(
                        onClick = {
                            l10n.language = if (l10n.language == Language.RU) Language.EN else Language.RU
                        },
                        modifier = Modifier.height(32.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        Text(
                            text = l10n.language.name,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = ApexGreenContainer,
                        )
                    }
                }
            }

            // Bottom border
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(ApexSlate800)
            )
        }
    }
}
