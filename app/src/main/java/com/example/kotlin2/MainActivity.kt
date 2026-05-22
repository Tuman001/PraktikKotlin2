package com.example.kotlin2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

data class User(val name: String, val lastSeenSeconds: Int, val avatarColor: Color)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ContactListScreen()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactListScreen() {
    var users by remember { mutableStateOf(listOf(
        User("Alex", 10, Color.Black),
        User("Вася", 3480, Color.Blue),
        User("Женя :)", 3601, Color.LightGray),
        User("Олег", 3600, Color.Red),
        User("Аркадий", 7200, Color.DarkGray),
        User("Crazy Frog", 10800, Color.Gray)
    )) }

    var searchQuery by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var newContactName by remember { mutableStateOf("") }

    val filteredUsers = users.filter { it.name.contains(searchQuery, ignoreCase = true) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        // Поиск без иконки (просто текстовое поле)
        TextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Поиск") },
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = Color(0xFFF5F5F5),
                focusedContainerColor = Color(0xFFF5F5F5)
            ),
            shape = CircleShape
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Кнопка добавления (только текст)
        Text(
            text = "Добавить контакт",
            color = Color(0xFF2196F3),
            fontSize = 16.sp,
            modifier = Modifier
                .clickable { showDialog = true }
                .padding(vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))
        Divider(color = Color.LightGray, thickness = 0.5.dp)

        LazyColumn {
            items(filteredUsers) { user ->
                ContactItem(user)
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Новый контакт") },
            text = {
                TextField(
                    value = newContactName,
                    onValueChange = { newContactName = it },
                    placeholder = { Text("Имя контакта") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (newContactName.isNotBlank()) {
                        users = users + User(newContactName, 0, Color(Random.nextInt()))
                        newContactName = ""
                        showDialog = false
                    }
                }) { Text("ОК") }
            }
        )
    }
}

@Composable
fun ContactItem(user: User) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(42.dp).background(user.avatarColor, shape = CircleShape))
        Spacer(modifier = Modifier.width(15.dp))
        Column {
            Text(text = user.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(text = agoToText(user.lastSeenSeconds), color = Color.Gray, fontSize = 13.sp)
        }
    }
}

// Логика agoToText (не меняется)
fun agoToText(seconds: Int): String {
    return when (seconds) {
        in 0..60 -> "был(а) только что"
        in 61..(60 * 60) -> "был(а) в сети ${minutesToText(seconds / 60)}"
        in (60 * 60 + 1)..(24 * 60 * 60) -> "был(а) в сети ${hoursToText(seconds / 3600)}"
        in (24 * 60 * 60 + 1)..(2 * 24 * 60 * 60) -> "был(а) вчера"
        in (2 * 24 * 60 * 60 + 1)..(3 * 24 * 60 * 60) -> "был(а) позавчера"
        else -> "был(а) давно"
    }
}

fun minutesToText(minutes: Int): String {
    val count = when {
        minutes % 10 == 1 && minutes % 100 != 11 -> "$minutes минуту"
        minutes % 10 in 2..4 && (minutes % 100 !in 12..14) -> "$minutes минуты"
        else -> "$minutes минут"
    }
    return "$count назад"
}

fun hoursToText(hours: Int): String {
    val count = when {
        hours % 10 == 1 && hours % 100 != 11 -> "$hours час"
        hours % 10 in 2..4 && (hours % 100 !in 12..14) -> "$hours часа"
        else -> "$hours часов"
    }
    return "$count назад"
}
