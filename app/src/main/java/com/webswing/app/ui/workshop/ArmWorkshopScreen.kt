package com.webswing.app.ui.workshop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.webswing.app.game.ArmConfig
import com.webswing.app.game.ArmMaterial
import com.webswing.app.game.HandStyle

@Composable
fun ArmWorkshopScreen(onBack: () -> Unit) {
    var config by remember { mutableStateOf(ArmConfig()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0E17))
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "ARM WORKSHOP",
            color = Color(0xFF00E5FF),
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 2.sp
        )
        Text(
            text = "Your arms are your identity",
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(Color(0xFF121826), RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(40.dp)) {
                ArmPreview(config, isLeft = true)
                ArmPreview(config, isLeft = false)
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        SectionTitle("PRIMARY COLOR")
        ColorRow(
            colors = listOf(
                Color(0xFFE53935), Color(0xFF1E88E5), Color(0xFF43A047),
                Color(0xFFFB8C00), Color(0xFF8E24AA), Color(0xFF00ACC1),
                Color(0xFFFDD835), Color(0xFFEC407A)
            ),
            selected = config.primaryColor
        ) { config = config.copy(primaryColor = it) }

        Spacer(modifier = Modifier.height(16.dp))

        SectionTitle("SECONDARY COLOR")
        ColorRow(
            colors = listOf(
                Color(0xFFB71C1C), Color(0xFF0D47A1), Color(0xFF1B5E20),
                Color(0xFFE65100), Color(0xFF4A148C), Color(0xFF006064),
                Color(0xFFF9A825), Color(0xFF880E4F)
            ),
            selected = config.secondaryColor
        ) { config = config.copy(secondaryColor = it) }

        Spacer(modifier = Modifier.height(16.dp))

        SectionTitle("WEB COLOR")
        ColorRow(
            colors = listOf(
                Color(0xFF00E5FF), Color(0xFFFFFFFF), Color(0xFFBB86FC),
                Color(0xFFFF6B35), Color(0xFF69F0AE), Color(0xFFFFEB3B)
            ),
            selected = config.webColor
        ) { config = config.copy(webColor = it) }

        Spacer(modifier = Modifier.height(16.dp))

        SectionTitle("MATERIAL")
        ChipRow(
            options = ArmMaterial.entries.map { it.name },
            selected = config.material.name
        ) { name ->
            config = config.copy(material = ArmMaterial.valueOf(name))
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionTitle("HAND STYLE")
        ChipRow(
            options = HandStyle.entries.map { it.name },
            selected = config.handStyle.name
        ) { name ->
            config = config.copy(handStyle = HandStyle.valueOf(name))
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF)),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("SAVE & RETURN", color = Color.Black, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        color = Color.White.copy(alpha = 0.5f),
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun ColorRow(colors: List<Color>, selected: Color, onSelect: (Color) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        colors.forEach { c ->
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(c, CircleShape)
                    .then(
                        if (c == selected) Modifier.border(2.dp, Color.White, CircleShape)
                        else Modifier
                    )
                    .clickable { onSelect(c) }
            )
        }
    }
}

@Composable
private fun ChipRow(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { opt ->
            val isSelected = opt == selected
            Box(
                modifier = Modifier
                    .background(
                        if (isSelected) Color(0xFF00E5FF) else Color(0xFF1B263B),
                        RoundedCornerShape(20.dp)
                    )
                    .clickable { onSelect(opt) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = opt,
                    color = if (isSelected) Color.Black else Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ArmPreview(config: ArmConfig, isLeft: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(width = 36.dp, height = 90.dp)
                .background(config.primaryColor, RoundedCornerShape(12.dp))
        )
        Box(
            modifier = Modifier
                .size(width = 28.dp, height = 50.dp)
                .background(config.secondaryColor, RoundedCornerShape(10.dp))
        )
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(config.primaryColor, CircleShape)
        )
    }
}
