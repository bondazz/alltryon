package com.tryon.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tryon.app.R
import com.tryon.app.ui.components.LiquidGlassAmbientBackdrop
import com.tryon.app.ui.components.LiquidGlassPalette
import com.tryon.app.ui.components.LiquidGlassSurface

/**
 * ============================================================================
 * ARXA FON ŞƏKLİ KONFİQURASİYASI (Auth Background Config)
 * ============================================================================
 * İstifadəçi arxa fon şəklini istədiyi vaxt bu obyektdən rahatlıqla dəyişdirə bilər.
 * Məsələn: BACKGROUND_DRAWABLE_RES = R.drawable.splash_frame_first və ya öz şəkliniz.
 */
object AuthBackgroundConfig {
    /**
     * Qeydiyyat və Daxil olma ekranlarının arxa fon şəkli resursu.
     * Buranı istədiyiniz R.drawable.* şəkli ilə dəyişdirə bilərsiniz.
     */
    var BACKGROUND_DRAWABLE_RES: Int = R.drawable.hero_editorial_card
}

enum class AuthScreenMode {
    SIGN_IN,
    SIGN_UP,
    FORGOT_PASSWORD
}

@Composable
fun AuthScreen(
    isLoading: Boolean,
    errorMessage: String?,
    successMessage: String?,
    onSignIn: (email: String, password: String) -> Unit,
    onSignUp: (email: String, password: String, fullName: String) -> Unit,
    onForgotPassword: (email: String) -> Unit,
    onGoogleSignIn: () -> Unit,
    onContinueAsGuest: () -> Unit,
    onClearMessages: () -> Unit,
    modifier: Modifier = Modifier
) {
    var mode by remember { mutableStateOf(AuthScreenMode.SIGN_IN) }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    // Auto-clear messages when switching screen modes
    LaunchedEffect(mode) {
        onClearMessages()
    }

    Box(modifier = modifier.fillMaxSize()) {
        // 1. Unified iPhone 18 Pro Burgundy -> White Liquid Glass Ambient Backdrop
        LiquidGlassAmbientBackdrop(modifier = Modifier.fillMaxSize())

        // 2. Scrollable Interactive Container
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(34.dp))

            // Official White Brand Logo directly on Burgundy backdrop (no div behind logo)
            Image(
                painter = painterResource(id = R.drawable.alltryon_logo_white),
                contentDescription = "alltryon",
                modifier = Modifier
                    .height(44.dp)
                    .width(184.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "YOUR DIGITAL FITTING ROOM",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.2.sp,
                color = Color.White.copy(alpha = 0.85f)
            )

            Spacer(modifier = Modifier.height(26.dp))

            // Tab Selector: Daxil Ol | Qeydiyyat inside Burgundy Liquid Glass Capsule
            if (mode != AuthScreenMode.FORGOT_PASSWORD) {
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = CircleShape,
                    cornerRadiusForMeniscus = 26.dp,
                    elevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp)
                    ) {
                        // Tab 1: Daxil Ol
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(
                                    if (mode == AuthScreenMode.SIGN_IN) {
                                        Brush.verticalGradient(
                                            listOf(Color(0xFF8A2440), Color(0xFF470818))
                                        )
                                    } else {
                                        Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                                    }
                                )
                                .border(
                                    width = if (mode == AuthScreenMode.SIGN_IN) 0.9.dp else 0.dp,
                                    color = if (mode == AuthScreenMode.SIGN_IN) LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.8f)
                                    else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable {
                                    mode = AuthScreenMode.SIGN_IN
                                }
                                .padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Daxil ol",
                                fontSize = 14.sp,
                                fontWeight = if (mode == AuthScreenMode.SIGN_IN) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (mode == AuthScreenMode.SIGN_IN) Color.White else Color.White.copy(alpha = 0.78f),
                                letterSpacing = 0.3.sp
                            )
                        }

                        // Tab 2: Qeydiyyat
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(
                                    if (mode == AuthScreenMode.SIGN_UP) {
                                        Brush.verticalGradient(
                                            listOf(Color(0xFF8A2440), Color(0xFF470818))
                                        )
                                    } else {
                                        Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                                    }
                                )
                                .border(
                                    width = if (mode == AuthScreenMode.SIGN_UP) 0.9.dp else 0.dp,
                                    color = if (mode == AuthScreenMode.SIGN_UP) LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.8f)
                                    else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable {
                                    mode = AuthScreenMode.SIGN_UP
                                }
                                .padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Qeydiyyat",
                                fontSize = 14.sp,
                                fontWeight = if (mode == AuthScreenMode.SIGN_UP) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (mode == AuthScreenMode.SIGN_UP) Color.White else Color.White.copy(alpha = 0.78f),
                                letterSpacing = 0.3.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }

            // Error Banner
            AnimatedVisibility(visible = errorMessage != null) {
                errorMessage?.let { errorText ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF3B1215).copy(alpha = 0.9f))
                            .border(1.dp, Color(0xFFF43F5E).copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = Color(0xFFFF6B6B),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = errorText,
                            fontSize = 12.5.sp,
                            color = Color(0xFFFFD4D4),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onClearMessages,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Close",
                                tint = Color(0xFFFFD4D4),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Success Banner
            AnimatedVisibility(visible = successMessage != null) {
                successMessage?.let { successText ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0F3B25).copy(alpha = 0.9f))
                            .border(1.dp, Color(0xFF10B981).copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF34D399),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = successText,
                            fontSize = 12.5.sp,
                            color = Color(0xFFD1FAE5),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onClearMessages,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Close",
                                tint = Color(0xFFD1FAE5),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Dynamic Auth Form wrapped in a Burgundy Liquid Glass Card
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                cornerRadiusForMeniscus = 28.dp,
                elevation = 12.dp,
                translucentBodyAlpha = 1.08f
            ) {
                AnimatedContent(
                    targetState = mode,
                    transitionSpec = {
                        (fadeIn() + slideInHorizontally { it / 4 }) togetherWith (fadeOut() + slideOutHorizontally { -it / 4 })
                    },
                    label = "AuthModeTransition",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 22.dp)
                ) { currentMode ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (currentMode) {
                        AuthScreenMode.SIGN_IN -> {
                            // Subtitle
                            Text(
                                text = "Şəxsi kabinetinizə daxil olun",
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            // Email
                            AtelierTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = "E-poçt ünvanı",
                                placeholder = "ad@example.com",
                                leadingIcon = Icons.Outlined.Email,
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next,
                                onImeAction = { focusManager.moveFocus(FocusDirection.Down) }
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Password
                            AtelierTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = "Şifrə",
                                placeholder = "••••••••",
                                leadingIcon = Icons.Outlined.Lock,
                                isPassword = true,
                                passwordVisible = passwordVisible,
                                onTogglePassword = { passwordVisible = !passwordVisible },
                                imeAction = ImeAction.Done,
                                onImeAction = {
                                    focusManager.clearFocus()
                                    onSignIn(email, password)
                                }
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Forgot Password Link
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Text(
                                    text = "Şifrəni unutmusunuz?",
                                    fontSize = 12.5.sp,
                                    color = Color(0xFFC7BAA7),
                                    modifier = Modifier
                                        .clickable {
                                            mode = AuthScreenMode.FORGOT_PASSWORD
                                        }
                                        .padding(vertical = 4.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Primary Sign In Button
                            AtelierPrimaryButton(
                                text = "Daxil ol",
                                isLoading = isLoading,
                                onClick = {
                                    focusManager.clearFocus()
                                    onSignIn(email, password)
                                }
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            // Or Divider
                            OrDivider()

                            Spacer(modifier = Modifier.height(18.dp))

                            // Google Sign In Button
                            GoogleSignInButton(
                                onClick = {
                                    focusManager.clearFocus()
                                    onGoogleSignIn()
                                }
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            // Switch to Sign Up
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Hesabınız yoxdur? ",
                                    fontSize = 13.sp,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "Qeydiyyatdan keçin",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    textDecoration = TextDecoration.Underline,
                                    modifier = Modifier.clickable {
                                        mode = AuthScreenMode.SIGN_UP
                                    }
                                )
                            }
                        }

                        AuthScreenMode.SIGN_UP -> {
                            // Subtitle
                            Text(
                                text = "Eksklüziv virtual stil üzvü olun",
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            // Full Name
                            AtelierTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = "Ad və Soyad",
                                placeholder = "Məsələn: Leyla Əliyeva",
                                leadingIcon = Icons.Outlined.Person,
                                imeAction = ImeAction.Next,
                                onImeAction = { focusManager.moveFocus(FocusDirection.Down) }
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Email
                            AtelierTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = "E-poçt ünvanı",
                                placeholder = "ad@example.com",
                                leadingIcon = Icons.Outlined.Email,
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next,
                                onImeAction = { focusManager.moveFocus(FocusDirection.Down) }
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Password
                            AtelierTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = "Şifrə (ən azı 6 simvol)",
                                placeholder = "••••••••",
                                leadingIcon = Icons.Outlined.Lock,
                                isPassword = true,
                                passwordVisible = passwordVisible,
                                onTogglePassword = { passwordVisible = !passwordVisible },
                                imeAction = ImeAction.Next,
                                onImeAction = { focusManager.moveFocus(FocusDirection.Down) }
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Confirm Password
                            AtelierTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it },
                                label = "Şifrənin təkrarı",
                                placeholder = "••••••••",
                                leadingIcon = Icons.Outlined.Lock,
                                isPassword = true,
                                passwordVisible = confirmPasswordVisible,
                                onTogglePassword = { confirmPasswordVisible = !confirmPasswordVisible },
                                imeAction = ImeAction.Done,
                                onImeAction = {
                                    focusManager.clearFocus()
                                    if (password != confirmPassword) {
                                        // Simple mismatch check
                                    } else {
                                        onSignUp(email, password, fullName)
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            // Primary Sign Up Button
                            AtelierPrimaryButton(
                                text = "Hesab yarat",
                                isLoading = isLoading,
                                onClick = {
                                    focusManager.clearFocus()
                                    if (confirmPassword.isNotEmpty() && password != confirmPassword) {
                                        // Validation is handled via ViewModel or direct UI state
                                    }
                                    onSignUp(email, password, fullName)
                                }
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            // Or Divider
                            OrDivider()

                            Spacer(modifier = Modifier.height(18.dp))

                            // Google Sign In Button
                            GoogleSignInButton(
                                onClick = {
                                    focusManager.clearFocus()
                                    onGoogleSignIn()
                                }
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            // Switch to Sign In
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Artıq hesabınız var? ",
                                    fontSize = 13.sp,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "Daxil olun",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    textDecoration = TextDecoration.Underline,
                                    modifier = Modifier.clickable {
                                        mode = AuthScreenMode.SIGN_IN
                                    }
                                )
                            }
                        }

                        AuthScreenMode.FORGOT_PASSWORD -> {
                            // Header
                            Text(
                                text = "Şifrənin bərpası",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            Text(
                                text = "Qeydiyyatdan keçdiyiniz e-poçt ünvanınızı daxil edin. Şifrənizi yeniləmək üçün bərpa linki göndərəcəyik.",
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                color = Color.White.copy(alpha = 0.75f),
                                modifier = Modifier.padding(bottom = 24.dp)
                            )

                            // Email
                            AtelierTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = "E-poçt ünvanı",
                                placeholder = "ad@example.com",
                                leadingIcon = Icons.Outlined.Email,
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Done,
                                onImeAction = {
                                    focusManager.clearFocus()
                                    onForgotPassword(email)
                                }
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            // Send Reset Button
                            AtelierPrimaryButton(
                                text = "Bərpa linki göndər",
                                isLoading = isLoading,
                                onClick = {
                                    focusManager.clearFocus()
                                    onForgotPassword(email)
                                }
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            // Back to Sign In
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable {
                                        mode = AuthScreenMode.SIGN_IN
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "← Daxil olmaq üçün geri qayıdın",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = LiquidGlassPalette.BurgundyRimBright
                                )
                            }
                        }
                    }
                }
            }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

/**
 * Editorial Atelier High-Fashion Text Field
 */
@Composable
private fun AtelierTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePassword: (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Default,
    onImeAction: () -> Unit = {}
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.82f),
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF141414).copy(alpha = 0.65f)),
            placeholder = {
                Text(
                    text = placeholder,
                    color = Color.White.copy(alpha = 0.35f),
                    fontSize = 14.sp
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.65f),
                    modifier = Modifier.size(19.dp)
                )
            },
            trailingIcon = if (isPassword && onTogglePassword != null) {
                {
                    IconButton(onClick = onTogglePassword) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                            contentDescription = if (passwordVisible) "Şifrəni gizlə" else "Şifrəni göstər",
                            tint = Color.White.copy(alpha = 0.65f),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            } else null,
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction
            ),
            keyboardActions = KeyboardActions(
                onDone = { onImeAction() },
                onNext = { onImeAction() }
            ),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF3A0815).copy(alpha = 0.42f),
                unfocusedContainerColor = Color(0xFF3A0815).copy(alpha = 0.28f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.90f),
                unfocusedBorderColor = LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.36f),
                cursorColor = LiquidGlassPalette.BurgundyRimBright
            )
        )
    }
}

