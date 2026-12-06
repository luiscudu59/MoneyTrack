package com.ipn.upiicsa.moneytrack.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ipn.upiicsa.moneytrack.data.local.MovimientoEntity
import com.ipn.upiicsa.moneytrack.ui.components.GraficaCategoriasCard
import com.ipn.upiicsa.moneytrack.ui.components.SaludFinancieraCard
import com.ipn.upiicsa.moneytrack.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigateToAdd: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var mostrarDialogoPresupuesto by remember { mutableStateOf(false) }
    var nuevoPresupuestoTexto by remember { mutableStateOf("") }

    var filtroPeriodo by remember { mutableStateOf("MES") } // "SEMANA", "MES", "TODO"
    var movimientoAEditar by remember { mutableStateOf<MovimientoEntity?>(null) }

    val ahora = System.currentTimeMillis()
    val unDiaMs = 24L * 60 * 60 * 1000

    val movimientosFiltrados = remember(state.movimientos, filtroPeriodo) {
        state.movimientos.filter { mov ->
            when (filtroPeriodo) {
                "SEMANA" -> (ahora - mov.fecha) <= 7 * unDiaMs
                "MES" -> (ahora - mov.fecha) <= 30 * unDiaMs
                else -> true
            }
        }
    }

    val ingresosFiltrados = movimientosFiltrados.filter { it.tipo == "INGRESO" }.sumOf { it.monto }
    val gastosFiltrados = movimientosFiltrados.filter { it.tipo == "GASTO" }.sumOf { it.monto }
    val saldoFiltrado = ingresosFiltrados - gastosFiltrados
    val porcentajeFiltrado = if (state.presupuestoMensual > 0) {
        (gastosFiltrados / state.presupuestoMensual).toFloat()
    } else 0f

    val gastosPorCategoriaFiltrados = movimientosFiltrados
        .filter { it.tipo == "GASTO" }
        .groupBy { it.categoria }
        .mapValues { entry -> entry.value.sumOf { it.monto } }

    val mayorGastoFiltrado = gastosPorCategoriaFiltrados.maxByOrNull { it.value }?.key ?: "Sin gastos"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("MoneyTrack", fontWeight = FontWeight.Bold)
                        Text(
                            text = if (state.pendientesSincronizar == 0)
                                "Nube sincronizada"
                            else
                                "${state.pendientesSincronizar} pendiente(s) offline",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.pendientesSincronizar == 0) Color(0xFF2E7D32) else Color(0xFFE65100)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.sincronizarAhora() }) {
                        Icon(Icons.Default.Sync, contentDescription = "Sincronizar con nube")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToAdd) {
                Icon(Icons.Default.Add, contentDescription = "Registrar movimiento")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                // Panel Principal: Saldo Disponible, Ingresos y Gastos del periodo
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Saldo Disponible", style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = "$${String.format("%.2f", saldoFiltrado)}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Ingresos: +$${String.format("%.2f", ingresosFiltrados)}", color = Color(0xFF1B5E20))
                            Text("Gastos: -$${String.format("%.2f", gastosFiltrados)}", color = Color(0xFFB71C1C))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Mayor gasto: $mayorGastoFiltrado",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            item {
                SaludFinancieraCard(
                    gastado = gastosFiltrados,
                    presupuesto = state.presupuestoMensual,
                    porcentaje = porcentajeFiltrado,
                    onEditarPresupuesto = {
                        nuevoPresupuestoTexto = state.presupuestoMensual.toString()
                        mostrarDialogoPresupuesto = true
                    }
                )
            }

            item {
                GraficaCategoriasCard(gastosPorCategoria = gastosPorCategoriaFiltrados)
            }

            item {
                Column {
                    Text(
                        text = "Historial de Movimientos",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "SEMANA" to "Esta semana",
                            "MES" to "Este mes",
                            "TODO" to "Todos"
                        ).forEach { (clave, etiqueta) ->
                            FilterChip(
                                selected = filtroPeriodo == clave,
                                onClick = { filtroPeriodo = clave },
                                label = { Text(etiqueta) }
                            )
                        }
                    }
                }
            }

            items(movimientosFiltrados, key = { it.id }) { mov ->
                MovimientoItemCard(
                    mov = mov,
                    onEditar = { movimientoAEditar = mov },
                    onEliminar = { viewModel.eliminarMovimiento(mov) }
                )
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }

    if (mostrarDialogoPresupuesto) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoPresupuesto = false },
            title = { Text("Presupuesto Mensual") },
            text = {
                OutlinedTextField(
                    value = nuevoPresupuestoTexto,
                    onValueChange = { nuevoPresupuestoTexto = it },
                    label = { Text("Monto límite ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    nuevoPresupuestoTexto.toDoubleOrNull()?.let { viewModel.actualizarPresupuesto(it) }
                    mostrarDialogoPresupuesto = false
                }) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoPresupuesto = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    movimientoAEditar?.let { mov ->
        var tituloEditado by remember { mutableStateOf(mov.titulo) }
        var montoEditado by remember { mutableStateOf(mov.monto.toString()) }
        var categoriaEditada by remember { mutableStateOf(mov.categoria) }
        val categorias = listOf("Alimentación", "Transporte", "Entretenimiento", "Servicios", "Otros")

        AlertDialog(
            onDismissRequest = { movimientoAEditar = null },
            title = { Text("Editar Movimiento") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = tituloEditado,
                        onValueChange = { tituloEditado = it },
                        label = { Text("Descripción") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = montoEditado,
                        onValueChange = { montoEditado = it },
                        label = { Text("Monto ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (mov.tipo == "GASTO") {
                        Text("Categoría:", style = MaterialTheme.typography.labelMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            categorias.take(3).forEach { cat ->
                                FilterChip(
                                    selected = categoriaEditada == cat,
                                    onClick = { categoriaEditada = cat },
                                    label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            categorias.drop(3).forEach { cat ->
                                FilterChip(
                                    selected = categoriaEditada == cat,
                                    onClick = { categoriaEditada = cat },
                                    label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val montoDouble = montoEditado.toDoubleOrNull()
                    if (tituloEditado.isNotBlank() && montoDouble != null && montoDouble > 0.0) {
                        viewModel.editarMovimiento(
                            movimiento = mov,
                            nuevoTitulo = tituloEditado,
                            nuevoMonto = montoDouble,
                            nuevaCategoria = if (mov.tipo == "INGRESO") "Ingreso" else categoriaEditada
                        )
                        movimientoAEditar = null
                    }
                }) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { movimientoAEditar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun MovimientoItemCard(
    mov: MovimientoEntity,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    val esIngreso = mov.tipo == "INGRESO"
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEditar() },
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(mov.titulo, fontWeight = FontWeight.Bold)
                    if (!mov.rutaFotoLocal.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            Icons.Default.Receipt,
                            contentDescription = "Tiene ticket",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Text(
                    text = mov.categoria,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${if (esIngreso) "+" else "-"}$${String.format("%.2f", mov.monto)}",
                    fontWeight = FontWeight.Bold,
                    color = if (esIngreso) Color(0xFF2E7D32) else Color(0xFFC62828)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = if (mov.sincronizado) Icons.Default.CloudDone else Icons.Default.CloudOff,
                    contentDescription = if (mov.sincronizado) "Sincronizado" else "Pendiente",
                    tint = if (mov.sincronizado) Color(0xFF2E7D32) else Color(0xFFE65100),
                    modifier = Modifier.size(18.dp)
                )
                IconButton(
                    onClick = onEliminar,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar movimiento",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}