package com.fooddash.presentation.cart

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.fooddash.common.collectFlow
import com.fooddash.common.hide
import com.fooddash.common.show
import com.fooddash.common.showIf
import com.fooddash.databinding.FragmentCartBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * CartFragment — shows all items added to cart with quantity controls.
 * Cart persists across app restarts via Room DB.
 *
 * New feature: Swipe to delete!
 */
@AndroidEntryPoint
class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CartViewModel by viewModels()
    private lateinit var cartAdapter: CartAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSwipeToDelete()
        observeViewModel()
        setupPlaceOrderButton()
    }

    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(
            onIncrease = { item -> viewModel.increaseQuantity(item) },
            onDecrease = { item -> viewModel.decreaseQuantity(item) },
            onRemove   = { item -> viewModel.removeItem(item.id) }
        )
        binding.rvCart.adapter = cartAdapter
    }

    /**
     * Implements Swipe-to-Delete logic.
     * Items can be swiped left or right to remove from Room.
     */
    private fun setupSwipeToDelete() {
        val swipeCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val item = cartAdapter.getCartItemAt(position)
                viewModel.removeItem(item.id)
            }
        }
        ItemTouchHelper(swipeCallback).attachToRecyclerView(binding.rvCart)
    }

    private fun observeViewModel() {
        // Observe cart items — Room Flow auto-updates this on any DB change
        collectFlow(viewModel.cartItems) { items ->
            cartAdapter.submitList(items)

            val isEmpty = items.isEmpty()
            binding.layoutEmptyCart.showIf(isEmpty)
            binding.rvCart.showIf(!isEmpty)
            binding.cardOrderSummary.showIf(!isEmpty)
            binding.btnPlaceOrder.showIf(!isEmpty)
        }

        // Observe live total
        collectFlow(viewModel.cartTotal) { total ->
            binding.tvSubtotal.text = "₹$total"
            val deliveryFee = if (total >= 500) 0 else 40
            binding.tvDeliveryFee.text = if (deliveryFee == 0) "FREE" else "₹$deliveryFee"
            binding.tvGrandTotal.text = "₹${total + deliveryFee}"
        }
    }

    private fun setupPlaceOrderButton() {
        binding.btnPlaceOrder.setOnClickListener {
            viewModel.placeOrder()
            // Navigate to tracking screen after placing order
            findNavController().navigate(
                CartFragmentDirections.actionCartFragmentToTrackingFragment()
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
