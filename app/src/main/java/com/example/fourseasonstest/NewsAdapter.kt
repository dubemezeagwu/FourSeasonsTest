package com.example.fourseasonstest

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.fourseasonstest.databinding.ItemArticleGridBinding
import com.example.fourseasonstest.databinding.ItemArticleListBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class NewsAdapter : ListAdapter<Article, RecyclerView.ViewHolder>(ArticleDiffCallback()) {

    companion object {
        private const val VIEW_TYPE_GRID = 0
        private const val VIEW_TYPE_LIST = 1

        private fun formatTimestamp(timestamp: String): String {
            return try {
                val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
                val date = sdf.parse(timestamp)
                val now = Date()
                val diffInMillis = now.time - (date?.time ?: 0)

                when {
                    diffInMillis < TimeUnit.MINUTES.toMillis(1) -> "Just now"
                    diffInMillis < TimeUnit.HOURS.toMillis(1) -> {
                        val minutes = TimeUnit.MILLISECONDS.toMinutes(diffInMillis)
                        "${minutes}m ago"
                    }
                    diffInMillis < TimeUnit.DAYS.toMillis(1) -> {
                        val hours = TimeUnit.MILLISECONDS.toHours(diffInMillis)
                        "${hours}h ago"
                    }
                    else -> {
                        val days = TimeUnit.MILLISECONDS.toDays(diffInMillis)
                        "${days}d ago"
                    }
                }
            } catch (e: Exception) {
                timestamp
            }
        }

        private fun bindArticleData(
            article: Article,
            sourceName: android.widget.TextView,
            articleTitle: android.widget.TextView,
            timestampAndAuthor: android.widget.TextView,
            articleImage: android.widget.ImageView
        ) {
            sourceName.text = article.source.name.uppercase()
            articleTitle.text = article.title

            val timeStr = formatTimestamp(article.publishedAt)
            val authorStr = article.author?.takeIf { it.isNotBlank() }
            timestampAndAuthor.text = if (authorStr != null) {
                "$timeStr  •  $authorStr"
            } else {
                timeStr
            }

            Glide.with(articleImage.context)
                .load(article.urlToImage)
                .placeholder(android.R.color.darker_gray)
                .error(android.R.color.darker_gray)
                .into(articleImage)
        }
    }

    override fun getItemViewType(position: Int): Int {
        return if (position < 2) VIEW_TYPE_GRID else VIEW_TYPE_LIST
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_GRID) {
            val binding = ItemArticleGridBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            GridViewHolder(binding)
        } else {
            val binding = ItemArticleListBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            ListViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val article = getItem(position)
        when (holder) {
            is GridViewHolder -> holder.bind(article)
            is ListViewHolder -> holder.bind(article)
        }
    }

    class GridViewHolder(private val binding: ItemArticleGridBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(article: Article) {
            binding.apply {
                bindArticleData(article, sourceName, articleTitle, timestampAndAuthor, articleImage)
            }
        }
    }

    class ListViewHolder(private val binding: ItemArticleListBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(article: Article) {
            binding.apply {
                bindArticleData(article, sourceName, articleTitle, timestampAndAuthor, articleImage)
            }
        }
    }

    class ArticleDiffCallback : DiffUtil.ItemCallback<Article>() {
        override fun areItemsTheSame(oldItem: Article, newItem: Article): Boolean {
            return oldItem.url == newItem.url
        }

        override fun areContentsTheSame(oldItem: Article, newItem: Article): Boolean {
            return oldItem == newItem
        }
    }
}
