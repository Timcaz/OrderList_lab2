package com.example.orderlist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = ShoppingDatabase.getDatabase(applicationContext)
        val dao = db.shoppingDao()

        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                ShoppingListScreen(dao)
            }
        }
    }
}

@Composable
fun ShoppingListScreen(dao: ShoppingDao) {
    val items by dao.getAllItems().collectAsState(initial = emptyList())

    var textState by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    val totalCount = items.size
    val boughtCount = items.count { it.isBought }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = textState,
            onValueChange = { textState = it },
            label = { Text("Додати товар") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (textState.isNotBlank()) {
                    val newItem = ShoppingItem(name = textState)
                    scope.launch { dao.insertItem(newItem) }
                    textState = ""
                }
            },
            modifier = Modifier
                .padding(top = 8.dp)
                .fillMaxWidth()
        ) {
            Text("Додати")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Text(
                text = "Всього: $totalCount | Куплено: $boughtCount",
                modifier = Modifier.padding(12.dp),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Список покупок
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(items) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    ) {
                        Checkbox(
                            checked = item.isBought,
                            onCheckedChange = { isChecked ->
                                scope.launch {
                                    dao.updateItem(item.copy(isBought = isChecked))
                                }
                            }
                        )

                        Text(
                            text = item.name,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 8.dp),
                            style = if (item.isBought) LocalTextStyle.current.copy(textDecoration = TextDecoration.LineThrough)
                            else LocalTextStyle.current
                        )

                        IconButton(
                            onClick = {
                                scope.launch {
                                    dao.deleteItem(item)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Видалити",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}