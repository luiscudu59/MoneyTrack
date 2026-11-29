package com.ipn.upiicsa.moneytrack.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "movimientos")
data class MovimientoEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val titulo: String,
    val monto: Double,
    val tipo: String, // "INGRESO" o "GASTO"
    val categoria: String,
    val fecha: Long = System.currentTimeMillis(),
    val rutaFotoLocal: String? = null,
    val urlFotoNube: String? = null,
    val sincronizado: Boolean = false
)
