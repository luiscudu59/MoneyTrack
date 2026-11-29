package com.ipn.upiicsa.moneytrack.data.repository

import android.net.Uri
import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.ipn.upiicsa.moneytrack.data.local.MovimientoDao
import com.ipn.upiicsa.moneytrack.data.local.MovimientoEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import java.io.File

class MovimientoRepository(private val dao: MovimientoDao) {

    val todosLosMovimientos: Flow<List<MovimientoEntity>> = dao.obtenerTodos()

    suspend fun guardarMovimiento(movimiento: MovimientoEntity) {
        // 1. Guarda inmediatamente en SQLite (Room) -> Resiliencia total en Modo Avión
        dao.insertar(movimiento)
        Log.d("MoneyTrackSync", "Guardado local en Room: ${movimiento.titulo} ($${movimiento.monto})")

        // 2. Intenta sincronizar con la nube
        sincronizarUno(movimiento)
    }

    suspend fun actualizarMovimiento(movimiento: MovimientoEntity) {
        val actualizado = movimiento.copy(sincronizado = false)
        dao.actualizarMovimiento(actualizado)
        sincronizarPendientes()
    }

    suspend fun eliminarMovimiento(movimiento: MovimientoEntity) {
        dao.eliminarMovimiento(movimiento)
        try {
            FirebaseFirestore.getInstance()
                .collection("movimientos")
                .document(movimiento.id)
                .delete()
                .await()
            Log.d("MoneyTrackSync", "Eliminado en Firebase: ${movimiento.id}")
        } catch (e: Exception) {
            Log.w("MoneyTrackSync", "Eliminado localmente; pendiente en nube")
        }
    }

    suspend fun sincronizarPendientes() {
        val pendientes = dao.obtenerNoSincronizados()
        Log.d("MoneyTrackSync", "Sincronizando cola pendiente: ${pendientes.size} registros")
        for (item in pendientes) {
            sincronizarUno(item)
        }
    }

    private suspend fun sincronizarUno(movimiento: MovimientoEntity) {
        try {
            val firestore = FirebaseFirestore.getInstance()
            var urlNube: String? = movimiento.urlFotoNube

            if (!movimiento.rutaFotoLocal.isNullOrEmpty() && urlNube == null) {
                try {
                    val storage = FirebaseStorage.getInstance()
                    val archivo = File(movimiento.rutaFotoLocal)
                    if (archivo.exists()) {
                        val ref = storage.reference.child("tickets/${movimiento.id}.jpg")
                        ref.putFile(Uri.fromFile(archivo)).await()
                        urlNube = ref.downloadUrl.await().toString()
                    }
                } catch (e: Exception) {
                    Log.w("MoneyTrackSync", "Storage no disponible, guardando solo datos en Firestore")
                }
            }

            val datosNube = hashMapOf(
                "id" to movimiento.id,
                "titulo" to movimiento.titulo,
                "monto" to movimiento.monto,
                "tipo" to movimiento.tipo,
                "categoria" to movimiento.categoria,
                "fecha" to movimiento.fecha,
                "urlFotoNube" to urlNube
            )

            firestore.collection("movimientos")
                .document(movimiento.id)
                .set(datosNube)
                .await()

            dao.marcarComoSincronizado(movimiento.id, urlNube)
            Log.d("MoneyTrackSync", "Sincronizado en Firebase: ${movimiento.id}")
        } catch (e: Exception) {
            // Sin internet o sin google-services.json: se conserva en Room con sincronizado = false
            Log.w("MoneyTrackSync", "Pendiente de red (Offline): ${e.message}")
        }
    }
}