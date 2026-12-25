package ir.studytracker.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { StudyTrackerScreen(this) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyTrackerScreen(activity: MainActivity) {
    val context = activity
    var refresh by remember { mutableIntStateOf(0) }
    var subject by remember { mutableStateOf("") }
    var minutes by remember { mutableStateOf("60") }
    var note by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    val dateKey = selectedDate.toString()
    val entries = remember(refresh, dateKey) { StudyData.all(context).filter { it.date == dateKey } }
    val total = entries.sumOf { it.minutes }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = androidx.compose.ui.graphics.Color(0xFF2563EB),
            background = androidx.compose.ui.graphics.Color(0xFFF5F7FB),
            surface = androidx.compose.ui.graphics.Color.White
        )
    ) {
        Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(top = 22.dp, bottom = 28.dp)
            ) {
                item {
                    Text("StudyTracker", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("مدیریت ساده و آفلاین مطالعه", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                item {
                    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color(0xFF172554))) {
                        Column(Modifier.fillMaxWidth().padding(20.dp)) {
                            Text(if (selectedDate == LocalDate.now()) "مجموع مطالعه امروز" else "مجموع مطالعه این روز", color = androidx.compose.ui.graphics.Color(0xFFBFDBFE))
                            Spacer(Modifier.height(8.dp))
                            Text("${total / 60} ساعت و ${total % 60} دقیقه", color = androidx.compose.ui.graphics.Color.White,
                                style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                            Text("${entries.size} جلسه ثبت‌شده", color = androidx.compose.ui.graphics.Color(0xFFBFDBFE))
                        }
                    }
                }
                item {
                    Card(shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("ثبت جلسه مطالعه", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            OutlinedTextField(subject, { subject = it }, label = { Text("نام درس") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            OutlinedTextField(minutes, { minutes = it.filter(Char::isDigit).take(4) },
                                label = { Text("مدت مطالعه (دقیقه)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(), singleLine = true)
                            OutlinedTextField(note, { note = it }, label = { Text("یادداشت (اختیاری)") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                            Button(
                                onClick = {
                                    val value = minutes.toIntOrNull() ?: 0
                                    if (subject.isNotBlank() && value in 1..1440) {
                                        StudyData.add(context, subject, value, note, dateKey)
                                        subject = ""; note = ""; minutes = "60"
                                        refresh++
                                        StudyWidgetProvider.refresh(context)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("ذخیره جلسه") }
                            Text("مدت باید بین ۱ تا ۱۴۴۰ دقیقه باشد.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                item {
                    Card(shape = RoundedCornerShape(18.dp)) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("سوابق روزانه", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(onClick = { selectedDate = selectedDate.minusDays(1) }) { Text("‹") }
                                Text(selectedDate.format(DateTimeFormatter.ofPattern("yyyy/MM/dd", Locale.US)))
                                TextButton(onClick = { selectedDate = selectedDate.plusDays(1) }) { Text("›") }
                            }
                        }
                        if (selectedDate != LocalDate.now()) {
                            TextButton(onClick = { selectedDate = LocalDate.now() }, modifier = Modifier.padding(start = 8.dp)) { Text("بازگشت به امروز") }
                        }
                    }
                }
                if (entries.isEmpty()) {
                    item { Text("برای این روز هنوز جلسه‌ای ثبت نشده است.", modifier = Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                } else {
                    items(entries, key = { it.id }) { entry ->
                        Card(shape = RoundedCornerShape(16.dp)) {
                            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(entry.subject, fontWeight = FontWeight.SemiBold)
                                    Text("${entry.minutes} دقیقه${if (entry.note.isNotBlank()) " • ${entry.note}" else ""}",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = {
                                    StudyData.delete(context, entry.id)
                                    refresh++
                                    StudyWidgetProvider.refresh(context)
                                }) { Icon(Icons.Default.Delete, contentDescription = "حذف جلسه") }
                            }
                        }
                    }
                }
                item {
                    Text("اطلاعات فقط روی همین گوشی ذخیره می‌شود و برای ثبت مطالعه نیازی به اینترنت نیست.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
