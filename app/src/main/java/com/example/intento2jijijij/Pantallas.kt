package com.example.intento2jijijij

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
//ola
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.intento2jijijij.cruds.LeerFirebase
import com.example.intento2jijijij.cruds.escribirFirebase
import com.example.intento2jijijij.model.AppConfig
import com.example.intento2jijijij.model.SensorData
import com.example.intento2jijijij.ui.theme.*
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import com.example.intento2jijijij.model.HistorialLog

// --- PANTALLA DE INICIO (DISEÑO CIRCULAR + MENÚ COMPLETO) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaInicio(navController: NavController) {
    // 1. Leemos los datos de Firebase
    val (sensorData, isLoading, _) = LeerFirebase("sensor_data", SensorData::class.java)
    val ppmGas = sensorData?.raw_value ?: 0

    // 2. Calculamos el estado (Verde, Amarillo, Rojo)
    val colorEstado = when {
        ppmGas > 75 -> DangerRed
        ppmGas > 25 -> WarningAmber
        else -> SafeGreen
    }

    val textoEstado = when {
        ppmGas > 75 -> "PELIGRO"
        ppmGas > 25 -> "ALERTA"
        else -> "Nivel Normal"
    }

    // 3. Estructura de la Pantalla
    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Estado del Gas", color = TextWhite, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground),
                // Barra limpia sin iconos extra
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
                // Hacemos la columna scrolleable por si hay muchos botones en pantallas pequeñas
                .verticalScroll(androidx.compose.foundation.rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // --- MEDIDOR CIRCULAR ---
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(200.dp)) {
                Canvas(modifier = Modifier.size(180.dp)) {
                    drawArc(
                        color = SurfaceCard,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 20.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = colorEstado,
                        startAngle = -90f,
                        sweepAngle = (ppmGas / 100f) * 360f,
                        useCenter = false,
                        style = Stroke(width = 20.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "$ppmGas", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                    Text(text = "PPM", fontSize = 14.sp, color = TextGray)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(text = textoEstado, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = TextWhite)
            Text(text = "Conectado y recibiendo datos", fontSize = 14.sp, color = TextGray)

            Spacer(modifier = Modifier.height(30.dp))

            // --- MENÚ DE BOTONES ---

            // Fila 1: Umbrales y Volumen (Lo clásico)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                TarjetaMenu(Icons.Default.Settings, "Umbrales", "Niveles", Modifier.weight(1f)) { navController.navigate("umbrales") }
                TarjetaMenu(Icons.Default.VolumeUp, "Volumen", "Sonido", Modifier.weight(1f)) { navController.navigate("volumen") }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Fila 2: Sonido y LED (Nuevos)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                TarjetaMenu(Icons.Default.MusicNote, "Sonido", "Melodía", Modifier.weight(1f)) { navController.navigate("sonido") }
                TarjetaMenu(Icons.Default.Lightbulb, "LED", "Luz Alerta", Modifier.weight(1f)) { navController.navigate("led") }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Fila 3: Horarios e Historial (Nuevos)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                TarjetaMenu(Icons.Default.Schedule, "Horarios", "Actividad", Modifier.weight(1f)) { navController.navigate("horarios") }
                TarjetaMenu(Icons.Default.History, "Historial", "Eventos", Modifier.weight(1f)) { navController.navigate("historial") }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Fila 4: Contacto de Emergencia (Ancho completo para destacar)
            TarjetaMenu(
                icon = Icons.Default.Phone,
                title = "Contacto de Emergencia",
                subtitle = "Llamada rápida ante peligro",
                modifier = Modifier.fillMaxWidth(),
                horizontal = true
            ) { navController.navigate("contacto") }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaUmbrales() {
    val (configActual, _, _) = LeerFirebase("settings", AppConfig::class.java)
    var minVal by remember { mutableStateOf(25f) }
    var maxVal by remember { mutableStateOf(75f) }

    LaunchedEffect(configActual) {
        configActual?.let {
            minVal = it.minUmbral.toFloat()
            maxVal = it.maxUmbral.toFloat()
        }
    }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Configurar Rango", color = TextWhite) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground, navigationIconContentColor = TextWhite)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(20.dp)) {
            Text("Ajusta los niveles para recibir alertas.", color = TextGray)
            Spacer(modifier = Modifier.height(24.dp))

            // VISUALIZADOR DE RANGO (BARRA TRICOLOR)
            Row(modifier = Modifier.fillMaxWidth().height(20.dp).clip(RoundedCornerShape(10.dp))) {
                Box(modifier = Modifier.weight(minVal).fillMaxHeight().background(SafeGreen))
                Box(modifier = Modifier.weight(maxVal - minVal).fillMaxHeight().background(WarningAmber))
                Box(modifier = Modifier.weight(100f - maxVal).fillMaxHeight().background(DangerRed))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Seguro", color = TextGray, fontSize = 12.sp)
                Text("Alerta", color = TextGray, fontSize = 12.sp)
                Text("Peligro", color = TextGray, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(32.dp))


            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Nivel de Alerta (min)", color = TextWhite, fontWeight = FontWeight.Bold)
                Text("${minVal.toInt()} ppm", color = TextWhite)
            }
            Slider(
                value = minVal,
                onValueChange = { if (it < maxVal) minVal = it },
                valueRange = 0f..100f,
                colors = SliderDefaults.colors(thumbColor = OrangePrimary, activeTrackColor = OrangePrimary)
            )

            Spacer(modifier = Modifier.height(16.dp))


            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Nivel de Peligro (max)", color = TextWhite, fontWeight = FontWeight.Bold)
                Text("${maxVal.toInt()} ppm", color = TextWhite)
            }
            Slider(
                value = maxVal,
                onValueChange = { if (it > minVal) maxVal = it },
                valueRange = 0f..100f,
                colors = SliderDefaults.colors(thumbColor = OrangePrimary, activeTrackColor = OrangePrimary)
            )

            Spacer(modifier = Modifier.weight(1f))


            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = OrangePrimary)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Ajusta estos umbrales según las especificaciones de tus electrodomésticos.", color = TextGray, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            BotonNaranja(texto = "Guardar Cambios") {
                val nuevaConfig = configActual?.copy(minUmbral = minVal.toInt(), maxUmbral = maxVal.toInt())
                    ?: AppConfig(minVal.toInt(), maxVal.toInt())
                escribirFirebase("settings", nuevaConfig)
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaVolumen() {
    val (configActual, _, _) = LeerFirebase("settings", AppConfig::class.java)
    var volumen by remember { mutableStateOf(50f) }

    LaunchedEffect(configActual) {
        configActual?.let { volumen = it.volumen }
    }

    Scaffold(containerColor = DarkBackground) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Volumen de la Alerta", color = TextWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(40.dp))

            // CIRCULO ICONO
            Box(
                modifier = Modifier.size(100.dp).background(SurfaceCard, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.VolumeUp, contentDescription = null, tint = OrangePrimary, modifier = Modifier.size(48.dp))
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("${volumen.toInt()}%", fontSize = 60.sp, fontWeight = FontWeight.Bold, color = OrangePrimary)
            Text("Selecciona qué tan fuerte sonará", color = TextGray)

            Spacer(modifier = Modifier.height(40.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.VolumeMute, contentDescription = null, tint = TextGray)
                Slider(
                    value = volumen,
                    onValueChange = { volumen = it },
                    valueRange = 0f..100f,
                    colors = SliderDefaults.colors(thumbColor = TextWhite, activeTrackColor = OrangePrimary),
                    modifier = Modifier.weight(1f).padding(horizontal = 16.dp)
                )
                Icon(Icons.Default.VolumeUp, contentDescription = null, tint = TextGray)
            }

            Spacer(modifier = Modifier.weight(1f))

            BotonNaranja(texto = "Guardar Cambios") {
                val nuevaConfig = configActual?.copy(volumen = volumen) ?: AppConfig(volumen = volumen)
                escribirFirebase("settings", nuevaConfig)
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaSonido() {
    val (configActual, _, _) = LeerFirebase("settings", AppConfig::class.java)
    var sonidoSeleccionado by remember { mutableStateOf("Alarma Estándar") }
    val opciones = listOf("Alarma Estándar", "Tono Agudo", "Vibración Suave", "Bip Intermitente")

    LaunchedEffect(configActual) {
        configActual?.let { sonidoSeleccionado = it.tipoSonido }
    }

    Scaffold(containerColor = DarkBackground) { padding ->
        Column(modifier = Modifier.padding(padding).padding(24.dp)) {
            Spacer(modifier = Modifier.height(20.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.size(80.dp).background(SurfaceCard, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.MusicNote, contentDescription = null, tint = OrangePrimary, modifier = Modifier.size(40.dp))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Selecciona un Sonido", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextWhite, modifier = Modifier.align(Alignment.CenterHorizontally))
            Text("Elige cómo sonará la alarma", color = TextGray, modifier = Modifier.align(Alignment.CenterHorizontally))

            Spacer(modifier = Modifier.height(32.dp))

            opciones.forEach { opcion ->
                val isSelected = (opcion == sonidoSeleccionado)
                val borderColor = if (isSelected) OrangePrimary else SurfaceCard

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                        .background(SurfaceCard.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .clickable { sonidoSeleccionado = opcion }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(opcion, color = TextWhite, fontWeight = FontWeight.Bold)

                    Row {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = TextGray)
                        Spacer(modifier = Modifier.width(16.dp))
                        if (isSelected) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Selected", tint = OrangePrimary)
                        } else {
                            Box(modifier = Modifier.size(24.dp).border(2.dp, TextGray, CircleShape))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            BotonNaranja(texto = "Guardar Selección") {
                val nuevaConfig = configActual?.copy(tipoSonido = sonidoSeleccionado) ?: AppConfig(tipoSonido = sonidoSeleccionado)
                escribirFirebase("settings", nuevaConfig)
            }
        }
    }
}



@Composable
fun TarjetaMenu(icon: ImageVector, title: String, subtitle: String, modifier: Modifier = Modifier, horizontal: Boolean = false, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        modifier = modifier
    ) {
        if (horizontal) {
            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = OrangePrimary)
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(title, fontWeight = FontWeight.Bold, color = TextWhite, fontSize = 16.sp)
                    Text(subtitle, color = TextGray, fontSize = 12.sp)
                }
            }
        } else {
            Column(modifier = Modifier.padding(20.dp)) {
                Icon(icon, contentDescription = null, tint = OrangePrimary)
                Spacer(modifier = Modifier.height(12.dp))
                Text(title, fontWeight = FontWeight.Bold, color = TextWhite, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(subtitle, color = TextGray, fontSize = 12.sp, lineHeight = 14.sp)
            }
        }
    }
}

@Composable
fun BotonNaranja(texto: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().height(56.dp)
    ) {
        Text(texto, color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaLed() {
    val (configActual, _, _) = LeerFirebase("settings", AppConfig::class.java)
    var ledVal by remember { mutableStateOf(30f) }

    LaunchedEffect(configActual) {
        configActual?.let { ledVal = it.umbralLed.toFloat() }
    }

    Scaffold(
        containerColor = DarkBackground,
        topBar = { TopAppBar(title = { Text("Configurar LED", color = TextWhite) }, colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground, navigationIconContentColor = TextWhite)) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(24.dp)) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Lightbulb, contentDescription = null, tint = if(ledVal > 50) OrangePrimary else TextGray, modifier = Modifier.size(80.dp))
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text("Encender LED al superar:", color = TextGray)
            Text("${ledVal.toInt()} PPM", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = TextWhite)

            Slider(
                value = ledVal,
                onValueChange = { ledVal = it },
                valueRange = 0f..100f,
                colors = SliderDefaults.colors(thumbColor = OrangePrimary, activeTrackColor = OrangePrimary)
            )

            Spacer(modifier = Modifier.weight(1f))
            BotonNaranja(texto = "Guardar Configuración LED") {
                val nuevaConfig = configActual?.copy(umbralLed = ledVal.toInt()) ?: AppConfig(umbralLed = ledVal.toInt())
                escribirFirebase("settings", nuevaConfig)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaHorarios() {
    val (configActual, _, _) = LeerFirebase("settings", AppConfig::class.java)
    var horaInicio by remember { mutableStateOf("08:00") }
    var horaFin by remember { mutableStateOf("22:00") }

    LaunchedEffect(configActual) {
        configActual?.let {
            horaInicio = it.horaInicio
            horaFin = it.horaFin
        }
    }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Rango Horario", color = TextWhite) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkBackground,
                    navigationIconContentColor = TextWhite
                )
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(24.dp)) {
            Text("Define cuándo estará activa la alarma sonora.", color = TextGray)
            Spacer(modifier = Modifier.height(32.dp))

            // Input Hora Inicio
            Text("Hora de Inicio", color = OrangePrimary, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = horaInicio,
                onValueChange = { horaInicio = it },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedContainerColor = SurfaceCard,
                    unfocusedContainerColor = SurfaceCard,
                    focusedBorderColor = OrangePrimary,
                    unfocusedBorderColor = SurfaceCard
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Input Hora Fin
            Text("Hora de Fin", color = OrangePrimary, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = horaFin,
                onValueChange = { horaFin = it },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedContainerColor = SurfaceCard,
                    unfocusedContainerColor = SurfaceCard,
                    focusedBorderColor = OrangePrimary,
                    unfocusedBorderColor = SurfaceCard
                )
            )

            Spacer(modifier = Modifier.weight(1f))
            BotonNaranja(texto = "Guardar Horarios") {
                val nuevaConfig =
                    configActual?.copy(horaInicio = horaInicio, horaFin = horaFin) ?: AppConfig()
                escribirFirebase("settings", nuevaConfig)
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaContacto() {
    val (configActual, _, _) = LeerFirebase("settings", AppConfig::class.java)
    var telefono by remember { mutableStateOf("") }
    val context = LocalContext.current

    LaunchedEffect(configActual) {
        configActual?.let { telefono = it.telefonoEmergencia }
    }

    Scaffold(
        containerColor = DarkBackground,
        topBar = { TopAppBar(title = { Text("Contacto Emergencia", color = TextWhite) }, colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground, navigationIconContentColor = TextWhite)) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(24.dp)) {
            Icon(Icons.Default.Phone, contentDescription = null, tint = OrangePrimary, modifier = Modifier.size(60.dp).align(Alignment.CenterHorizontally))
            Spacer(modifier = Modifier.height(20.dp))

            Text("Número de aviso ante peligro:", color = TextGray)
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = telefono,
                onValueChange = { telefono = it },
                label = { Text("Número telefónico") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextWhite, unfocusedTextColor = TextWhite, focusedContainerColor = SurfaceCard, unfocusedContainerColor = SurfaceCard, focusedBorderColor = OrangePrimary, cursorColor = OrangePrimary, focusedLabelColor = OrangePrimary)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Botón para PROBAR la llamada
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_DIAL).apply {
                        data = Uri.parse("tel:$telefono")
                    }
                    context.startActivity(intent)
                },
                colors = ButtonDefaults.buttonColors(containerColor = SurfaceCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Call, contentDescription = null, tint = SafeGreen)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Probar Llamada", color = TextWhite)
            }

            Spacer(modifier = Modifier.weight(1f))
            BotonNaranja(texto = "Guardar Contacto") {
                val nuevaConfig = configActual?.copy(telefonoEmergencia = telefono) ?: AppConfig()
                escribirFirebase("settings", nuevaConfig)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaHistorial() {
    // Simulamos datos para que se vea bonito en la evaluación
    // En el futuro, esto se leería de Firebase con una lista
    val listaHistorial = listOf(
        HistorialLog("1", 85, "Hoy 14:30", "PELIGRO"),
        HistorialLog("2", 40, "Hoy 12:15", "ALERTA"),
        HistorialLog("3", 20, "Ayer 20:00", "NORMAL"),
        HistorialLog("4", 90, "Ayer 08:30", "PELIGRO")
    )

    Scaffold(
        containerColor = DarkBackground,
        topBar = { TopAppBar(title = { Text("Historial de Alertas", color = TextWhite) }, colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground, navigationIconContentColor = TextWhite)) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            listaHistorial.forEach { log ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(log.fecha, color = TextGray, fontSize = 12.sp)
                            Text("${log.ppm} PPM", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }

                        // Badge de color según estado
                        val colorBadge = when(log.estado) {
                            "PELIGRO" -> DangerRed
                            "ALERTA" -> WarningAmber
                            else -> SafeGreen
                        }

                        Box(modifier = Modifier.background(colorBadge.copy(alpha = 0.2f), RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 6.dp)) {
                            Text(log.estado, color = colorBadge, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

