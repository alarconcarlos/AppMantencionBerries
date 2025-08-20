package com.example.mantencionberries.ui.supervisor

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.mantencionberries.R
import com.example.mantencionberries.databinding.FragmentCrearSolicitudBinding 
import com.example.mantencionberries.model.Reparacion
import com.example.mantencionberries.model.Usuario 
import com.example.mantencionberries.ui.ViewModelFactory
import java.sql.Date
import java.sql.Time
import java.util.Calendar

class CrearSolicitudFragment : Fragment() {
    private var _binding: FragmentCrearSolicitudBinding? = null
    private val binding get() = _binding!!
    private lateinit var supervisorViewModel: SupervisorViewModel
    private var supervisorActual: Usuario? = null 

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCrearSolicitudBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val factory = ViewModelFactory(usuarioActual = supervisorActual) 
        
        supervisorViewModel = ViewModelProvider(this, factory).get(SupervisorViewModel::class.java)


        setupListeners()
        setupObservers()

        
        supervisorViewModel.cargarCodigosDeEquipos()
    }

    private fun setupListeners() {
        binding.etIdProceso.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val idProceso = s?.toString()?.toIntOrNull()
                if (idProceso != null) {
                    supervisorViewModel.buscarInfoPlanilla(idProceso)
                } else {
                    binding.tvTipoProceso.text = ""
                    binding.tvSala.text = ""
                }
            }
        })

        binding.actvCodigoEquipo.setOnItemClickListener { parent, _, position, _ ->
            val selectedCodigo = parent.getItemAtPosition(position) as String
            supervisorViewModel.seleccionarEquipoPorCodigo(selectedCodigo)
        }
        
        
        

        binding.btnCrearSolicitud.setOnClickListener {
            crearSolicitud()
        }
    }

    private fun setupObservers() {
        supervisorViewModel.infoPlanilla.observe(viewLifecycleOwner) { planilla ->
            if (planilla != null) {
                binding.tvTipoProceso.text = planilla.nom_tipo_proceso 
                binding.tvSala.text = planilla.nom_sala             
            } else {
                binding.tvTipoProceso.text = "No encontrado"
                binding.tvSala.text = "No encontrado"
            }
        }

        supervisorViewModel.codigosEquipos.observe(viewLifecycleOwner) { codigos ->
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, codigos)
            binding.actvCodigoEquipo.setAdapter(adapter)
        }

        supervisorViewModel.equipoSeleccionado.observe(viewLifecycleOwner) { equipo ->
            if (equipo != null) {
                binding.tvNombreEquipo.text = equipo.nombreequipo 
            } else {
                binding.tvNombreEquipo.text = "No encontrado"
            }
        }

        supervisorViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            
            binding.progressBarCrearSolicitud.isVisible = isLoading
            binding.btnCrearSolicitud.isEnabled = !isLoading
        }

        supervisorViewModel.creacionSolicitudResult.observe(viewLifecycleOwner) { result ->
            result?.let {
                binding.progressBarCrearSolicitud.isVisible = false 
                when (it) {
                    is CreacionSolicitudResult.Success -> {
                        Toast.makeText(context, it.message, Toast.LENGTH_LONG).show()
                        supervisorViewModel.creacionResultadoMostrado() 
                        findNavController().popBackStack() 
                    }
                    is CreacionSolicitudResult.Error -> {
                        Toast.makeText(context, "Error: ${it.message}", Toast.LENGTH_LONG).show()
                        supervisorViewModel.creacionResultadoMostrado() 
                    }
                }
            }
        }

        supervisorViewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(context, "Error general: $it", Toast.LENGTH_LONG).show()
                supervisorViewModel.errorMostrado() 
            }
        }
    }

    private fun crearSolicitud() {
        val idProceso = binding.etIdProceso.text.toString().toIntOrNull()
        val tipoProceso = binding.tvTipoProceso.text.toString() 
        val sala = binding.tvSala.text.toString()             
        val codigoEquipo = binding.actvCodigoEquipo.text.toString().toIntOrNull() 
        val nombreEquipo = binding.tvNombreEquipo.text.toString() 
        val detencionProceso = if (binding.switchDetencionProceso.isChecked) 1 else 0
        val descripcionFalla = binding.etDescripcionFalla.text.toString()

        
        if (idProceso == null) {
            binding.tilIdProceso.error = "ID de proceso requerido"
            return
        } else {
            binding.tilIdProceso.error = null
        }
        if (tipoProceso.isBlank() || tipoProceso == "No encontrado") {
            Toast.makeText(context, "Información de proceso no válida", Toast.LENGTH_SHORT).show()
            return
        }
        if (codigoEquipo == null) { 
            binding.tilCodigoEquipo.error = "Código de equipo requerido"
            return
        } else {
            binding.tilCodigoEquipo.error = null
        }
        if (nombreEquipo.isBlank() || nombreEquipo == "No encontrado") {
            Toast.makeText(context, "Información de equipo no válida", Toast.LENGTH_SHORT).show()
            return
        }
        if (descripcionFalla.isBlank()) {
            binding.tilDescripcionFalla.error = "Descripción de falla requerida"
            return
        } else {
            binding.tilDescripcionFalla.error = null
        }


        
        val supervisorLogueado = supervisorViewModel.getSupervisor() 
        if (supervisorLogueado == null) {
            Toast.makeText(context, "Error: No se pudo identificar al supervisor.", Toast.LENGTH_LONG).show()
            return
        }

        val calendar = Calendar.getInstance()
        val nuevaReparacion = Reparacion(
            idsupervisor = supervisorLogueado.id,
            nombresupervisor = supervisorLogueado.nombre,
            idproceso = idProceso,
            tipoproceso = tipoProceso,
            sala = sala,
            detencionproceso = detencionProceso,
            descripcionfalla = descripcionFalla,
            fechasolicitud = Date(calendar.timeInMillis),
            horasolicitud = Time(calendar.timeInMillis),
            estadoreparacion = 1, 
            codigoequipo = codigoEquipo,
            nombreequipo = nombreEquipo,
            
            comentarioinicialreparacion = null 
        )

        supervisorViewModel.crearNuevaSolicitud(nuevaReparacion)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
