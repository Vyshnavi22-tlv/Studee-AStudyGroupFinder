package com.example.studee

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupDashboardScreen(
    groupId: String,
    viewModel: StudyGroupViewModel,
    onBack: () -> Unit
) {
    val group = viewModel.getGroupById(groupId)
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Overview", "Chat", "Notes", "Members")
    var showLeaveDialog by remember { mutableStateOf(false) }

    // 🎨 Pastel Purple Theme
    val pastelPurpleBackground = Color(0xFFF3E8FF)
    val primaryPurple = Color(0xFFB388FF)
    val darkPurpleText = Color(0xFF4A148C)

    if (group == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Group not found")
        }
        return
    }

    Scaffold(
        containerColor = pastelPurpleBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        group.name,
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
                actions = {
                    if (group.creatorName != viewModel.currentUserName) {
                        IconButton(onClick = { showLeaveDialog = true }) {
                            Icon(
                                Icons.Default.ExitToApp,
                                contentDescription = "Leave Group",
                                tint = darkPurpleText
                            )
                        }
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

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color(0xFFE9D5FF),
                contentColor = primaryPurple
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                title,
                                color = if (selectedTab == index)
                                    darkPurpleText
                                else
                                    Color.Gray
                            )
                        }
                    )
                }
            }

            when (selectedTab) {
                0 -> GroupOverviewTab(group)
                1 -> GroupChatScreen(groupId = groupId, viewModel = viewModel)
                2 -> NotesApp()
                3 -> GroupMembersTab(group, viewModel)
            }
        }
    }

    if (showLeaveDialog) {
        AlertDialog(
            onDismissRequest = { showLeaveDialog = false },
            containerColor = pastelPurpleBackground,
            title = {
                Text(
                    "Leave Group",
                    color = darkPurpleText
                )
            },
            text = {
                Text("Are you sure you want to leave ${group.name}?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.leaveGroup(groupId)
                        showLeaveDialog = false
                        onBack()
                    }
                ) {
                    Text("Leave", color = primaryPurple)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveDialog = false }) {
                    Text("Cancel", color = darkPurpleText)
                }
            }
        )
    }
}

@Composable
fun GroupOverviewTab(group: StudyGroup) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFE9D5FF)
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = group.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4A148C)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = group.domain,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF7C4DFF)
                        )
                    }
                    Icon(
                        Icons.Filled.AccountCircle,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = Color(0xFF7C4DFF)
                    )
                }

                if (group.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = group.description,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Group Information",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4A148C)
        )

        Spacer(modifier = Modifier.height(16.dp))

        InfoCard(
            icon = Icons.Default.Person,
            title = "Created By",
            content = group.creatorName
        )

        Spacer(modifier = Modifier.height(12.dp))

        InfoCard(
            icon = Icons.Filled.AccountCircle,
            title = "Members",
            content = "${group.members.size} / ${group.maxMembers} members"
        )

        Spacer(modifier = Modifier.height(12.dp))

        InfoCard(
            icon = Icons.Default.Info,
            title = "Status",
            content = if (group.members.size >= group.maxMembers) "Full" else "Open"
        )
    }
}

@Composable
fun InfoCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    content: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFFFFF)
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.padding(end = 16.dp),
                tint = Color(0xFF7C4DFF)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF4A148C)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = content,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun GroupMembersTab(group: StudyGroup, viewModel: StudyGroupViewModel) {
    val currentUser = viewModel.currentUserName

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Members (${group.members.size}/${group.maxMembers})",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4A148C)
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(group.members) { member ->
                MemberCard(
                    member = member,
                    isCreator = member == group.creatorName,
                    isCurrentUser = member == currentUser
                )
            }
        }
    }
}

@Composable
fun MemberCard(
    member: String,
    isCreator: Boolean,
    isCurrentUser: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 12.dp),
                    tint = Color(0xFF7C4DFF)
                )

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = member,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (isCurrentUser) FontWeight.Bold else FontWeight.Normal
                        )
                        if (isCurrentUser) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "(You)",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF7C4DFF)
                            )
                        }
                    }
                    if (isCreator) {
                        Text(
                            text = "Group Creator",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF9575CD)
                        )
                    }
                }
            }

            if (isCreator) {
                Icon(
                    Icons.Default.Star,
                    contentDescription = "Creator",
                    tint = Color(0xFF9575CD)
                )
            }
        }
    }
}
