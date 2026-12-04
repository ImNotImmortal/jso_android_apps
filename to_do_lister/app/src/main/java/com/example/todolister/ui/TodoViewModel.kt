package com.example.todolister.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolister.model.TodoItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.text.Normalizer
import java.util.regex.Pattern

class TodoViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("todo_lister_prefs", Context.MODE_PRIVATE)

    private val _todoItems = MutableStateFlow<List<TodoItem>>(loadTodoItems())
    val todoItems: StateFlow<List<TodoItem>> = _todoItems.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Zoznam činností filtrovaný bez ohľadu na diakritiku a veľké/malé písmená
    val filteredTodoItems: StateFlow<List<TodoItem>> = combine(_todoItems, _searchQuery) { items, query ->
        if (query.isBlank()) {
            items
        } else {
            val normalizedQuery = query.removeDiacritics()
            items.filter { item ->
                item.title.removeDiacritics().contains(normalizedQuery) ||
                        item.description.removeDiacritics().contains(normalizedQuery)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), _todoItems.value)

    // Ponuka vyhľadávania (našepkávač / sugestie) na základe písaného textu
    val searchSuggestions: StateFlow<List<String>> = combine(_todoItems, _searchQuery) { items, query ->
        if (query.isBlank()) {
            emptyList()
        } else {
            val normalizedQuery = query.removeDiacritics()
            items
                .map { it.title }
                .filter { title ->
                    title.removeDiacritics().contains(normalizedQuery) &&
                            !title.equals(query, ignoreCase = true)
                }
                .distinct()
                .take(5)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedTodo = MutableStateFlow<TodoItem?>(null)
    val selectedTodo: StateFlow<TodoItem?> = _selectedTodo.asStateFlow()

    private val _editingTodo = MutableStateFlow<TodoItem?>(null)
    val editingTodo: StateFlow<TodoItem?> = _editingTodo.asStateFlow()

    private val _showAddDialog = MutableStateFlow(false)
    val showAddDialog: StateFlow<Boolean> = _showAddDialog.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(true)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addTodo(title: String, description: String) {
        if (title.isBlank()) return
        val newItem = TodoItem(
            title = title.trim(),
            description = description.trim()
        )
        _todoItems.update { currentList ->
            val updated = listOf(newItem) + currentList
            saveTodoItems(updated)
            updated
        }
        _showAddDialog.value = false
    }

    fun updateTodo(id: String, title: String, description: String) {
        if (title.isBlank()) return
        val updatedTitle = title.trim()
        val updatedDesc = description.trim()

        _todoItems.update { currentList ->
            val updated = currentList.map { item ->
                if (item.id == id) {
                    item.copy(title = updatedTitle, description = updatedDesc)
                } else {
                    item
                }
            }
            saveTodoItems(updated)
            updated
        }

        if (_selectedTodo.value?.id == id) {
            _selectedTodo.value = _selectedTodo.value?.copy(title = updatedTitle, description = updatedDesc)
        }

        _editingTodo.value = null
    }

    fun toggleTodo(id: String) {
        _todoItems.update { currentList ->
            val updated = currentList.map { item ->
                if (item.id == id) {
                    val toggled = item.copy(isCompleted = !item.isCompleted)
                    if (_selectedTodo.value?.id == id) {
                        _selectedTodo.value = toggled
                    }
                    toggled
                } else {
                    item
                }
            }
            saveTodoItems(updated)
            updated
        }
    }

    fun deleteTodo(id: String) {
        _todoItems.update { currentList ->
            val updated = currentList.filterNot { it.id == id }
            saveTodoItems(updated)
            updated
        }
        if (_selectedTodo.value?.id == id) {
            _selectedTodo.value = null
        }
    }

    fun selectTodo(item: TodoItem?) {
        _selectedTodo.value = item
    }

    fun setEditingTodo(item: TodoItem?) {
        _editingTodo.value = item
    }

    fun setShowAddDialog(show: Boolean) {
        _showAddDialog.value = show
    }

    fun toggleDarkTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    private fun loadTodoItems(): List<TodoItem> {
        val jsonString = prefs.getString("todo_items_key", null)
        if (jsonString.isNullOrBlank()) {
            val defaultList = listOf(
                TodoItem(
                    title = "Kúpiť potraviny",
                    description = "Kúpiť mlieko, čerstvý chlieb, maslo, vajíčka a ovocie v lokálnych potravinách.",
                    isCompleted = false
                ),
                TodoItem(
                    title = "Dokončiť projektové zadanie",
                    description = "Napísať technickú dokumentáciu a pripraviť prezentáciu pre tím na zajtrajšie stretnutie.",
                    isCompleted = false
                ),
                TodoItem(
                    title = "Zavolať doktorovi",
                    description = "Objednať sa na preventívnu prehliadku na budúci týždeň v ranných hodinách.",
                    isCompleted = true
                )
            )
            saveTodoItems(defaultList)
            return defaultList
        }

        return try {
            val jsonArray = JSONArray(jsonString)
            val list = mutableListOf<TodoItem>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    TodoItem(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        description = obj.optString("description", ""),
                        isCompleted = obj.optBoolean("isCompleted", false)
                    )
                )
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun saveTodoItems(items: List<TodoItem>) {
        try {
            val jsonArray = JSONArray()
            for (item in items) {
                val obj = JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("description", item.description)
                    put("isCompleted", item.isCompleted)
                }
                jsonArray.put(obj)
            }
            prefs.edit().putString("todo_items_key", jsonArray.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

/**
 * Pomocná funkcia na odstránenie diakritiky z reťazca pre vyhľadávanie bez ohľadu na mäkčene a dĺžne.
 */
fun String.removeDiacritics(): String {
    val normalized = Normalizer.normalize(this, Normalizer.Form.NFD)
    val pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+")
    return pattern.matcher(normalized).replaceAll("").lowercase()
}
