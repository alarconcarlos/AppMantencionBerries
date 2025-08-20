package com.example.mantencionberries.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.sql.Date 
import java.sql.Time 
import java.sql.Timestamp 

@Parcelize
data class Reparacion(
    val id: Long? = null,
    val idsupervisor: Int?,
    val nombresupervisor: String?,
    val idproceso: Int?,
    val tipoproceso: String?,
    val sala: String?,
    val detencionproceso: Int?, 
    val descripcionfalla: String?,
    val fechasolicitud: Date?,
    val horasolicitud: Time?,
    var estadoreparacion: Int?, 
    val codigoequipo: Int?,
    val nombreequipo: String?,
    val comentarioinicialreparacion: String?,

    
    var idtecnico: Int? = null,
    var nombretecnico: String? = null,
    var fechainicioreparacion: Timestamp? = null, 
    var codigofalla: Int? = null,
    var nombrefalla: String? = null,
    var horainicioreparacion: Time? = null, 
    var fechafinreparacion: Timestamp? = null, 
    var horafinreparacion: Time? = null, 
    
    var comentariofinalreparacion: String? = null,
    var tiemporespuesta: String? = null,
    var tiemporeparacion: String? = null
) : Parcelable
