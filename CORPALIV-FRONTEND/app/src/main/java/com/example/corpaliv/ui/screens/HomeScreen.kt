package com.example.corpaliv.ui.screens

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.MotionEvent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ZoomOutMap
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.corpaliv.R
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.io.File

private val VerdeCorpaliv = Color(0xFF176B50)
private val FondoInicio = Color(0xFFF5F7F4)
private val VerdeSuave = Color(0xFFE4F1E9)

/**
 * Ubicación física oficial de CORPALIV (Escuela Especial Jan Van Dijk),
 * resuelta desde el enlace oficial de Google Maps de la organización.
 */
private object UbicacionCorpalivConfig {
    const val NOMBRE_LUGAR = "CORPALIV"
    const val DIRECCION = "Lo Encalada 207, Ñuñoa, Región Metropolitana"
    const val LATITUD = -33.454058
    const val LONGITUD = -70.625424
}

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onProgramasClick: () -> Unit = {},
    onColaborarClick: () -> Unit = {},
    onCompartirClick: () -> Unit = {}
) {
    val configuracion = LocalConfiguration.current
    val horizontal = configuracion.screenWidthDp > configuracion.screenHeightDp

    val colores = MaterialTheme.colorScheme
    val esOscuro = colores.background == Color(0xFF121212)
    val esAltoContraste = colores.background == Color.White &&
            colores.onBackground == Color.Black

    val fondo = when {
        esOscuro -> Color(0xFF121212)
        esAltoContraste -> Color.White
        else -> FondoInicio
    }
    val verde = when {
        esOscuro -> Color(0xFF278A68)
        esAltoContraste -> Color(0xFF003D2B)
        else -> VerdeCorpaliv
    }
    val verdeSuave = when {
        esOscuro -> Color(0xFF263A33)
        esAltoContraste -> Color(0xFFE8F3EE)
        else -> VerdeSuave
    }
    val textoPrincipal = colores.onSurface
    val textoSecundario = when {
        esOscuro -> Color(0xFFD0D0D0)
        esAltoContraste -> Color.Black
        else -> Color(0xFF59645E)
    }
    val colorTarjeta = colores.surface
    val altoLogo = if (horizontal) 55.dp else 82.dp
    val altoImagen = if (horizontal) 135.dp else 210.dp
    val espacio = if (horizontal) 10.dp else 18.dp
    val paddingContenido = if (horizontal) 14.dp else 18.dp

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(fondo)
            .verticalScroll(rememberScrollState())
            .padding(vertical = espacio),
        verticalArrangement = Arrangement.spacedBy(espacio),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = paddingContenido),
            verticalArrangement = Arrangement.spacedBy(espacio),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_corpaliv),
                contentDescription = "Logo oficial de CORPALIV",
                modifier = Modifier.fillMaxWidth().height(altoLogo),
                contentScale = ContentScale.Fit
            )

            Text(
                text = "Inclusión que transforma vidas",
                fontSize = if (horizontal) 14.sp else 16.sp,
                color = textoSecundario,
                textAlign = TextAlign.Center
            )

            Image(
                painter = painterResource(id = R.drawable.corpaliv_inclusion_real),
                contentDescription = "Estudiante de la Escuela Especial Jan Van Dijk participando en una actividad junto a una profesional",
                modifier = Modifier.fillMaxWidth().height(altoImagen).clip(RoundedCornerShape(22.dp)),
                contentScale = ContentScale.Crop
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = verde),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(if (horizontal) 16.dp else 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Bienvenido a CORPALIV",
                        fontSize = if (horizontal) 20.sp else 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Somos una corporación comprometida con " +
                                "la inclusión y el desarrollo de personas con " +
                                "discapacidad múltiple.",
                        fontSize = 14.sp,
                        color = Color.White,
                        lineHeight = 21.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "¿Cómo puedes participar?",
                    fontSize = if (horizontal) 20.sp else 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = verde
                )
                Text(
                    text = "Conoce nuestra labor y descubre cómo contribuir " +
                            "a una sociedad con más oportunidades.",
                    fontSize = 14.sp,
                    color = textoSecundario,
                    lineHeight = 21.sp
                )
            }

            TarjetaInicio(
                emoji = "💚",
                titulo = "Aportes solidarios",
                descripcion = "Registra tu interés en realizar un aporte y selecciona la fecha que prefieras.",
                textoBoton = "Quiero colaborar",
                onClick = onColaborarClick,
                horizontal = horizontal,
                colorTarjeta = colorTarjeta,
                colorTexto = textoPrincipal,
                colorTextoSecundario = textoSecundario,
                colorVerde = verde
            )

            TarjetaInicio(
                emoji = "📚",
                titulo = "Nuestros programas",
                descripcion = "Conoce la Escuela Especial Jan Van Dijk y la Red de Inclusión Sociolaboral Alba Lab.",
                textoBoton = "Descubrir programas",
                onClick = onProgramasClick,
                horizontal = horizontal,
                colorTarjeta = colorTarjeta,
                colorTexto = textoPrincipal,
                colorTextoSecundario = textoSecundario,
                colorVerde = verde
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = verdeSuave)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Juntos construimos más oportunidades 🌱",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (esOscuro) Color(0xFFB7F0D8) else verde,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Cada persona tiene capacidades, talentos y sueños que merecen ser reconocidos.",
                        fontSize = 14.sp,
                        color = if (esOscuro) Color(0xFFE0F2E9) else verde,
                        textAlign = TextAlign.Center,
                        lineHeight = 21.sp
                    )
                }
            }

            Button(
                onClick = onCompartirClick,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = verde,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Compartir CORPALIV",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            TarjetaEncuentranos(
                horizontal = horizontal,
                esOscuro = esOscuro,
                esAltoContraste = esAltoContraste,
                colorTarjeta = colorTarjeta,
                colorTexto = textoPrincipal,
                colorTextoSecundario = textoSecundario,
                colorVerde = verde,
                colorVerdeSuave = verdeSuave
            )

        }

        // Imagen panorámica al final de Inicio, a todo el ancho disponible.
        Image(
            painter = painterResource(id = R.drawable.abajo),
            contentDescription = "Transformamos vidas: mensaje de inclusión de CORPALIV",
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2048f / 460f),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
private fun TarjetaInicio(
    emoji: String,
    titulo: String,
    descripcion: String,
    textoBoton: String,
    onClick: () -> Unit,
    horizontal: Boolean,
    colorTarjeta: Color,
    colorTexto: Color,
    colorTextoSecundario: Color,
    colorVerde: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colorTarjeta),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(if (horizontal) 14.dp else 18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "$emoji  $titulo",
                fontSize = if (horizontal) 17.sp else 19.sp,
                fontWeight = FontWeight.Bold,
                color = colorVerde
            )
            Text(
                text = descripcion,
                fontSize = 14.sp,
                color = colorTextoSecundario,
                lineHeight = 21.sp
            )
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth().height(46.dp),
                shape = RoundedCornerShape(13.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorVerde,
                    contentColor = Color.White
                )
            ) {
                Text(text = textoBoton, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun TarjetaEncuentranos(
    horizontal: Boolean,
    esOscuro: Boolean,
    esAltoContraste: Boolean,
    colorTarjeta: Color,
    colorTexto: Color,
    colorTextoSecundario: Color,
    colorVerde: Color,
    colorVerdeSuave: Color
) {
    val context = LocalContext.current
    val coordenadasOficiales = remember {
        GeoPoint(UbicacionCorpalivConfig.LATITUD, UbicacionCorpalivConfig.LONGITUD)
    }
    var mostrarMapaAmpliado by remember { mutableStateOf(false) }

    val colorBadgeTexto = if (esOscuro) Color(0xFFB7F0D8) else colorVerde
    val bordeTarjeta = if (esAltoContraste) {
        BorderStroke(1.dp, colorTexto)
    } else {
        BorderStroke(1.dp, colorVerde.copy(alpha = 0.14f))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colorTarjeta),
        border = bordeTarjeta,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (horizontal) 14.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = colorVerdeSuave
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = colorBadgeTexto,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Encuéntranos",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colorBadgeTexto
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "¿Cómo llegar a CORPALIV?",
                    fontSize = if (horizontal) 16.sp else 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorVerde
                )
                Text(
                    text = "Encuentra nuestra ubicación",
                    fontSize = 13.sp,
                    color = colorTextoSecundario
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (horizontal) 130.dp else 160.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .semantics {
                        contentDescription =
                            "Mapa de OpenStreetMap centrado en CORPALIV, ${UbicacionCorpalivConfig.DIRECCION}"
                    }
            ) {
                MapaOpenStreetMap(
                    coordenadas = coordenadasOficiales,
                    tituloMarcador = UbicacionCorpalivConfig.NOMBRE_LUGAR,
                    descripcionMarcador = UbicacionCorpalivConfig.DIRECCION,
                    zoomInicial = 16.2,
                    mostrarInfoMarcador = false,
                    modifier = Modifier.fillMaxSize()
                )

                AtribucionOpenStreetMap(
                    colorTarjeta = colorTarjeta,
                    colorTextoSecundario = colorTextoSecundario,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp)
                )
            }

            Text(
                text = UbicacionCorpalivConfig.DIRECCION,
                fontSize = 12.sp,
                color = colorTextoSecundario,
                lineHeight = 17.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { mostrarMapaAmpliado = true },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colorVerde.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colorVerde)
                ) {
                    Icon(
                        imageVector = Icons.Default.ZoomOutMap,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "Ampliar",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = { abrirComoLlegarGoogleMaps(context, coordenadasOficiales) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorVerde,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "Cómo llegar",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    if (mostrarMapaAmpliado) {
        DialogoMapaAmpliado(
            coordenadas = coordenadasOficiales,
            direccion = UbicacionCorpalivConfig.DIRECCION,
            colorTarjeta = colorTarjeta,
            colorTexto = colorTexto,
            colorTextoSecundario = colorTextoSecundario,
            colorVerde = colorVerde,
            onDismiss = { mostrarMapaAmpliado = false },
            onAbrirGoogleMaps = { abrirUbicacionGoogleMaps(context, coordenadasOficiales) }
        )
    }
}

@SuppressLint("ClickableViewAccessibility")
@Composable
private fun MapaOpenStreetMap(
    coordenadas: GeoPoint,
    tituloMarcador: String,
    descripcionMarcador: String,
    zoomInicial: Double,
    mostrarInfoMarcador: Boolean,
    modifier: Modifier = Modifier,
    onMapViewReady: (MapView) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    remember(context) {
        val baseDir = File(context.cacheDir, "osmdroid")
        val legacyTilesDir = File(baseDir, "tiles")
        if (legacyTilesDir.exists()) {
            legacyTilesDir.deleteRecursively()
        }
        Configuration.getInstance().apply {
            // Identificador propio acorde a la política de uso de teselas de OpenStreetMap.
            userAgentValue = "CORPALIV-Android/1.0 (+https://corpaliv.cl)"
            osmdroidBasePath = baseDir
            osmdroidTileCache = File(baseDir, "tiles_v2")
            tileDownloadThreads = 2.toShort()
            tileDownloadMaxQueueSize = 20.toShort()
            expirationExtendedDuration = 1000L * 60 * 60 * 24 * 7
        }
        true
    }

    val mapView = remember(context, zoomInicial, mostrarInfoMarcador) {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            isHorizontalMapRepetitionEnabled = false
            isVerticalMapRepetitionEnabled = false
            minZoomLevel = 4.0
            maxZoomLevel = 19.0
            setExpectedCenter(coordenadas)
            controller.setZoom(zoomInicial)
            controller.setCenter(coordenadas)
            setOnTouchListener { view, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE ->
                        view.parent?.requestDisallowInterceptTouchEvent(true)
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                        view.parent?.requestDisallowInterceptTouchEvent(false)
                }
                false
            }
            onResume()
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        onMapViewReady(mapView)
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { view ->
            val claveEstado = "${coordenadas.latitude},${coordenadas.longitude},$zoomInicial,$mostrarInfoMarcador"
            if (view.tag != claveEstado) {
                view.tag = claveEstado
                view.overlays.clear()
                val marcador = Marker(view).apply {
                    position = coordenadas
                    title = tituloMarcador
                    snippet = descripcionMarcador
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }
                view.overlays.add(marcador)
                view.post {
                    view.controller.setZoom(zoomInicial)
                    view.controller.setCenter(coordenadas)
                    if (mostrarInfoMarcador) {
                        marcador.showInfoWindow()
                    }
                    view.invalidate()
                }
            }
        }
    )
}

@Composable
private fun DialogoMapaAmpliado(
    coordenadas: GeoPoint,
    direccion: String,
    colorTarjeta: Color,
    colorTexto: Color,
    colorTextoSecundario: Color,
    colorVerde: Color,
    onDismiss: () -> Unit,
    onAbrirGoogleMaps: () -> Unit
) {
    var mapViewRef by remember { mutableStateOf<MapView?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = colorTarjeta)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = UbicacionCorpalivConfig.NOMBRE_LUGAR,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorVerde
                        )
                        Text(
                            text = direccion,
                            fontSize = 13.sp,
                            color = colorTextoSecundario
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar mapa ampliado",
                            tint = colorTexto
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(330.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    MapaOpenStreetMap(
                        coordenadas = coordenadas,
                        tituloMarcador = UbicacionCorpalivConfig.NOMBRE_LUGAR,
                        descripcionMarcador = direccion,
                        zoomInicial = 16.8,
                        mostrarInfoMarcador = true,
                        modifier = Modifier.fillMaxSize(),
                        onMapViewReady = { mapViewRef = it }
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colorTarjeta.copy(alpha = 0.92f),
                            shadowElevation = 2.dp
                        ) {
                            IconButton(
                                onClick = {
                                    mapViewRef?.controller?.animateTo(coordenadas)
                                },
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MyLocation,
                                    contentDescription = "Centrar en CORPALIV",
                                    tint = colorVerde,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colorTarjeta.copy(alpha = 0.92f),
                            shadowElevation = 2.dp
                        ) {
                            Column {
                                IconButton(
                                    onClick = { mapViewRef?.controller?.zoomIn() },
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Acercar mapa",
                                        tint = colorTexto,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { mapViewRef?.controller?.zoomOut() },
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Remove,
                                        contentDescription = "Alejar mapa",
                                        tint = colorTexto,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    AtribucionOpenStreetMap(
                        colorTarjeta = colorTarjeta,
                        colorTextoSecundario = colorTextoSecundario,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                    )
                }

                Button(
                    onClick = onAbrirGoogleMaps,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorVerde,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "Abrir en Google Maps",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun AtribucionOpenStreetMap(
    colorTarjeta: Color,
    colorTextoSecundario: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = colorTarjeta.copy(alpha = 0.88f)
    ) {
        Text(
            text = "© OpenStreetMap contributors",
            fontSize = 10.sp,
            color = colorTextoSecundario,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

private fun abrirComoLlegarGoogleMaps(context: Context, coordenadas: GeoPoint) {
    val urlRuta = "https://www.google.com/maps/dir/?api=1&destination=${coordenadas.latitude},${coordenadas.longitude}"
    abrirUrlExterna(context, urlRuta)
}

private fun abrirUbicacionGoogleMaps(context: Context, coordenadas: GeoPoint) {
    val urlLugar = "https://www.google.com/maps/search/?api=1&query=${coordenadas.latitude},${coordenadas.longitude}"
    abrirUrlExterna(context, urlLugar)
}

private fun abrirUrlExterna(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(
            context,
            "No se encontró una aplicación de mapas o navegador disponible.",
            Toast.LENGTH_SHORT
        ).show()
    }
}
