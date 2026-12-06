package com.hurairah.dailyexpense.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hurairah.dailyexpense.data.ExpenseEntity
import com.hurairah.dailyexpense.ui.theme.BlueBorder
import com.hurairah.dailyexpense.ui.theme.BlueContainer
import com.hurairah.dailyexpense.ui.theme.BluePrimary
import com.hurairah.dailyexpense.ui.theme.CardBorder
import com.hurairah.dailyexpense.ui.theme.DeleteRed
import com.hurairah.dailyexpense.ui.theme.PureWhite
import com.hurairah.dailyexpense.ui.theme.SoftBackground
import com.hurairah.dailyexpense.ui.theme.TextPrimary
import com.hurairah.dailyexpense.ui.theme.TextSecondary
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
        containerColor = SoftBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditing) "Edit Expense" else "Add Expense",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = TextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhite)
            )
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
                    color = TextPrimary
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input ->
                        val sanitized = sanitizeDecimalInput(input)
                        amountText = sanitized
                        amountError = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = amountError != null,
                    prefix = {
                        Text(
                            text = "Rs ",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = BluePrimary
                        )
                    },
                    placeholder = {
                        Text(
                            text = "0",
                            fontSize = 22.sp,
                            color = TextSecondary.copy(alpha = 0.5f)
                        )
                    },
                    textStyle = TextStyle(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PureWhite,
                        unfocusedContainerColor = PureWhite,
                        focusedBorderColor = BluePrimary,
                        unfocusedBorderColor = CardBorder
                    )
                )
                if (amountError != null) {
                    Text(
                        text = amountError ?: "",
                        color = DeleteRed,
                        fontSize = 13.sp
                    )
                }
            }

            // Note field + quick suggestions
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Note",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = "e.g., Lunch, Petrol",
                            fontSize = 16.sp,
                            color = TextSecondary.copy(alpha = 0.6f)
                        )
                    },
                    textStyle = TextStyle(
                        fontSize = 17.sp,
                        color = TextPrimary
                    ),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PureWhite,
                        unfocusedContainerColor = PureWhite,
                        focusedBorderColor = BluePrimary,
                        unfocusedBorderColor = CardBorder
                    )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickNoteOptions.forEach { suggestion ->
                        SuggestionChip(
                            onClick = { noteText = suggestion },
                            label = {
                                Text(
                                    text = suggestion,
                                    color = BluePrimary,
                                    fontWeight = FontWeight.Medium
                                )
                            },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = BlueContainer
                            ),
                            border = BorderStroke(1.dp, BlueBorder)
                        )
                    }
                }
            }

            // Date selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Date",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showDatePicker = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, CardBorder)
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
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = "Select date",
                                tint = BluePrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = if (dateKey == Formatters.todayDateKey()) {
                                    "Today · ${Formatters.formatFullDate(dateKey)}"
                                } else {
                                    Formatters.formatFullDate(dateKey)
                                },
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = "Change",
                            color = BluePrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Big Save button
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
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BluePrimary,
                    contentColor = PureWhite
                )
            ) {
                Text(
                    text = if (isEditing) "Update Expense" else "Save Expense",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Delete option when editing an existing expense
            val existing = loadedExpense
            if (isEditing && existing != null) {
                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, DeleteRed),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DeleteRed)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Delete Expense",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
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
                    Text("OK", fontWeight = FontWeight.Bold, color = BluePrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    val existingToDelete = loadedExpense
    if (showDeleteDialog && existingToDelete != null) {
        com.hurairah.dailyexpense.ui.components.DeleteExpenseDialog(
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
