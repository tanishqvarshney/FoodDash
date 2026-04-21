package com.fooddash.presentation.auth

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.fooddash.R
import com.fooddash.common.UiState
import com.fooddash.common.collectFlow
import com.fooddash.common.showIf
import com.fooddash.databinding.FragmentLoginBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * Fragment for User Login.
 */
@AndroidEntryPoint
class LoginFragment : Fragment(R.layout.fragment_login) {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentLoginBinding.bind(view)

        setupListeners()
        observeState()
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            val email = binding.tilEmail.editText?.text.toString()
            val password = binding.tilPassword.editText?.text.toString()
            viewModel.login(email, password)
        }

        binding.tvRegisterAction.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }
    }

    private fun observeState() {
        collectFlow(viewModel.authState) { state ->
            binding.progressBar.showIf(state is UiState.Loading)
            binding.btnLogin.isEnabled = state !is UiState.Loading
            
            if (state is UiState.Error) {
                Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
            }
        }

        collectFlow(viewModel.navigateToHome) {
            findNavController().navigate(R.id.action_global_homeFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
