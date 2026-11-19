package pl.edu.todocompose

import android.content.Context
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.util.UUID

/**
 * WARSTWA ZAPISU DANYCH
 * --------------------
 * SharedPreferences przechowuje niewielkie porcje danych w pamięci aplikacji.
 * Tutaj zapisujemy całą listę zadań jako jeden tekst w formacie JSON.
 *
 * Dla większych projektów zwykle stosuje się Room lub DataStore.
 * SharedPreferences wybraliśmy celowo: łatwiej zrozumieć podstawy.
 */
class TaskStorage(context: Context) {

    // MODE_PRIVATE: ustawienia są dostępne tylko dla tej aplikacji.
    // applicationContext zapobiega przypadkowemu zatrzymaniu Activity w pamięci.
    private val preferences = context.applicationContext.getSharedPreferences(
        "todo_preferences",
        Context.MODE_PRIVATE
    )

    companion object {
        private const val KEY_TASKS = "saved_tasks"
    }

    /**
     * Pobiera listę zadań z pamięci urządzenia.
     * Jeśli aplikacja nie zapisała jeszcze niczego, zwracamy pustą listę.
     */
    fun loadTasks(): List<Task> {
        val jsonText = preferences.getString(KEY_TASKS, "[]") ?: "[]"

        return try {
            val jsonArray = JSONArray(jsonText)
            val result = mutableListOf<Task>()

            // JSONArray to tablica. Przechodzimy po jej elementach.
            for (index in 0 until jsonArray.length()) {
                val item = jsonArray.getJSONObject(index)
                val title = item.optString("title").trim()

                // Nie przywracamy przypadkowo zapisanych pustych zadań.
                if (title.isNotEmpty()) {
                    result.add(
                        Task(
                            id = item.optString("id").ifBlank {
                                UUID.randomUUID().toString()
                            },
                            title = title,
                            isDone = item.optBoolean("isDone", false)
                        )
                    )
                }
            }
            result
        } catch (exception: JSONException) {
            // Jeśli zapis został uszkodzony, aplikacja nadal się uruchomi.
            emptyList()
        }
    }

    /** Zapisuje aktualną listę po każdym dodaniu, usunięciu lub zmianie stanu. */
    fun saveTasks(tasks: List<Task>) {
        val jsonArray = JSONArray()

        for (task in tasks) {
            // JSONObject reprezentuje pojedynczy obiekt { "id": ..., ... }.
            val item = JSONObject()
                .put("id", task.id)
                .put("title", task.title)
                .put("isDone", task.isDone)

            jsonArray.put(item)
        }

        // apply() zapisuje bez blokowania głównego wątku UI.
        preferences.edit()
            .putString(KEY_TASKS, jsonArray.toString())
            .apply()
    }
}
