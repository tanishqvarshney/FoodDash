package com.fooddash.presentation.detail

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.fooddash.common.loadImage
import com.fooddash.databinding.ItemMenuBinding
import com.fooddash.domain.model.MenuItem

/**
 * RecyclerView Adapter for menu items in RestaurantDetailFragment.
 * Groups are handled at the Fragment level by filtering per category header.
 */
class MenuAdapter(
    private val onAddToCart: (MenuItem) -> Unit
) : ListAdapter<MenuItem, MenuAdapter.MenuViewHolder>(MenuDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val binding = ItemMenuBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MenuViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MenuViewHolder(
        private val binding: ItemMenuBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MenuItem) = with(binding) {
            ivMenuItem.loadImage(item.imageUrl)
            tvMenuItemName.text = item.name
            tvMenuItemDesc.text = item.description
            tvMenuItemPrice.text = "₹${item.price}"

            // Veg indicator: green dot for veg, red for non-veg
            ivVegIndicator.setImageResource(
                if (item.isVeg) com.fooddash.R.drawable.ic_veg
                else com.fooddash.R.drawable.ic_non_veg
            )

            // Add to Cart button with micro-animation and haptics
            btnAddToCart.setOnClickListener {
                // 1. Trigger haptic feedback
                it.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS)

                // 2. Perform bounce animation
                it.animate()
                    .scaleX(1.1f)
                    .scaleY(1.1f)
                    .setDuration(100)
                    .withEndAction {
                        it.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
                    }
                    .start()

                onAddToCart(item)
            }
        }
    }

    class MenuDiffCallback : DiffUtil.ItemCallback<MenuItem>() {
        override fun areItemsTheSame(oldItem: MenuItem, newItem: MenuItem): Boolean =
            oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: MenuItem, newItem: MenuItem): Boolean =
            oldItem == newItem
    }
}
