package com.hurairah.dailyexpense.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.hurairah.dailyexpense.data.ExpenseEntity
import com.hurairah.dailyexpense.util.Formatters
import kotlin.math.abs
import kotlin.math.round
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Applies a subtle 0.96 spring press-scale effect without triggering parent recompositions.
 */
fun Modifier.pressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.96f
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "buttonPressScale"
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Smoothly counts PKR totals up/down over 600 ms and adds a gentle bounce when the total changes.
 */
@Composable
fun AnimatedPkrTotalText(
    targetAmount: Double,
    color: Color,
    style: TextStyle,
    modifier: Modifier = Modifier
) {
    val animatedValue by animateFloatAsState(
        targetValue = targetAmount.toFloat(),
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "animatedTotalAmount"
    )

    val bounceScale = remember { Animatable(1f) }
    var previousTarget by remember { mutableStateOf<Double?>(null) }

    LaunchedEffect(targetAmount) {
        if (previousTarget != null && previousTarget != targetAmount) {
            bounceScale.animateTo(
                targetValue = 1.06f,
                animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing)
            )
            bounceScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
        previousTarget = targetAmount
    }

    val targetIsWhole = remember(targetAmount) {
        abs(targetAmount - round(targetAmount)) < 0.005
    }

    val displayAmount = if (targetIsWhole) {
        round(animatedValue.toDouble())
    } else {
        animatedValue.toDouble()
    }

    Text(
        text = Formatters.formatPkr(displayAmount),
        color = color,
        style = style,
        modifier = modifier.graphicsLayer {
            scaleX = bounceScale.value
            scaleY = bounceScale.value
        }
    )
}

/**
 * Expense item card supporting staggered entrance, new-item highlight, press spring scale,
 * tap-to-edit, repeatable swipe-to-delete (with growing trash icon & cancel slide-back),
 * and long press.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExpenseItemCard(
    expense: ExpenseEntity,
    index: Int,
    isHighlighted: Boolean,
    isPendingDelete: Boolean,
    onClick: (ExpenseEntity) -> Unit,
    onRequestDelete: (ExpenseEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentExpense by rememberUpdatedState(expense)
    val currentOnRequestDelete by rememberUpdatedState(onRequestDelete)
    val interactionSource = remember { MutableInteractionSource() }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    val density = LocalDensity.current

    val formattedTime = remember(expense.timestampMillis) {
        Formatters.formatTime(expense.timestampMillis)
    }
    val formattedAmount = remember(expense.amount) {
        Formatters.formatPkr(expense.amount)
    }

    // Staggered entrance animation (50 ms per item)
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val staggerDelayMs = (index.coerceAtMost(8)) * 50L
        if (staggerDelayMs > 0L) delay(staggerDelayMs)
        visible = true
    }

    val enterAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "itemAlpha"
    )
    val slideOffsetPx = with(density) { 18.dp.toPx() }
    val enterTranslationY by animateFloatAsState(
        targetValue = if (visible) 0f else slideOffsetPx,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "itemSlideY"
    )

    val cardContainerColor by animateColorAsState(
        targetValue = if (isHighlighted) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "highlightBg"
    )
    val cardBorderColor by animateColorAsState(
        targetValue = if (isHighlighted) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outline
        },
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "highlightBorder"
    )

    // Smooth GPU-backed horizontal swipe offset (repeatable infinitely, never locks up)
    val swipeOffsetX = remember { Animatable(0f) }
    val thresholdPx = with(density) { 80.dp.toPx() }
    val maxDragPx = with(density) { 128.dp.toPx() }
    val peekOffsetPx = with(density) { -88.dp.toPx() }

    val draggableState = rememberDraggableState { delta ->
        scope.launch {
            val next = (swipeOffsetX.value + delta).coerceIn(-maxDragPx, 0f)
            swipeOffsetX.snapTo(next)
        }
    }

    // When Cancel is tapped in the dialog, smoothly slide the card back to 0f
    LaunchedEffect(isPendingDelete) {
        if (!isPendingDelete && swipeOffsetX.value != 0f) {
            swipeOffsetX.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = enterAlpha
                translationY = enterTranslationY
            }
    ) {
        // Delete background revealed behind card as user swipes left
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.inverseSurface)
                .padding(horizontal = 22.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete expense",
                tint = MaterialTheme.colorScheme.inverseOnSurface,
                modifier = Modifier
                    .size(26.dp)
                    .graphicsLayer {
                        val progress = (-swipeOffsetX.value / thresholdPx).coerceIn(0f, 1f)
                        val iconScale = 0.55f + 0.70f * progress
                        scaleX = iconScale
                        scaleY = iconScale
                        alpha = 0.35f + 0.65f * progress
                    }
            )
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    translationX = swipeOffsetX.value
                }
                .draggable(
                    state = draggableState,
                    orientation = Orientation.Horizontal,
                    enabled = !isPendingDelete,
                    onDragStopped = {
                        scope.launch {
                            if (-swipeOffsetX.value >= thresholdPx) {
                                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                swipeOffsetX.animateTo(
                                    targetValue = peekOffsetPx,
                                    animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing)
                                )
                                currentOnRequestDelete(currentExpense)
                            } else {
                                swipeOffsetX.animateTo(
                                    targetValue = 0f,
                                    animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
                                )
                            }
                        }
                    }
                )
                .pressScale(interactionSource = interactionSource, pressedScale = 0.96f)
                .clip(RoundedCornerShape(14.dp))
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = { onClick(expense) },
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onRequestDelete(expense)
                    }
                ),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = cardContainerColor),
            border = BorderStroke(1.dp, cardBorderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = expense.note.ifBlank { "Expense" },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = formattedAmount,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

/**
 * Confirmation dialog with soft scale and fade open/close animation.
 */
