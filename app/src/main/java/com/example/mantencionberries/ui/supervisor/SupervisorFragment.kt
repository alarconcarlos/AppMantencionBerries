package com.example.mantencionberries.ui.supervisor

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs 
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mantencionberries.R 
import com.example.mantencionberries.databinding.FragmentSupervisorBinding
import com.example.mantencionberries.model.Usuario
import com.example.mantencionberries.ui.ViewModelFactory
import com.example.mantencionberries.ui.adapters.ReparacionAdapter

class SupervisorFragment : Fragment() {

    private var _binding: FragmentSupervisorBinding? = null
    private val binding get() = _binding!!

    private lateinit var supervisorViewModel: SupervisorViewModel
    private lateinit var reparacionAdapter: ReparacionAdapter

    
    private val args: SupervisorFragmentArgs by navArgs()
    private lateinit var supervisorActual: Usuario

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSupervisorBinding.inflate(inflater, container, false)
        supervisorActual = args.supervisorActual 
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        
        val factory = ViewModelFactory(supervisorActual)
        supervisorViewModel = ViewModelProvider(this, factory).get(SupervisorViewModel::class.java)

        setupUI()
        setupRecyclerView()
        observeViewModel()

        
        
    }

    private fun setupUI() {
        binding.textViewBienvenidoSupervisor.text = "Bienvenido, ${supervisorActual.nombre}"

        binding.buttonCrearSolicitud.setOnClickListener {
            
            
            
            
            
            Toast.makeText(requireContext(), "TODO: Abrir pantalla/dialog para crear solicitud", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupRecyclerView() {
        reparacionAdapter = ReparacionAdapter { reparacion ->
            
            
            
            Toast.makeText(requireContext(), "Reparación ID: ${reparacion.id} clicada", Toast.LENGTH_SHORT).show()
        }
        binding.recyclerViewSolicitudesSupervisor.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = reparacionAdapter
        }
    }

    private fun observeViewModel() {
        supervisorViewModel.solicitudesEnProceso.observe(viewLifecycleOwner) { solicitudes ->
            if (solicitudes.isNullOrEmpty()) {
                binding.recyclerViewSolicitudesSupervisor.visibility = View.GONE
                binding.textViewNoSolicitudesSupervisor.visibility = View.VISIBLE
            } else {
                binding.recyclerViewSolicitudesSupervisor.visibility = View.VISIBLE
                binding.textViewNoSolicitudesSupervisor.visibility = View.GONE
                reparacionAdapter.submitList(solicitudes)
            }
        }

        supervisorViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBarSupervisor.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        supervisorViewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            errorMsg?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                supervisorViewModel.errorMostrado() 
            }
        }

        supervisorViewModel.creacionSolicitudResult.observe(viewLifecycleOwner) { result ->
            
            
            
            result?.let {
                when (it) {
                    is CreacionSolicitudResult.Success -> {
                        Toast.makeText(requireContext(), it.message, Toast.LENGTH_LONG).show()
                    }
                    is CreacionSolicitudResult.Error -> {
                        Toast.makeText(requireContext(), "Error creación: ${it.message}", Toast.LENGTH_LONG).show()
                    }
                }
                supervisorViewModel.creacionResultadoMostrado()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
