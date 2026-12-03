package pl.edu.androidshop

// Data class przechowuje dane jednego produktu.
// Cenę zapisujemy w groszach (Int), aby uniknąć błędów zaokrągleń Double.
data class Product(
    val id: String,
    val name: String,
    val description: String,
    val priceGrosze: Int
)
