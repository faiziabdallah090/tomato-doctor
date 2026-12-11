package com.tomatoai.app

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ScanHistoryScreen(
    onBack: () -> Unit,
    onDiseaseClick: (Int) -> Unit
) {

    val context = LocalContext.current
    val storage = remember(context) { ScanHistoryStorage(context) }

    var scans by remember { mutableStateOf(storage.getScans()) }
    var scanToDelete by remember { mutableStateOf<ScanHistory?>(null) }
    var showClearDialog by remember { mutableStateOf(false) }

    val green = Color(0xFF174D35)

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Ltr
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {

            Text(
                text = "📋 Saved scans history",
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(green)
                    .padding(18.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Number of scans: ${scans.size}",
                    color = Color.White,
                    fontSize = 17.sp
                )

                Button(
                    onClick = { showClearDialog = true },
                    enabled = scans.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF7A1F1F)
                    )
                ) {
                    Text("🗑 Clear all")
                }
            }

            if (scans.isEmpty()) {

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No saved scans yet 🍅",
                        color = Color.White,
                        fontSize = 18.sp
                    )
                }

            } else {

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    items(items = scans, key = { it.id }) { scan ->
                        ScanCard(
                            scan = scan,
                            onDelete = { scanToDelete = scan },
                            onDiseaseClick = onDiseaseClick
                        )
                    }
                }
            }

            Button(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = green)
            ) {
                Text(text = "Back", fontSize = 17.sp)
            }
        }

        scanToDelete?.let { scan ->
            AlertDialog(
                onDismissRequest = { scanToDelete = null },
                title = { Text("Delete scan") },
                text = {
                    Text("Delete the scan from ${scan.date} ${scan.time}?")
                },
                confirmButton = {
                    TextButton(onClick = {
                        storage.deleteScan(scan.id)
                        scans = storage.getScans()
                        scanToDelete = null
                    }) { Text("Delete") }
                },
                dismissButton = {
                    TextButton(onClick = { scanToDelete = null }) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (showClearDialog) {
            AlertDialog(
                onDismissRequest = { showClearDialog = false },
                title = { Text("Clear history") },
                text = { Text("All saved scans will be permanently deleted.") },
                confirmButton = {
                    TextButton(onClick = {
                        storage.clearHistory()
                        scans = storage.getScans()
                        showClearDialog = false
                    }) { Text("Clear all") }
                },
                dismissButton = {
                    TextButton(onClick = { showClearDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
private fun ScanCard(
    scan: ScanHistory,
    onDelete: () -> Unit,
    onDiseaseClick: (Int) -> Unit
) {

    val thumbnail = remember(scan.thumbnailPath) {
        scan.thumbnailPath?.let { BitmapFactory.decodeFile(it) }
    }

    val isImage = scan.source == ScanHistory.SOURCE_IMAGE

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF183B30))
    ) {

        Column(modifier = Modifier.padding(16.dp)) {

            Row(verticalAlignment = Alignment.CenterVertically) {

                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0F2A21)),
                    contentAlignment = Alignment.Center
                ) {
                    if (thumbnail != null) {
                        Image(
                            bitmap = thumbnail.asImageBitmap(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(if (isImage) "🖼️" else "📷", fontSize = 30.sp)
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = if (isImage) "🖼️ Image scan" else "📷 Camera scan",
                        color = Color(0xFF00C853),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "📅 Date: ${scan.date}",
                        color = Color.White,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "🕒 Time: ${scan.time}",
                        color = Color.White,
                        fontSize = 15.sp
                    )
                }
            }

            if (scan.diseases.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))

                scan.diseases.entries
                    .sortedByDescending { it.value }
                    .forEach { (classId, count) ->
                        Text(
                            text = "• ${diseaseName(classId)} ($count)  ⓘ",
                            color = Color(0xFFB9E4C9),
                            fontSize = 15.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onDiseaseClick(classId) }
                                .padding(vertical = 4.dp)
                        )
                    }
            }

            Spacer(modifier = Modifier.height(10.dp))

            HorizontalDivider(color = Color.Gray)

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🟢 ${scan.healthyCount}",
                    color = Color(0xFF00C853),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "🔴 ${scan.sickCount}",
                    color = Color(0xFFFF5252),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "🍅 ${scan.totalCount}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onDelete) {
                    Text("🗑 Delete", color = Color(0xFFFF8A80))
                }
            }
        }
    }
}
