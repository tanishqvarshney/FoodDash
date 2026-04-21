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
import com.fooddash.databinding.FragmentRegisterBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * Fragment for User Registration.
 */
@AndroidEntryPoint
class RegisterFragment : Fragment(R.layout.fragment_register) {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentRegisterBinding.bind(view)

        setupListeners()
        observeState()
    }

    private fun setupListeners() {
        binding.btnSignup.setOnClickListener {
            val name = binding.tilFullName.editText?.text.toString()
            val email = binding.tilEmail.editText?.text.toString()
            val password = binding.tilPassword.editText?.text.toString()
            viewModel.signup(name, email, password)
        }

        binding.tvLoginAction.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun observeState() {
        collectFlow(viewModel.authState) { state ->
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
