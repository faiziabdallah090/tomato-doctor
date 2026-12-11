package com.tomatoai.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DiseaseDetailScreen(classId: Int, onBack: () -> Unit) {

    val info = diseaseInfo(classId)
    val green = Color(0xFF174D35)

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Ltr
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F7F2))
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(green)
                    .padding(18.dp)
            ) {
                Text(
                    text = "🍅 ${info?.nameEn ?: "Unknown"}",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (info == null) {
                    Text("No information is available for this condition.")
                } else {
                    InfoCard("📝 Overview") {
                        Text(info.summary, fontSize = 16.sp)
                    }

                    InfoCard("🔍 Symptoms") {
                        info.symptoms.forEach {
                            Text("• $it", fontSize = 16.sp)
                        }
                    }

                    InfoCard("⚠️ Causes") {
                        Text(info.causes, fontSize = 16.sp)
                    }

                    InfoCard("🛠️ Advice and treatment") {
                        info.treatment.forEach {
                            Text("• $it", fontSize = 16.sp)
                        }
                    }

                    Text(
                        text = "This is general information for awareness only and does not replace " +
                                "the advice of an agricultural engineer, especially when choosing pesticides.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }

            Button(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = green)
            ) {
                Text("Back", fontSize = 17.sp)
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF174D35)
            )
            content()
        }
    }
}
