package pl.edu.androidshop

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

// ViewModel zachowuje stan np. przy obrocie ekranu.
// Zmiana mutableStateOf powoduje automatyczne odświeżenie Compose.
class ShopViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FavoritesRepository().also { it.initialize(application) }
    val firebaseConfigured = FirebaseApp.getApps(application).isNotEmpty()

    var products by mutableStateOf(emptyList<Product>())
        private set
    var favorites by mutableStateOf(emptyList<Product>())
        private set
    var apiLoading by mutableStateOf(false)
        private set
    var firebaseLoading by mutableStateOf(false)
        private set
    var apiError by mutableStateOf<String?>(null)
        private set
    var firebaseError by mutableStateOf<String?>(null)
        private set

    init {
        loadProducts()
        if (firebaseConfigured) loadFavorites()
    }

    fun loadProducts() {
        if (apiLoading) return
        apiLoading = true
        apiError = null
        // viewModelScope anuluje korutyny po zakończeniu życia ViewModel.
        viewModelScope.launch {
            try {
                products = ProductApi.getProducts()
            } catch (e: CancellationException) {
                throw e // Nie zamieniamy anulowania korutyny na błąd sieci.
            } catch (e: Exception) {
                apiError = "Nie udało się pobrać katalogu: ${e.message}"
            } finally {
                apiLoading = false
            }
        }
    }

    fun loadFavorites() = firebaseOperation { favorites = repository.getFavorites() }

    fun toggleFavorite(product: Product) = firebaseOperation {
        if (favorites.any { it.id == product.id }) repository.delete(product.id)
        else repository.save(product)
        // Ponownie czytamy bazę, aby ekran odzwierciedlał zapisane dane.
        favorites = repository.getFavorites()
    }

    private fun firebaseOperation(action: suspend () -> Unit) {
        if (!firebaseConfigured || firebaseLoading) return
        firebaseLoading = true
        firebaseError = null
        viewModelScope.launch {
            try {
                // Ograniczamy oczekiwanie UI, gdy np. brak Internetu.
                withTimeout(25000) { action() }
            } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
                firebaseError = "Przekroczono czas oczekiwania. Odśwież ulubione; zapis mógł zostać zakolejkowany."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                firebaseError = "Błąd Firebase: ${e.message}"
            } finally {
                firebaseLoading = false
            }
        }
    }
}
