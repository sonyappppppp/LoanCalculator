package com.example.loancalculator

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.math.BigDecimal
import java.math.RoundingMode

class MainActivity : AppCompatActivity() {

    companion object {
        private const val MIN_AMOUNT = 1000
        private const val MAX_AMOUNT = 10_000_000
        private const val MIN_RATE = 0.1
        private const val MAX_RATE = 30.0
        private const val MIN_MONTHS = 1
        private const val MAX_MONTHS = 360
        private const val MONTHS_IN_YEAR = 12
        private const val PERCENT_DIVISOR = 100
        private const val DECIMAL_SCALE = 2
    }

    private lateinit var etAmount: TextInputEditText
    private lateinit var etRate: TextInputEditText
    private lateinit var etMonths: TextInputEditText
    private lateinit var btnCalculate: Button
    private lateinit var tvMonthly: TextView
    private lateinit var tvTotal: TextView
    private lateinit var tvOverpayment: TextView
    private lateinit var tilAmount: TextInputLayout
    private lateinit var tilRate: TextInputLayout
    private lateinit var tilMonths: TextInputLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etAmount = findViewById(R.id.et_amount)
        etRate = findViewById(R.id.et_rate)
        etMonths = findViewById(R.id.et_months)
        btnCalculate = findViewById(R.id.btn_calculate)
        tvMonthly = findViewById(R.id.tv_monthly)
        tvTotal = findViewById(R.id.tv_total)
        tvOverpayment = findViewById(R.id.tv_overpayment)
        tilAmount = findViewById(R.id.til_amount)
        tilRate = findViewById(R.id.til_rate)
        tilMonths = findViewById(R.id.til_months)

        btnCalculate.setOnClickListener {
            calculateCredit()
        }
    }

    private fun calculateCredit() {
        clearErrors()

        val amount = getAmount() ?: return
        val rate = getRate() ?: return
        val months = getMonths() ?: return

        val monthlyRate = rate.divide(
            BigDecimal(MONTHS_IN_YEAR * PERCENT_DIVISOR),
            10,
            RoundingMode.HALF_UP
        )

        val annuity = calculateAnnuity(amount, monthlyRate, months)
        val total = annuity.multiply(BigDecimal(months))
        val overpayment = total.subtract(amount)

        displayResults(annuity, total, overpayment)
    }

    private fun getAmount(): BigDecimal? {
        val input = etAmount.text.toString()
        if (input.isEmpty()) {
            showError(tilAmount, "Введите сумму кредита")
            return null
        }
        return try {
            val amount = BigDecimal(input)
            if (amount < BigDecimal(MIN_AMOUNT) || amount > BigDecimal(MAX_AMOUNT)) {
                showError(tilAmount, "Сумма от $MIN_AMOUNT до $MAX_AMOUNT")
                return null
            }
            amount
        } catch (e: NumberFormatException) {
            showError(tilAmount, "Некорректное число")
            null
        }
    }

    private fun getRate(): BigDecimal? {
        val input = etRate.text.toString()
        if (input.isEmpty()) {
            showError(tilRate, "Введите процентную ставку")
            return null
        }
        return try {
            val rate = BigDecimal(input)
            if (rate < BigDecimal(MIN_RATE.toString()) || rate > BigDecimal(MAX_RATE.toString())) {
                showError(tilRate, "Ставка от $MIN_RATE до $MAX_RATE %")
                return null
            }
            rate
        } catch (e: NumberFormatException) {
            showError(tilRate, "Некорректное число")
            null
        }
    }

    private fun getMonths(): Int? {
        val input = etMonths.text.toString()
        if (input.isEmpty()) {
            showError(tilMonths, "Введите срок кредита")
            return null
        }
        return try {
            val months = input.toInt()
            if (months < MIN_MONTHS || months > MAX_MONTHS) {
                showError(tilMonths, "Срок от $MIN_MONTHS до $MAX_MONTHS мес.")
                return null
            }
            months
        } catch (e: NumberFormatException) {
            showError(tilMonths, "Некорректное число")
            null
        }
    }

    private fun calculateAnnuity(
        amount: BigDecimal,
        monthlyRate: BigDecimal,
        months: Int
    ): BigDecimal {
        val onePlusRate = BigDecimal.ONE.add(monthlyRate)
        val powFactor = onePlusRate.pow(months)
        val numerator = monthlyRate.multiply(powFactor)
        val denominator = powFactor.subtract(BigDecimal.ONE)
        val coefficient = numerator.divide(denominator, 10, RoundingMode.HALF_UP)
        return amount.multiply(coefficient).setScale(DECIMAL_SCALE, RoundingMode.HALF_UP)
    }

    private fun displayResults(annuity: BigDecimal, total: BigDecimal, overpayment: BigDecimal) {
        tvMonthly.text = "${annuity.setScale(DECIMAL_SCALE)} руб."
        tvTotal.text = "${total.setScale(DECIMAL_SCALE)} руб."
        tvOverpayment.text = "${overpayment.setScale(DECIMAL_SCALE)} руб."
    }

    private fun clearErrors() {
        tilAmount.error = null
        tilRate.error = null
        tilMonths.error = null
    }

    private fun showError(layout: TextInputLayout, message: String) {
        layout.error = message
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}