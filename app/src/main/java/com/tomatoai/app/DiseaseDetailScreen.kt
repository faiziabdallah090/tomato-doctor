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
        LocalLayoutDirection provides LayoutDirection.Rtl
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
                    text = "🍅 ${info?.nameAr ?: "غير معروف"}",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                if (info != null) {
                    Text(
                        text = info.nameEn,
                        color = Color(0xFFB9E4C9),
                        fontSize = 14.sp
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (info == null) {
                    Text("لا توجد معلومات لهذه الحالة.")
                } else {
                    InfoCard("📝 نبذة") {
                        Text(info.summary, fontSize = 16.sp)
                    }

                    InfoCard("🔍 الأعراض") {
                        info.symptoms.forEach {
                            Text("• $it", fontSize = 16.sp)
                        }
                    }

                    InfoCard("⚠️ الأسباب") {
                        Text(info.causes, fontSize = 16.sp)
                    }

                    InfoCard("🛠️ الإرشادات والعلاج") {
                        info.treatment.forEach {
                            Text("• $it", fontSize = 16.sp)
                        }
                    }

                    Text(
                        text = "هذه إرشادات عامة للتوعية ولا تغني عن استشارة مهندس زراعي، " +
                                "خاصة عند اختيار المبيدات.",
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
                Text("رجوع", fontSize = 17.sp)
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
