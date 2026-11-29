package com.ipn.upiicsa.moneytrack.utils

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

object NotificacionUtils {
    private const val CHANNEL_ID = "moneytrack_alertas_presupuesto"

    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Alertas de Presupuesto",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones cuando tus gastos se acercan o superan tu presupuesto mensual"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun enviarAlertaPresupuesto(context: Context, porcentaje: Int, gastado: Double, limite: Double) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
        }

        val titulo = if (porcentaje >= 100) {
            "⚠️ ¡Presupuesto Mensual Excedido!"
        } else {
            "🔔 Alerta de Salud Financiera ($porcentaje%)"
        }

        val mensaje = "Has gastado $${String.format("%.2f", gastado)} de tu límite de $${String.format("%.2f", limite)}."

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        NotificationManagerCompat.from(context).notify(1001, builder.build())
    }
}
