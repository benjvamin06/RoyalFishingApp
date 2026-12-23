package cl.royalfishing.data

import androidx.compose.runtime.mutableStateListOf

/** Ids de productos favoritos, el más reciente primero. */
class FavoritesState(
    initial: List<String> = emptyList(),
    private val onChange: (List<String>) -> Unit = {},
) {
    private val _ids = mutableStateListOf<String>().apply { addAll(initial) }
    val ids: List<String> get() = _ids
    val count: Int get() = _ids.size

    fun isFavorite(id: String): Boolean = id in _ids

    fun toggle(id: String) {
        if (!_ids.remove(id)) _ids.add(0, id)
        onChange(_ids.toList())
    }
}