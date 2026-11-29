package com.ipn.upiicsa.moneytrack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
                // Panel Principal: Saldo Disponible, Ingresos y Gastos
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Saldo Disponible", style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = "$${String.format("%.2f", state.saldoDisponible)}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Ingresos: +$${String.format("%.2f", state.totalIngresos)}", color = Color(0xFF1B5E20))
                            Text("Gastos: -$${String.format("%.2f", state.totalGastos)}", color = Color(0xFFB71C1C))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Mayor gasto: ${state.categoriaMayorGasto}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            item {
                SaludFinancieraCard(
                    gastado = state.totalGastos,
                    presupuesto = state.presupuestoMensual,
                    porcentaje = state.porcentajePresupuesto,
                    onEditarPresupuesto = {
                        nuevoPresupuestoTexto = state.presupuestoMensual.toString()
                        mostrarDialogoPresupuesto = true
                    }
                )
            }

            item {
                GraficaCategoriasCard(gastosPorCategoria = state.gastosPorCategoria)
            }

            item {
                Text(
                    text = "Historial de Movimientos",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(state.movimientos) { mov ->
                MovimientoItemCard(mov)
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
}

@Composable
fun MovimientoItemCard(mov: MovimientoEntity) {
    val esIngreso = mov.tipo == "INGRESO"
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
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
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = if (mov.sincronizado) Icons.Default.CloudDone else Icons.Default.CloudOff,
                    contentDescription = if (mov.sincronizado) "Sincronizado" else "Pendiente",
                    tint = if (mov.sincronizado) Color(0xFF2E7D32) else Color(0xFFE65100),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
