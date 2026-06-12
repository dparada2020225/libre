package com.denil.libre.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.denil.libre.data.Habit
import com.denil.libre.data.Relapse
import com.denil.libre.util.DAY_MS
import com.denil.libre.util.MILESTONES
import com.denil.libre.util.formatDate
import com.denil.libre.util.formatDuration
import com.denil.libre.util.formatDurationFull
import com.denil.libre.util.rememberNow
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    habit: Habit,
    onBack: () -> Unit,
    onRename: (String) -> Unit,
    onRelapse: (String) -> Unit,
    onDelete: () -> Unit
) {
    val now = rememberNow()
    val elapsed = (now - habit.start).coerceAtLeast(0)
    var showRelapse by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var showRename by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(habit.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = { showRename = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar nombre")
                    }
                    IconButton(onClick = { showDelete = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { StreakCounter(habit.emoji, elapsed) }
            item { MilestoneProgress(elapsed) }
            item { MilestoneChips(elapsed) }
            item {
                Button(
                    onClick = { showRelapse = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Recaí 😔") }
            }
            if (habit.relapses.isNotEmpty()) {
                item {
                    Text(
                        text = "Historial de recaídas",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                val sorted = habit.relapses.sortedBy { it.time }
                val withDurations = sorted.mapIndexed { i, r ->
                    r to (r.time - (if (i == 0) habit.created else sorted[i - 1].time))
                }.reversed()
                items(withDurations) { (relapse, lasted) ->
                    RelapseItem(relapse, lasted)
                }
            }
        }
    }

    if (showRelapse) {
        RelapseDialog(
            onDismiss = { showRelapse = false },
            onConfirm = { note ->
                onRelapse(note)
                showRelapse = false
            }
        )
    }

    if (showRename) {
        var newName by remember { mutableStateOf(habit.name) }
        AlertDialog(
            onDismissRequest = { showRename = false },
            title = { Text("Editar nombre") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Nombre del hábito") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    enabled = newName.isNotBlank(),
                    onClick = {
                        onRename(newName.trim())
                        showRename = false
                    }
                ) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { showRename = false }) { Text("Cancelar") }
            }
        )
    }

    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Eliminar hábito") },
            text = { Text("Se borrará \"${habit.name}\" y todo su historial. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = onDelete) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { showDelete = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun StreakCounter(emoji: String, elapsed: Long) {
    val days = elapsed / DAY_MS
    val rem = elapsed % DAY_MS
    val h = rem / 3_600_000
    val m = (rem % 3_600_000) / 60_000
    val s = (rem % 60_000) / 1000
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(top = 8.dp)
    ) {
        Text(emoji, fontSize = 48.sp)
        Text(
            text = "$days",
            fontSize = 76.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = if (days == 1L) "día" else "días",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = String.format(Locale.getDefault(), "%02d:%02d:%02d", h, m, s),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MilestoneProgress(elapsed: Long) {
    val next = MILESTONES.firstOrNull { it.days * DAY_MS > elapsed }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            if (next != null) {
                val target = next.days * DAY_MS
                val progress = (elapsed.toFloat() / target).coerceIn(0f, 1f)
                Text(
                    text = "Próximo hito: ${next.label}",
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = progress,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Faltan ${formatDuration(target - elapsed)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "¡Superaste todos los hitos! 🏆",
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}

@Composable
private fun MilestoneChips(elapsed: Long) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(MILESTONES) { m ->
            val achieved = elapsed >= m.days * DAY_MS
            Surface(
                shape = MaterialTheme.shapes.small,
                color = if (achieved)
                    MaterialTheme.colorScheme.primaryContainer
                else
                    MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = (if (achieved) "✓ " else "") + m.label,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (achieved)
                        MaterialTheme.colorScheme.onPrimaryContainer
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun RelapseItem(relapse: Relapse, lasted: Long) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(
                text = formatDate(relapse.time),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "La racha duró ${formatDurationFull(lasted)}",
                style = MaterialTheme.typography.bodyMedium
            )
            if (relapse.note.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "“${relapse.note}”",
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic
                )
            }
        }
    }
}

@Composable
private fun RelapseDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var note by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("¿Recaíste?") },
        text = {
            Column {
                Text("Está bien, es parte del proceso. Tu racha se reiniciará, pero lo aprendido se queda contigo.")
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Nota (opcional)") }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(note.trim()) }) { Text("Reiniciar racha") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
