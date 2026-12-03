package pl.edu.androidshop

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

object ProductApi {
    // 10.0.2.2 oznacza komputer gospodarza w standardowym emulatorze Androida.
    // Na telefonie użyj adresu IP komputera w sieci lokalnej (patrz README).
    private const val BASE_URL = "http://10.0.2.2:5000"

    // suspend pozwala wywołać funkcję z korutyny.
    // Dispatchers.IO wykonuje blokujące operacje sieciowe poza wątkiem UI.
    suspend fun getProducts(): List<Product> = withContext(Dispatchers.IO) {
        val connection = URL("$BASE_URL/api/products").openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.setRequestProperty("Accept", "application/json")
            // Kod 200 oznacza powodzenie. Inne kody traktujemy jako błąd.
            if (connection.responseCode != 200) {
                error("Błąd HTTP: ${connection.responseCode}")
            }
            val json = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val array = JSONArray(json)
            // Zamieniamy tablicę JSON na listę obiektów Kotlin.
            List(array.length()) { index ->
                val item = array.getJSONObject(index)
                Product(
                    id = item.getString("id"),
                    name = item.getString("name"),
                    description = item.getString("description"),
                    priceGrosze = item.getInt("priceGrosze")
                )
            }
        } finally {
            connection.disconnect() // Zwalniamy zasoby również w przypadku wyjątku.
        }
    }
}
