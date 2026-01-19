package com.example.pertemuan11todolist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pertemuan11todolist.data.model.GoogleAuthUiClient
import com.example.pertemuan11todolist.presentation.sign_in.SignInScreen
import com.example.pertemuan11todolist.presentation.sign_in.SignInViewModel
import com.example.pertemuan11todolist.presentation.todo.EditTodoScreen
import com.example.pertemuan11todolist.presentation.todo.TodoScreen
import com.example.pertemuan11todolist.presentation.todo.TodoViewModel
import com.example.pertemuan11todolist.ui.theme.Pertemuan11todoListTheme
import kotlinx.coroutines.launch
import java.lang.String

class MainActivity : ComponentActivity() {

    private val googleAuthUiClient by lazy {
        GoogleAuthUiClient(context = applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            Pertemuan11todoListTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val todoViewModel: TodoViewModel = viewModel()
                    val scope = rememberCoroutineScope()

                    NavHost(navController = navController, startDestination = "sign_in"){
                        composable("sign_in") {
                            val signInViewModel: SignInViewModel = viewModel()
                            val state by signInViewModel.state.collectAsStateWithLifecycle()

                            LaunchedEffect(Unit) {
                                if (googleAuthUiClient.getSignInUser() != null) {
                                    navController.navigate("todo_list") {
                                        popUpTo("sign_in") { inclusive = true }
                                    }
                                }
                            }

                            LaunchedEffect(state.isSignInSuccessful) {
                                if (state.isSignInSuccessful) {
                                    navController.navigate("todo_list") {
                                        popUpTo("sign_in") { inclusive = true }
                                    }
                                    signInViewModel.resetState()
                                }
                            }

                            SignInScreen(
                                state = state,
                                onSignInClick = {
                                    scope.launch {
                                        val result = googleAuthUiClient.signIn()
                                        signInViewModel.onSignInResult(result)
                                    }
                                }
                            )
                        }

                        // 2. SCREEN: TODO LIST
                        composable("todo_list") {
                            TodoScreen(
                                userData = googleAuthUiClient.getSignInUser(),
                                viewModel = todoViewModel,
                                onSignOut = {
                                    scope.launch {
                                        googleAuthUiClient.signOut()
                                        navController.navigate("sign_in") {
                                            popUpTo("todo_list") { inclusive = true }
                                        }
                                    }
                                },
                                onNavigateToEdit = { todo ->
                                    navController.navigate("edit_todo/${todo.todoId}")
                                }
                            )
                        }

                        // 3. SCREEN: EDIT TODO
                        composable(
                            route = "edit_todo/{todoId}",
                            arguments = listOf(navArgument("todoId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val todoId = backStackEntry.arguments?.getString("todoId") ?: ""
                            val todos by todoViewModel.todos.collectAsStateWithLifecycle()
                            val todo = todos.find { it.todoId == todoId }
                            val userId = googleAuthUiClient.getSignInUser()?.userId ?: ""

                            todo?.let {
                                EditTodoScreen(
                                    todo = it,
                                    onSave = { newTitle ->
                                        todoViewModel.updateTitle(userId, todoId, newTitle)
                                        navController.popBackStack()
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}