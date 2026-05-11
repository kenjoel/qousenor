package com.kenjoel.qousernor.ui.screens.onboarding

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

data class OnboardingPage(
    val icon: ImageVector,
    val emoji: String,
    val title: String,
    val subtitle: String,
    val body: String,
    val gradientColors: List<Color>,
)

private val pages = listOf(
    OnboardingPage(
        icon = Icons.Default.FitnessCenter,
        emoji = "💪",
        title = "Track Every Rep",
        subtitle = "Progressive overload made simple",
        body = "People who track workouts see 30% more gains. Log exercises, weights & sets — watch your strength skyrocket with beautiful progress charts.",
        gradientColors = listOf(Color(0xFF1B5E20), Color(0xFF43A047)),
    ),
    OnboardingPage(
        icon = Icons.Default.Psychology,
        emoji = "🧠",
        title = "AI Workout Plans",
        subtitle = "Your personal AI coach",
        body = "Tell us your goals and fitness level. Our AI builds a personalized plan with exercises, sets, reps & rest times. No more guessing at the gym.",
        gradientColors = listOf(Color(0xFF0D47A1), Color(0xFF42A5F5)),
    ),
    OnboardingPage(
        icon = Icons.Default.Savings,
        emoji = "💰",
        title = "Save While You Train",
        subtitle = "Healthy body, healthy wallet",
        body = "Build financial discipline alongside physical discipline. Set aside money every time you hit a milestone. Your future self will thank you.",
        gradientColors = listOf(Color(0xFFE65100), Color(0xFFFF9800)),
    ),
)

@Composable
fun OnboardingScreen(onFinished: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    // Entrance animation
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Box(modifier = Modifier.fillMaxSize()) {
        // Animated gradient background
        val bgProgress = pagerState.currentPage + (pagerState.currentPageOffsetFraction)
        val bgColor1 by animateColorAsState(
            targetValue = pages[pagerState.currentPage].gradientColors[0].copy(alpha = 0.08f),
            animationSpec = tween(600), label = "bg1",
        )
        val bgColor2 by animateColorAsState(
            targetValue = pages[pagerState.currentPage].gradientColors[1].copy(alpha = 0.15f),
            animationSpec = tween(600), label = "bg2",
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(bgColor1, MaterialTheme.colorScheme.surface, bgColor2),
                    )
                )
        )

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(800)) + slideInVertically(tween(800)) { it / 4 },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding(),
            ) {
                // Top bar with skip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // App name
                    Text(
                        text = "Qousernor",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    // Skip
                    AnimatedVisibility(
                        visible = pagerState.currentPage < pages.size - 1,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        TextButton(onClick = onFinished) {
                            Text(
                                "Skip",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }

                // Pager with parallax effect
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f),
                ) { pageIndex ->
                    val pageOffset = (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction
                    OnboardingPageContent(
                        page = pages[pageIndex],
                        pageOffset = pageOffset,
                    )
                }

                // Bottom section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp)
                        .padding(bottom = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Pill-style dot indicators
                    Row(
                        modifier = Modifier.padding(bottom = 32.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(pages.size) { index ->
                            val isSelected = index == pagerState.currentPage
                            val width by animateDpAsState(
                                targetValue = if (isSelected) 28.dp else 8.dp,
                                animationSpec = spring(dampingRatio = 0.7f, stiffness = 300f),
                                label = "dotWidth",
                            )
                            val color by animateColorAsState(
                                targetValue = if (isSelected)
                                    pages[pagerState.currentPage].gradientColors[1]
                                else
                                    MaterialTheme.colorScheme.outlineVariant,
                                animationSpec = tween(300),
                                label = "dotColor",
                            )
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .height(8.dp)
                                    .width(width)
                                    .clip(CircleShape)
                                    .background(color),
                            )
                        }
                    }

                    // Animated button
                    val isLastPage = pagerState.currentPage == pages.size - 1
                    val buttonColors = pages[pagerState.currentPage].gradientColors

                    Button(
                        onClick = {
                            if (!isLastPage) {
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                            } else {
                                onFinished()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .shadow(
                                elevation = 12.dp,
                                shape = RoundedCornerShape(16.dp),
                                ambientColor = buttonColors[1].copy(alpha = 0.3f),
                                spotColor = buttonColors[1].copy(alpha = 0.5f),
                            ),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                        ),
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(buttonColors),
                                    RoundedCornerShape(16.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                AnimatedContent(
                                    targetState = isLastPage,
                                    transitionSpec = {
                                        fadeIn(tween(300)) + slideInVertically { -it } togetherWith
                                                fadeOut(tween(300)) + slideOutVertically { it }
                                    },
                                    label = "buttonText",
                                ) { last ->
                                    Text(
                                        text = if (last) "Get Started" else "Next",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingPageContent(page: OnboardingPage, pageOffset: Float) {
    // Parallax + scale based on page offset
    val scale by animateFloatAsState(
        targetValue = 1f - (pageOffset.absoluteValue * 0.15f).coerceIn(0f, 0.15f),
        animationSpec = tween(300), label = "scale",
    )
    val alpha by animateFloatAsState(
        targetValue = 1f - (pageOffset.absoluteValue * 0.5f).coerceIn(0f, 0.5f),
        animationSpec = tween(300), label = "alpha",
    )

    // Icon breathing animation
    val infiniteTransition = rememberInfiniteTransition(label = "breathe")
    val iconScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "iconBreathe",
    )
    val iconRotation by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "iconRotation",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
                translationX = pageOffset * 100f
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // Emoji
        Text(
            text = page.emoji,
            fontSize = 48.sp,
            modifier = Modifier.padding(bottom = 16.dp),
        )

        // Animated icon circle
        Surface(
            modifier = Modifier
                .size(140.dp)
                .scale(iconScale)
                .graphicsLayer { rotationZ = iconRotation }
                .shadow(
                    elevation = 20.dp,
                    shape = CircleShape,
                    ambientColor = page.gradientColors[1].copy(alpha = 0.3f),
                    spotColor = page.gradientColors[1].copy(alpha = 0.4f),
                ),
            shape = CircleShape,
            color = Color.Transparent,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                page.gradientColors[1].copy(alpha = 0.9f),
                                page.gradientColors[0],
                            )
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = page.icon,
                    contentDescription = null,
                    modifier = Modifier.size(60.dp),
                    tint = Color.White,
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = page.title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            letterSpacing = (-0.5).sp,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = page.subtitle,
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.Center,
            color = page.gradientColors[1],
            fontWeight = FontWeight.SemiBold,
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = page.body,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 26.sp,
        )
    }
}
