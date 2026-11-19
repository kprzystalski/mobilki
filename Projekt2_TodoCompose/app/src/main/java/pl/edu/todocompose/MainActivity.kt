package pl.edu.todocompose

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import java.util.UUID

/**
 * AKTYWNOŚĆ NR 1: LISTA ZADAŃ
 * --------------------------
 * Activity to element Androida obsługujący jeden ekran aplikacji.
 * W onCreate() przygotowujemy dane, a setContent { ... } wyświetla Compose.
 *
 * Ekran umożliwia:
 * - zobaczenie listy zadań,
 * - zaznaczenie zadania jako wykonanego,
 * - usunięcie zadania,
 * - przejście do AddTaskActivity.
 */
class MainActivity : ComponentActivity() {

    // Compose obserwuje zmiany w SnapshotStateList.
    // Dzięki temu po dodaniu / usunięciu elementu aktualizuje UI automatycznie.
    private val tasks = mutableStateListOf<Task>()

    private lateinit var storage: TaskStorage

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        storage = TaskStorage(applicationContext)
        tasks.addAll(storage.loadTasks())

        // W Compose nie piszemy setContentView(R.layout...).
        // Zamiast tego budujemy interfejs w Kotlinie.
        setContent {
            /*
             * Activity Result API:
             * - uruchamiamy drugą aktywność,
             * - oczekujemy na jej wynik,
             * - odbieramy Intent z tytułem nowego zadania.
             *
             */
            val addTaskLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) { result ->
                if (result.resultCode == RESULT_OK) {
                    val title = result.data
                        ?.getStringExtra(AddTaskActivity.EXTRA_TASK_TITLE)
                        ?.trim()
                        .orEmpty()

                    if (title.isNotEmpty()) {
                        // UUID zapewnia, że każde zadanie ma inne id.
                        tasks.add(Task(id = UUID.randomUUID().toString(), title = title))
                        storage.saveTasks(tasks)
                    }
                }
            }

            MaterialTheme {
                MainScreen(
                    tasks = tasks,
                    onAddTask = {
                        // Jawny Intent wskazuje klasę Activity, którą otwieramy.
                        val intent = Intent(this, AddTaskActivity::class.java)
                        addTaskLauncher.launch(intent)
                    },
                    onDoneChanged = { taskId, checked ->
                        val index = tasks.indexOfFirst { it.id == taskId }
                        if (index >= 0) {
                            // copy() tworzy nową wersję Task i wywołuje rekompozycję.
                            tasks[index] = tasks[index].copy(isDone = checked)
                            storage.saveTasks(tasks)
                        }
                    },
                    onDeleteTask = { taskId ->
                        tasks.removeAll { it.id == taskId }
                        storage.saveTasks(tasks)
                    }
                )
            }
        }
    }
}

/**
 * Composable to funkcja opisująca część interfejsu.
 * Oddzielamy ją od Activity, aby łatwiej testować, czytać i podglądać UI.
 *
 * Przekazujemy listę oraz funkcje CALLBACK (co zrobić po kliknięciu).
 * Ten wzorzec nazywamy "state hoisting": dane i logika są wyżej,
 * a komponent jedynie je prezentuje.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    tasks: List<Task>,
    onAddTask: () -> Unit,
    onDoneChanged: (id: String, checked: Boolean) -> Unit,
    onDeleteTask: (id: String) -> Unit
) {
    // Scaffold to gotowy szkielet ekranu Material Design.
    Scaffold(
        topBar = { TopAppBar(title = { Text("Moja lista TODO") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddTask) {
                Text("+ Dodaj", modifier = Modifier.padding(horizontal = 16.dp))
            }
        }
    ) { innerPadding ->
        // innerPadding to przestrzeń potrzebna, aby nie zasłonić np. paska u góry.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // count() z warunkiem liczy jedynie ukończone zadania.
            val completedCount = tasks.count { it.isDone }
            Text(
                text = "Wykonane: $completedCount / ${tasks.size}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (tasks.isEmpty()) {
                // Warunek if w Compose steruje tym, który widok jest widoczny.
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Nie masz jeszcze zadań.\nKliknij „+ Dodaj”, aby rozpocząć.",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                // LazyColumn jest odpowiednikiem efektywnej listy przewijanej:
                // tworzy tylko widoczne na ekranie elementy.
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // key identyfikuje element także wtedy, gdy inne są usuwane.
                    items(items = tasks, key = { it.id }) { task ->
                        TaskRow(
                            task = task,
                            onCheckedChange = { checked ->
                                onDoneChanged(task.id, checked)
                            },
                            onDelete = { onDeleteTask(task.id) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Jeden wiersz listy. Komponent nie zapisuje danych, a jedynie wysyła
 * informację o kliknięciu do MainActivity przez przekazane lambdy.
 */
@Composable
fun TaskRow(
    task: Task,
    onCheckedChange: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Stan checkboxa zawsze wynika z aktualnego modelu zadania.
            Checkbox(
                checked = task.isDone,
                onCheckedChange = onCheckedChange
            )

            Text(
                text = task.title,
                modifier = Modifier.weight(1f).padding(start = 4.dp),
                // Ukończone zadania są przekreślone.
                textDecoration = if (task.isDone) TextDecoration.LineThrough else null
            )

            TextButton(onClick = onDelete) {
                Text("Usuń")
            }
        }
    }
}

// @Preview służy wyłącznie do zobaczenia ekranu w Android Studio.
// Parametry callbacks są tu puste: podgląd nie zapisuje danych.
@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    MaterialTheme {
        MainScreen(
            tasks = listOf(
                Task(id = "1", title = "Przeczytać rozdział o Compose"),
                Task(id = "2", title = "Oddać zadanie z Kotlina", isDone = true)
            ),
            onAddTask = {},
            onDoneChanged = { _, _ -> },
            onDeleteTask = {}
        )
    }
}
