package com.hurairah.dailyexpense.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hurairah.dailyexpense.R
import com.hurairah.dailyexpense.data.ExpenseEntity
import com.hurairah.dailyexpense.ui.components.DeleteExpenseDialog
import com.hurairah.dailyexpense.ui.components.pressScale
import com.hurairah.dailyexpense.ui.theme.MainBlack
import com.hurairah.dailyexpense.ui.theme.MutedGrey
import com.hurairah.dailyexpense.ui.theme.PoppinsFontFamily
import com.hurairah.dailyexpense.ui.theme.PureWhite
import com.hurairah.dailyexpense.ui.theme.SelectedPillGrey
import com.hurairah.dailyexpense.ui.theme.SoftCardGrey
import com.hurairah.dailyexpense.ui.theme.SubtleBorderGrey
import com.hurairah.dailyexpense.util.Formatters

private val quickNoteOptions = listOf("Lunch", "Petrol", "Groceries", "Tea", "Transport", "Bills")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditExpenseScreen(
    expenseId: Long?,
    loadExpense: suspend (Long) -> ExpenseEntity?,
    onSave: (expenseId: Long?, amount: Double, note: String, dateKey: String) -> Unit,
    onDelete: (ExpenseEntity) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEditing = expenseId != null && expenseId > 0L

    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var dateKey by remember { mutableStateOf(Formatters.todayDateKey()) }
    var loadedExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    val saveInteraction = remember { MutableInteractionSource() }
    val deleteInteraction = remember { MutableInteractionSource() }
    val dateCardInteraction = remember { MutableInteractionSource() }

    val formattedDateDisplay by remember(dateKey) {
        derivedStateOf {
            if (dateKey == Formatters.todayDateKey()) {
                "Today · ${Formatters.formatFullDate(dateKey)}"
            } else {
                Formatters.formatFullDate(dateKey)
            }
        }
    }

    LaunchedEffect(expenseId) {
        if (isEditing && expenseId != null) {
            val existing = loadExpense(expenseId)
            if (existing != null) {
                loadedExpense = existing
                amountText = Formatters.formatAmountInput(existing.amount)
                noteText = existing.note
                dateKey = existing.dateKey
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = PureWhite,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = if (isEditing) "Edit Expense" else "Add Expense",
                            style = MaterialTheme.typography.titleLarge,
                            color = MainBlack
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MainBlack
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhite)
                )
                HorizontalDivider(thickness = 1.dp, color = SubtleBorderGrey)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Amount field
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Amount (PKR)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MainBlack
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input ->
                        amountText = sanitizeDecimalInput(input)
                        amountError = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = amountError != null,
                    prefix = {
                        Text(
                            text = "Rs ",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MainBlack
                        )
                    },
                    placeholder = {
                        Text(
                            text = "0",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 22.sp,
                            color = MutedGrey.copy(alpha = 0.55f)
                        )
                    },
                    textStyle = TextStyle(
                        fontFamily = PoppinsFontFamily,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MainBlack
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SoftCardGrey,
                        unfocusedContainerColor = SoftCardGrey,
                        focusedBorderColor = MainBlack,
                        unfocusedBorderColor = SubtleBorderGrey
                    )
                )
                if (amountError != null) {
                    Text(
                        text = amountError ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MainBlack
                    )
                }
            }

            // Note field + quick suggestions
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Note",
                    style = MaterialTheme.typography.titleMedium,
                    color = MainBlack
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = "e.g., Lunch, Petrol",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MutedGrey.copy(alpha = 0.65f)
                        )
                    },
                    textStyle = TextStyle(
                        fontFamily = PoppinsFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal,
                        color = MainBlack
                    ),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SoftCardGrey,
                        unfocusedContainerColor = SoftCardGrey,
                        focusedBorderColor = MainBlack,
                        unfocusedBorderColor = SubtleBorderGrey
                    )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickNoteOptions.forEach { suggestion ->
                        val isSelected = noteText.equals(suggestion, ignoreCase = true)
                        SuggestionChip(
                            onClick = { noteText = suggestion },
                            label = {
                                Text(
                                    text = suggestion,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = MainBlack
                                )
                            },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = if (isSelected) SelectedPillGrey else SoftCardGrey
                            ),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) MainBlack else SubtleBorderGrey
                            )
                        )
                    }
                }
            }

            // Date selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Date",
                    style = MaterialTheme.typography.titleMedium,
                    color = MainBlack
                )
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pressScale(dateCardInteraction)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(
                            interactionSource = dateCardInteraction,
                            indication = null
                        ) { showDatePicker = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SoftCardGrey),
                    border = BorderStroke(1.dp, SubtleBorderGrey)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_today),
                                contentDescription = "Select date",
                                tint = MainBlack,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = formattedDateDisplay,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MainBlack
                            )
                        }
                        Text(
                            text = "Change",
                            style = MaterialTheme.typography.titleSmall,
                            color = MutedGrey
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Save button (black accent button with white text + 0.96 press scale)
            Button(
                onClick = {
                    if (isSaving) return@Button
                    val parsed = amountText.toDoubleOrNull()
                    if (parsed == null || parsed <= 0.0) {
                        amountError = "Please enter an amount greater than 0"
                        return@Button
                    }
                    isSaving = true
                    val finalNote = noteText.trim().ifBlank { "Expense" }
                    onSave(expenseId, parsed, finalNote, dateKey)
                },
                enabled = !isSaving,
                interactionSource = saveInteraction,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .pressScale(saveInteraction),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MainBlack,
                    contentColor = PureWhite
                )
            ) {
                Text(
                    text = if (isEditing) "Update Expense" else "Save Expense",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            val existing = loadedExpense
            if (isEditing && existing != null) {
                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    interactionSource = deleteInteraction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .pressScale(deleteInteraction),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SubtleBorderGrey),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SoftCardGrey,
                        contentColor = MainBlack
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        tint = MainBlack,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Delete Expense",
                        style = MaterialTheme.typography.labelLarge,
                        color = MainBlack
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = Formatters.dateKeyToPickerMillis(dateKey)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            dateKey = Formatters.pickerMillisToDateKey(millis)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(text = "OK", fontWeight = FontWeight.SemiBold, color = MainBlack)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(text = "Cancel", color = MutedGrey)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    val existingToDelete = loadedExpense
    if (showDeleteDialog && existingToDelete != null) {
        DeleteExpenseDialog(
            expense = existingToDelete,
            onConfirm = {
                showDeleteDialog = false
                onDelete(existingToDelete)
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

private fun sanitizeDecimalInput(input: String): String {
    val builder = StringBuilder()
    var hasDot = false
    var decimals = 0
    for (ch in input) {
        if (ch.isDigit()) {
            if (!hasDot || decimals < 2) {
                builder.append(ch)
                if (hasDot) decimals++
            }
        } else if (ch == '.' && !hasDot) {
            if (builder.isEmpty()) {
                builder.append('0')
            }
            builder.append('.')
            hasDot = true
        }
    }
    return builder.toString()
}
