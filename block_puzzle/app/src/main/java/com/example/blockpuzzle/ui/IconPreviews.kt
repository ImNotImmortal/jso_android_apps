package com.example.blockpuzzle.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Preview(name = "Navrh 1 - Neon Grid", widthDp = 100, heightDp = 100)
@Composable
fun IconProposal1Preview() {
    Surface(
        modifier = Modifier.size(100.dp),
        color = Color(0xFF12121E)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
                .border(2.dp, Color(0xFF2196F3).copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                .background(Color(0xFF1A1A2B), RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.size(20.dp).background(Color(0xFFFF5252), RoundedCornerShape(4.dp)))
                    Box(modifier = Modifier.size(20.dp).background(Color(0xFF2196F3), RoundedCornerShape(4.dp)))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.size(20.dp).background(Color(0xFF4CAF50), RoundedCornerShape(4.dp)))
                    Box(modifier = Modifier.size(20.dp).background(Color(0xFFFFEB3B), RoundedCornerShape(4.dp)))
                }
            }
        }
    }
}

@Preview(name = "Navrh 2 - Cube Fusion", widthDp = 100, heightDp = 100)
@Composable
fun IconProposal2Preview() {
    Surface(
        modifier = Modifier.size(100.dp),
        color = Color(0xFF12121E)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFFFF9800), Color(0xFF9C27B0))
                    ),
                    shape = RoundedCornerShape(24.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Box(modifier = Modifier.size(22.dp).background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(6.dp)))
                    Box(modifier = Modifier.size(22.dp).background(Color(0xFFFFEB3B), RoundedCornerShape(6.dp)))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Box(modifier = Modifier.size(22.dp).background(Color(0xFF00BCD4), RoundedCornerShape(6.dp)))
                    Box(modifier = Modifier.size(22.dp).background(Color(0xFFFF5252), RoundedCornerShape(6.dp)))
                }
            }
        }
    }
}

@Preview(name = "Navrh 3 - Minimalist Glow", widthDp = 100, heightDp = 100)
@Composable
fun IconProposal3Preview() {
    Surface(
        modifier = Modifier.size(100.dp),
        color = Color(0xFF12121E)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
                .background(Color(0xFF1A1A2B), RoundedCornerShape(28.dp))
                .border(3.dp, Color(0xFF4CAF50).copy(alpha = 0.8f), RoundedCornerShape(28.dp)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF4CAF50), Color(0xFF2196F3))
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
            )
        }
    }
}
