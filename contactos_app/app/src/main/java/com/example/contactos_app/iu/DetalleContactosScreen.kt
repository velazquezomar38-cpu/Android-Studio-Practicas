package com.example.contactos_app.iu

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.contactos_app.data.Contacto
import com.example.contactos_app.data.DatabaseHelper

@Composable
fun DetalleContactoScreen(
    db: DatabaseHelper,
    contactoId: Int,
    onVolver: () -> Unit,
    onEditar: () -> Unit
) {
    val context = LocalContext.current
    var contacto by remember { mutableStateOf<Contacto?>(null) }
    var mostrarDialogo by remember { mutableStateOf(false) }

    val AzulPrimario = Color(0xFF3D5A80)
    val FondoClaro = Color(0xFFF8F9FF)

    LaunchedEffect(contactoId) {
        contacto = db.obtenerPorId(contactoId)
    }

    contacto?.let { c ->
        if (mostrarDialogo) {
            AlertDialog(
                onDismissRequest = { mostrarDialogo = false },
                title = { Text("Eliminar contacto") },
                text = { Text("¿Seguro que deseas eliminar a ${c.nombre}?") },
                confirmButton = {
                    TextButton(onClick = {
                        db.eliminarContacto(contactoId)
                        mostrarDialogo = false
                        onVolver()
                    }) { Text("Eliminar", color = Color.Red) }
                },
                dismissButton = {
                    TextButton(onClick = { mostrarDialogo = false }) { Text("Cancelar") }
                }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .background(FondoClaro)
        ) {
            // --- CABECERA AZUL ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AzulPrimario)
                    .padding(top = 40.dp, bottom = 40.dp)
            ) {
                // Botones superiores
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onVolver, modifier = Modifier.background(Color.White.copy(0.2f), CircleShape)) {
                        Icon(Icons.Default.ArrowBack, "Volver", tint = Color.White)
                    }
                    Row {
                        IconButton(onClick = onEditar, modifier = Modifier.background(Color.White.copy(0.2f), CircleShape)) {
                            Icon(Icons.Default.Edit, "Editar", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = { mostrarDialogo = true }, modifier = Modifier.background(Color.White.copy(0.2f), CircleShape)) {
                            Icon(Icons.Default.Delete, "Eliminar", tint = Color.White)
                        }
                    }
                }

                // Avatar y Nombre
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 60.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AvatarContacto(contacto = c, size = 140)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = c.nombre,
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // --- BOTONES DE ACCIÓN (Llamar / Correo) ---
            Row(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .offset(y = (-35).dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                BotonAccionCircular(Icons.Default.Call, "Llamar", AzulPrimario) {
                    if (c.telefono.isNotEmpty()) {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${c.telefono}"))
                        context.startActivity(intent)
                    }
                }
                Spacer(modifier = Modifier.width(40.dp))
                BotonAccionCircular(Icons.Default.Email, "Correo", AzulPrimario) {
                    if (c.email.isNotEmpty()) {
                        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${c.email}"))
                        context.startActivity(intent)
                    }
                }
            }

            // --- TARJETA DE INFORMACIÓN ---
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    InfoItem(Icons.Default.Email, "Correo Electrónico", c.email, AzulPrimario)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), thickness = 0.5.dp, color = Color.LightGray)
                    InfoItem(Icons.Default.Phone, "Teléfono", c.telefono, AzulPrimario)
                }
            }
        }
    }
}

@Composable
fun BotonAccionCircular(icono: ImageVector, texto: String, colorTema: Color, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier
                .size(60.dp)
                .clickable { onClick() },
            shape = CircleShape,
            color = Color(0xFFECEFF1) // Gris muy claro para el fondo del botón
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icono, contentDescription = null, tint = Color.DarkGray, modifier = Modifier.size(28.dp))
            }
        }
        Text(texto, color = Color.Gray, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
fun InfoItem(icono: ImageVector, titulo: String, valor: String, colorTema: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icono, null, tint = colorTema, modifier = Modifier.size(28.dp))
        Spacer(modifier = Modifier.width(20.dp))
        Column {
            Text(titulo, fontSize = 13.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
            Text(valor.ifEmpty { "No disponible" }, fontSize = 17.sp, color = Color.Black, fontWeight = FontWeight.SemiBold)
        }
    }
}
