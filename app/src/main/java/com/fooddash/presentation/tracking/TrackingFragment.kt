package com.fooddash.presentation.tracking

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.fooddash.common.collectFlow
import com.fooddash.databinding.FragmentTrackingBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * TrackingFragment — displays the live order status stepper UI.
 *
 * No real Maps integration. Shows a mock delivery illustration
 * and auto-progressing status steps powered by TrackingViewModel.
 */
@AndroidEntryPoint
class TrackingFragment : Fragment() {

    private var _binding: FragmentTrackingBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TrackingViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTrackingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeOrderStatus()
        observeTimer()
    }

    private fun observeOrderStatus() {
        collectFlow(viewModel.currentStatus) { status ->
            // Update status label and description
            binding.tvCurrentStatusLabel.text = status.label
            binding.tvCurrentStatusDesc.text  = status.description

            // Highlight stepper steps based on current ordinal
            val stepOrdinal = status.ordinal

            // Step indicators: highlight completed + current steps
            updateStep(binding.viewStep1, binding.tvStep1, binding.tvStep1Label,
                       stepOrdinal >= OrderStatus.PLACED.ordinal, "Placed")
            updateStep(binding.viewStep2, binding.tvStep2, binding.tvStep2Label,
                       stepOrdinal >= OrderStatus.CONFIRMED.ordinal, "Confirmed")
            updateStep(binding.viewStep3, binding.tvStep3, binding.tvStep3Label,
                       stepOrdinal >= OrderStatus.OUT_FOR_DELIVERY.ordinal, "Out for Delivery")
            updateStep(binding.viewStep4, binding.tvStep4, binding.tvStep4Label,
                       stepOrdinal >= OrderStatus.DELIVERED.ordinal, "Delivered")

            // Show celebration layout when delivered
            if (status == OrderStatus.DELIVERED) {
                binding.layoutDelivered.visibility = View.VISIBLE
                binding.tvMapPlaceholder.text = "🎉 Your food has arrived!"
            }
        }
    }

    private fun observeTimer() {
        collectFlow(viewModel.estimatedMinutes) { mins ->
            binding.tvEta.text = if (mins > 0) "$mins min away" else "Arrived!"
        }
    }

    /**
     * Updates a single stepper step's visual state.
     * Active = filled circle + bold text. Inactive = outlined circle + grey text.
     */
    private fun updateStep(
        stepDot: View,
        stepNumber: android.widget.TextView,
        stepLabel: android.widget.TextView,
        isActive: Boolean,
        label: String
    ) {
        val context = requireContext()
        if (isActive) {
            stepDot.setBackgroundResource(com.fooddash.R.drawable.bg_step_active)
            stepLabel.setTextColor(context.getColor(com.fooddash.R.color.orange_primary))
            stepLabel.text = "✓ $label"
        } else {
            stepDot.setBackgroundResource(com.fooddash.R.drawable.bg_step_inactive)
            stepLabel.setTextColor(context.getColor(com.fooddash.R.color.text_secondary))
            stepLabel.text = label
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
