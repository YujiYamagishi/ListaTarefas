package com.empresa.listatarefas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.material3.Text
import androidx.compose.ui.tooling.preview.Preview
import com.empresa.listatarefas.interfaces.TaskListScreen
import com.empresa.listatarefas.repository.TaskRepository
import com.empresa.listatarefas.ui.theme.ListaTarefasTheme

class MainActivity : ComponentActivity() {

    private lateinit var repository: TaskRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        repository = TaskRepository(context = this)

        setContent {
            ListaTarefasTheme(dynamicColor = false) {
                TaskListScreen(repository = repository)
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ListaTarefasTheme {
        Greeting("Android")
    }
}