@Composable
fun DeleteExpenseDialog(
    expense: ExpenseEntity,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    var visible by remember { mutableStateOf(false) }

    val cancelInteraction = remember { MutableInteractionSource() }
    val deleteInteraction = remember { MutableInteractionSource() }

    LaunchedEffect(Unit) {
        visible = true
    }

    val closeAnimated: (() -> Unit) -> Unit = { afterClose ->
        scope.launch {
            visible = false
            delay(260L)
            afterClose()
        }
    }

    val formattedAmount = remember(expense.amount) {
        Formatters.formatPkr(expense.amount)
    }
    val noteLabel = remember(expense.note) {
        expense.note.ifBlank { "Expense" }
    }

    val dialogScale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.88f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "dialogScale"
    )
    val dialogAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "dialogAlpha"
    )

    Dialog(
        onDismissRequest = { closeAnimated(onDismiss) },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
                .graphicsLayer {
                    scaleX = dialogScale
                    scaleY = dialogScale
                    alpha = dialogAlpha
                },
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            tonalElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 20.dp)
            ) {
                Text(
                    text = "Delete expense?",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "This will remove $noteLabel - $formattedAmount. You cannot undo this.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { closeAnimated(onDismiss) },
                        interactionSource = cancelInteraction,
                        modifier = Modifier.pressScale(cancelInteraction),
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Text(
                            text = "Cancel",
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    TextButton(
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                            closeAnimated(onConfirm)
                        },
                        interactionSource = deleteInteraction,
                        modifier = Modifier.pressScale(deleteInteraction),
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Text(
                            text = "Delete",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}

/**
 * Animated empty state with gentle breathing icon and calm typography.
 */
@Composable
fun AnimatedEmptyState(
    iconRes: Int,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "emptyIconFloat")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "emptyFloatY"
    )
    val iconScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "emptyScale"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .graphicsLayer {
                    translationY = floatOffset
                    scaleX = iconScale
                    scaleY = iconScale
                }
                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(30.dp)
            )
        }
        Text(
            text = "No expenses yet",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * SnackbarHost with soft fade and scale-in animation.
 */
@Composable
fun AnimatedUndoSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    SnackbarHost(
        hostState = hostState,
        modifier = modifier
    ) { data ->
        var visible by remember(data) { mutableStateOf(false) }
        LaunchedEffect(data) { visible = true }

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(260, easing = FastOutSlowInEasing)) +
                scaleIn(tween(260, easing = FastOutSlowInEasing), initialScale = 0.92f),
            exit = fadeOut(tween(250, easing = FastOutSlowInEasing)) +
                scaleOut(tween(250, easing = FastOutSlowInEasing), targetScale = 0.92f)
        ) {
            Snackbar(
                snackbarData = data,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                actionColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}

/**
 * Shows the "Expense deleted" snackbar with an "Undo" action for exactly 5 seconds.
 */
fun showFiveSecondUndoSnackbar(
    scope: CoroutineScope,
    snackbarHostState: SnackbarHostState,
    onUndo: () -> Unit
) {
    scope.launch {
        snackbarHostState.currentSnackbarData?.dismiss()
        val dismissJob = launch {
            delay(5_000L)
            snackbarHostState.currentSnackbarData?.dismiss()
        }
        val result = snackbarHostState.showSnackbar(
            message = "Expense deleted",
            actionLabel = "Undo",
            duration = SnackbarDuration.Indefinite
        )
        dismissJob.cancel()
        if (result == SnackbarResult.ActionPerformed) {
            onUndo()
        }
    }
}
