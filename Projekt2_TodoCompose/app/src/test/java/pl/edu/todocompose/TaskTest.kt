package pl.edu.todocompose

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Przykłady prostych testów jednostkowych dla studentów. */
class TaskTest {

    @Test
    fun nowoUtworzoneZadanieNieJestWykonane() {
        val task = Task(id = "a", title = "Zadanie")
        assertFalse(task.isDone)
    }

    @Test
    fun copyZmieniaStatusAleZachowujeId() {
        val before = Task(id = "a", title = "Zadanie")
        val after = before.copy(isDone = true)

        assertTrue(after.isDone)
        assertFalse(before.isDone) // stary obiekt się nie zmienił
        assertEquals(before.id, after.id)
    }
}
