package com.example.studee

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: StudyGroupViewModel,
    onCreateNew: () -> Unit,
    onJoinGroup: () -> Unit,
    onGroupClick: (String) -> Unit
) {
    val groups = viewModel.groups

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
                        "My Study Groups",
                        color = darkPurpleText
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFE9D5FF)
                )
            )
        }
    ) { paddingValues ->

        if (groups.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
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
                        "No study groups yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = darkPurpleText
                    )

                    Text(
                        "Create or join a group to get started",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {

                        Button(
                            onClick = onCreateNew,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = primaryPurple
                            )
                        ) {
                            Icon(
                                Icons.Filled.Add,
                                contentDescription = null,
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Create Group", color = Color.White)
                        }

                        OutlinedButton(
                            onClick = onJoinGroup,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = primaryPurple
                            )
                        ) {
                            Text("Join Group")
                        }
                    }
                }
            }
        } else {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {

                groups.forEach { group ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable { onGroupClick(group.id) },
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Column(Modifier.padding(16.dp)) {

                            Text(
                                text = group.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = darkPurpleText
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = group.domain,
                                style = MaterialTheme.typography.bodyMedium,
                                color = primaryPurple
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "${group.members.size}/${group.maxMembers} members",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Button(
                        onClick = onCreateNew,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryPurple
                        )
                    ) {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = null,
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Create New", color = Color.White)
                    }

                    OutlinedButton(
                        onClick = onJoinGroup,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = primaryPurple
                        )
                    ) {
                        Text("Join Group")
                    }
                }
            }
        }
    }
}
