package com.fooddash.presentation.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.fooddash.common.loadImage
import com.fooddash.databinding.ItemRestaurantBinding
import com.fooddash.domain.model.Restaurant

/**
 * RecyclerView Adapter for the restaurant list on HomeFragment.
 *
 * Transitioned from ListAdapter to PagingDataAdapter to support Paging 3.
 * Automatically handles data slicing and recycling for large lists.
 */
class RestaurantAdapter(
    private val onRestaurantClick: (Restaurant) -> Unit
) : PagingDataAdapter<Restaurant, RestaurantAdapter.RestaurantViewHolder>(RestaurantDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RestaurantViewHolder {
        val binding = ItemRestaurantBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return RestaurantViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RestaurantViewHolder, position: Int) {
        val item = getItem(position)
        if (item != null) {
            holder.bind(item)
        }
    }

    inner class RestaurantViewHolder(
        private val binding: ItemRestaurantBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(restaurant: Restaurant) = with(binding) {
            // Load image with Glide extension
            ivRestaurant.loadImage(restaurant.imageUrl)

            // Text fields
            tvRestaurantName.text = restaurant.name
            tvCuisine.text = restaurant.cuisine
            tvRating.text = restaurant.rating.toString()
            tvDeliveryTime.text = "${restaurant.deliveryTimeMinutes} min"
            tvDeliveryFee.text = if (restaurant.deliveryFee == 0) "Free delivery"
                                 else "₹${restaurant.deliveryFee} delivery"
            tvPriceForTwo.text = "₹${restaurant.priceForTwo} for two"

            // Show CLOSED badge if restaurant not accepting orders
            tvClosedBadge.visibility = if (restaurant.isOpen) android.view.View.GONE
                                       else android.view.View.VISIBLE

            // Click listener — navigate to RestaurantDetail
            root.setOnClickListener { onRestaurantClick(restaurant) }
        }
    }

    /** DiffCallback: efficient list diffing without full rebind */
    class RestaurantDiffCallback : DiffUtil.ItemCallback<Restaurant>() {
        // Called to decide if two items represent the same entity
        override fun areItemsTheSame(oldItem: Restaurant, newItem: Restaurant): Boolean =
            oldItem.id == newItem.id

        // Called when areItemsTheSame returns true — checks if visual content changed
        override fun areContentsTheSame(oldItem: Restaurant, newItem: Restaurant): Boolean =
            oldItem == newItem
    }
}
