package com.apex.trader.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.apex.trader.ui.theme.*
import com.apex.trader.util.l10n

/**
 * Login / Register screen with mode toggle.
 * - Shield icon + "APEX TRADER" title
 * - Login / Register tabs
 * - Login + Password inputs (+ Confirm Password in register mode)
 * - Trust device checkbox
 * - Action button
 * - Demo account cards for quick login
 */
@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var passwordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isAuthenticated) {
        if (uiState.isAuthenticated) {
            onLoginSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ApexBackground)
            .systemBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Language Toggle for Login Screen too
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                val currentL10n = com.apex.trader.util.L10n.current
                TextButton(
                    onClick = {
                        currentL10n.language = if (currentL10n.language == com.apex.trader.util.Language.RU) 
                            com.apex.trader.util.Language.EN else com.apex.trader.util.Language.RU
                    },
                    modifier = Modifier.height(32.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Text(
                        text = currentL10n.language.name,
                        style = LabelXsStyle.copy(fontWeight = FontWeight.Bold),
                        color = ApexGreen
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = ApexSurface),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = Brush.linearGradient(listOf(ApexSurfaceVariant, ApexSurfaceVariant))
                ),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Green gradient accent bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(ApexSurface, ApexGreenContainer, ApexSurface)
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))

                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Security",
                            tint = ApexGreen,
                            modifier = Modifier.size(48.dp),
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = l10n("app_title"),
                            style = DisplayStyle.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-0.03).sp,
                            ),
                            color = ApexGreen,
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // ── Login / Register Tabs ──
                        Card(
                            shape = RoundedCornerShape(4.dp),
                            colors = CardDefaults.cardColors(containerColor = ApexSurfaceContainer),
                            border = CardDefaults.outlinedCardBorder().copy(
                                brush = Brush.linearGradient(listOf(ApexSurfaceVariant, ApexSurfaceVariant))
                            ),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                            ) {
                                Button(
                                    onClick = { if (uiState.isRegisterMode) viewModel.toggleMode() },
                                    modifier = Modifier.weight(1f).height(36.dp),
                                    shape = RoundedCornerShape(2.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (!uiState.isRegisterMode) ApexGreen else ApexSurfaceContainer,
                                        contentColor = if (!uiState.isRegisterMode) OnApexGreen else ApexOnSurfaceVariant,
                                    ),
                                    contentPadding = PaddingValues(0.dp),
                                ) {
                                    Icon(Icons.Default.Login, null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(l10n("login_tab"), style = LabelXsStyle.copy(letterSpacing = 1.sp))
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                Button(
                                    onClick = { if (!uiState.isRegisterMode) viewModel.toggleMode() },
                                    modifier = Modifier.weight(1f).height(36.dp),
                                    shape = RoundedCornerShape(2.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (uiState.isRegisterMode) ApexGreen else ApexSurfaceContainer,
                                        contentColor = if (uiState.isRegisterMode) OnApexGreen else ApexOnSurfaceVariant,
                                    ),
                                    contentPadding = PaddingValues(0.dp),
                                ) {
                                    Icon(Icons.Default.PersonAdd, null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(l10n("register_tab"), style = LabelXsStyle.copy(letterSpacing = 1.sp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // ── Login Field ──
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = l10n("login_label"),
                                style = LabelXsStyle,
                                color = ApexOutline,
                                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
                            )
                            OutlinedTextField(
                                value = uiState.login,
                                onValueChange = viewModel::onLoginChange,
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = {
                                    Text(l10n("login_placeholder"), style = DataMonoStyle, color = ApexSurfaceVariant)
                                },
                                leadingIcon = {
                                    Icon(Icons.Outlined.Person, null, tint = ApexOutline, modifier = Modifier.size(18.dp))
                                },
                                textStyle = DataMonoStyle.copy(color = ApexOnSurface),
                                singleLine = true,
                                shape = RoundedCornerShape(4.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedBorderColor = ApexSurfaceVariant,
                                    focusedBorderColor = ApexGreen,
                                    unfocusedContainerColor = ApexSurfaceContainerLow,
                                    focusedContainerColor = ApexSurfaceContainerLow,
                                    cursorColor = ApexGreen,
                                ),
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // ── Password Field ──
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = l10n("password_label"),
                                style = LabelXsStyle,
                                color = ApexOutline,
                                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
                            )
                            OutlinedTextField(
                                value = uiState.password,
                                onValueChange = viewModel::onPasswordChange,
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = {
                                    Text("••••••••", style = DataMonoStyle.copy(letterSpacing = 4.sp), color = ApexSurfaceVariant)
                                },
                                leadingIcon = {
                                    Icon(Icons.Outlined.Key, null, tint = ApexOutline, modifier = Modifier.size(18.dp))
                                },
                                trailingIcon = {
                                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(
                                            imageVector = if (passwordVisible) Icons.Default.Visibility
                                            else Icons.Default.VisibilityOff,
                                            contentDescription = "Toggle visibility",
                                            tint = ApexOutline,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                },
                                visualTransformation = if (passwordVisible) VisualTransformation.None
                                else PasswordVisualTransformation(),
                                textStyle = DataMonoStyle.copy(color = ApexOnSurface, letterSpacing = 3.sp),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                shape = RoundedCornerShape(4.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedBorderColor = ApexSurfaceVariant,
                                    focusedBorderColor = ApexGreen,
                                    unfocusedContainerColor = ApexSurfaceContainerLow,
                                    focusedContainerColor = ApexSurfaceContainerLow,
                                    cursorColor = ApexGreen,
                                ),
                            )
                        }

                        // ── Confirm Password (Register mode only) ──
                        AnimatedVisibility(visible = uiState.isRegisterMode) {
                            Column(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                                Text(
                                    text = l10n("confirm_password_label"),
                                    style = LabelXsStyle,
                                    color = ApexOutline,
                                    modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
                                )
                                OutlinedTextField(
                                    value = uiState.confirmPassword,
                                    onValueChange = viewModel::onConfirmPasswordChange,
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = {
                                        Text("••••••••", style = DataMonoStyle.copy(letterSpacing = 4.sp), color = ApexSurfaceVariant)
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Outlined.Key, null, tint = ApexOutline, modifier = Modifier.size(18.dp))
                                    },
                                    visualTransformation = PasswordVisualTransformation(),
                                    textStyle = DataMonoStyle.copy(color = ApexOnSurface, letterSpacing = 3.sp),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    shape = RoundedCornerShape(4.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        unfocusedBorderColor = ApexSurfaceVariant,
                                        focusedBorderColor = ApexGreen,
                                        unfocusedContainerColor = ApexSurfaceContainerLow,
                                        focusedContainerColor = ApexSurfaceContainerLow,
                                        cursorColor = ApexGreen,
                                    ),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // ── Error Message ──
                        AnimatedVisibility(
                            visible = uiState.error != null,
                            enter = fadeIn() + slideInVertically(),
                        ) {
                            Text(
                                text = uiState.error ?: "",
                                color = ApexError,
                                style = BodySmStyle,
                                modifier = Modifier.padding(bottom = 8.dp),
                            )
                        }

                        // ── Action Button ──
                        Button(
                            onClick = viewModel::onLogin,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            enabled = !uiState.isLoading,
                            shape = RoundedCornerShape(4.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ApexGreen,
                                contentColor = OnApexGreen,
                            ),
                        ) {
                            if (uiState.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = OnApexGreen,
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Icon(
                                    if (uiState.isRegisterMode) Icons.Default.PersonAdd else Icons.Default.Login,
                                    null,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    if (uiState.isRegisterMode) l10n("register_button") else l10n("login_button"),
                                    style = HeaderSmStyle.copy(letterSpacing = 1.sp),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        HorizontalDivider(color = ApexSurfaceVariant, thickness = 1.dp)

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Default.Lock, null, tint = ApexOutline, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("END-TO-END ENCRYPTED", style = LabelXsStyle.copy(letterSpacing = 2.sp), color = ApexOutline)
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
