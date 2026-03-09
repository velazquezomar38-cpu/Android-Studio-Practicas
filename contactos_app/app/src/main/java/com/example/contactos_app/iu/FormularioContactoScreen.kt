package com.example.contactos_app.iu

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.contactos_app.data.Contacto
import com.example.contactos_app.data.DatabaseHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioContactoScreen(
    db: DatabaseHelper,
    contactoId: Int,
    onGuardar: () -> Unit,
    onVolver: () -> Unit
) {
    val context = LocalContext.current
    val esEdicion = contactoId != -1
    val AzulPrimario = Color(0xFF3D5A80)
    val FondoClaro = Color(0xFFF8F9FF)

    var nombre by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var fotoUri by remember { mutableStateOf("") }

    var errorNombre by remember { mutableStateOf<String?>(null) }
    var errorTelefono by remember { mutableStateOf<String?>(null) }
    var errorEmail by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(contactoId) {
        if (esEdicion) {
            db.obtenerPorId(contactoId)?.let {
                nombre = it.nombre
                telefono = it.telefono
                email = it.email
                fotoUri = it.fotoUri
            }
        }
    }

    val galeriaLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(
                    it, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                fotoUri = it.toString()
            } catch (_: Exception) {
                fotoUri = it.toString()
            }
        }
    }

    val permisoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) galeriaLauncher.launch(arrayOf("image/*"))
    }

    fun abrirGaleria() {
        val permiso = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            Manifest.permission.READ_MEDIA_IMAGES
        else
            Manifest.permission.READ_EXTERNAL_STORAGE

        if (ContextCompat.checkSelfPermission(context, permiso) == PackageManager.PERMISSION_GRANTED) {
            galeriaLauncher.launch(arrayOf("image/*"))
        } else {
            permisoLauncher.launch(permiso)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(FondoClaro)
    ) {
        // Cabecera con fondo azul
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .background(AzulPrimario)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp, start = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onVolver) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.White)
                }
                Text(
                    text = if (esEdicion) "Editar Contacto" else "Nuevo Contacto",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            // Avatar central con botón de cámara
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 20.dp)
                    .clickable { abrirGaleria() }
            ) {
                AvatarContacto(contacto = Contacto(nombre = nombre, fotoUri = fotoUri), size = 130)
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(40.dp),
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 4.dp
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = "Cambiar Foto",
                        tint = AzulPrimario,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }

        // Campos del Formulario
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Nombre
            OutlinedTextField(
                value = nombre,
                onValueChange = { if (it.length <= 10) { nombre = it; errorNombre = null } },
                label = { Text("Nombre") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = AzulPrimario) },
                modifier = Modifier.fillMaxWidth(),
                isError = errorNombre != null,
                textStyle = TextStyle(color = Color.Black, fontWeight = FontWeight.SemiBold),
                supportingText = { 
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        // Se invirtió el orden: primero el contador, luego el error
                        Text("${nombre.length}/10")
                        Text(errorNombre ?: "", color = MaterialTheme.colorScheme.error)
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Móvil
            OutlinedTextField(
                value = telefono,
                onValueChange = { input ->
                    if (input.all { it.isDigit() } && input.length <= 10) {
                        telefono = input
                        errorTelefono = null
                    }
                },
                label = { Text("Móvil") },
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = AzulPrimario) },
                modifier = Modifier.fillMaxWidth(),
                isError = errorTelefono != null,
                textStyle = TextStyle(color = Color.Black, fontWeight = FontWeight.SemiBold),
                supportingText = { errorTelefono?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Correo
            OutlinedTextField(
                value = email,
                onValueChange = { email = it; errorEmail = null },
                label = { Text("Correo") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = AzulPrimario) },
                modifier = Modifier.fillMaxWidth(),
                isError = errorEmail != null,
                textStyle = TextStyle(color = Color.Black, fontWeight = FontWeight.SemiBold),
                supportingText = { errorEmail?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Botón de Acción
            Button(
                onClick = {
                    var esValido = true
                    if (nombre.trim().length < 3) {
                        errorNombre = "El nombre debe tener al menos 3 letras"
                        esValido = false
                    }
                    if (telefono.isEmpty()) {
                        errorTelefono = "El teléfono es obligatorio"
                        esValido = false
                    }
                    if (email.isNotEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                        errorEmail = "Correo no válido"
                        esValido = false
                    }

                    if (esValido) {
                        val contacto = Contacto(
                            id = if (esEdicion) contactoId else 0,
                            nombre = nombre.trim(),
                            telefono = telefono.trim(),
                            email = email.trim(),
                            fotoUri = fotoUri
                        )
                        if (esEdicion) db.actualizarContacto(contacto)
                        else db.insertarContacto(contacto)
                        onGuardar()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (esEdicion) "Actualizar" else "Guardar",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
