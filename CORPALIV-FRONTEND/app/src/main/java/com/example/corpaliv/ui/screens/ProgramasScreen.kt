package com.example.corpaliv.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.corpaliv.R
import com.example.corpaliv.data.remote.ProgramaDto
import com.example.corpaliv.ui.viewmodel.ProgramasViewModel
import java.util.Locale

private val VerdeCorpaliv = Color(0xFF176B50)
private val FondoProgramas = Color(0xFFF5F7F4)
private val VerdeSuave = Color(0xFFE4F1E9)

@Composable
fun ProgramasScreen(
    modifier: Modifier = Modifier,
    modelo: ProgramasViewModel = viewModel()
) {
    val expandidos = remember { mutableStateMapOf<Long, Boolean>() }
    var busqueda by remember { mutableStateOf("") }

    val colores = MaterialTheme.colorScheme
    val fondo = when {
        colores.background == Color.White && colores.onBackground == Color.Black -> Color.White
        colores.background == Color(0xFF121212) -> Color(0xFF121212)
        else -> FondoProgramas
    }
    val colorTextoSecundario = colores.onSurfaceVariant
    val verde = if (colores.background == Color(0xFF121212)) Color(0xFF278A68)
    else if (colores.background == Color.White && colores.onBackground == Color.Black) Color(0xFF003D2B)
    else VerdeCorpaliv
    val fondoSuave = if (colores.background == Color(0xFF121212)) Color(0xFF263A33)
    else if (colores.background == Color.White && colores.onBackground == Color.Black) Color(0xFFE8F3EE)
    else VerdeSuave

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(fondo)
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = verde)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "CORPALIV",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Nuestros programas",
                    color = Color.White,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 33.sp
                )
                Text(
                    text = "Acompañamos el desarrollo de personas con discapacidad múltiple, promoviendo oportunidades de aprendizaje, participación e inclusión.",
                    color = Color.White,
                    fontSize = 15.sp,
                    lineHeight = 23.sp
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Dos espacios, un propósito",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = verde
            )
            Text(
                text = "CORPALIV desarrolla su labor mediante el trabajo educativo y la promoción de oportunidades sociolaborales.",
                fontSize = 15.sp,
                color = colorTextoSecundario,
                lineHeight = 22.sp
            )
        }

        OutlinedTextField(
            value = busqueda,
            onValueChange = { busqueda = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            label = { Text("Buscar programas") },
            placeholder = { Text("Ej. Alba, educativa, sociolaboral...") },
            leadingIcon = { Text("🔎") },
            trailingIcon = {
                if (busqueda.isNotBlank()) {
                    TextButton(onClick = { busqueda = "" }) {
                        Text("Limpiar")
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = verde,
                focusedLabelColor = verde,
                cursorColor = verde
            )
        )

        val consulta = busqueda.trim().lowercase(Locale.getDefault())
        val programasFiltrados = remember(modelo.programas, consulta) {
            if (consulta.isBlank()) {
                modelo.programas
            } else {
                modelo.programas.filter { programa ->
                    programa.nombre.lowercase(Locale.getDefault()).contains(consulta) ||
                        (programa.descripcion?.lowercase(Locale.getDefault())?.contains(consulta) == true)
                }
            }
        }

        when {
            modelo.cargando && modelo.programas.isEmpty() -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = colores.surface)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = verde)
                        Text(
                            text = "Cargando programas...",
                            color = colorTextoSecundario,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            modelo.error != null && modelo.programas.isEmpty() -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = colores.errorContainer)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = modelo.error ?: "No se pudieron cargar los programas.",
                            color = colores.onErrorContainer,
                            fontSize = 15.sp
                        )
                        OutlinedButton(
                            onClick = { modelo.cargarProgramas() },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Reintentar")
                        }
                    }
                }
            }

            modelo.programas.isEmpty() -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = colores.surface)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "No hay programas disponibles en este momento.",
                            color = colores.onSurface,
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center
                        )
                        OutlinedButton(
                            onClick = { modelo.cargarProgramas() },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Actualizar")
                        }
                    }
                }
            }

            programasFiltrados.isEmpty() -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = colores.surface)
                ) {
                    Text(
                        text = "No encontramos programas para \"$busqueda\". Prueba con otra palabra.",
                        modifier = Modifier.padding(18.dp),
                        color = colores.onSurface,
                        fontSize = 15.sp
                    )
                }
            }

            else -> {
                programasFiltrados.forEach { programa ->
                    val estaExpandido = expandidos[programa.id] == true
                    TarjetaProgramaRemoto(
                        programa = programa,
                        expandido = estaExpandido,
                        onToggleExpandir = {
                            expandidos[programa.id] = !estaExpandido
                        },
                        verde = verde,
                        fondoSuave = fondoSuave,
                        colorTarjeta = colores.surface,
                        colorTexto = colores.onSurface,
                        colorTextoSecundario = colorTextoSecundario
                    )
                }
            }
        }

        Text(
            text = "Nuestros valores",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = verde
        )
        TarjetaValor("🤝", "Compromiso", "Trabajar por el desarrollo y la inclusión.", colores.surface, verde, colores.onSurface, fondoSuave)
        TarjetaValor("💚", "Respeto y empatía", "Reconocer las necesidades, capacidades y diferencias de cada persona.", colores.surface, verde, colores.onSurface, fondoSuave)
        TarjetaValor("🌱", "Solidaridad", "Promover la colaboración para construir una sociedad con menos barreras.", colores.surface, verde, colores.onSurface, fondoSuave)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = fondoSuave)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Cada persona merece oportunidades",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = verde,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Conocer, participar y colaborar son pasos importantes hacia una sociedad más inclusiva.",
                    fontSize = 15.sp,
                    color = verde,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun TarjetaProgramaRemoto(
    programa: ProgramaDto,
    expandido: Boolean,
    onToggleExpandir: () -> Unit,
    verde: Color,
    fondoSuave: Color,
    colorTarjeta: Color,
    colorTexto: Color,
    colorTextoSecundario: Color
) {
    val icono = if (programa.nombre.contains("Alba", ignoreCase = true)) "🤝" else "📚"
    val imagenLocal = when (programa.imagenUrl?.trim()) {
        "escuela_jan_van_dijk" -> R.drawable.escuela_jan_van_dijk
        "albalab_cumple_un_ano" -> R.drawable.albalab_cumple_un_ano
        else -> null
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = colorTarjeta),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when {
                imagenLocal != null -> {
                    Image(
                        painter = painterResource(id = imagenLocal),
                        contentDescription = programa.nombre,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                !programa.imagenUrl.isNullOrBlank() -> {
                    AsyncImage(
                        model = programa.imagenUrl,
                        contentDescription = programa.nombre,
                        placeholder = painterResource(id = R.drawable.escuela_jan_van_dijk),
                        error = painterResource(id = R.drawable.escuela_jan_van_dijk),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }
            Box(
                modifier = Modifier
                    .background(fondoSuave, RoundedCornerShape(14.dp))
                    .padding(13.dp)
            ) {
                Text(text = icono, fontSize = 28.sp)
            }
            Text(
                text = programa.nombre,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = verde,
                lineHeight = 27.sp
            )
            if (!programa.descripcion.isNullOrBlank()) {
                Text(
                    text = programa.descripcion,
                    fontSize = 15.sp,
                    color = colorTexto,
                    lineHeight = 23.sp
                )
            }
            AnimatedVisibility(visible = expandido, enter = fadeIn(), exit = fadeOut()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextoPunto(
                        texto = "Estado: ${if (programa.activo != false) "Activo" else "Inactivo"}",
                        colorVerde = verde,
                        colorTexto = colorTextoSecundario
                    )
                    programa.fechaCreacion?.take(10)?.let { fecha ->
                        TextoPunto(
                            texto = "Publicado: $fecha",
                            colorVerde = verde,
                            colorTexto = colorTextoSecundario
                        )
                    }
                }
            }
            Button(
                onClick = onToggleExpandir,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = verde,
                    contentColor = Color.White
                )
            ) {
                Text(if (expandido) "Ver menos" else "Conocer más")
            }
        }
    }
}

@Composable
private fun TextoPunto(texto: String, colorVerde: Color, colorTexto: Color) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = "•", color = colorVerde, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(text = texto, modifier = Modifier.weight(1f), fontSize = 14.sp, color = colorTexto, lineHeight = 21.sp)
    }
}

@Composable
private fun TarjetaValor(
    simbolo: String,
    titulo: String,
    descripcion: String,
    colorTarjeta: Color,
    colorTitulo: Color,
    colorTexto: Color,
    colorIcono: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colorTarjeta),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier.background(colorIcono, RoundedCornerShape(12.dp)).padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = simbolo, fontSize = 24.sp)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(text = titulo, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colorTitulo)
                Text(text = descripcion, fontSize = 14.sp, color = colorTexto, lineHeight = 20.sp)
            }
        }
    }
}
