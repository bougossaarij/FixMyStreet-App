package com.example.fixmystreet.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Preview(showBackground = true, backgroundColor = 0xFFF8F7FC)
@Composable
private fun ThemePreview() {
    FixMyStreetTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(HeaderGradient, MaterialTheme.shapes.medium)
                    .padding(16.dp)
            ) {
                Text(
                    "Header en gradient",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
            }

            Text("Titre principal", style = MaterialTheme.typography.headlineMedium)
            Text("Texte de description courant", style = MaterialTheme.typography.bodyMedium)

            Button(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                Text("Bouton principal")
            }
            OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                Text("Bouton secondaire")
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Card lavande pâle aux coins arrondis",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ColorSquare(StatusReported)
                ColorSquare(StatusInProgress)
                ColorSquare(StatusResolved)
                ColorSquare(BlueAccent)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ColorSquare(VioletDark)
                ColorSquare(VioletPrimary)
                ColorSquare(VioletLight)
                ColorSquare(Lavender)
                ColorSquare(LavenderPale)
            }
        }
    }
}

@Composable
private fun ColorSquare(color: Color) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .background(color, MaterialTheme.shapes.small)
    )
}
