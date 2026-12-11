package com.example.monplan

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.example.monplan.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private var _binding: ActivityMainBinding? = null
    private val binding get() = _binding!!

    private val clearHistoryLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                clearHistory()
            }
        }

    private val expenses = StringBuilder()
    private var total = 0
    private var dailyLimit = LimitActivity.DEFAULT_DAY
    private var selectedCategory = FOOD

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        selectCategory(FOOD)
        updateTotal()

        binding.btnInfo.setOnClickListener {
            startActivity(Intent(this, AuthorActivity::class.java))
        }

        binding.btnLimits.setOnClickListener {
            startActivity(Intent(this, LimitActivity::class.java))
        }

        binding.btnSettings.setOnClickListener {
            clearHistoryLauncher.launch(Intent(this, SettingsActivity::class.java))
        }

        binding.chipFood.setOnClickListener { selectCategory(FOOD) }
        binding.chipTransport.setOnClickListener { selectCategory(TRANSPORT) }
        binding.chipFun.setOnClickListener { selectCategory(FUN) }

        binding.btnAdd.setOnClickListener { addExpense() }
    }

    override fun onResume() {
        super.onResume()
        dailyLimit = getSharedPreferences(LimitActivity.PREFS, MODE_PRIVATE)
            .getInt(LimitActivity.KEY_DAY, LimitActivity.DEFAULT_DAY)
        updateTotal()
    }

    private fun selectCategory(category: Int) {
        selectedCategory = category
        binding.chipFood.setBackgroundResource(
            if (category == FOOD) R.drawable.bg_chip_food else R.drawable.bg_chip_unselected
        )
        binding.chipTransport.setBackgroundResource(
            if (category == TRANSPORT) R.drawable.bg_chip_transport else R.drawable.bg_chip_unselected
        )
        binding.chipFun.setBackgroundResource(
            if (category == FUN) R.drawable.bg_chip_fun else R.drawable.bg_chip_unselected
        )
    }

    private fun addExpense() {
        val amount = binding.etAmount.text.toString().toIntOrNull()
        if (amount == null || amount <= 0) {
            Toast.makeText(this, R.string.error_amount, Toast.LENGTH_SHORT).show()
            return
        }

        if (expenses.isNotEmpty()) expenses.append("\n")
        expenses.append(getString(R.string.expense_line, amount, categoryName(selectedCategory)))

        total += amount
        binding.tvExpenses.text = expenses.toString()
        binding.etAmount.text?.clear()
        updateTotal()

        val scroll = binding.scrollExpenses
        scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
    }

    private fun clearHistory() {
        expenses.setLength(0)
        total = 0
        binding.tvExpenses.setText(R.string.expenses_empty)
        updateTotal()
        Toast.makeText(this, R.string.history_cleared, Toast.LENGTH_SHORT).show()
    }

    private fun updateTotal() {
        binding.tvTotal.text = getString(R.string.total_format, total)

        if (dailyLimit > 0) {
            binding.tvLimitInfo.text = getString(R.string.limit_info_format, dailyLimit)
            binding.tvWarning.text = getString(R.string.limit_warning, dailyLimit)
        } else {
            binding.tvLimitInfo.text = getString(R.string.limit_info_none)
        }

        val overLimit = dailyLimit > 0 && total > dailyLimit
        binding.tvWarning.isVisible = overLimit
        binding.totalCard.setBackgroundResource(
            if (overLimit) R.drawable.bg_total_over else R.drawable.bg_total_normal
        )
        binding.tvTotal.setTextColor(
            ContextCompat.getColor(this, if (overLimit) R.color.danger else R.color.text_primary)
        )
    }

    private fun categoryName(category: Int): String = when (category) {
        FOOD -> getString(R.string.category_food)
        TRANSPORT -> getString(R.string.category_transport)
        else -> getString(R.string.category_fun)
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

    companion object {
        private const val FOOD = 0
        private const val TRANSPORT = 1
        private const val FUN = 2
    }
}
