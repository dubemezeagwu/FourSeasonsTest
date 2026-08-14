package com.example.fourseasonstest

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.fourseasonstest.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MainViewModel
    private lateinit var adapter: NewsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(true)

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        setupRecyclerView()
        observeArticles()
        loadArticles()
    }

    private fun setupRecyclerView() {
        adapter = NewsAdapter()

        val gridLayoutManager = GridLayoutManager(this, 2)
        gridLayoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int {
                // First 2 items span 1 column (grid), rest span 2 columns (full width)
                return if (position < 2) 1 else 2
            }
        }

        binding.recyclerView.apply {
            layoutManager = gridLayoutManager
            adapter = this@MainActivity.adapter
        }
    }

    private fun observeArticles() {
        lifecycleScope.launch {
            viewModel.articles.collect { articles ->
                binding.progressBar.visibility = View.GONE
                adapter.submitList(articles)
            }
        }
    }

    private fun loadArticles() {
        binding.progressBar.visibility = View.VISIBLE
        viewModel.fetchArticles()
    }
}