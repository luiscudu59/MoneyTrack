package com.ipn.upiicsa.moneytrack.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MovimientoDao {

    @Query("SELECT * FROM movimientos ORDER BY fecha DESC")
    fun obtenerTodos(): Flow<List<MovimientoEntity>>

    @Query("SELECT * FROM movimientos WHERE sincronizado = 0")
    suspend fun obtenerNoSincronizados(): List<MovimientoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(movimiento: MovimientoEntity)

    @Query("UPDATE movimientos SET sincronizado = 1, urlFotoNube = :urlNube WHERE id = :id")
    suspend fun marcarComoSincronizado(id: String, urlNube: String?)

    @Delete
    suspend fun eliminar(movimiento: MovimientoEntity)
    @Update
    suspend fun actualizarMovimiento(movimiento: MovimientoEntity)

    @Delete
    suspend fun eliminarMovimiento(movimiento: MovimientoEntity)
}
