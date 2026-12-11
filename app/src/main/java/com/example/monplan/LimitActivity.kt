package com.example.monplan

import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.monplan.databinding.ActivityLimitBinding

class LimitActivity : AppCompatActivity() {

    private var _binding: ActivityLimitBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityLimitBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        binding.etDayLimit.setText(prefs.getInt(KEY_DAY, DEFAULT_DAY).toString())
        binding.etWeekLimit.setText(prefs.getInt(KEY_WEEK, DEFAULT_WEEK).toString())
        binding.etMonthLimit.setText(prefs.getInt(KEY_MONTH, DEFAULT_MONTH).toString())

        binding.btnSaveLimits.setOnClickListener { saveLimits(prefs) }
        binding.btnBackLimits.setOnClickListener { finish() }
    }

    private fun saveLimits(prefs: SharedPreferences) {
        val day = binding.etDayLimit.text.toString().toIntOrNull()
        if (day == null || day < 0) {
            Toast.makeText(this, R.string.error_limit, Toast.LENGTH_SHORT).show()
            return
        }

        val week = binding.etWeekLimit.text.toString().toIntOrNull() ?: 0
        val month = binding.etMonthLimit.text.toString().toIntOrNull() ?: 0

        prefs.edit()
            .putInt(KEY_DAY, day)
            .putInt(KEY_WEEK, week)
            .putInt(KEY_MONTH, month)
            .apply()

        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

    companion object {
        const val PREFS = "monplan"
        const val KEY_DAY = "limit_day"
        const val KEY_WEEK = "limit_week"
        const val KEY_MONTH = "limit_month"
        const val DEFAULT_DAY = 1000
        const val DEFAULT_WEEK = 5000
        const val DEFAULT_MONTH = 20000
    }
}
