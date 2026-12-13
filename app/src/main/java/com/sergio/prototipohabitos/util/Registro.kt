package com.sergio.prototipohabitos.util

import android.util.Log
import com.sergio.prototipohabitos.BuildConfig

/** Logs solo en debug. Se registra el tipo de fallo, nunca datos del usuario. */
object Registro {
    fun error(operacion: String, causa: Throwable) {
        if (BuildConfig.DEBUG) {
            Log.e("PrototipoHabitos", "$operacion: ${causa.javaClass.simpleName}")
        }
    }
}
