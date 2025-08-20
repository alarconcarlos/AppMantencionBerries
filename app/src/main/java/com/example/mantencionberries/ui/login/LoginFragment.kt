package com.example.mantencionberries.ui.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController // Para Jetpack Navigation
import com.example.mantencionberries.R
import com.example.mantencionberries.databinding.FragmentLoginBinding // Importa el ViewBinding generado
import com.example.mantencionberries.model.Usuario
import com.example.mantencionberries.ui.ViewModelFactory

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!! // This property is only valid between onCreateView and onDestroyView.

    private lateinit var loginViewModel: LoginViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inicializa ViewModel usando la Factory sin usuario (para LoginViewModel no se necesita)
        val factory = ViewModelFactory() // LoginViewModel no necesita 'usuarioActual'
        loginViewModel = ViewModelProvider(this, factory).get(LoginViewModel::class.java)

        binding.buttonLogin.setOnClickListener {
            val user = binding.editTextUser.text.toString().trim()
            val pass = binding.editTextPassword.text.toString().trim()

            if (user.isNotEmpty() && pass.isNotEmpty()) {
                loginViewModel.login(user, pass)
            } else {
                Toast.makeText(requireContext(), "Por favor, ingrese usuario y contraseña", Toast.LENGTH_SHORT).show()
            }
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        loginViewModel.loginResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is LoginResult.Success -> {
                    Toast.makeText(requireContext(), "Login exitoso: ${result.usuario.nombre}", Toast.LENGTH_LONG).show()
                    navigateToRoleScreen(result.usuario)
                }
                is LoginResult.Error -> {
                    Toast.makeText(requireContext(), "Error: ${result.message}", Toast.LENGTH_LONG).show()
                }
            }
        }

        loginViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBarLogin.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.buttonLogin.isEnabled = !isLoading
            binding.editTextUser.isEnabled = !isLoading
            binding.editTextPassword.isEnabled = !isLoading
        }
    }

    private fun navigateToRoleScreen(usuario: Usuario) {
        when (usuario.tipousuario) {
            1 -> { // Supervisor
                // Uso de Safe Args para la navegación
                val action = LoginFragmentDirections.actionLoginFragmentToSupervisorFragment(usuario)
                findNavController().navigate(action)
            }
            2 -> { // Tecnico
                // Uso de Safe Args para la navegación
                val action = LoginFragmentDirections.actionLoginFragmentToTecnicoFragment(usuario)
                findNavController().navigate(action)
            }
            else -> {
                Toast.makeText(requireContext(), "Tipo de usuario desconocido", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null // Limpiar la referencia al binding para evitar memory leaks
    }
}
