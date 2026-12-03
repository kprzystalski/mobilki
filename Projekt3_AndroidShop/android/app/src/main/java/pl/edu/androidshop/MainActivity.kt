package pl.edu.androidshop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Compose tworzy UI w Kotlinie, bez plików XML z layoutem.
        setContent { MaterialTheme { ShopScreen() } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopScreen(vm: ShopViewModel = viewModel()) {
    // rememberSaveable zachowuje prosty stan interfejsu po obrocie ekranu.
    var showFavorites by rememberSaveable { mutableStateOf(false) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    val selected = (vm.products + vm.favorites).firstOrNull { it.id == selectedId }
    val list = if (showFavorites) vm.favorites else vm.products

    // Przycisk systemowy Wstecz zamyka szczegóły produktu.
    BackHandler(enabled = selectedId != null || showFavorites) {
        if (selectedId != null) selectedId = null else showFavorites = false
    }
    Scaffold(topBar = { TopAppBar(title = { Text("Android Shop") }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (selected != null) {
                TextButton(onClick = { selectedId = null }) { Text("← Wróć do listy") }
                Text(selected.name, style = MaterialTheme.typography.headlineMedium)
                Text(price(selected.priceGrosze), style = MaterialTheme.typography.titleLarge)
                Text(selected.description)
                FavoriteButton(selected, vm)
                FirebaseStatus(vm)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { showFavorites = false }, enabled = showFavorites) { Text("Katalog") }
                    Button(onClick = { showFavorites = true }, enabled = !showFavorites) { Text("Ulubione") }
                }
                TextButton(onClick = {
                    if (showFavorites) vm.loadFavorites() else vm.loadProducts()
                }, enabled = if (showFavorites) vm.firebaseConfigured && !vm.firebaseLoading else !vm.apiLoading) {
                    Text("Odśwież dane")
                }
                if (showFavorites) FirebaseStatus(vm) else {
                    if (vm.apiLoading) LinearProgressIndicator(Modifier.fillMaxWidth())
                    vm.apiError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    FirebaseStatus(vm)
                }
                if (list.isEmpty() && !(if (showFavorites) vm.firebaseLoading else vm.apiLoading)) {
                    Text(if (showFavorites) "Brak ulubionych produktów." else "Brak produktów do wyświetlenia.")
                }
                // LazyColumn tworzy tylko elementy, które są potrzebne na ekranie.
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(list, key = { it.id }) { product ->
                        ProductCard(product, vm, onClick = { selectedId = product.id })
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductCard(product: Product, vm: ShopViewModel, onClick: () -> Unit) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(12.dp)) {
            // Kliknięcie w nazwę otwiera szczegóły.
            Column(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(bottom = 4.dp)) {
                Text(product.name, style = MaterialTheme.typography.titleMedium)
                Text(price(product.priceGrosze))
                Text("Zobacz szczegóły", style = MaterialTheme.typography.bodySmall)
            }
            FavoriteButton(product, vm)
        }
    }
}

@Composable
private fun FavoriteButton(product: Product, vm: ShopViewModel) {
    val saved = vm.favorites.any { it.id == product.id }
    OutlinedButton(onClick = { vm.toggleFavorite(product) },
        enabled = vm.firebaseConfigured && !vm.firebaseLoading) {
        Text(if (saved) "Usuń z ulubionych" else "Dodaj do ulubionych")
    }
}

@Composable
private fun FirebaseStatus(vm: ShopViewModel) {
    if (!vm.firebaseConfigured) Text("Firebase nie jest skonfigurowany. Katalog działa niezależnie.",
        style = MaterialTheme.typography.bodySmall)
    if (vm.firebaseLoading) LinearProgressIndicator(Modifier.fillMaxWidth())
    vm.firebaseError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
}

// Formatowanie liczby groszy jako ceny w złotych.
private fun price(grosze: Int): String = String.format(Locale.forLanguageTag("pl-PL"), "%.2f zł", grosze / 100.0)
