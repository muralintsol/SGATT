package com.sga.timetable.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sga.timetable.domain.model.BlockType
import com.sga.timetable.domain.model.TimeSlot
import com.sga.timetable.domain.model.TimetableCell
import com.sga.timetable.domain.model.WeekDays

@Composable
fun TimetableGrid(
    cells: List<TimetableCell>,
    timeSlots: List<TimeSlot>,
    days: List<Int>,
    readOnly: Boolean = false,
    onCellClick: ((TimetableCell) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val teachingSlots = timeSlots.filter { it.isTeaching }
    val scrollState = rememberScrollState()

    Column(modifier) {
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
        ) {
            Column {
                Box(
                    Modifier
                        .width(72.dp)
                        .height(40.dp)
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Time", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                teachingSlots.forEach { slot ->
                    TimeLabel(slot)
                }
            }
            days.forEach { day ->
                Column(Modifier.width(100.dp)) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            WeekDays.labels[day - 1],
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                    teachingSlots.forEach { slot ->
                        val cell = cells.find { it.dayOfWeek == day && it.timeSlot.id == slot.id }
                        if (cell != null) {
                            TimetableCellView(
                                cell = cell,
                                readOnly = readOnly,
                                onClick = { onCellClick?.invoke(cell) }
                            )
                        } else {
                            EmptyCell()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeLabel(slot: TimeSlot) {
    Box(
        Modifier
            .width(72.dp)
            .height(72.dp)
            .padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(slot.label, fontSize = 9.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
            Text("${slot.startTime}", fontSize = 8.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun TimetableCellView(
    cell: TimetableCell,
    readOnly: Boolean,
    onClick: () -> Unit
) {
    val subjectColor = cell.subject?.colorArgb?.let { Color(it) }
        ?: MaterialTheme.colorScheme.surfaceVariant
    val hasConflict = cell.conflicts.isNotEmpty()
    val borderColor = if (hasConflict) MaterialTheme.colorScheme.error else Color.Transparent

    Surface(
        modifier = Modifier
            .padding(2.dp)
            .width(96.dp)
            .height(68.dp)
            .clip(RoundedCornerShape(6.dp))
            .border(2.dp, borderColor, RoundedCornerShape(6.dp))
            .then(if (!readOnly) Modifier.clickable(onClick = onClick) else Modifier),
        color = subjectColor.copy(alpha = if (cell.subject != null) 0.25f else 0.1f)
    ) {
        Column(
            Modifier.padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = cell.subject?.code ?: "—",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = cell.teacher?.code ?: "",
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (cell.entry?.blockType != BlockType.REGULAR && cell.entry != null) {
                BlockBadge(cell.entry.blockType)
            }
        }
    }
}

@Composable
private fun BlockBadge(blockType: BlockType) {
    val bg = when (blockType) {
        BlockType.LAB -> Color(0xFF0277BD)
        BlockType.KCET -> Color(0xFFE65100)
        BlockType.NEET -> Color(0xFF6A1B9A)
        BlockType.REGULAR -> Color.Transparent
    }
    Text(
        text = blockType.label,
        fontSize = 7.sp,
        color = Color.White,
        modifier = Modifier
            .background(bg, RoundedCornerShape(2.dp))
            .padding(horizontal = 3.dp, vertical = 1.dp)
    )
}

@Composable
private fun EmptyCell() {
    Box(
        Modifier
            .padding(2.dp)
            .width(96.dp)
            .height(68.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    )
}
