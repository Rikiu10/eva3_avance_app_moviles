package com.example.intento2jijijij.model

data class AppConfig(
    val minUmbral: Int = 25,
    val maxUmbral: Int = 75,
    val volumen: Float = 50f,
    val tipoSonido: String = "Alarma Estándar",
    val umbralLed: Int = 30, // Para el LED
    val horaInicio: String = "08:00", // Rango horario
    val horaFin: String = "22:00",
    val telefonoEmergencia: String = "" // Contacto
) {
    // Constructor vacío necesario para Firebase
    constructor() : this(25, 75, 50f, "Alarma Estándar", 30, "08:00","20:00","")
}

data class SensorData(
    val raw_value: Int = 0,
    val device: String = ""
) {
    // Constructor vacío necesario para Firebase
    constructor() : this(0, "")
}

data class HistorialLog(
    val id: String = "",
    val ppm: Int = 0,
    val fecha: String = "", // Ej: "04/12/2025 14:30"
    val estado: String = "ALERTA"
) {
    constructor() : this("", 0, "", "ALERTA")
}



