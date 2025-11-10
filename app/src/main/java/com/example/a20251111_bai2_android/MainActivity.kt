package com.example.a20251111_bai2_android

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ListView
import android.widget.RadioButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.sqrt

class MainActivity : AppCompatActivity() {

    private lateinit var etNumberN: EditText
    private lateinit var lvNumbers: ListView
    private lateinit var tvNoResult: TextView
    private lateinit var rbOdd: RadioButton
    private lateinit var rbEven: RadioButton
    private lateinit var rbPrime: RadioButton
    private lateinit var rbPerfect: RadioButton
    private lateinit var rbSquare: RadioButton
    private lateinit var rbFibonacci: RadioButton

    private lateinit var allRadioButtons: List<RadioButton>
    private var selectedType: NumberType = NumberType.ODD
    enum class NumberType {
        ODD, EVEN, PRIME, PERFECT, SQUARE, FIBONACCI
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etNumberN = findViewById(R.id.et_number_n)
        lvNumbers = findViewById(R.id.lv_numbers)
        tvNoResult = findViewById(R.id.tv_no_result)
        rbOdd = findViewById(R.id.rb_odd)
        rbEven = findViewById(R.id.rb_even)
        rbPrime = findViewById(R.id.rb_prime)
        rbPerfect = findViewById(R.id.rb_perfect)
        rbSquare = findViewById(R.id.rb_square)
        rbFibonacci = findViewById(R.id.rb_fibonacci)

        allRadioButtons = listOf(rbOdd, rbEven, rbPrime, rbPerfect, rbSquare, rbFibonacci)
        setupRadioButtonListeners()
        setupEditTextListener()
        etNumberN.setText("100")
        updateNumberList()
    }

    private fun setupRadioButtonListeners() {
        for (button in allRadioButtons) {
            button.setOnClickListener { view ->
                val clickedButton = view as RadioButton
                uncheckOthers(clickedButton)
                selectedType = when (clickedButton.id) {
                    R.id.rb_odd -> NumberType.ODD
                    R.id.rb_even -> NumberType.EVEN
                    R.id.rb_prime -> NumberType.PRIME
                    R.id.rb_perfect -> NumberType.PERFECT
                    R.id.rb_square -> NumberType.SQUARE
                    R.id.rb_fibonacci -> NumberType.FIBONACCI
                    else -> NumberType.ODD
                }
                updateNumberList()
            }
        }
    }
    private fun uncheckOthers(checkedButton: RadioButton) {
        for (button in allRadioButtons) {
            if (button.id != checkedButton.id) {
                button.isChecked = false
            } else {
                button.isChecked = true
            }
        }
    }

    private fun setupEditTextListener() {
        etNumberN.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateNumberList()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun updateNumberList() {
        val nText = etNumberN.text.toString()
        val n = nText.toIntOrNull() ?: 0

        if (n <= 1) {
            displayResults(emptyList())
            return
        }

        val resultList = mutableListOf<String>()
        val start = when (selectedType) {
            NumberType.PRIME, NumberType.PERFECT -> 2
            else -> 1
        }

        for (i in start until n) {
            if (checkNumber(i, selectedType)) {
                resultList.add(i.toString())
            }
        }

        displayResults(resultList)
    }

    private fun displayResults(results: List<String>) {
        if (results.isEmpty()) {
            tvNoResult.visibility = View.VISIBLE
            lvNumbers.visibility = View.GONE
        } else {
            tvNoResult.visibility = View.GONE
            lvNumbers.visibility = View.VISIBLE

            val adapter = ArrayAdapter(
                this,
                android.R.layout.simple_list_item_1,
                results
            )
            lvNumbers.adapter = adapter
        }
    }

    private fun checkNumber(i: Int, type: NumberType): Boolean {
        return when (type) {
            NumberType.ODD -> i % 2 != 0
            NumberType.EVEN -> i % 2 == 0
            NumberType.PRIME -> isPrime(i)
            NumberType.PERFECT -> isPerfect(i)
            NumberType.SQUARE -> isSquare(i)
            NumberType.FIBONACCI -> isFibonacci(i)
        }
    }

    private fun isPrime(n: Int): Boolean {
        if (n <= 1) return false
        if (n <= 3) return true
        if (n % 2 == 0 || n % 3 == 0) return false
        var i = 5
        while (i * i <= n) {
            if (n % i == 0 || n % (i + 2) == 0) return false
            i += 6
        }
        return true
    }

    private fun isPerfect(n: Int): Boolean {
        if (n <= 1) return false
        var sum = 1
        val limit = n / 2
        for (i in 2..limit) {
            if (n % i == 0) {
                sum += i
            }
        }
        return sum == n
    }

    private fun isSquare(n: Int): Boolean {
        if (n < 0) return false
        val root = sqrt(n.toDouble()).toLong()
        return root * root == n.toLong()
    }

    private fun isFibonacci(n: Int): Boolean {
        fun isPerfectSquare(x: Int): Boolean {
            if (x < 0) return false
            val s = sqrt(x.toDouble()).toInt()
            return s * s == x
        }
        if (n <= 0) return false
        return isPerfectSquare(5 * n * n + 4) || isPerfectSquare(5 * n * n - 4)
    }
}
