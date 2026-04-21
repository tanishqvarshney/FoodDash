package com.fooddash.presentation.checkout

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.fooddash.R
import com.fooddash.common.collectFlow
import com.fooddash.databinding.FragmentCheckoutBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CheckoutFragment : Fragment(R.layout.fragment_checkout) {

    private var _binding: FragmentCheckoutBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CheckoutViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentCheckoutBinding.bind(view)

        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.btnPayNow.setOnClickListener {
            val address = binding.tvFullAddress.text.toString()
            val paymentMethod = when (binding.rgPayment.checkedRadioButtonId) {
                R.id.rbGooglePay -> "Google Pay"
                R.id.rbCard -> "Card"
                else -> "Cash on Delivery"
            }
            viewModel.placeOrder(address, paymentMethod)
        }
    }

    private fun observeViewModel() {
        collectFlow(viewModel.cartItems) { items ->
            val subtotal = items.sumOf { it.price * it.quantity }
            val deliveryFee = 40
            val taxes = (subtotal * 0.05).toInt() // 5% GST
            val grandTotal = subtotal + deliveryFee + taxes

            binding.tvItemTotal.text = "₹$subtotal"
            binding.tvDeliveryFee.text = "₹$deliveryFee"
            binding.tvTax.text = "₹$taxes"
            binding.tvGrandTotal.text = "₹$grandTotal"
            binding.tvBottomTotal.text = "₹$grandTotal"
        }

        collectFlow(viewModel.orderPlaced) {
            findNavController().navigate(R.id.action_checkoutFragment_to_successFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
