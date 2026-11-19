package pl.edu.todocompose

/**
 * MODEL DANYCH
 * -------------
 * Data class to prosty sposób przechowywania jednego zadania.
 *
 * @param id unikalny identyfikator; dzięki niemu można znaleźć zadanie
 *           niezależnie od jego pozycji na liście.
 * @param title treść zadania podana przez użytkownika.
 * @param isDone informacja, czy zadanie zostało ukończone.
 *
 * Słowo "data" sprawia, że Kotlin sam generuje m.in. metodę copy().
 * copy() wykorzystamy, aby zmieniać stan zadania bez mutowania obiektu.
 */
data class Task(
    val id: String,
    val title: String,
    val isDone: Boolean = false
)
