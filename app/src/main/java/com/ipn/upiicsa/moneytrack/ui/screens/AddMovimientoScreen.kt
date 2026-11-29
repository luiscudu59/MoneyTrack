package com.ipn.upiicsa.moneytrack.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.ipn.upiicsa.moneytrack.ui.viewmodel.MainViewModel
import com.ipn.upiicsa.moneytrack.utils.CamaraUtils
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddMovimientoScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val titulo by viewModel.tituloInput.collectAsState()
    val monto by viewModel.montoInput.collectAsState()
    val tipo by viewModel.tipoInput.collectAsState()
    val categoria by viewModel.categoriaInput.collectAsState()
    val rutaFoto by viewModel.rutaFotoInput.collectAsState()
    val errorValidacion by viewModel.errorValidacion.collectAsState()

    var permisoCamaraDenegado by remember { mutableStateOf(false) }
    var archivoTempActual by remember { mutableStateOf<File?>(null) }

    val categorias = listOf("Alimentación", "Transporte", "Educación", "Servicios", "Entretenimiento", "Otros")

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { exito ->
        if (exito) {
            viewModel.onFotoCapturada(archivoTempActual?.absolutePath)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            permisoCamaraDenegado = false
            val (archivo, uri) = CamaraUtils.crearArchivoTemporal(context)
            archivoTempActual = archivo
            cameraLauncher.launch(uri)
        } else {
            // Manejo seguro de permiso denegado sin SecurityException (CP-02)
            permisoCamaraDenegado = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registrar Movimiento") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Selector GASTO / INGRESO
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = tipo == "GASTO",
                    onClick = { viewModel.onTipoChange("GASTO") },
                    label = { Text("Gasto") }
                )
                FilterChip(
                    selected = tipo == "INGRESO",
                    onClick = { viewModel.onTipoChange("INGRESO") },
                    label = { Text("Ingreso") }
                )
            }

            OutlinedTextField(
                value = titulo,
                onValueChange = { viewModel.onTituloChange(it) },
                label = { Text("Descripción (ej. Comida cafetería)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = monto,
                onValueChange = { viewModel.onMontoChange(it) },
                label = { Text("Monto ($ MXN)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            if (tipo == "GASTO") {
                Text("Categoría", fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categorias.forEach { cat ->
                        FilterChip(
                            selected = categoria == cat,
                            onClick = { viewModel.onCategoriaChange(cat) },
                            label = { Text(cat) }
                        )
                    }
                }

                // Integración de Hardware: Cámara para Ticket (CP-02 y CP-03)
                OutlinedButton(
                    onClick = {
                        val tienePermiso = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED

                        if (tienePermiso) {
                            val (archivo, uri) = CamaraUtils.crearArchivoTemporal(context)
                            archivoTempActual = archivo
                            cameraLauncher.launch(uri)
                        } else {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (rutaFoto == null) "Escanear Ticket con Cámara" else "Volver a tomar foto del ticket")
                }

                if (permisoCamaraDenegado) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Permiso de cámara denegado. Puedes guardar el gasto sin foto o habilitar el permiso para adjuntar comprobantes.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE65100)
                            )
                            TextButton(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                                Text("Conceder permiso ahora")
                            }
                        }
                    }
                }

                rutaFoto?.let { path ->
                    AsyncImage(
                        model = Uri.fromFile(File(path)),
                        contentDescription = "Ticket escaneado",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            errorValidacion?.let { errorMsg ->
                Text(
                    text = errorMsg,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { viewModel.guardarMovimiento(onGuardadoExitoso = onBack) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar Movimiento")
            }
        }
    }
}
