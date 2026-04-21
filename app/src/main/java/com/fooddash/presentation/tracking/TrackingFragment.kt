package com.fooddash.presentation.tracking

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.fooddash.R
import com.fooddash.common.collectFlow
import com.fooddash.databinding.FragmentTrackingBinding
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import dagger.hilt.android.AndroidEntryPoint

/**
 * TrackingFragment — displays the live order status stepper UI and Map.
 *
 * Integrated with Google Maps for a real tracking experience.
 */
@AndroidEntryPoint
class TrackingFragment : Fragment(R.layout.fragment_tracking), OnMapReadyCallback {

    private var _binding: FragmentTrackingBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TrackingViewModel by viewModels()
    private var googleMap: GoogleMap? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentTrackingBinding.bind(view)

        // Initialize MapView
        binding.mapView.onCreate(savedInstanceState)
        binding.mapView.getMapAsync(this)

        observeOrderStatus()
        observeTimer()
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        
        // Mock delivery location (Noida Example)
        val deliveryLoc = LatLng(28.6273, 77.3725)
        map.addMarker(MarkerOptions().position(deliveryLoc).title("Delivery Partner"))
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(deliveryLoc, 15f))
    }

    private fun observeOrderStatus() {
        collectFlow(viewModel.currentStatus) { status ->
            binding.tvCurrentStatusLabel.text = status.label
            binding.tvCurrentStatusDesc.text  = status.description

            val stepOrdinal = status.ordinal

            updateStep(binding.viewStep1, binding.tvStep1, binding.tvStep1Label,
                       stepOrdinal >= OrderStatus.PLACED.ordinal, "Placed")
            updateStep(binding.viewStep2, binding.tvStep2, binding.tvStep2Label,
                       stepOrdinal >= OrderStatus.CONFIRMED.ordinal, "Confirmed")
            updateStep(binding.viewStep3, binding.tvStep3, binding.tvStep3Label,
                       stepOrdinal >= OrderStatus.OUT_FOR_DELIVERY.ordinal, "Out for Delivery")
            updateStep(binding.viewStep4, binding.tvStep4, binding.tvStep4Label,
                       stepOrdinal >= OrderStatus.DELIVERED.ordinal, "Delivered")

            if (status == OrderStatus.DELIVERED) {
                binding.layoutDelivered.visibility = View.VISIBLE
            }
        }
    }

    private fun observeTimer() {
        collectFlow(viewModel.estimatedMinutes) { mins ->
            binding.tvEta.text = if (mins > 0) "$mins min away" else "Arrived!"
        }
    }

    private fun updateStep(
        stepDot: View,
        stepNumber: android.widget.TextView,
        stepLabel: android.widget.TextView,
        isActive: Boolean,
        label: String
    ) {
        val context = requireContext()
        if (isActive) {
            stepDot.setBackgroundResource(R.drawable.bg_step_active)
            stepLabel.setTextColor(context.getColor(R.color.orange_primary))
            stepLabel.text = "✓ $label"
        } else {
            stepDot.setBackgroundResource(R.drawable.bg_step_inactive)
            stepLabel.setTextColor(context.getColor(R.color.text_secondary))
            stepLabel.text = label
        }
    }

    // Lifecycle requirements for MapView
    override fun onResume() {
        super.onResume()
        binding.mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        binding.mapView.onPause()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.mapView.onDestroy()
        _binding = null
    }

    override fun onLowMemory() {
        super.onLowMemory()
        binding.mapView.onLowMemory()
    }
}
