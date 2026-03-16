package com.example.galleryapp71

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.galleryapp71.db.Category
import com.google.android.material.card.MaterialCardView

class CategoryAdapter(
    private val onEditClick: (Category) -> Unit,
    private val onCategoryClick: (Category) -> Unit,
    private val viewModel: SharedViewModel
) : ListAdapter<Category, CategoryAdapter.CategoryViewHolder>(CategoryDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category, parent, false)
        return CategoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val category = getItem(position)
        holder.bind(category, onEditClick, onCategoryClick, viewModel)
    }

    class CategoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView),
        View.OnCreateContextMenuListener {

        private val cardView: MaterialCardView = itemView.findViewById(R.id.cardViewCategory)
        private val nameTextView: TextView = itemView.findViewById(R.id.textViewCategoryName)
        private val privacyTextView: TextView = itemView.findViewById(R.id.textViewCategoryPrivacy)
        private val photoStubTextView: TextView = itemView.findViewById(R.id.textViewPhotoStub)

        private lateinit var currentCategory: Category
        private lateinit var onEditClickCallback: (Category) -> Unit
        private lateinit var onCategoryClickCallback: (Category) -> Unit

        init {
            itemView.setOnCreateContextMenuListener(this)

            cardView.setOnClickListener {
                onCategoryClickCallback(currentCategory)
            }
        }

        fun bind(
            category: Category,
            onEditClick: (Category) -> Unit,
            onCategoryClick: (Category) -> Unit,
            viewModel: SharedViewModel
        ) {
            currentCategory = category
            onEditClickCallback = onEditClick
            onCategoryClickCallback = onCategoryClick

            nameTextView.text = category.name
            privacyTextView.text = category.privacy

            val photoStub = viewModel.getCategoryPhotoStub(category.id ?: -1)

            if (photoStub != null) {
                photoStubTextView.text = photoStub.description
                photoStubTextView.visibility = View.VISIBLE
            } else {
                photoStubTextView.visibility = View.GONE
            }
        }

        override fun onCreateContextMenu(
            menu: android.view.ContextMenu,
            v: View?,
            menuInfo: android.view.ContextMenu.ContextMenuInfo?
        ) {
            val editItem = menu.add(0, v!!.id, 0, "Редактировать")

            editItem.setOnMenuItemClickListener {
                onEditClickCallback(currentCategory)
                true
            }
        }
    }
}

class CategoryDiffCallback : DiffUtil.ItemCallback<Category>() {
    override fun areItemsTheSame(oldItem: Category, newItem: Category): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Category, newItem: Category): Boolean {
        return oldItem.name == newItem.name && oldItem.privacy == newItem.privacy
    }
}