package com.example.studee

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun UserInfoScreen(
    onSubmit: (String, String, String) -> Unit
) {
    var username by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("") }
    var interest by remember { mutableStateOf("") }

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
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Tell us about yourself",
                style = MaterialTheme.typography.headlineSmall,
                color = darkPurpleText
            )

            Spacer(Modifier.height(24.dp))

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = level,
                onValueChange = { level = it },
                label = { Text("Study Level (e.g., 10th, UG, PG)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = interest,
                onValueChange = { interest = it },
                label = { Text("Study Interest") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = { onSubmit(username, level, interest) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryPurple
                )
            ) {
                Text("Continue", color = Color.White)
            }
        }
    }
}
