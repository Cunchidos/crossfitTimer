package com.crossfit.timer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_workouts")
data class DailyWorkout(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val date: Long,                     // timestamp en milisegundos
    val title: String,                  // Nombre del WOD
    val description: String,            // Descripción completa (texto OCR + ediciones)

    val results: String? = null,        // Resultados/pesos añadidos por el usuario
    val photoUri: String? = null,       // URI de la foto original

    val createdAt: Long,                // timestamp de creación
    val updatedAt: Long                 // timestamp de última actualización
)
