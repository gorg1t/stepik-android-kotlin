package com.example.mad.tictactoe

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.mad.tictactoe.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    /** 9 клеток поля построчно: spinner11 … spinner33. */
    private lateinit var cells: List<Spinner>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBarInsets()

        cells = with(binding) {
            listOf(
                spinner11, spinner12, spinner13,
                spinner21, spinner22, spinner23,
                spinner31, spinner32, spinner33,
            )
        }

        // Пересчитываем статус при любом изменении любой клетки.
        val onCellChanged = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) =
                updateStatus()

            override fun onNothingSelected(parent: AdapterView<*>?) = updateStatus()
        }

        val symbols = Cell.entries.map { it.symbol } // "", "0", "X"
        cells.forEachIndexed { index, spinner ->
            spinner.adapter = ArrayAdapter(this, R.layout.item_cell, symbols).apply {
                setDropDownViewResource(R.layout.item_cell_dropdown)
            }
            spinner.onItemSelectedListener = onCellChanged
            spinner.contentDescription = getString(R.string.cell_description, index / 3 + 1, index % 3 + 1)
        }

        binding.reset.setOnClickListener { cells.forEach { it.setSelection(0) } }

        updateStatus()
    }

    private fun updateStatus() {
        val board = cells.map { Cell.fromSymbol(it.selectedItem as String) }
        binding.status.text = GameAnalyzer.analyze(board).label
    }

    private fun applySystemBarInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
    }
}
