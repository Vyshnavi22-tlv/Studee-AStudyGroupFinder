package com.example.studee

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JoinGroupScreen(
    viewModel: StudyGroupViewModel,
    onBack: () -> Unit
) {
    val availableGroups = viewModel.getAvailableGroups()
    var showJoinDialog by remember { mutableStateOf(false) }
    var selectedGroup by remember { mutableStateOf<StudyGroup?>(null) }
    var joinMessage by remember { mutableStateOf("") }
    var showMessage by remember { mutableStateOf(false) }

    // 🎨 Same Pastel Purple Theme
    val pastelPurpleBackground = Color(0xFFF3E8FF)
    val primaryPurple = Color(0xFFB388FF)
    val darkPurpleText = Color(0xFF4A148C)

    Scaffold(
        containerColor = pastelPurpleBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Join a Group",
                        color = darkPurpleText
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = darkPurpleText
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFE9D5FF)
                )
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            if (showMessage) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFEDE7F6)
                    )
                ) {
                    Text(
                        text = joinMessage,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = darkPurpleText
                    )
                }
            }

            if (availableGroups.isEmpty()) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {

                        Icon(
                            Icons.Filled.AccountCircle,
                            contentDescription = null,
                            modifier = Modifier.size(80.dp),
                            tint = primaryPurple
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            "No available groups",
                            style = MaterialTheme.typography.titleMedium,
                            color = darkPurpleText
                        )

                        Text(
                            "You've joined all available groups!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                    }
                }
            } else {

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(availableGroups) { group ->
                        AvailableGroupCard(
                            group = group,
                            onJoinClick = {
                                selectedGroup = group
                                showJoinDialog = true
                            },
                            primaryPurple = primaryPurple,
                            darkPurpleText = darkPurpleText
                        )
                    }
                }
            }
        }
    }

    if (showJoinDialog && selectedGroup != null) {
        AlertDialog(
            onDismissRequest = { showJoinDialog = false },
            containerColor = pastelPurpleBackground,
            title = {
                Text(
                    "Join ${selectedGroup?.name}?",
                    color = darkPurpleText
                )
            },
            text = {
                Column {
                    Text("Do you want to join this study group?")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Domain: ${selectedGroup?.domain}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "Members: ${selectedGroup?.members?.size}/${selectedGroup?.maxMembers}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val success = viewModel.joinGroup(selectedGroup!!.id)
                        if (success) {
                            joinMessage = "Successfully joined ${selectedGroup?.name}!"
                            showMessage = true
                        } else {
                            joinMessage = "Failed to join group"
                            showMessage = true
                        }
                        showJoinDialog = false
                    }
                ) {
                    Text("Join", color = primaryPurple)
                }
            },
            dismissButton = {
                TextButton(onClick = { showJoinDialog = false }) {
                    Text("Cancel", color = darkPurpleText)
                }
            }
        )
    }
}

@Composable
fun AvailableGroupCard(
    group: StudyGroup,
    onJoinClick: () -> Unit,
    primaryPurple: Color,
    darkPurpleText: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = group.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = darkPurpleText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = group.domain,
                        style = MaterialTheme.typography.bodyMedium,
                        color = primaryPurple
                    )
                }

                Button(
                    onClick = onJoinClick,
                    enabled = group.members.size < group.maxMembers,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryPurple
                    )
                ) {
                    Text("Join", color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = group.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Person,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Created by ${group.creatorName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.AccountCircle,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${group.members.size}/${group.maxMembers}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
