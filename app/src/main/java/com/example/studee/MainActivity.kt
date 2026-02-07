package com.example.studee

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.example.studee.ui.theme.StudeeTheme
import com.google.android.gms.auth.api.signin.*

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val googleClient = getGoogleClient()

        setContent {
            StudeeTheme {

                val navController = rememberNavController()
                val viewModel: StudyGroupViewModel = viewModel()

                val googleLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.StartActivityForResult()
                ) { result ->
                    val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                    if (task.isSuccessful) {
                        val account = task.result
                        viewModel.currentUserName = account?.displayName ?: "User"
                        navController.navigate("userinfo")
                    } else {
                        println("Google Sign-In Failed: ${task.exception}")
                    }
                }

                NavHost(navController, startDestination = "login") {

                    composable("login") {
                        LoginScreen(
                            onValidEmailLogin = { email, _ ->
                                // Extract username from email
                                viewModel.currentUserName = email.substringBefore("@")
                                navController.navigate("userinfo")
                            },
                            onGoogleLogin = {
                                googleLauncher.launch(googleClient.signInIntent)
                            },
                            onForgotPassword = {
                                navController.navigate("forgot_password")
                            }
                        )
                    }

                    composable("forgot_password") {
                        ForgotPasswordScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("userinfo") {
                        UserInfoScreen(
                            onSubmit = { username, _, _ ->
                                if (username.isNotBlank()) {
                                    viewModel.currentUserName = username
                                }
                                navController.navigate("dashboard") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("dashboard") {
                        DashboardScreen(
                            viewModel = viewModel,
                            onCreateNew = { navController.navigate("create_group") },
                            onJoinGroup = { navController.navigate("join_group") },
                            onGroupClick = { groupId ->
                                navController.navigate("group_dashboard/$groupId")
                            }
                        )
                    }

                    composable("create_group") {
                        CreateStudyGroupScreen(
                            onSubmit = { name, domain, description, maxMembers ->
                                viewModel.addGroup(name, domain, description, maxMembers)
                                navController.popBackStack()
                            }
                        )
                    }

                    composable("join_group") {
                        JoinGroupScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("group_dashboard/{groupId}") { backStackEntry ->
                        val groupId = backStackEntry.arguments?.getString("groupId") ?: ""
                        GroupDashboardScreen(
                            groupId = groupId,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }

    private fun getGoogleClient(): GoogleSignInClient {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .build()

        return GoogleSignIn.getClient(this, gso)
    }
}