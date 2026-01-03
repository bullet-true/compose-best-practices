package com.ifedorov.composetraining

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.ifedorov.composetraining.bestPractices.Contact
import com.ifedorov.composetraining.bestPractices.ContactListWithRemember
import com.ifedorov.composetraining.bestPractices.MessagesScreen
import com.ifedorov.composetraining.ui.theme.ComposeTrainingTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ComposeTrainingTheme {
                Scaffold { innerPadding ->
                    //MessagesScreen(innerPadding)
                    //ContactListWithRemember(contacts,innerPadding)
                }
            }
        }
    }
}

val contacts = listOf(
    Contact("Alice", 25),
    Contact("Bob", 30),
    Contact("Charlie", 20),
    Contact("David", 25),
    Contact("David", 23),
    Contact("David", 28),
    Contact("David", 28),
    Contact("David", 28),
    Contact("David", 28),
    Contact("David", 28),
    Contact("David", 28),
    Contact("David", 28),
    Contact("David", 28),
    Contact("David", 28),
    Contact("David", 28),
    Contact("David", 28),
    Contact("David", 28),
    Contact("David", 28),
    Contact("David", 28),
    Contact("David", 28),
    Contact("David", 28),
    Contact("David", 28),
    Contact("David", 28),
    Contact("David", 28),
    Contact("David", 88),
    Contact("David", 48),
    Contact("David", 38),
)