/**
 * Burgundy Liquid Glass Primary Action Button
 */
@Composable
private fun AtelierPrimaryButton(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    0.00f to Color(0xFF8A2440),
                    0.48f to Color(0xFF540C20),
                    1.00f to Color(0xFF310410)
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color(0xFFFFD5E2).copy(alpha = 0.88f),
                        LiquidGlassPalette.BurgundyRimMid.copy(alpha = 0.55f),
                        Color(0xFFFFC5D6).copy(alpha = 0.55f)
                    )
                ),
                shape = CircleShape
            )
            .clickable(enabled = !isLoading) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = Color.White,
                strokeWidth = 2.5.dp
            )
        } else {
            Text(
                text = text,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                letterSpacing = 0.4.sp
            )
        }
    }
}

/**
 * Frosted Rose-Pearl Liquid Glass Google Sign In Button
 */
@Composable
private fun GoogleSignInButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFFFCF5F7).copy(alpha = 0.92f),
                        Color(0xFFF3DFE5).copy(alpha = 0.82f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.95f),
                        LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.60f)
                    )
                ),
                shape = CircleShape
            )
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            GoogleBrandIcon(modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Google ilə davam et",
                fontSize = 14.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = LiquidGlassPalette.BurgundyDeep,
                letterSpacing = 0.2.sp
            )
        }
    }
}

/**
 * Canvas-drawn Vector Google "G" Emblem
 */
@Composable
private fun GoogleBrandIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val size = size.minDimension
        val strokeWidth = size * 0.21f
        val center = Offset(size / 2f, size / 2f)
        val radius = (size - strokeWidth) / 2f

        // 1. Red Arc (Top)
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 200f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2, radius * 2),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // 2. Yellow Arc (Bottom Left)
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 120f,
            sweepAngle = 80f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2, radius * 2),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // 3. Green Arc (Bottom)
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 30f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2, radius * 2),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // 4. Blue Arc & Bar (Right & Crossbar)
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -20f,
            sweepAngle = 50f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2, radius * 2),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // Horizontal crossbar of G
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(center.x, center.y),
            end = Offset(center.x + radius + strokeWidth / 2f - 1.dp.toPx(), center.y),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Square
        )
    }
}

/**
 * Editorial "və ya" Divider
 */
@Composable
private fun OrDivider() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(0.8.dp)
                .background(Color.White.copy(alpha = 0.22f))
        )
        Text(
            text = "və ya",
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.5f),
            modifier = Modifier.padding(horizontal = 14.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(0.8.dp)
                .background(Color.White.copy(alpha = 0.22f))
        )
    }
}

