package com.hurairah.dailyexpense

import android.app.Application
import com.hurairah.dailyexpense.data.ExpenseDatabase
import com.hurairah.dailyexpense.data.ExpenseRepository

/**
 * Application entry point holding the single offline database and repository instance.
 */
class DailyExpenseApplication : Application() {

    val database: ExpenseDatabase by lazy {
        ExpenseDatabase.getInstance(this)
    }

    val repository: ExpenseRepository by lazy {
        ExpenseRepository(database.expenseDao())
    }
}
