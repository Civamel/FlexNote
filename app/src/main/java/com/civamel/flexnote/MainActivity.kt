package com.civamel.flexnote

import android.os.Bundle
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.civamel.flexnote.data.ChecklistEntity
import com.civamel.flexnote.data.ChecklistDao
import com.civamel.flexnote.data.FlexNoteDatabase
import com.civamel.flexnote.data.NoteDao
import com.civamel.flexnote.data.NoteEntity
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = FlexNoteDatabase.getInstance(applicationContext)
        setContent { MaterialTheme { FlexNoteApp(database.noteDao(), database.checklistDao()) } }
    }
}

private data class NavItem(val label: String, val icon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FlexNoteApp(dao: NoteDao, checklistDao: ChecklistDao) {
    val items = listOf(
        NavItem("Notes", Icons.Default.Description),
        NavItem("Checklist", Icons.Default.CheckBox),
        NavItem("Themes", Icons.Default.Palette),
        NavItem("Settings", Icons.Default.Settings)
    )
    val context = LocalContext.current
    var selected by remember { mutableIntStateOf(0) }
    var showLanguagePicker by remember { mutableStateOf(false) }
    val languages = listOf("English", "Indonesian", "Spanish", "French", "German", "Portuguese", "Italian", "Japanese", "Korean", "Chinese", "Arabic", "Hindi", "Turkish", "Russian", "Dutch", "Thai", "Vietnamese", "Bengali", "Urdu", "Polish")
    var languageChoice by remember { mutableIntStateOf(context.getSharedPreferences("flexnote_settings", android.content.Context.MODE_PRIVATE).getInt("language_choice", 0).coerceIn(0, 19)) }
    var themeChoice by remember { mutableIntStateOf(context.getSharedPreferences("flexnote_settings", android.content.Context.MODE_PRIVATE).getInt("theme_choice", 0).coerceIn(0, 4)) }
    val themeNames = listOf("Ocean", "Lavender", "Forest", "Sunset", "Midnight")
    val themeColors = listOf(Color(0xFFE8F4FA), Color(0xFFF1EAFE), Color(0xFFE8F4E8), Color(0xFFFFF0E5), Color(0xFF20242C))
    val themeTextColors = listOf(Color(0xFF183746), Color(0xFF392B58), Color(0xFF23452B), Color(0xFF633A20), Color(0xFFF4F4F5))
    val notes by dao.observeAll().collectAsState(initial = emptyList())
    val checklists by checklistDao.observeAll().collectAsState(initial = emptyList())
    var showChecklistEditor by remember { mutableStateOf(false) }
    var editingChecklist by remember { mutableStateOf<ChecklistEntity?>(null) }
    var pendingDeleteChecklist by remember { mutableStateOf<ChecklistEntity?>(null) }
    var pendingDeleteNote by remember { mutableStateOf<NoteEntity?>(null) }
    var checklistTitle by remember { mutableStateOf("") }
    var checklistSearch by remember { mutableStateOf("") }
    var checklistItems by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<NoteEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Umum") }
    var noteSearch by remember { mutableStateOf("") }
    var showArchived by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("All") }
    var sortAlphabetically by remember { mutableStateOf(false) }
    val categories = listOf("All") + notes.map { it.category }.filter { it.isNotBlank() }.distinct().sorted()
    val filteredNotes = notes.filter { it.isArchived == showArchived && (selectedCategory == "All" || it.category == selectedCategory) && (it.title.contains(noteSearch, ignoreCase = true) || it.body.contains(noteSearch, ignoreCase = true)) }.let { filtered -> if (sortAlphabetically) filtered.sortedBy { it.title.lowercase() } else filtered.sortedWith(compareByDescending<NoteEntity> { it.isPinned }.thenByDescending { it.updatedAt }) }

    fun startNewNote() {
        editing = null
        title = ""
        body = ""
        category = "Umum"
        showEditor = true
    }
    fun startEdit(note: NoteEntity) {
        editing = note
        title = note.title
        body = note.body
        category = note.category
        showEditor = true
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Flex Note") }) },
        bottomBar = {
            NavigationBar {
                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selected == index,
                        onClick = { selected = index },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (selected == 0 || selected == 1) {
                FloatingActionButton(onClick = {
                    if (selected == 0) startNewNote() else {
                        editingChecklist = null
                        checklistTitle = ""
                        checklistItems = ""
                        showChecklistEditor = true
                    }
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Create note")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().background(themeColors[themeChoice]).padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = when (selected) {
                    0 -> "Your notes"
                    1 -> "Your checklists"
                    2 -> "Choose your style"
                    else -> "Settings"
                },
                style = MaterialTheme.typography.headlineSmall
            )
            when (selected) {
                0 -> {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) { 
                        TextButton(onClick = { showArchived = false }) { Text("Notes") } 
                        TextButton(onClick = { showArchived = true }) { Text("Archive") } 
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        categories.forEach { categoryName ->
                            TextButton(onClick = { selectedCategory = categoryName }) { Text(if (selectedCategory == categoryName) "• $categoryName" else categoryName) }
                        }
                    }
                    OutlinedTextField(value = noteSearch, onValueChange = { noteSearch = it }, label = { Text("Search notes") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { sortAlphabetically = false }) { Text(if (!sortAlphabetically) "• Recent / pinned" else "Recent / pinned") }
                        TextButton(onClick = { sortAlphabetically = true }) { Text(if (sortAlphabetically) "• A–Z" else "A–Z") }
                    }
                    if (filteredNotes.isEmpty()) {
                        Text(if (showArchived) "No archived notes." else if (noteSearch.isBlank()) "No notes yet. Tap + to create your first note." else "No matching notes found.")
                    } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(filteredNotes, key = { it.id }) { note ->
                            Card(modifier = Modifier.fillMaxWidth().clickable { startEdit(note) }) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(note.title.ifBlank { "Untitled note" }, style = MaterialTheme.typography.titleMedium)
                                        Text("Kategori: ${note.category}", style = MaterialTheme.typography.labelSmall)
                                        if (note.body.isNotBlank()) {
                                            Text(note.body, maxLines = 3, style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                    TextButton(onClick = {
                                        val sharedText = buildString {
                                            append(note.title.ifBlank { "Untitled note" })
                                            append("\nCategory: ")
                                            append(note.category)
                                            if (note.body.isNotBlank()) {
                                                append("\n\n")
                                                append(note.body)
                                            }
                                        }
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, sharedText)
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "Share note"))
                                    }) { Text("Share") }
                                    TextButton(onClick = {
                                        scope.launch {
                                            dao.update(note.copy(isPinned = !note.isPinned, updatedAt = System.currentTimeMillis()))
                                        }
                                    }) { Text(if (note.isPinned) "Unpin" else "Pin") }
                                    TextButton(onClick = { scope.launch { dao.update(note.copy(isArchived = !note.isArchived, updatedAt = System.currentTimeMillis())) } }) { Text(if (note.isArchived) "Restore" else "Archive") }
                                    IconButton(onClick = { pendingDeleteNote = note }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete note")
                                    }
                                }
                            }
                        }
                    }
                    }
                }
                1 -> {
                    OutlinedTextField(
                        value = checklistSearch,
                        onValueChange = { checklistSearch = it },
                        label = { Text("Search checklists") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    val visibleChecklists = checklists.filter { it.title.contains(checklistSearch, ignoreCase = true) || it.items.contains(checklistSearch, ignoreCase = true) }
                    if (visibleChecklists.isEmpty()) {
                        Text(if (checklists.isEmpty()) "No checklists yet. Tap + to create one." else "No matching checklists found.")
                    } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(visibleChecklists, key = { it.id }) { list ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Text(list.title.ifBlank { "Untitled checklist" }, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                        TextButton(onClick = {
                                            val sharedText = buildString {
                                                append(list.title.ifBlank { "Untitled checklist" })
                                                append("\n\n")
                                                append(list.items.lines().joinToString("\n") { if (it.startsWith("✓ ")) "[x] ${it.removePrefix("✓ ")}" else "[ ] $it" })
                                            }
                                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, sharedText)
                                            }
                                            context.startActivity(Intent.createChooser(sendIntent, "Share checklist"))
                                        }) { Text("Share") }
                                        TextButton(onClick = { editingChecklist = list; checklistTitle = list.title; checklistItems = list.items.lines().joinToString("\n") { if (it.startsWith("✓ ")) "[x] ${it.removePrefix("✓ ")}" else "[ ] $it" }; showChecklistEditor = true }) { Text("Edit") }
                                        IconButton(onClick = { pendingDeleteChecklist = list }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete checklist")
                                        }
                                    }
                                    val checklistLines = list.items.lines().filter { it.isNotBlank() }
                                    val completedCount = checklistLines.count { it.startsWith("✓ ") }
                                    Text("$completedCount / ${checklistLines.size} completed", style = MaterialTheme.typography.labelMedium)
                                    if (checklistLines.isNotEmpty()) {
                                        TextButton(onClick = {
                                            val markAll = completedCount < checklistLines.size
                                            val updatedItems = list.items.lines().map { line ->
                                                when {
                                                    line.isBlank() -> line
                                                    markAll && !line.startsWith("✓ ") -> "✓ $line"
                                                    !markAll && line.startsWith("✓ ") -> line.removePrefix("✓ ")
                                                    else -> line
                                                }.trimEnd()
                                            }.joinToString("\n")
                                            scope.launch { checklistDao.update(list.copy(items = updatedItems, updatedAt = System.currentTimeMillis())) }
                                        }) { Text(if (completedCount == checklistLines.size) "Uncheck all" else "Complete all") }
                                    }
                                    if (completedCount > 0) {
                                        TextButton(onClick = {
                                            val remaining = list.items.lines().filter { it.isNotBlank() && !it.startsWith("✓ ") }.joinToString("\n")
                                            scope.launch { checklistDao.update(list.copy(items = remaining, updatedAt = System.currentTimeMillis())) }
                                        }) { Text("Clear completed") }
                                    }
                                    list.items.lines().filter { it.isNotBlank() }.forEachIndexed { index, line ->
                                        val checked = line.startsWith("✓ ")
                                        val label = if (checked) line.removePrefix("✓ ") else line
                                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                            Checkbox(checked = checked, onCheckedChange = {
                                                val changed = list.items.lines().toMutableList()
                                                changed[index] = if (it) "✓ $label" else label
                                                scope.launch { checklistDao.update(list.copy(items = changed.joinToString("\n"), updatedAt = System.currentTimeMillis())) }
                                            })
                                            Text(label, modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    }
                }
                2 -> {
                    Text("Choose a theme", style = MaterialTheme.typography.titleMedium)
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(themeNames.size) { index ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { themeChoice = index; context.getSharedPreferences("flexnote_settings", android.content.Context.MODE_PRIVATE).edit().putInt("theme_choice", index).apply() },
                                colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = themeColors[index])
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(themeNames[index], color = themeTextColors[index])
                                    Text(if (themeChoice == index) "Selected ✓" else "Choose", color = themeTextColors[index])
                                }
                            }
                        }
                    }
                }
                else -> {
                    Text("Flex Note – Smart Notepad", style = MaterialTheme.typography.titleLarge)
                    Text("A simple space for notes, ideas, and checklists.")
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Your data", style = MaterialTheme.typography.titleMedium)
                            Text("Notes and checklists are stored locally on this device. They remain available when you reopen the app.")
                        }
                    }
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Language", style = MaterialTheme.typography.titleMedium)
                            Text("Current language: ${languages[languageChoice]}")
                            TextButton(onClick = { showLanguagePicker = true }) { Text("Choose language") }
                        }
                    }
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Appearance", style = MaterialTheme.typography.titleMedium)
                            Text("Current theme: ${themeNames[themeChoice]}")
                            TextButton(onClick = { selected = 2 }) { Text("Change theme") }
                        }
                    }
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("About Flex Note", style = MaterialTheme.typography.titleMedium)
                            Text("Organize everyday thoughts with notes, categories, archives, and checklists.")
                            Text("Version 1.0")
                        }
                    }
                }
            }
        }
    }

    if (showLanguagePicker) {
        AlertDialog(
            onDismissRequest = { showLanguagePicker = false },
            title = { Text("Choose language") },
            text = {
                LazyColumn {
                    items(languages) { language ->
                        TextButton(
                            onClick = {
                                languageChoice = languages.indexOf(language)
                                context.getSharedPreferences("flexnote_settings", android.content.Context.MODE_PRIVATE).edit().putInt("language_choice", languageChoice).apply()
                                showLanguagePicker = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(if (languages.indexOf(language) == languageChoice) "✓ $language" else language) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showLanguagePicker = false }) { Text("Close") } }
        )
    }

    if (pendingDeleteNote != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteNote = null },
            title = { Text("Delete note?") },
            text = { Text("This note will be permanently deleted.") },
            confirmButton = {
                Button(onClick = {
                    val noteToDelete = pendingDeleteNote
                    pendingDeleteNote = null
                    if (noteToDelete != null) scope.launch { dao.delete(noteToDelete) }
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { pendingDeleteNote = null }) { Text("Cancel") } }
        )
    }

    if (pendingDeleteChecklist != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteChecklist = null },
            title = { Text("Delete checklist?") },
            text = { Text("This checklist will be permanently deleted.") },
            confirmButton = {
                Button(onClick = {
                    val checklistToDelete = pendingDeleteChecklist
                    pendingDeleteChecklist = null
                    if (checklistToDelete != null) scope.launch { checklistDao.delete(checklistToDelete) }
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { pendingDeleteChecklist = null }) { Text("Cancel") } }
        )
    }

    if (showChecklistEditor) {
        AlertDialog(
            onDismissRequest = { showChecklistEditor = false },
            title = { Text(if (editingChecklist == null) "New checklist" else "Edit checklist") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = checklistTitle, onValueChange = { checklistTitle = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = checklistItems, onValueChange = { checklistItems = it }, label = { Text("Items (one per line)") }, modifier = Modifier.fillMaxWidth(), minLines = 4)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val lines = checklistItems.lines().map { it.trim() }.filter { it.isNotEmpty() }.joinToString("\n") { line -> when { line.startsWith("[x] ", ignoreCase = true) -> "✓ ${line.substring(4).trim()}"; line.startsWith("[ ] ") -> line.substring(4).trim(); else -> line } }
                    scope.launch {
                        val existing = editingChecklist
                        if (existing == null) checklistDao.insert(ChecklistEntity(title = checklistTitle.trim(), items = lines))
                        else checklistDao.update(existing.copy(title = checklistTitle.trim(), items = lines, updatedAt = System.currentTimeMillis()))
                    }
                    editingChecklist = null
                    showChecklistEditor = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingChecklist = null; showChecklistEditor = false }) { Text("Cancel") } }
        )
    }

    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = { Text(if (editing == null) "New note" else "Edit note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Category (e.g. Work, Personal, Ideas)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it },
                        label = { Text("Write a note…") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4
                    )
                    Text(
                        "${body.length} characters · ${body.trim().let { if (it.isBlank()) 0 else it.split(Regex("\\s+")).size }} words",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val old = editing
                    scope.launch {
                        if (old == null) {
                            dao.insert(NoteEntity(title = title.trim(), body = body.trim(), category = category.trim().ifBlank { "Umum" }))
                        } else {
                            dao.update(old.copy(title = title.trim(), body = body.trim(), category = category.trim().ifBlank { "Umum" }, updatedAt = System.currentTimeMillis()))
                        }
                    }
                    showEditor = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditor = false }) { Text("Cancel") }
            }
        )
    }
}
