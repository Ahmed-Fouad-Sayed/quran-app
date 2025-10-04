package com.ahmedfouad.myquranapp.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ahmedfouad.myquranapp.data.repository.ReadingStats
import com.ahmedfouad.myquranapp.presentation.theme.IslamicColors
import com.ahmedfouad.myquranapp.data.repository.SimpleChapter

/**
 * More subtle jump dialog with reset option included
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubtleJumpDialog(
    currentProgress: ReadingStats,
    onDismiss: () -> Unit,
    onJump: (Int, Int) -> Unit,
    onResetProgress: () -> Unit
) {
    val chapters = remember {
        listOf(
            SimpleChapter(1, "الفاتحة", 1),
            SimpleChapter(2, "البقرة", 2),
            SimpleChapter(3, "آل عمران", 3),
            SimpleChapter(4, "النساء", 4),
            SimpleChapter(5, "المائدة", 5),
            SimpleChapter(6, "الأنعام", 6),
            SimpleChapter(7, "الأعراف", 7),
            SimpleChapter(8, "الأنفال", 8),
            SimpleChapter(9, "التوبة", 9),
            SimpleChapter(10, "يونس", 10),
            SimpleChapter(11, "هود", 11),
            SimpleChapter(12, "يوسف", 12),
            SimpleChapter(13, "الرعد", 13),
            SimpleChapter(14, "إبراهيم", 14),
            SimpleChapter(15, "الحجر", 15),
            SimpleChapter(16, "النحل", 16),
            SimpleChapter(17, "الإسراء", 17),
            SimpleChapter(18, "الكهف", 18),
            SimpleChapter(19, "مريم", 19),
            SimpleChapter(20, "طه", 20),
            SimpleChapter(21, "الأنبياء", 21),
            SimpleChapter(22, "الحج", 22),
            SimpleChapter(23, "المؤمنون", 23),
            SimpleChapter(24, "النور", 24),
            SimpleChapter(25, "الفرقان", 25),
            SimpleChapter(26, "الشعراء", 26),
            SimpleChapter(27, "النمل", 27),
            SimpleChapter(28, "القصص", 28),
            SimpleChapter(29, "العنكبوت", 29),
            SimpleChapter(30, "الروم", 30),
            SimpleChapter(31, "لقمان", 31),
            SimpleChapter(32, "السجدة", 32),
            SimpleChapter(33, "الأحزاب", 33),
            SimpleChapter(34, "سبأ", 34),
            SimpleChapter(35, "فاطر", 35),
            SimpleChapter(36, "يس", 36),
            SimpleChapter(37, "الصافات", 37),
            SimpleChapter(38, "ص", 38),
            SimpleChapter(39, "الزمر", 39),
            SimpleChapter(40, "غافر", 40),
            SimpleChapter(41, "فصلت", 41),
            SimpleChapter(42, "الشورى", 42),
            SimpleChapter(43, "الزخرف", 43),
            SimpleChapter(44, "الدخان", 44),
            SimpleChapter(45, "الجاثية", 45),
            SimpleChapter(46, "الأحقاف", 46),
            SimpleChapter(47, "محمد", 47),
            SimpleChapter(48, "الفتح", 48),
            SimpleChapter(49, "الحجرات", 49),
            SimpleChapter(50, "ق", 50),
            SimpleChapter(51, "الذاريات", 51),
            SimpleChapter(52, "الطور", 52),
            SimpleChapter(53, "النجم", 53),
            SimpleChapter(54, "القمر", 54),
            SimpleChapter(55, "الرحمن", 55),
            SimpleChapter(56, "الواقعة", 56),
            SimpleChapter(57, "الحديد", 57),
            SimpleChapter(58, "المجادلة", 58),
            SimpleChapter(59, "الحشر", 59),
            SimpleChapter(60, "الممتحنة", 60),
            SimpleChapter(61, "الصف", 61),
            SimpleChapter(62, "الجمعة", 62),
            SimpleChapter(63, "المنافقون", 63),
            SimpleChapter(64, "التغابن", 64),
            SimpleChapter(65, "الطلاق", 65),
            SimpleChapter(66, "التحريم", 66),
            SimpleChapter(67, "الملك", 67),
            SimpleChapter(68, "القلم", 68),
            SimpleChapter(69, "الحاقة", 69),
            SimpleChapter(70, "المعارج", 70),
            SimpleChapter(71, "نوح", 71),
            SimpleChapter(72, "الجن", 72),
            SimpleChapter(73, "المزمل", 73),
            SimpleChapter(74, "المدثر", 74),
            SimpleChapter(75, "القيامة", 75),
            SimpleChapter(76, "الإنسان", 76),
            SimpleChapter(77, "المرسلات", 77),
            SimpleChapter(78, "النبأ", 78),
            SimpleChapter(79, "النازعات", 79),
            SimpleChapter(80, "عبس", 80),
            SimpleChapter(81, "التكوير", 81),
            SimpleChapter(82, "الانفطار", 82),
            SimpleChapter(83, "المطففين", 83),
            SimpleChapter(84, "الانشقاق", 84),
            SimpleChapter(85, "البروج", 85),
            SimpleChapter(86, "الطارق", 86),
            SimpleChapter(87, "الأعلى", 87),
            SimpleChapter(88, "الغاشية", 88),
            SimpleChapter(89, "الفجر", 89),
            SimpleChapter(90, "البلد", 90),
            SimpleChapter(91, "الشمس", 91),
            SimpleChapter(92, "الليل", 92),
            SimpleChapter(93, "الضحى", 93),
            SimpleChapter(94, "الشرح", 94),
            SimpleChapter(95, "التين", 95),
            SimpleChapter(96, "العلق", 96),
            SimpleChapter(97, "القدر", 97),
            SimpleChapter(98, "البينة", 98),
            SimpleChapter(99, "الزلزلة", 99),
            SimpleChapter(100, "العاديات", 100),
            SimpleChapter(101, "القارعة", 101),
            SimpleChapter(102, "التكاثر", 102),
            SimpleChapter(103, "العصر", 103),
            SimpleChapter(104, "الهمزة", 104),
            SimpleChapter(105, "الفيل", 105),
            SimpleChapter(106, "قريش", 106),
            SimpleChapter(107, "الماعون", 107),
            SimpleChapter(108, "الكوثر", 108),
            SimpleChapter(109, "الكافرون", 109),
            SimpleChapter(110, "النصر", 110),
            SimpleChapter(111, "المسد", 111),
            SimpleChapter(112, "الإخلاص", 112),
            SimpleChapter(113, "الفلق", 113),
            SimpleChapter(114, "الناس", 114)
        )
    }
    
    var selectedChapter by remember { 
        mutableStateOf(
            chapters.find { it.number == currentProgress.currentChapter } 
                ?: chapters.firstOrNull() 
                ?: SimpleChapter(1, "الفاتحة", 1)
        ) 
    }
    var verseNumber by remember { mutableStateOf("${currentProgress.currentVerse}") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Jump button
                Button(
                    onClick = {
                        val verse = verseNumber.toIntOrNull() ?: 1
                        onJump(selectedChapter.number, verse)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = IslamicColors.IslamicGreen
                    )
                ) {
                    Icon(
                        Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("انتقل")
                }
                
                // Reset button
                OutlinedButton(
                    onClick = onResetProgress,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = IslamicColors.WarningAmber
                    )
                ) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("إعادة البدء")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء", color = IslamicColors.ArabicTextSecondary)
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.MenuBook,
                    contentDescription = null,
                    tint = IslamicColors.IslamicGreen
                )
                Text(
                    "الانتقال والإعدادات",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Current position info
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = IslamicColors.SoftGreen
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = IslamicColors.IslamicGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            "الموقع الحالي: سورة ${currentProgress.currentChapter}، آية ${currentProgress.currentVerse}",
                            style = MaterialTheme.typography.bodySmall,
                            color = IslamicColors.ArabicTextPrimary
                        )
                    }
                }
                
                // Chapter selection
                Text(
                    "اختيار السورة:",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = IslamicColors.ArabicTextPrimary
                )
                
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    TextField(
                        value = selectedChapter.name,
                        onValueChange = { },
                        readOnly = true,
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        },
                        modifier = Modifier.menuAnchor(),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = IslamicColors.SoftOffWhite,
                            unfocusedContainerColor = IslamicColors.SoftOffWhite
                        )
                    )
                    
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        chapters.forEach { chapter ->
                            DropdownMenuItem(
                                text = { 
                                    Text("${chapter.number}. ${chapter.name}")
                                },
                                onClick = {
                                    selectedChapter = chapter
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                
                // Verse number input
                Text(
                    "رقم الآية:",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = IslamicColors.ArabicTextPrimary
                )
                
                TextField(
                    value = verseNumber,
                    onValueChange = { verseNumber = it },
                    placeholder = { Text("رقم الآية") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = IslamicColors.SoftOffWhite,
                        unfocusedContainerColor = IslamicColors.SoftOffWhite
                    )
                )
            }
        },
        containerColor = IslamicColors.CardBackground,
        titleContentColor = IslamicColors.ArabicTextPrimary,
        textContentColor = IslamicColors.ArabicTextSecondary,
        shape = RoundedCornerShape(16.dp)
    )
}
