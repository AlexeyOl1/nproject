package com.example.nproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MeshtasticApp()
        }
    }
}

private val BgDark = Color(0xFF0E130F)
private val CardDark = Color(0xFF1A221B)
private val InputDark = Color(0xFF151C16)
private val BorderDark = Color(0xFF28352A)
private val AccentGreen = Color(0xFF6CE694)
private val TextWhite = Color(0xFFF2F5F3)
private val TextGray = Color(0xFF8E9B90)
private val DangerRed = Color(0xFFE57373)

data class QuickButtonItem(
    val id: Int,
    val title: String,
    val message: String,
    val channel: String = "Канал 1",
    val requestAck: Boolean = true
)

data class ChatMessage(
    val id: Int,
    val sender: String,
    val text: String,
    val time: String,
    val isOutgoing: Boolean,
    val status: String = ""
)

@Preview(showBackground = true, widthDp = 390, heightDp = 820)
@Composable
fun MeshtasticApp() {
    var currentTab by remember { mutableIntStateOf(0) }
    var editingButton by remember { mutableStateOf<QuickButtonItem?>(null) }
    var isCreatingNew by remember { mutableStateOf(false) }

    val quickButtons = remember {
        mutableStateListOf(
            QuickButtonItem(1, "Я в порядке", "Я в порядке, всё хорошо."),
            QuickButtonItem(2, "Еду домой", "Выезжаю домой, буду по плану."),
            QuickButtonItem(3, "Нужна помощь", "Нужна помощь, моя позиция выше. Жду ответа."),
            QuickButtonItem(4, "Где ты?", "Где ты? Ответь, как будет связь."),
            QuickButtonItem(5, "Жду на месте", "Я на месте, жду.")
        )
    }

    val messages = remember {
        mutableStateListOf(
            ChatMessage(1, "Роман Т-2", "Вышла на маршрут, связь есть?", "09:14", false),
            ChatMessage(2, "Вы", "Связь есть, иду к перевалу", "09:16", true, "✓✓ Доставлено"),
            ChatMessage(3, "Борис Т-3", "Ок, жду на развилке", "09:21", false),
            ChatMessage(4, "Вы", "Буду через 40 минут", "09:22", true, "✓ Отправлено в сеть"),
            ChatMessage(5, "Роман Т-2", "Принято", "09:24", false),
            ChatMessage(6, "Вы", "Я в порядке", "09:31", true, "Отправка...")
        )
    }

    Surface(modifier = Modifier.fillMaxSize(), color = BgDark) {
        if (isCreatingNew || editingButton != null) {
            ButtonEditorScreen(
                existing = editingButton,
                totalCount = quickButtons.size,
                onBack = {
                    isCreatingNew = false
                    editingButton = null
                },
                onSave = { item ->
                    if (editingButton != null) {
                        val index = quickButtons.indexOfFirst { it.id == editingButton!!.id }
                        if (index != -1) quickButtons[index] = item
                    } else if (quickButtons.size < 8) {
                        quickButtons.add(item.copy(id = (quickButtons.maxOfOrNull { it.id } ?: 0) + 1))
                    }
                    isCreatingNew = false
                    editingButton = null
                },
                onDelete = {
                    editingButton?.let { target -> quickButtons.removeAll { it.id == target.id } }
                    isCreatingNew = false
                    editingButton = null
                }
            )
        } else {
            Scaffold(
                containerColor = BgDark,
                bottomBar = {
                    BottomNavBar(selectedTab = currentTab, onSelect = { currentTab = it })
                }
            ) { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding)) {
                    when (currentTab) {
                        0 -> MessagesScreen(
                            messages = messages,
                            quickButtons = quickButtons,
                            onSendMessage = { text ->
                                if (text.isNotBlank()) {
                                    messages.add(
                                        ChatMessage(
                                            id = messages.size + 1,
                                            sender = "Вы",
                                            text = text,
                                            time = "09:35",
                                            isOutgoing = true,
                                            status = "Отправка..."
                                        )
                                    )
                                }
                            }
                        )
                        1 -> QuickButtonsListScreen(
                            buttons = quickButtons,
                            onAddClick = { isCreatingNew = true },
                            onEditClick = { editingButton = it }
                        )
                        2 -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Настройки узла T-1", color = TextGray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MessagesScreen(
    messages: List<ChatMessage>,
    quickButtons: List<QuickButtonItem>,
    onSendMessage: (String) -> Unit
) {
    var filter by remember { mutableIntStateOf(0) }
    var inputText by remember { mutableStateOf("") }

    val filteredMessages = messages.filter {
        when (filter) {
            1 -> !it.isOutgoing
            2 -> it.isOutgoing
            else -> true
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Сообщения", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                Text("• 12 узлов в сети", fontSize = 13.sp, color = TextGray)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(CardDark)
                    .border(1.dp, BorderDark, RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("• T-1 • 87%", color = AccentGreen, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Все", "Входящие", "Исходящие").forEachIndexed { idx, label ->
                val selected = filter == idx
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) AccentGreen else Color.Transparent)
                        .border(1.dp, if (selected) AccentGreen else BorderDark, RoundedCornerShape(50))
                        .clickable { filter = idx }
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = label,
                        color = if (selected) BgDark else TextWhite,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Text("Сегодня", color = TextGray, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredMessages) { msg ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (msg.isOutgoing) Alignment.End else Alignment.Start
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 280.dp)
                            .clip(
                                RoundedCornerShape(
                                    topStart = 18.dp,
                                    topEnd = 18.dp,
                                    bottomStart = if (msg.isOutgoing) 18.dp else 4.dp,
                                    bottomEnd = if (msg.isOutgoing) 4.dp else 18.dp
                                )
                            )
                            .background(if (msg.isOutgoing) AccentGreen else CardDark)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Column {
                            if (!msg.isOutgoing) {
                                Text(msg.sender, color = AccentGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(2.dp))
                            }
                            Text(
                                text = msg.text,
                                color = if (msg.isOutgoing) BgDark else TextWhite,
                                fontSize = 15.sp
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (msg.status.isNotEmpty()) "${msg.time} • ${msg.status}" else msg.time,
                                color = if (msg.isOutgoing) BgDark.copy(alpha = 0.7f) else TextGray,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickButtons.forEach { btn ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .border(1.dp, AccentGreen, RoundedCornerShape(50))
                        .clickable { onSendMessage(btn.message) }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(btn.title, color = AccentGreen, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Встречаемся у озера", color = TextGray) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(50),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = InputDark,
                    unfocusedContainerColor = InputDark,
                    focusedBorderColor = AccentGreen,
                    unfocusedBorderColor = BorderDark,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                )
            )
            IconButton(
                onClick = {
                    onSendMessage(inputText)
                    inputText = ""
                },
                modifier = Modifier.size(50.dp).clip(CircleShape).background(AccentGreen)
            ) {
                Text("➤", color = BgDark, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun QuickButtonsListScreen(
    buttons: List<QuickButtonItem>,
    onAddClick: () -> Unit,
    onEditClick: (QuickButtonItem) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Быстрые кнопки", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TextWhite)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(CardDark)
                    .border(1.dp, BorderDark, RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("${buttons.size} из 8", color = AccentGreen, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            "Шаблоны появляются над полем ввода. Перетаскивайте, чтобы менять порядок.",
            color = TextGray,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(16.dp))
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(buttons) { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardDark)
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("⋮⋮", color = TextGray, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(2.dp))
                        Text(item.message, color = TextGray, fontSize = 13.sp, maxLines = 1)
                    }
                    IconButton(onClick = { onEditClick(item) }) {
                        Text("✎", color = TextGray, fontSize = 18.sp)
                    }
                }
            }
        }

        Button(
            onClick = onAddClick,
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).height(54.dp),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = AccentGreen)
        ) {
            Text("+ Добавить кнопку", color = BgDark, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun ButtonEditorScreen(
    existing: QuickButtonItem?,
    totalCount: Int,
    onBack: () -> Unit,
    onSave: (QuickButtonItem) -> Unit,
    onDelete: () -> Unit
) {
    var title by remember { mutableStateOf(existing?.title ?: "Нужна помощь") }
    var message by remember { mutableStateOf(existing?.message ?: "Нужна помощь, моя позиция выше. Жду ответа.") }
    var channel by remember { mutableStateOf(existing?.channel ?: "Канал 1") }
    var requestAck by remember { mutableStateOf(existing?.requestAck ?: true) }

    val byteCount = message.toByteArray(Charsets.UTF_8).size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Text("←", color = TextWhite, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = if (existing != null) "Редактирование" else "Новая кнопка",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )
            }
            Text("$totalCount / 12", color = TextGray, fontSize = 14.sp)
        }

        Spacer(Modifier.height(16.dp))
        Text("Название на кнопке (до 12 символов)", color = TextGray, fontSize = 13.sp)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = title,
            onValueChange = { if (it.length <= 12) title = it },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = InputDark,
                unfocusedContainerColor = InputDark,
                focusedBorderColor = AccentGreen,
                unfocusedBorderColor = BorderDark,
                focusedTextColor = TextWhite,
                unfocusedTextColor = TextWhite
            )
        )

        Spacer(Modifier.height(16.dp))
        Text("Текст сообщения", color = TextGray, fontSize = 13.sp)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = message,
            onValueChange = { if (it.toByteArray(Charsets.UTF_8).size <= 200) message = it },
            modifier = Modifier.fillMaxWidth().height(110.dp),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = InputDark,
                unfocusedContainerColor = InputDark,
                focusedBorderColor = AccentGreen,
                unfocusedBorderColor = BorderDark,
                focusedTextColor = TextWhite,
                unfocusedTextColor = TextWhite
            )
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "$byteCount / 200 байт",
            color = TextGray,
            fontSize = 12.sp,
            modifier = Modifier.align(Alignment.End)
        )

        Spacer(Modifier.height(12.dp))
        Text("Канал", color = TextGray, fontSize = 13.sp)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = channel,
            onValueChange = { channel = it },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = InputDark,
                unfocusedContainerColor = InputDark,
                focusedBorderColor = AccentGreen,
                unfocusedBorderColor = BorderDark,
                focusedTextColor = TextWhite,
                unfocusedTextColor = TextWhite
            )
        )

        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(CardDark)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Подтверждение доставки", color = TextWhite, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text("Запрашивать ACK от получателя", color = TextGray, fontSize = 12.sp)
            }
            Switch(
                checked = requestAck,
                onCheckedChange = { requestAck = it },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = BgDark,
                    checkedTrackColor = AccentGreen
                )
            )
        }

        Spacer(Modifier.height(16.dp))
        Text("Так кнопка выглядит в чате", color = TextGray, fontSize = 13.sp)
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .border(1.dp, AccentGreen, RoundedCornerShape(50))
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            Text(title.ifBlank { "Кнопка" }, color = AccentGreen, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }

        Spacer(Modifier.height(28.dp))
        Button(
            onClick = {
                onSave(
                    QuickButtonItem(
                        id = existing?.id ?: 0,
                        title = title.ifBlank { "Без названия" },
                        message = message,
                        channel = channel,
                        requestAck = requestAck
                    )
                )
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = AccentGreen)
        ) {
            Text("Сохранить", color = BgDark, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onDelete,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, BorderDark)
        ) {
            Text("Удалить кнопку", color = DangerRed, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun BottomNavBar(selectedTab: Int, onSelect: (Int) -> Unit) {
    NavigationBar(containerColor = CardDark) {
        NavigationBarItem(
            selected = selectedTab == 0,
            onClick = { onSelect(0) },
            icon = { Text("💬", fontSize = 18.sp) },
            label = { Text("Сообщения") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AccentGreen,
                selectedTextColor = AccentGreen,
                indicatorColor = Color.Transparent,
                unselectedIconColor = TextGray,
                unselectedTextColor = TextGray
            )
        )
        NavigationBarItem(
            selected = selectedTab == 1,
            onClick = { onSelect(1) },
            icon = { Text("⚡", fontSize = 18.sp) },
            label = { Text("Кнопки") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AccentGreen,
                selectedTextColor = AccentGreen,
                indicatorColor = Color.Transparent,
                unselectedIconColor = TextGray,
                unselectedTextColor = TextGray
            )
        )
        NavigationBarItem(
            selected = selectedTab == 2,
            onClick = { onSelect(2) },
            icon = { Text("☀", fontSize = 18.sp) },
            label = { Text("Настройки") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AccentGreen,
                selectedTextColor = AccentGreen,
                indicatorColor = Color.Transparent,
                unselectedIconColor = TextGray,
                unselectedTextColor = TextGray
            )
        )
    }
}
