package cl.royalfishing.data

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel

class CartViewModel : ViewModel() {
    val cart = CartState()
}

class SearchViewModel : ViewModel() {
    val search = SearchState()
}

class FavoritesViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("favorites", Context.MODE_PRIVATE)

    val favorites = FavoritesState(
        initial = prefs.getString(KEY, "").orEmpty().split(",").filter { it.isNotBlank() },
        onChange = { prefs.edit().putString(KEY, it.joinToString(",")).apply() },
    )

    private companion object {
        const val KEY = "ids"
    }
}