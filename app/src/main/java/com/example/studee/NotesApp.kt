package com.example.studee

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun NotesApp() {
    var currentScreen by remember { mutableStateOf("list") }
    var currentNote by remember { mutableStateOf<Note?>(null) }
    var allNotes by remember { mutableStateOf(listOf<Note>()) }

    when (currentScreen) {
        "list" -> {
            NotesListScreen(
                { },
                notes = allNotes,
                onCreateNote = {
                    currentNote = null
                    currentScreen = "editor"
                },
                onEditNote = { note ->
                    currentNote = note
                    currentScreen = "editor"
                }
            ) { note ->
                allNotes = allNotes.filter { it.id != note.id }
            }
        }

        "editor" -> {
            NotesEditorScreen(
                existingNote = currentNote,
                onNavigateBack = { currentScreen = "list" },
                onNoteSaved = { note ->
                    allNotes = if (currentNote != null) {
                        allNotes.map { if (it.id == note.id) note else it }
                    } else {
                        allNotes + note
                    }
                    currentScreen = "list"
                }
            )
        }
    }
}

data class Note(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val content: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val lastModified: Long = System.currentTimeMillis()
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesListScreen(
    function: () -> Unit,
    notes: List<Note>,
    onCreateNote: () -> Unit,
    onEditNote: (Note) -> Unit,
    onDeleteNote: (Note) -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var noteToDelete by remember { mutableStateOf<Note?>(null) }

    // 🎨 Pastel Purple Theme
    val pastelPurpleBackground = Color(0xFFF3E8FF)
    val primaryPurple = Color(0xFFB388FF)
    val darkPurpleText = Color(0xFF4A148C)

    Scaffold(
        containerColor = pastelPurpleBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text("My Notes", color = darkPurpleText)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFE9D5FF)
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateNote,
                containerColor = primaryPurple
            ) {
                Icon(Icons.Default.Add, "Create Note", tint = Color.White)
            }
        }
    ) { paddingValues ->

        if (notes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {

                    Icon(
                        Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(80.dp),
                        tint = primaryPurple
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        "No notes yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = darkPurpleText
                    )

                    Text(
                        "Tap + to create your first note",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(notes) { note ->
                    NoteCard(
                        note = note,
                        onClick = { onEditNote(note) },
                        onDelete = {
                            noteToDelete = note
                            showDeleteDialog = true
                        }
                    )
                }
            }
        }
    }

    if (showDeleteDialog && noteToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = pastelPurpleBackground,
            title = { Text("Delete Note", color = darkPurpleText) },
            text = { Text("Are you sure?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        noteToDelete?.let { onDeleteNote(it) }
                        showDeleteDialog = false
                    }
                ) {
                    Text("Delete", color = primaryPurple)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = darkPurpleText)
                }
            }
        )
    }
}

@Composable
fun NoteCard(
    note: Note,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Text(
                    text = note.title.ifBlank { "Untitled" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    color = Color(0xFF4A148C)
                )

                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color(0xFF9575CD)
                    )
                }
            }

            if (note.content.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = note.content,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = formatDate(note.lastModified),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesEditorScreen(
    existingNote: Note? = null,
    onNavigateBack: () -> Unit,
    onNoteSaved: (Note) -> Unit
) {
    var title by remember { mutableStateOf(existingNote?.title ?: "") }
    var content by remember { mutableStateOf(existingNote?.content ?: "") }
    var showDialog by remember { mutableStateOf(false) }

    val hasChanges =
        title != (existingNote?.title ?: "") ||
                content != (existingNote?.content ?: "")

    val pastelPurpleBackground = Color(0xFFF3E8FF)
    val primaryPurple = Color(0xFFB388FF)
    val darkPurpleText = Color(0xFF4A148C)

    Scaffold(
        containerColor = pastelPurpleBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (existingNote == null) "New Note" else "Edit Note",
                        color = darkPurpleText
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (hasChanges) showDialog = true
                            else onNavigateBack()
                        }
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            "Back",
                            tint = darkPurpleText
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val note = existingNote?.copy(
                                title = title,
                                content = content,
                                lastModified = System.currentTimeMillis()
                            ) ?: Note(title = title, content = content)
                            onNoteSaved(note)
                        },
                        enabled = hasChanges && (title.isNotBlank() || content.isNotBlank())
                    ) {
                        Icon(Icons.Default.Check, "Save", tint = primaryPurple)
                    }
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Title") },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                placeholder = { Text("Start typing...") }
            )

            if (hasChanges) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(primaryPurple)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Unsaved changes",
                        style = MaterialTheme.typography.labelSmall,
                        color = darkPurpleText
                    )
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = pastelPurpleBackground,
            title = { Text("Unsaved Changes", color = darkPurpleText) },
            text = { Text("Save before leaving?") },
            confirmButton = {
                TextButton(onClick = {
                    val note = existingNote?.copy(
                        title = title,
                        content = content,
                        lastModified = System.currentTimeMillis()
                    ) ?: Note(title = title, content = content)
                    onNoteSaved(note)
                    showDialog = false
                }) {
                    Text("Save", color = primaryPurple)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDialog = false
                    onNavigateBack()
                }) {
                    Text("Discard", color = darkPurpleText)
                }
            }
        )
    }
}

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
