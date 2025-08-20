package com.example.mantencionberries.ui.tecnico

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
import com.example.mantencionberries.databinding.FragmentTecnicoBinding
import com.example.mantencionberries.model.Usuario
import com.example.mantencionberries.ui.ViewModelFactory
import com.example.mantencionberries.ui.adapters.ReparacionAdapter

class TecnicoFragment : Fragment() {

    private var _binding: FragmentTecnicoBinding? = null
    private val binding get() = _binding!!

    private lateinit var tecnicoViewModel: TecnicoViewModel
    private lateinit var reparacionAdapter: ReparacionAdapter

    private val args: TecnicoFragmentArgs by navArgs()
    private lateinit var tecnicoActual: Usuario

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTecnicoBinding.inflate(inflater, container, false)
        tecnicoActual = args.tecnicoActual // Obtener el usuario de los argumentos
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val factory = ViewModelFactory(tecnicoActual)
        tecnicoViewModel = ViewModelProvider(this, factory).get(TecnicoViewModel::class.java)

        setupUI()
        setupRecyclerView()
        observeViewModel()
    }

    private fun setupUI() {
        binding.textViewBienvenidoTecnico.text = "Bienvenido, ${tecnicoActual.nombre}"
    }

    private fun setupRecyclerView() {
        reparacionAdapter = ReparacionAdapter { reparacion ->
            // Al hacer clic, navegar a una pantalla de detalle donde el técnico puede actuar
            // val action = TecnicoFragmentDirections.actionTecnicoFragmentToDetalleReparacionTecnicoFragment(reparacion.id, tecnicoActual)
            // findNavController().navigate(action)
            Toast.makeText(requireContext(), "Técnico: Reparación ID ${reparacion.id} clicada. Estado: ${reparacion.estadoreparacion}", Toast.LENGTH_LONG).show()
            // Aquí iría la lógica para decidir si navegar a "Iniciar Reparación" o "Finalizar Reparacion"
        }
        binding.recyclerViewSolicitudesTecnico.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = reparacionAdapter
        }
    }

    private fun observeViewModel() {
        tecnicoViewModel.solicitudesTecnico.observe(viewLifecycleOwner) { solicitudes ->
            if (solicitudes.isNullOrEmpty()) {
                binding.recyclerViewSolicitudesTecnico.visibility = View.GONE
                binding.textViewNoSolicitudesTecnico.visibility = View.VISIBLE
            } else {
                binding.recyclerViewSolicitudesTecnico.visibility = View.VISIBLE
                binding.textViewNoSolicitudesTecnico.visibility = View.GONE
                reparacionAdapter.submitList(solicitudes)
            }
        }

        tecnicoViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBarTecnico.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        tecnicoViewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            errorMsg?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                tecnicoViewModel.errorMostrado()
            }
        }

        tecnicoViewModel.operacionReparacionResult.observe(viewLifecycleOwner) { result ->
            // Este observador sería más relevante en la pantalla de detalle/acción de reparación.
            result?.let {
                when (it) {
                    is OperacionReparacionResult.Success -> {
                        Toast.makeText(requireContext(), it.message, Toast.LENGTH_LONG).show()
                        // Podrías recargar la lista si la operación fue exitosa desde aquí
                        // tecnicoViewModel.cargarSolicitudesParaTecnico()
                    }
                    is OperacionReparacionResult.Error -> {
                        Toast.makeText(requireContext(), "Error operación: ${it.message}", Toast.LENGTH_LONG).show()
                    }
                }
                tecnicoViewModel.operacionResultadoMostrado()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
