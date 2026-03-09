package com.example.contactos_app.iu

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.contactos_app.data.Contacto
import com.example.contactos_app.data.DatabaseHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaContactosScreen(
    db: DatabaseHelper,
    onAgregar: () -> Unit,
    onContactoClick: (Int) -> Unit
) {
    var busqueda by remember { mutableStateOf("") }
    var contactos by remember { mutableStateOf(listOf<Contacto>()) }

    val AzulPrimario = Color(0xFF3D5A80)
    val FondoBlanco = Color.White
    val GrisClaro = Color(0xFFF1F4F8)

    LaunchedEffect(Unit) {
        contactos = db.obtenerTodos()
    }

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                contactos = db.obtenerTodos()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Búsqueda por letra inicial (startsWith)
    val filtrados = if (busqueda.isEmpty()) {
        contactos
    } else {
        contactos.filter {
            it.nombre.startsWith(busqueda, ignoreCase = true)
        }
    }

    Scaffold(
        topBar = {
            // Se quitó la palabra "Contacto" y se ajustó el padding
            Column(modifier = Modifier.background(FondoBlanco).padding(top = 32.dp)) {
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    placeholder = { Text("Buscar por inicial...", color = Color.Gray, fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = AzulPrimario) },
                    textStyle = TextStyle(color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = GrisClaro,
                        unfocusedContainerColor = GrisClaro,
                        focusedBorderColor = AzulPrimario,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    singleLine = true
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAgregar,
                containerColor = AzulPrimario,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.size(60.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar contacto", modifier = Modifier.size(30.dp))
            }
        },
        containerColor = FondoBlanco
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            val agrupados = filtrados.groupBy { it.getInicial() }
            agrupados.keys.sorted().forEach { letra ->
                item {
                    // Letra simple y oscura sin círculo
                    Text(
                        text = letra,
                        color = Color.Black,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(start = 24.dp, top = 24.dp, bottom = 8.dp)
                    )
                }
                items(agrupados[letra]!!) { contacto ->
                    ItemContacto(contacto = contacto, onClick = { onContactoClick(contacto.id) })
                }
            }
        }
    }
}

@Composable
fun ItemContacto(contacto: Contacto, onClick: () -> Unit) {
    val GrisClaro = Color(0xFFF1F4F8)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(0.dp),
        colors = CardDefaults.cardColors(containerColor = GrisClaro)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarContacto(contacto = contacto, size = 56)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = contacto.nombre,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = Color(0xFF1A1A2E)
                )
                val sub = if (contacto.telefono.isNotEmpty()) contacto.telefono else contacto.email
                if (sub.isNotEmpty()) {
                    Text(
                        text = sub,
                        fontSize = 13.sp,
                        color = Color.DarkGray
                    )
                }
            }
        }
    }
}
