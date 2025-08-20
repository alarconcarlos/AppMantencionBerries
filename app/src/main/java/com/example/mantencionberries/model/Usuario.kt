package com.example.mantencionberries.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize 

@Parcelize 
data class Usuario(
    val id: Int,
    val nombre: String?, 
    val user: String?,
    
    val tipousuario: Int? 
) : Parcelable 
