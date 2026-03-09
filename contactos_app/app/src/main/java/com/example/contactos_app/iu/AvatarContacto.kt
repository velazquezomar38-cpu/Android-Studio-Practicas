package com.example.contactos_app.iu

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.contactos_app.data.Contacto

val coloresAvatar = listOf(
    Color(0xFF4A6FA5), Color(0xFF6B4A9B), Color(0xFF4A9B6B),
    Color(0xFF9B6B4A), Color(0xFF4A9B9B), Color(0xFF9B4A6B)
)

@Composable
fun AvatarContacto(contacto: Contacto, size: Int) {
    val context = LocalContext.current
    val colorIndex = kotlin.math.abs(contacto.nombre.hashCode()) % coloresAvatar.size

    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(coloresAvatar[colorIndex]),
        contentAlignment = Alignment.Center
    ) {
        if (contacto.fotoUri.isNotEmpty()) {
            val bitmap = remember(contacto.fotoUri) {
                try {
                    val uri = Uri.parse(contacto.fotoUri)
                    val stream = context.contentResolver.openInputStream(uri)
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                } catch (e: Exception) { null }
            }
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = "Foto de ${contacto.nombre}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else if (contacto.nombre.isNotEmpty()) {
                Text(contacto.getInicial(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = (size / 2.5).sp)
            } else {
                Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.padding(size.dp / 4))
            }
        } else if (contacto.nombre.isNotEmpty()) {
            Text(contacto.getInicial(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = (size / 2.5).sp)
        } else {
            Icon(
                Icons.Default.Person,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.fillMaxSize().padding((size/6).dp)
            )
        }
    }
}
