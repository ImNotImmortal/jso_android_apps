package com.example.todolister

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todolister.ui.TodoListScreen
import com.example.todolister.ui.TodoViewModel
import com.example.todolister.ui.theme.ToDoListerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: TodoViewModel = viewModel()
            val isDarkTheme by viewModel.isDarkTheme.collectAsState()

            ToDoListerTheme(darkTheme = isDarkTheme) {
                TodoListScreen(viewModel = viewModel)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TodoListScreenPreview() {
    ToDoListerTheme(darkTheme = true) {
        TodoListScreen()
    }
}
