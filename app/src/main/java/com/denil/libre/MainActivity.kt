package com.denil.libre

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.denil.libre.data.Habit
import com.denil.libre.data.HabitRepository
import com.denil.libre.data.Relapse
import com.denil.libre.ui.screens.DetailScreen
import com.denil.libre.ui.screens.HomeScreen
import com.denil.libre.ui.theme.LibreTheme
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LibreTheme {
                LibreApp()
            }
        }
    }
}

@Composable
fun LibreApp() {
    val context = LocalContext.current
    var habits by remember { mutableStateOf(HabitRepository.load(context)) }
    var selectedId by remember { mutableStateOf<String?>(null) }

    fun update(newList: List<Habit>) {
        habits = newList
        HabitRepository.save(context, newList)
    }

    val selected = habits.find { it.id == selectedId }

    BackHandler(enabled = selected != null) { selectedId = null }

    if (selected == null) {
        HomeScreen(
            habits = habits,
            onAdd = { name, emoji, daysAgo ->
                val start = System.currentTimeMillis() - daysAgo * 86_400_000L
                update(
                    habits + Habit(
                        id = UUID.randomUUID().toString(),
                        name = name,
                        emoji = emoji,
                        created = start,
                        start = start,
                        relapses = emptyList()
                    )
                )
            },
            onOpen = { selectedId = it }
        )
    } else {
        DetailScreen(
            habit = selected,
            onBack = { selectedId = null },
            onRename = { newName ->
                update(habits.map {
                    if (it.id == selected.id) it.copy(name = newName) else it
                })
            },
            onRelapse = { note ->
                val now = System.currentTimeMillis()
                update(habits.map {
                    if (it.id == selected.id)
                        it.copy(start = now, relapses = it.relapses + Relapse(now, note))
                    else it
                })
            },
            onDelete = {
                selectedId = null
                update(habits.filterNot { it.id == selected.id })
            }
        )
    }
}
