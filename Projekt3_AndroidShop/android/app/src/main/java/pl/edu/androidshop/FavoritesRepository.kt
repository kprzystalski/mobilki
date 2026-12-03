package pl.edu.androidshop

import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await

// Ta klasa ukrywa szczegóły komunikacji z bazą przed interfejsem użytkownika.
class FavoritesRepository {
    // Anonimowe logowanie nadaje użytkownikowi UID bez formularza logowania.
    // Każdy użytkownik ma własną kolekcję ulubionych produktów.
    private suspend fun collection(): com.google.firebase.firestore.CollectionReference {
        check(FirebaseApp.getApps(appContext).isNotEmpty()) {
            "Brak konfiguracji Firebase. Dodaj google-services.json i przebuduj aplikację."
        }
        val auth = FirebaseAuth.getInstance()
        val user = auth.currentUser ?: auth.signInAnonymously().await().user
        val uid = checkNotNull(user).uid
        return FirebaseFirestore.getInstance().collection("users")
            .document(uid).collection("favorites")
    }

    // Context aplikacji nie przechowuje referencji do Activity.
    private lateinit var appContext: android.content.Context
    fun initialize(context: android.content.Context) {
        appContext = context.applicationContext
    }

    // READ: odczyt dokumentów z serwera, a nie tylko z lokalnego cache.
    suspend fun getFavorites(): List<Product> {
        val snapshot = collection().get(Source.SERVER).await()
        return snapshot.documents.map { doc ->
            Product(doc.id, doc.getString("name").orEmpty(),
                doc.getString("description").orEmpty(),
                doc.getLong("priceGrosze")?.toInt() ?: 0)
        }.sortedBy { it.name }
    }

    // CREATE / UPDATE: set tworzy dokument lub nadpisuje go pod tym samym ID.
    suspend fun save(product: Product) {
        val data = mapOf("name" to product.name, "description" to product.description,
            "priceGrosze" to product.priceGrosze)
        collection().document(product.id).set(data).await()
    }

    // DELETE: usunięcie dokumentu, a nie produktu z katalogu Flask.
    suspend fun delete(id: String) {
        collection().document(id).delete().await()
    }
}
