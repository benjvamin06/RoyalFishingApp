package cl.royalfishing.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Estado del buscador en memoria. Las recientes se guardarán en DataStore más adelante. */
class SearchState(private val maxRecent: Int = 5) {
    var query by mutableStateOf("")

    private val _recent = mutableStateListOf<String>()
    val recent: List<String> get() = _recent

    fun commit(term: String) {
        val t = term.trim()
        if (t.isEmpty()) return
        _recent.removeAll { it.equals(t, ignoreCase = true) }
        _recent.add(0, t)
        while (_recent.size > maxRecent) _recent.removeAt(_recent.lastIndex)
    }

    fun removeRecent(term: String) {
        _recent.remove(term)
    }

    fun clearRecent() {
        _recent.clear()
    }
}