package com.hurairah.dailyexpense.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hurairah.dailyexpense.data.ExpenseEntity
import com.hurairah.dailyexpense.ui.theme.MainBlack
import com.hurairah.dailyexpense.ui.theme.MutedGrey
import com.hurairah.dailyexpense.ui.theme.PureWhite
import com.hurairah.dailyexpense.ui.theme.SelectedPillGrey
import com.hurairah.dailyexpense.ui.theme.SoftCardGrey
import com.hurairah.dailyexpense.ui.theme.SubtleBorderGrey
import com.hurairah.dailyexpense.util.Formatters
import kotlin.math.abs
import kotlin.math.round
import kotlinx.coroutines.delay

/**
 * Applies a calm 0.96 press-scale feedback (250 ms, FastOutSlowInEasing) driven by [interactionSource].
 */
fun Modifier.pressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.96f
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
        label = "buttonPressScale"
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Smoothly counts PKR totals up or down over 600 ms when [targetAmount] changes.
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
        modifier = modifier
    )
}

/**
 * Light-themed expense item card with staggered entrance, press feedback, tap-to-edit,
 * swipe-to-delete, and long-press-to-delete.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ExpenseItemCard(
    expense: ExpenseEntity,
    index: Int,
    onClick: (ExpenseEntity) -> Unit,
    onLongPress: (ExpenseEntity) -> Unit,
    onSwipeDelete: (ExpenseEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentExpense by rememberUpdatedState(expense)
    val currentOnSwipeDelete by rememberUpdatedState(onSwipeDelete)
    val interactionSource = remember { MutableInteractionSource() }

    val formattedTime = remember(expense.timestampMillis) {
        Formatters.formatTime(expense.timestampMillis)
    }
    val formattedAmount = remember(expense.amount) {
        Formatters.formatPkr(expense.amount)
    }

    // Staggered entrance animation when screen opens (50 ms delay between items)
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
    val slideOffsetPx = with(LocalDensity.current) { 18.dp.toPx() }
    val enterTranslationY by animateFloatAsState(
        targetValue = if (visible) 0f else slideOffsetPx,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "itemSlideY"
    )

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                currentOnSwipeDelete(currentExpense)
                true
            } else {
                false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = enterAlpha
                translationY = enterTranslationY
            },
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SelectedPillGrey)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Delete",
                        color = MainBlack,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    )
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete expense",
                        tint = MainBlack
                    )
                }
            }
        }
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .pressScale(interactionSource = interactionSource, pressedScale = 0.96f)
                .clip(RoundedCornerShape(14.dp))
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = { onClick(expense) },
                    onLongClick = { onLongPress(expense) }
                ),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = SoftCardGrey),
            border = BorderStroke(1.dp, SubtleBorderGrey),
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
                        color = MainBlack,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedGrey
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = formattedAmount,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MainBlack
                )
            }
        }
    }
}

@Composable
fun DeleteExpenseDialog(
    expense: ExpenseEntity,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val formattedAmount = remember(expense.amount) {
        Formatters.formatPkr(expense.amount)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Text(
                text = "Delete Expense?",
                style = MaterialTheme.typography.titleLarge,
                color = MainBlack
            )
        },
        text = {
            Text(
                text = "Remove \"${expense.note.ifBlank { "Expense" }}\" ($formattedAmount)?",
                style = MaterialTheme.typography.bodyLarge,
                color = MutedGrey
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = MainBlack)
            ) {
                Text(
                    text = "Delete",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = MutedGrey)
            ) {
                Text(
                    text = "Cancel",
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp
                )
            }
        }
    )
}
