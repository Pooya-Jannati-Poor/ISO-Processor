package ir.pooyadev.isoproccessor.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import dagger.hilt.android.AndroidEntryPoint
import ir.pooyadev.isoproccessor.R
import ir.pooyadev.isoproccessor.databinding.ActivityMainBinding
import ir.pooyadev.isoproccessor.ui.adapter.IsoFieldAdapter
import ir.pooyadev.isoproccessor.ui.viewmodel.MainViewModel

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private lateinit var adapter: IsoFieldAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerView()
        setupObservers()

        binding.btnGenerate.setOnClickListener {
            val pan = binding.etPan.text.toString()
            val amount = binding.etAmount.text.toString()
            viewModel.generateMessage(pan, amount)
        }
    }

    private fun setupRecyclerView() {
        adapter = IsoFieldAdapter()
        binding.rvFields.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.isoMessage.observe(this) { message ->
            adapter.submitList(message.fields)
            binding.tvFullMessage.text = message.fullMessage
        }

        viewModel.error.observe(this) { errorMessage ->
            Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
        }
    }
}