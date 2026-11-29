package com.ipn.upiicsa.moneytrack.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

val ColoresCategorias = mapOf(
    "Alimentación" to Color(0xFF4CAF50),
    "Transporte" to Color(0xFF2196F3),
    "Educación" to Color(0xFF9C27B0),
    "Servicios" to Color(0xFFFF9800),
    "Entretenimiento" to Color(0xFFE91E63),
    "Otros" to Color(0xFF607D8B)
)

@Composable
fun SaludFinancieraCard(
    gastado: Double,
    presupuesto: Double,
    porcentaje: Float,
    onEditarPresupuesto: () -> Unit
) {
    val porcentajeClamped = porcentaje.coerceIn(0f, 1f)
    val porcentajeTexto = (porcentaje * 100).toInt()

    val (colorIndicador, mensajeEstado) = when {
        porcentaje < 0.70f -> Color(0xFF2E7D32) to "Salud óptima: tus gastos están bajo control."
        porcentaje < 0.90f -> Color(0xFFF57C00) to "Precaución: te acercas al límite de tu presupuesto."
        else -> Color(0xFFC62828) to "Alerta: superaste o estás al límite del presupuesto."
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Indicador de Salud Financiera",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onEditarPresupuesto) {
                    Text("Editar límite")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(90.dp)) {
                    Canvas(modifier = Modifier.size(80.dp)) {
                        drawArc(
                            color = Color.LightGray.copy(alpha = 0.4f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 18f, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = colorIndicador,
                            startAngle = -90f,
                            sweepAngle = 360f * porcentajeClamped,
                            useCenter = false,
                            style = Stroke(width = 18f, cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = "$porcentajeTexto%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colorIndicador
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = mensajeEstado,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colorIndicador
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Gastado: $${String.format("%.2f", gastado)} / $${String.format("%.2f", presupuesto)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
fun GraficaCategoriasCard(gastosPorCategoria: Map<String, Double>) {
    val total = gastosPorCategoria.values.sum()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Distribución de Gastos por Categoría",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (total <= 0.0) {
                Text(
                    text = "Aún no hay gastos registrados para graficar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Canvas(modifier = Modifier.size(110.dp)) {
                        var startAngle = -90f
                        gastosPorCategoria.forEach { (categoria, monto) ->
                            val sweep = ((monto / total) * 360f).toFloat()
                            val color = ColoresCategorias[categoria] ?: Color.Gray
                            drawArc(
                                color = color,
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = Offset(10f, 10f),
                                size = Size(size.width - 20f, size.height - 20f),
                                style = Stroke(width = 28f)
                            )
                            startAngle += sweep
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        gastosPorCategoria.forEach { (categoria, monto) ->
                            val pct = ((monto / total) * 100).toInt()
                            val color = ColoresCategorias[categoria] ?: Color.Gray
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(color, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "$categoria ($pct%): $${String.format("%.0f", monto)}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
