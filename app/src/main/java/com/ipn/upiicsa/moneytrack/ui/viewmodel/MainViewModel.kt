package com.ipn.upiicsa.moneytrack.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ipn.upiicsa.moneytrack.data.local.AppDatabase
import com.ipn.upiicsa.moneytrack.data.local.MovimientoEntity
import com.ipn.upiicsa.moneytrack.data.local.PreferenciasManager
import com.ipn.upiicsa.moneytrack.data.repository.MovimientoRepository
import com.ipn.upiicsa.moneytrack.utils.NotificacionUtils
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ResumenFinancieroUiState(
    val movimientos: List<MovimientoEntity> = emptyList(),
    val presupuestoMensual: Double = 5000.0,
    val totalIngresos: Double = 0.0,
    val totalGastos: Double = 0.0,
    val saldoDisponible: Double = 0.0,
    val porcentajePresupuesto: Float = 0f,
    val categoriaMayorGasto: String = "Sin gastos",
    val gastosPorCategoria: Map<String, Double> = emptyMap(),
    val pendientesSincronizar: Int = 0
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = MovimientoRepository(database.movimientoDao())
    private val prefs = PreferenciasManager(application)

    // Estado del formulario en ViewModel -> Sobrevive a rotación de pantalla (CP-04)
    private val _tituloInput = MutableStateFlow("")
    val tituloInput: StateFlow<String> = _tituloInput.asStateFlow()

    private val _montoInput = MutableStateFlow("")
    val montoInput: StateFlow<String> = _montoInput.asStateFlow()

    private val _tipoInput = MutableStateFlow("GASTO")
    val tipoInput: StateFlow<String> = _tipoInput.asStateFlow()

    private val _categoriaInput = MutableStateFlow("Alimentación")
    val categoriaInput: StateFlow<String> = _categoriaInput.asStateFlow()

    private val _rutaFotoInput = MutableStateFlow<String?>(null)
    val rutaFotoInput: StateFlow<String?> = _rutaFotoInput.asStateFlow()

    private val _errorValidacion = MutableStateFlow<String?>(null)
    val errorValidacion: StateFlow<String?> = _errorValidacion.asStateFlow()

    val uiState: StateFlow<ResumenFinancieroUiState> = combine(
        repository.todosLosMovimientos,
        prefs.presupuestoMensual
    ) { movimientos, presupuesto ->
        val ingresos = movimientos.filter { it.tipo == "INGRESO" }.sumOf { it.monto }
        val gastos = movimientos.filter { it.tipo == "GASTO" }.sumOf { it.monto }
        val saldo = ingresos - gastos
        val porcentaje = if (presupuesto > 0) (gastos / presupuesto).toFloat() else 0f

        val porCategoria = movimientos
            .filter { it.tipo == "GASTO" }
            .groupBy { it.categoria }
            .mapValues { entry -> entry.value.sumOf { it.monto } }

        val topCat = porCategoria.maxByOrNull { it.value }?.key ?: "Sin gastos"
        val pendientes = movimientos.count { !it.sincronizado }

        ResumenFinancieroUiState(
            movimientos = movimientos,
            presupuestoMensual = presupuesto,
            totalIngresos = ingresos,
            totalGastos = gastos,
            saldoDisponible = saldo,
            porcentajePresupuesto = porcentaje,
            categoriaMayorGasto = topCat,
            gastosPorCategoria = porCategoria,
            pendientesSincronizar = pendientes
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ResumenFinancieroUiState()
    )

    fun onTituloChange(nuevo: String) {
        _tituloInput.value = nuevo
        _errorValidacion.value = null
    }

    fun onMontoChange(nuevo: String) {
        _montoInput.value = nuevo
        _errorValidacion.value = null
    }

    fun onTipoChange(nuevo: String) {
        _tipoInput.value = nuevo
    }

    fun onCategoriaChange(nuevo: String) {
        _categoriaInput.value = nuevo
    }

    fun onFotoCapturada(ruta: String?) {
        _rutaFotoInput.value = ruta
    }

    fun actualizarPresupuesto(nuevoPresupuesto: Double) {
        if (nuevoPresupuesto > 0) {
            viewModelScope.launch {
                prefs.guardarPresupuesto(nuevoPresupuesto)
            }
        }
    }

    fun sincronizarAhora() {
        viewModelScope.launch {
            repository.sincronizarPendientes()
        }
    }

    fun eliminarMovimiento(movimiento: MovimientoEntity) {
        viewModelScope.launch {
            repository.eliminarMovimiento(movimiento)
        }
    }

    fun editarMovimiento(
        movimiento: MovimientoEntity,
        nuevoTitulo: String,
        nuevoMonto: Double,
        nuevaCategoria: String
    ) {
        viewModelScope.launch {
            val editado = movimiento.copy(
                titulo = nuevoTitulo.trim(),
                monto = nuevoMonto,
                categoria = nuevaCategoria
            )
            repository.actualizarMovimiento(editado)
        }
    }

    fun guardarMovimiento(onGuardadoExitoso: () -> Unit) {
        val titulo = _tituloInput.value.trim()
        val monto = _montoInput.value.toDoubleOrNull()

        // Validación estricta (CP-01)
        if (titulo.isEmpty()) {
            _errorValidacion.value = "Campo obligatorio: ingresa una descripción."
            return
        }
        if (monto == null || monto <= 0.0) {
            _errorValidacion.value = "Ingresa un monto válido mayor a $0."
            return
        }

        val nuevoMovimiento = MovimientoEntity(
            titulo = titulo,
            monto = monto,
            tipo = _tipoInput.value,
            categoria = if (_tipoInput.value == "INGRESO") "Ingreso" else _categoriaInput.value,
            rutaFotoLocal = _rutaFotoInput.value,
            sincronizado = false
        )

        viewModelScope.launch {
            repository.guardarMovimiento(nuevoMovimiento)

            // Verificar alerta de presupuesto si fue GASTO
            if (nuevoMovimiento.tipo == "GASTO") {
                val nuevoTotalGastos = uiState.value.totalGastos + monto
                val limite = uiState.value.presupuestoMensual
                val porcentajeInt = ((nuevoTotalGastos / limite) * 100).toInt()
                if (porcentajeInt >= 80) {
                    NotificacionUtils.enviarAlertaPresupuesto(
                        getApplication(),
                        porcentajeInt,
                        nuevoTotalGastos,
                        limite
                    )
                }
            }

            // Limpiar formulario tras guardar
            _tituloInput.value = ""
            _montoInput.value = ""
            _rutaFotoInput.value = null
            _errorValidacion.value = null
            onGuardadoExitoso()
        }
    }
}
