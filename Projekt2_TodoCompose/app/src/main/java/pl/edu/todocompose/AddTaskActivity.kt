package pl.edu.todocompose

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * AKTYWNOŚĆ NR 2: DODAWANIE ZADANIA
 * --------------------------------
 * Wyświetla formularz i odsyła tekst do MainActivity.
 * Ta aktywność NIE edytuje bezpośrednio listy w MainActivity.
 */
class AddTaskActivity : ComponentActivity() {

    companion object {
        // Stały klucz; obie aktywności używają dokładnie tej samej nazwy.
        const val EXTRA_TASK_TITLE = "pl.edu.todocompose.EXTRA_TASK_TITLE"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                AddTaskScreen(
                    onSave = { title ->
                        // Tworzymy Intent z wynikiem (bez wskazywania nowej Activity).
                        val resultIntent = Intent().apply {
                            putExtra(EXTRA_TASK_TITLE, title)
                        }

                        // RESULT_OK oznacza, że użytkownik zatwierdził formularz.
                        setResult(RESULT_OK, resultIntent)
                        // finish() kończy tę aktywność i wraca do poprzedniej.
                        finish()
                    },
                    onCancel = {
                        // Nie ma danych do zwrócenia: wynik to anulowanie.
                        setResult(RESULT_CANCELED)
                        finish()
                    }
                )
            }
        }
    }
}

/**
 * Formularz z prostą walidacją:
 * - tekst nie może składać się wyłącznie ze spacji,
 * - ma maksymalnie 80 znaków,
 * - przycisk Zapisz działa tylko dla poprawnego tekstu.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(
    onSave: (String) -> Unit,
    onCancel: () -> Unit
) {
    // 'by' pozwala odczytywać i przypisywać String zamiast pisać title.value.
    // rememberSaveable przechowuje tekst np. przy obrocie ekranu telefonu.
    var title by rememberSaveable { mutableStateOf("") }

    val trimmedTitle = title.trim()
    val canSave = trimmedTitle.isNotEmpty()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Nowe zadanie") }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // OutlinedTextField to gotowe pole wpisywania tekstu w Compose.
            OutlinedTextField(
                value = title,
                onValueChange = { newValue ->
                    // Każda zmiana stanu powoduje aktualizację wyświetlanego UI.
                    if (newValue.length <= 80) title = newValue
                },
                label = { Text("Co jest do zrobienia?") },
                placeholder = { Text("Np. Przygotować projekt na zajęcia") },
                supportingText = { Text("${title.length}/80 znaków") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextButton(onClick = onCancel) {
                    Text("Anuluj")
                }
                Button(
                    enabled = canSave,
                    onClick = { onSave(trimmedTitle) }
                ) {
                    Text("Zapisz")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddTaskScreenPreview() {
    MaterialTheme {
        AddTaskScreen(onSave = {}, onCancel = {})
    }
}
