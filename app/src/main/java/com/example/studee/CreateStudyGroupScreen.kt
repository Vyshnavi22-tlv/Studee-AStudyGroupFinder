package com.example.studee

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun CreateStudyGroupScreen(
    onSubmit: (String, String, String, Int) -> Unit
) {
    var groupName by remember { mutableStateOf("") }
    var domain by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var maxMembers by remember { mutableStateOf("") }

    // 🎨 Same Pastel Purple Theme
    val pastelPurpleBackground = Color(0xFFF3E8FF)
    val primaryPurple = Color(0xFFB388FF)
    val darkPurpleText = Color(0xFF4A148C)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = pastelPurpleBackground
    ) {

        Column(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Create New Study Group",
                style = MaterialTheme.typography.headlineMedium,
                color = darkPurpleText
            )

            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value = groupName,
                onValueChange = { groupName = it },
                label = { Text("Group Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = domain,
                onValueChange = { domain = it },
                label = { Text("Domain / Subject") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = maxMembers,
                onValueChange = { maxMembers = it },
                label = { Text("Max Members") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    val count = maxMembers.toIntOrNull() ?: 10
                    onSubmit(groupName, domain, description, count)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryPurple
                )
            ) {
                Text("Create Group", color = Color.White)
            }
        }
    }
}
