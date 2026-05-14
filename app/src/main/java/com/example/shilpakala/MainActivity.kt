package com.example.shilpakala

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HomeScreen()
        }
    }
}

@Composable
fun HomeScreen() {
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize()) {

        // 🌳 WOOD BACKGROUND
        Image(
            painter = painterResource(id = R.drawable.wood_bg),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // 🔥 DARK OVERLAY
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // ✅ LOGO (NEW)
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Logo",
                modifier = Modifier
                    .height(120.dp)   // adjust size here if needed
                    .padding(bottom = 16.dp),
                contentScale = ContentScale.Fit
            )

            // TITLE
            Text(
                text = "Shilpa Kala",
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Crafting Karnataka's Heritage",
                fontSize = 16.sp,
                color = Color(0xFFD7CCC8)
            )

            Spacer(modifier = Modifier.height(50.dp))

            val buttonModifier = Modifier
                .fillMaxWidth()
                .height(55.dp)

            val buttonColors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF8D6E63),
                contentColor = Color.White
            )

            // CAMERA BUTTON
            Button(
                onClick = {
                    context.startActivity(
                        Intent(context, CameraActivity::class.java)
                    )
                },
                modifier = buttonModifier,
                shape = RoundedCornerShape(12.dp),
                colors = buttonColors
            ) {
                Text("Start Capturing")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // GALLERY BUTTON
            Button(
                onClick = {
                    context.startActivity(
                        Intent(context, GalleryActivity::class.java)
                    )
                },
                modifier = buttonModifier,
                shape = RoundedCornerShape(12.dp),
                colors = buttonColors
            ) {
                Text("Open Gallery")
            }
        }
    }
}