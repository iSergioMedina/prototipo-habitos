package com.sergio.prototipohabitos.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

/** Documento de la colección "habitos". Los valores por defecto los necesita Firestore. */
@Keep
data class Habito(
    @DocumentId val id: String = "",
    val uid: String = "",
    val nombre: String = "",
    val tipo: String = "Construir",
    val icono: String = "💪",
    val categoria: String = "Salud",
    val completadoHoy: Boolean = false,
    val racha: Int = 0,
    @ServerTimestamp val creadoEn: Timestamp? = null,
    @ServerTimestamp val actualizadoEn: Timestamp? = null,
)
