package com.denil.libre.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

const val DAY_MS = 86_400_000L

/** Hora actual que se actualiza cada segundo (para el contador en vivo). */
@Composable
fun rememberNow(): Long {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }
    return now
}

data class Milestone(val days: Int, val label: String)

val MILESTONES = listOf(
    Milestone(1, "1 día"),
    Milestone(3, "3 días"),
    Milestone(7, "1 semana"),
    Milestone(14, "2 semanas"),
    Milestone(30, "1 mes"),
    Milestone(60, "2 meses"),
    Milestone(90, "3 meses"),
    Milestone(180, "6 meses"),
    Milestone(365, "1 año")
)

fun formatDuration(ms: Long): String {
    val s = ms / 1000
    val d = s / 86400
    val h = (s % 86400) / 3600
    val m = (s % 3600) / 60
    val sec = s % 60
    return when {
        d > 0 -> "$d d $h h $m min"
        h > 0 -> "$h h $m min"
        m > 0 -> "$m min $sec s"
        else -> "$sec s"
    }
}

/** Formato completo y exacto: incluye siempre horas, minutos y segundos. Para el historial. */
fun formatDurationFull(ms: Long): String {
    val s = ms / 1000
    val d = s / 86400
    val h = (s % 86400) / 3600
    val m = (s % 3600) / 60
    val sec = s % 60
    val parts = mutableListOf<String>()
    if (d > 0) parts.add("$d d")
    if (h > 0 || d > 0) parts.add("$h h")
    if (m > 0 || h > 0 || d > 0) parts.add("$m min")
    parts.add("$sec s")
    return parts.joinToString(" ")
}

fun formatDate(ms: Long): String =
    SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(ms))

private val QUOTES = listOf(
    "Un día a la vez.",
    "No tienes que ser perfecto, solo constante.",
    "Cada día limpio es una victoria.",
    "La fuerza viene de vencer lo que creías que no podías.",
    "Recaer no es fracasar; rendirse sí.",
    "Tu yo del futuro te agradecerá lo que haces hoy.",
    "El mejor momento para empezar fue ayer. El segundo mejor es hoy.",
    "No cuentes los días, haz que los días cuenten.",
    "Eres más fuerte que tu peor impulso.",
    "Pequeños pasos todos los días suman grandes cambios.",
    "La disciplina es elegir lo que más quieres sobre lo que quieres ahora.",
    "Hoy elijo ser libre.",
    "Lo difícil de hoy es la fuerza de mañana.",
    "No estás solo en esto.",
    "Cada 'no' a tu vicio es un 'sí' a tu vida.",
    "El cambio empieza con una decisión.",
    "Caerse está permitido, levantarse es obligatorio.",
    "Tu racha es prueba de tu fuerza.",
    "Cree en ti: ya llegaste hasta aquí.",
    "La libertad se construye un día a la vez."
)

fun quoteOfTheDay(): String {
    val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    return QUOTES[day % QUOTES.size]
}
