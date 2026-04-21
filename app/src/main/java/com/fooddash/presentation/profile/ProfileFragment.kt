package com.fooddash.presentation.profile

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.fooddash.R
import com.fooddash.common.collectFlow
import com.fooddash.databinding.FragmentProfileBinding
import com.fooddash.domain.repository.AuthRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Fragment for User Profile and Account management.
 */
@AndroidEntryPoint
class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    // Using repository directly for simple logout/login-check logic
    // In a more complex app, we'd use a ProfileViewModel
    @Inject lateinit var authRepository: AuthRepository

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentProfileBinding.bind(view)

        setupListeners()
        observeUserData()
    }

    private fun setupListeners() {
        binding.btnLogout.setOnClickListener {
            CoroutineScope(Dispatchers.Main).launch {
                authRepository.logout()
                // Redirect to Auth flow (assuming Login is in the nav_graph as starting or separate)
                findNavController().navigate(R.id.action_global_homeFragment) // Trigger session check
            }
        }

        binding.btnMyOrders.setOnClickListener {
            findNavController().navigate(R.id.orderHistoryFragment)
        }
    }

    private fun observeUserData() {
        collectFlow(authRepository.getCurrentUser()) { user ->
            user?.let {
                binding.tvUserName.text = it.name
                binding.tvUserEmail.text = it.email
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
