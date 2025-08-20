package com.example.mantencionberries.ui.login 

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mantencionberries.model.Usuario
import com.example.mantencionberries.repository.AppRepository
import kotlinx.coroutines.launch

class LoginViewModel(private val appRepository: AppRepository) : ViewModel() {

    
    private val _loginResult = MutableLiveData<LoginResult>()
    val loginResult: LiveData<LoginResult> = _loginResult

    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun login(user: String, pass: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val usuario = appRepository.loginUsuario(user, pass)
                if (usuario != null) {
                    _loginResult.postValue(LoginResult.Success(usuario))
                } else {
                    _loginResult.postValue(LoginResult.Error("Usuario o contraseña incorrectos."))
                }
            } catch (e: Exception) {
                
                _loginResult.postValue(LoginResult.Error("Error de conexión: ${e.message}"))
                e.printStackTrace()
            } finally {
                _isLoading.postValue(false)
            }
        }
    }
}


sealed class LoginResult {
    data class Success(val usuario: Usuario) : LoginResult()
    data class Error(val message: String) : LoginResult()
}
