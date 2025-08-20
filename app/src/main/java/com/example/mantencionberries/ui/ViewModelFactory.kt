package com.example.mantencionberries.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.mantencionberries.dao.EncPlanillaDAO
import com.example.mantencionberries.dao.EquipoDAO
import com.example.mantencionberries.dao.FallaDAO
import com.example.mantencionberries.dao.ReparacionDAO
import com.example.mantencionberries.dao.UsuarioDAO
import com.example.mantencionberries.model.Usuario
import com.example.mantencionberries.repository.AppRepository
import com.example.mantencionberries.ui.login.LoginViewModel
import com.example.mantencionberries.ui.supervisor.SupervisorViewModel
import com.example.mantencionberries.ui.tecnico.TecnicoViewModel

@Suppress("UNCHECKED_CAST")
class ViewModelFactory(private val usuarioActual: Usuario? = null) : ViewModelProvider.Factory {

    
    
    private val usuarioDAO by lazy { UsuarioDAO() }
    private val reparacionDAO by lazy { ReparacionDAO() }
    private val equipoDAO by lazy { EquipoDAO() }
    private val fallaDAO by lazy { FallaDAO() }
    private val encPlanillaDAO by lazy { EncPlanillaDAO() }

    
    private val appRepository by lazy {
        AppRepository(usuarioDAO, reparacionDAO, equipoDAO, fallaDAO, encPlanillaDAO)
    }

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(LoginViewModel::class.java) -> {
                
                LoginViewModel(appRepository) as T
            }
            modelClass.isAssignableFrom(SupervisorViewModel::class.java) -> {
                if (usuarioActual != null && usuarioActual.tipousuario == 1) {
                    
                    SupervisorViewModel(usuarioActual) as T
                } else {
                    
                    
                    
                    throw IllegalArgumentException("Se requiere un usuario Supervisor válido para SupervisorViewModel.")
                }
            }
            modelClass.isAssignableFrom(TecnicoViewModel::class.java) -> {
                if (usuarioActual != null && usuarioActual.tipousuario == 2) {
                    
                    TecnicoViewModel(usuarioActual) as T
                } else {
                    throw IllegalArgumentException("Se requiere un usuario Técnico válido para TecnicoViewModel.")
                }
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
