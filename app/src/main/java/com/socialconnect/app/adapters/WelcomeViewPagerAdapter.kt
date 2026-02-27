package com.socialconnect.app.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.socialconnect.app.R

data class WelcomeItem(
    val image: Int,
    val title: String,
    val description: String
)

class WelcomeViewPagerAdapter(private val context: Context) :
    RecyclerView.Adapter<WelcomeViewPagerAdapter.WelcomeViewHolder>() {

    private val items = listOf(
        WelcomeItem(
            R.drawable.ic_welcome_connect,
            "Connect with Friends",
            "Share your moments and stay connected with people you care about"
        ),
        WelcomeItem(
            R.drawable.ic_welcome_share,
            "Share Your Story",
            "Post photos, videos and express yourself with our amazing community"
        ),
        WelcomeItem(
            R.drawable.ic_welcome_discover,
            "Discover New Content",
            "Explore trending topics and discover content from people around the world"
        )
    )

    inner class WelcomeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imageView: ImageView = itemView.findViewById(R.id.ivWelcome)
        private val titleView: TextView = itemView.findViewById(R.id.tvWelcomeTitle)
        private val descView: TextView = itemView.findViewById(R.id.tvWelcomeDescription)

        fun bind(item: WelcomeItem) {
            imageView.setImageResource(item.image)
            titleView.text = item.title
            descView.text = item.description
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WelcomeViewHolder {
        val view = LayoutInflater.from(context)
            .inflate(R.layout.item_welcome_page, parent, false)
        return WelcomeViewHolder(view)
    }

    override fun onBindViewHolder(holder: WelcomeViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size
}