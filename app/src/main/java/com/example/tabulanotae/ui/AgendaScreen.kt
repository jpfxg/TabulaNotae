package com.example.tabulanotae.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.tabulanotae.*
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

@Composable
fun PantallaHorarioYAgenda(
    materiasSemestreActual: List<Asignatura>,
    bloquesHorario: List<BloqueHorario>,
    eventosAcademicos: List<EventoAcademico>,
    onAgregarBloque: (BloqueHorario) -> Unit,
    onEliminarBloque: (String) -> Unit,
    onAgregarEvento: (EventoAcademico) -> Unit,
    onAlternarCompletadoEvento: (String) -> Unit,
    onEliminarEvento: (String) -> Unit
) {
    val hoy = remember { LocalDate.now() }
    val festivoHoy = remember(hoy) { ColombiaHolidays.nombreFestivo(hoy) }

    val diaHoyUnal = remember(hoy) {
        DiaSemanaUnal.entries.find { it.codigo == hoy.dayOfWeek.value }
    }

    var mesVisible by remember { mutableStateOf(YearMonth.from(hoy)) }
    var fechaSeleccionada by remember { mutableStateOf(hoy) }

    var mostrarDialogoBloque by remember { mutableStateOf(false) }
    var diaPreseleccionadoBloque by remember { mutableStateOf(diaHoyUnal ?: DiaSemanaUnal.LUNES) }
    var bloqueSeleccionadoDetalle by remember { mutableStateOf<BloqueHorario?>(null) }
    var mostrarDialogoEvento by remember { mutableStateOf(false) }

    val festivosMes = remember(mesVisible) {
        ColombiaHolidays.obtenerFestivosColombia(mesVisible.year)
            .filterKeys { it.month == mesVisible.month }
    }

    val proximosEventos = remember(eventosAcademicos, hoy) {
        eventosAcademicos
            .filter { runCatching { LocalDate.parse(it.fechaIso) }.getOrNull()?.isBefore(hoy) == false }
            .sortedBy { it.fechaIso }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Cabecera Expressive de Agenda & Festivos
        item {
            Surface(
                shape = RoundedCornerShape(34.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "HORARIO Y PARCIALES",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Agenda Académica",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ) {
                            Text(
                                text = "${proximosEventos.count { !it.completado }} pend.",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    if (festivoHoy != null) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Celebration, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text("Hoy es festivo en Colombia: $festivoHoy", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }

        // SECCIÓN 1: HORARIO SEMANAL EN VISTA SEMANA (LUNES A SÁBADO)
        item {
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Horario Semanal", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Vista semana · Lun a Sáb",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        FilledTonalButton(
                            onClick = {
                                diaPreseleccionadoBloque = diaHoyUnal ?: DiaSemanaUnal.LUNES
                                mostrarDialogoBloque = true
                            },
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Clase", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    VistaSemanaHorarioGrid(
                        bloques = bloquesHorario,
                        diaHoy = diaHoyUnal,
                        onClickBloque = { bloqueSeleccionadoDetalle = it },
                        onClickColumnaDia = { dia ->
                            diaPreseleccionadoBloque = dia
                            mostrarDialogoBloque = true
                        }
                    )
                }
            }
        }

        // SECCIÓN 2: CALENDARIO DE PARCIALES Y DÍAS FESTIVOS
        item {
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { mesVisible = mesVisible.minusMonths(1) }) {
                                Icon(Icons.Default.ChevronLeft, contentDescription = "Mes anterior")
                            }
                            val nombreMes = mesVisible.month.getDisplayName(TextStyle.FULL, Locale("es", "CO"))
                                .replaceFirstChar { it.uppercase() }
                            Text(
                                text = "$nombreMes ${mesVisible.year}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            IconButton(onClick = { mesVisible = mesVisible.plusMonths(1) }) {
                                Icon(Icons.Default.ChevronRight, contentDescription = "Mes siguiente")
                            }
                        }

                        Button(
                            onClick = { mostrarDialogoEvento = true },
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Parcial", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("L", "M", "X", "J", "V", "S", "D").forEach { letra ->
                            Text(
                                text = letra,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    CuadriculaCalendarioMes(
                        mes = mesVisible,
                        hoy = hoy,
                        fechaSeleccionada = fechaSeleccionada,
                        festivosMes = festivosMes,
                        eventos = eventosAcademicos,
                        onSelectFecha = { fechaSeleccionada = it }
                    )

                    val festivoSel = ColombiaHolidays.nombreFestivo(fechaSeleccionada)
                    val eventosDiaSel = eventosAcademicos.filter { it.fechaIso == fechaSeleccionada.toString() }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Fecha: $fechaSeleccionada",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                if (festivoSel != null) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.errorContainer,
                                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                                    ) {
                                        Text(
                                            text = "Festivo: $festivoSel",
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }

                            if (eventosDiaSel.isEmpty()) {
                                Text(
                                    text = if (festivoSel != null) "Día festivo nacional (sin clases regulares)."
                                    else "Sin evaluaciones programadas este día.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                eventosDiaSel.forEach { ev ->
                                    Text(
                                        text = "• [${ev.tipo.etiqueta}] ${ev.titulo} — ${ev.materiaNombre}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    if (festivosMes.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Festivos en este mes:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            festivosMes.toSortedMap().forEach { (fecha, nombre) ->
                                Text(
                                    text = "• ${fecha.dayOfMonth}/${fecha.monthValue}: $nombre",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // SECCIÓN 3: PRÓXIMOS PARCIALES Y ENTREGAS
        item {
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Próximas Evaluaciones", style = MaterialTheme.typography.titleMedium)

                    if (proximosEventos.isEmpty()) {
                        Text(
                            text = "No tienes parciales ni entregas próximas. Toca '+ Parcial' para agendar uno.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        proximosEventos.forEach { ev ->
                            TarjetaEventoAcademico(
                                evento = ev,
                                hoy = hoy,
                                onAlternarCompletado = { onAlternarCompletadoEvento(ev.id) },
                                onEliminar = { onEliminarEvento(ev.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (mostrarDialogoBloque) {
        DialogoNuevoBloqueHorario(
            diaInicial = diaPreseleccionadoBloque,
            materiasSugeridas = materiasSemestreActual,
            onDismiss = { mostrarDialogoBloque = false },
            onGuardar = {
                onAgregarBloque(it)
                mostrarDialogoBloque = false
            }
        )
    }

    if (bloqueSeleccionadoDetalle != null) {
        val b = bloqueSeleccionadoDetalle!!
        AlertDialog(
            onDismissRequest = { bloqueSeleccionadoDetalle = null },
            shape = RoundedCornerShape(30.dp),
            title = { Text(b.materiaNombre, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Día: ${b.dia.completo}", style = MaterialTheme.typography.bodyMedium)
                    Text("Horario: ${b.horaInicio}:00 - ${b.horaFin}:00", style = MaterialTheme.typography.bodyMedium)
                    if (b.salon.isNotBlank()) {
                        Text("Salón / Edificio: ${b.salon}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onEliminarBloque(b.id)
                        bloqueSeleccionadoDetalle = null
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { bloqueSeleccionadoDetalle = null }) { Text("Cerrar") }
            }
        )
    }

    if (mostrarDialogoEvento) {
        DialogoNuevoEventoAcademico(
            fechaInicial = fechaSeleccionada,
            materiasSugeridas = materiasSemestreActual,
            onDismiss = { mostrarDialogoEvento = false },
            onGuardar = {
                onAgregarEvento(it)
                mostrarDialogoEvento = false
            }
        )
    }
}

@Composable
private fun VistaSemanaHorarioGrid(
    bloques: List<BloqueHorario>,
    diaHoy: DiaSemanaUnal?,
    onClickBloque: (BloqueHorario) -> Unit,
    onClickColumnaDia: (DiaSemanaUnal) -> Unit
) {
    // Muestra Lun-Vie por defecto; incluye Sáb automáticamente si hay clases ese día o si hoy es sábado
    val diasVisibles = remember(bloques, diaHoy) {
        val haySabado = bloques.any { it.dia == DiaSemanaUnal.SABADO } || diaHoy == DiaSemanaUnal.SABADO
        if (haySabado) DiaSemanaUnal.entries else DiaSemanaUnal.entries.filter { it != DiaSemanaUnal.SABADO }
    }

    // Rango vertical ajustado a tus clases reales (con 1h de margen superior si hay espacio)
    val horaMin = remember(bloques) {
        if (bloques.isEmpty()) 8
        else (bloques.minOf { it.horaInicio } - 1).coerceAtLeast(6)
    }
    val horaMax = remember(bloques) {
        if (bloques.isEmpty()) 18
        else bloques.maxOf { it.horaFin }.coerceAtMost(22)
    }

    val totalHoras = (horaMax - horaMin).coerceAtLeast(2)
    val alturaPorHora = 36.dp
    val anchoColumnaHora = 34.dp

    Column(modifier = Modifier.fillMaxWidth()) {
        // Fila de encabezados de días ocupando el 100% del ancho sin scroll horizontal
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp)
        ) {
            Spacer(modifier = Modifier.width(anchoColumnaHora))
            diasVisibles.forEach { dia ->
                val esHoy = dia == diaHoy
                Surface(
                    onClick = { onClickColumnaDia(dia) },
                    shape = CircleShape,
                    color = if (esHoy) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = if (esHoy) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 2.dp)
                ) {
                    Text(
                        text = dia.corto,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (esHoy) FontWeight.Bold else FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 5.dp)
                    )
                }
            }
        }

        // Cuerpo de la cuadrícula horaria adaptada al ancho completo
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(alturaPorHora * totalHoras)
        ) {
            // Columna izquierda de horas
            Column(modifier = Modifier.width(anchoColumnaHora)) {
                for (h in horaMin until horaMax) {
                    Box(
                        modifier = Modifier
                            .height(alturaPorHora)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.TopStart
                    ) {
                        Text(
                            text = "${h}h",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Columnas por cada día (weight(1f) para encajar todas en pantalla)
            diasVisibles.forEach { dia ->
                val bloquesDia = remember(bloques, dia) {
                    bloques.filter { it.dia == dia }
                }
                val esHoy = dia == diaHoy

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(horizontal = 2.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (esHoy) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
                            else MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f)
                        )
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        for (h in horaMin until horaMax) {
                            Box(
                                modifier = Modifier
                                    .height(alturaPorHora)
                                    .fillMaxWidth()
                            ) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f),
                                    thickness = 0.6.dp
                                )
                            }
                        }
                    }

                    bloquesDia.forEach { bloque ->
                        val offsetHoras = (bloque.horaInicio - horaMin).coerceAtLeast(0)
                        val duracionHoras = (bloque.horaFin - bloque.horaInicio).coerceAtLeast(1)

                        val bgBloque = when (bloque.colorIndex % 4) {
                            0 -> MaterialTheme.colorScheme.primaryContainer
                            1 -> MaterialTheme.colorScheme.secondaryContainer
                            2 -> MaterialTheme.colorScheme.tertiaryContainer
                            else -> MaterialTheme.colorScheme.inversePrimary
                        }
                        val fgBloque = when (bloque.colorIndex % 4) {
                            0 -> MaterialTheme.colorScheme.onPrimaryContainer
                            1 -> MaterialTheme.colorScheme.onSecondaryContainer
                            2 -> MaterialTheme.colorScheme.onTertiaryContainer
                            else -> MaterialTheme.colorScheme.onSurface
                        }

                        Surface(
                            onClick = { onClickBloque(bloque) },
                            shape = RoundedCornerShape(10.dp),
                            color = bgBloque,
                            contentColor = fgBloque,
                            border = BorderStroke(1.dp, fgBloque.copy(alpha = 0.18f)),
                            modifier = Modifier
                                .offset(y = alturaPorHora * offsetHoras)
                                .height((alturaPorHora * duracionHoras) - 2.dp)
                                .fillMaxWidth()
                                .padding(horizontal = 1.dp, vertical = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 4.dp, vertical = 3.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = bloque.materiaNombre,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = androidx.compose.ui.unit.TextUnit(10f, androidx.compose.ui.unit.TextUnitType.Sp),
                                        lineHeight = androidx.compose.ui.unit.TextUnit(11.5f, androidx.compose.ui.unit.TextUnitType.Sp)
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = if (duracionHoras >= 2) 3 else 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${bloque.horaInicio}-${bloque.horaFin}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = androidx.compose.ui.unit.TextUnit(9f, androidx.compose.ui.unit.TextUnitType.Sp)
                                    ),
                                    color = fgBloque.copy(alpha = 0.78f),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CuadriculaCalendarioMes(
    mes: YearMonth,
    hoy: LocalDate,
    fechaSeleccionada: LocalDate,
    festivosMes: Map<LocalDate, String>,
    eventos: List<EventoAcademico>,
    onSelectFecha: (LocalDate) -> Unit
) {
    val primerDiaMes = mes.atDay(1)
    val offsetInicio = primerDiaMes.dayOfWeek.value - 1
    val totalDias = mes.lengthOfMonth()
    val totalCeldas = ((offsetInicio + totalDias + 6) / 7) * 7

    val fechasConEventos = remember(eventos) { eventos.map { it.fechaIso }.toSet() }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (fila in 0 until (totalCeldas / 7)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (col in 0 until 7) {
                    val indice = fila * 7 + col
                    val diaNum = indice - offsetInicio + 1
                    if (diaNum in 1..totalDias) {
                        val fecha = mes.atDay(diaNum)
                        val esFestivo = fecha in festivosMes || fecha.dayOfWeek.value == 7
                        val tieneEvento = fecha.toString() in fechasConEventos
                        val esSel = fecha == fechaSeleccionada
                        val esHoy = fecha == hoy

                        val bg = when {
                            esSel -> MaterialTheme.colorScheme.primary
                            esFestivo -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
                            esHoy -> MaterialTheme.colorScheme.secondaryContainer
                            else -> Color.Transparent
                        }
                        val fg = when {
                            esSel -> MaterialTheme.colorScheme.onPrimary
                            esFestivo -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.onSurface
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(bg)
                                .clickable { onSelectFecha(fecha) }
                                .padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = diaNum.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (esHoy || esSel) FontWeight.Bold else FontWeight.Normal,
                                color = fg
                            )
                            Box(
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (tieneEvento) {
                                            if (esSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.tertiary
                                        } else Color.Transparent
                                    )
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaEventoAcademico(
    evento: EventoAcademico,
    hoy: LocalDate,
    onAlternarCompletado: () -> Unit,
    onEliminar: () -> Unit
) {
    val fecha = runCatching { LocalDate.parse(evento.fechaIso) }.getOrNull() ?: hoy
    val diasFaltantes = ChronoUnit.DAYS.between(hoy, fecha).toInt()
    val festivoNombre = ColombiaHolidays.nombreFestivo(fecha)

    val textoCuenta = when {
        diasFaltantes == 0 -> "Hoy"
        diasFaltantes == 1 -> "Mañana"
        diasFaltantes > 1 -> "En $diasFaltantes días"
        else -> "Pasado"
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(onClick = onAlternarCompletado) {
                Icon(
                    imageVector = if (evento.completado) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = "Completar",
                    tint = if (evento.completado) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Text(
                            text = "${evento.tipo.etiqueta} · $textoCuenta",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    if (evento.porcentaje != null) {
                        Text(
                            text = "${evento.porcentaje.toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                Text(
                    text = evento.titulo,
                    style = MaterialTheme.typography.titleSmall.copy(
                        textDecoration = if (evento.completado) TextDecoration.LineThrough else TextDecoration.None
                    )
                )
                Text(
                    text = "${evento.materiaNombre} · ${evento.fechaIso}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (festivoNombre != null) {
                    Text(
                        text = "⚠ Cae en festivo ($festivoNombre)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            IconButton(onClick = onEliminar) {
                Icon(
                    Icons.Default.DeleteOutline,
                    contentDescription = "Eliminar",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun DialogoNuevoBloqueHorario(
    diaInicial: DiaSemanaUnal,
    materiasSugeridas: List<Asignatura>,
    onDismiss: () -> Unit,
    onGuardar: (BloqueHorario) -> Unit
) {
    var dia by remember { mutableStateOf(diaInicial) }
    var materia by remember { mutableStateOf(materiasSugeridas.firstOrNull()?.nombre ?: "") }
    var salon by remember { mutableStateOf("") }
    var horaInicio by remember { mutableStateOf("7") }
    var horaFin by remember { mutableStateOf("9") }
    var colorIdx by remember { mutableIntStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(32.dp),
        title = { Text("Agregar Clase al Horario", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(DiaSemanaUnal.entries) { d ->
                        FilterChip(
                            selected = dia == d,
                            onClick = { dia = d },
                            shape = CircleShape,
                            label = { Text(d.corto, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                if (materiasSugeridas.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(materiasSugeridas) { asig ->
                            FilterChip(
                                selected = materia == asig.nombre,
                                onClick = {
                                    materia = asig.nombre
                                    colorIdx = materiasSugeridas.indexOf(asig)
                                },
                                shape = CircleShape,
                                label = { Text(asig.nombre, maxLines = 1, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = materia,
                    onValueChange = { materia = it },
                    label = { Text("Asignatura") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = salon,
                    onValueChange = { salon = it },
                    label = { Text("Edificio / Salón (ej. Ed. 404 - 201)") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = horaInicio,
                        onValueChange = { horaInicio = it.filter { c -> c.isDigit() } },
                        label = { Text("Inicio (7-20)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = horaFin,
                        onValueChange = { horaFin = it.filter { c -> c.isDigit() } },
                        label = { Text("Fin (8-22)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val ini = (horaInicio.toIntOrNull() ?: 7).coerceIn(6, 21)
                    val fin = (horaFin.toIntOrNull() ?: (ini + 2)).coerceIn(ini + 1, 22)
                    if (materia.isNotBlank()) {
                        onGuardar(
                            BloqueHorario(
                                dia = dia,
                                materiaNombre = materia.trim(),
                                salon = salon.trim(),
                                horaInicio = ini,
                                horaFin = fin,
                                colorIndex = colorIdx
                            )
                        )
                    }
                },
                shape = CircleShape
            ) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
private fun DialogoNuevoEventoAcademico(
    fechaInicial: LocalDate,
    materiasSugeridas: List<Asignatura>,
    onDismiss: () -> Unit,
    onGuardar: (EventoAcademico) -> Unit
) {
    var tipo by remember { mutableStateOf(TipoEventoAcademico.PARCIAL) }
    var titulo by remember { mutableStateOf("Parcial 1") }
    var materia by remember { mutableStateOf(materiasSugeridas.firstOrNull()?.nombre ?: "") }
    var fechaTexto by remember { mutableStateOf(fechaInicial.toString()) }
    var porcentajeTexto by remember { mutableStateOf("25") }

    val fechaParsed = runCatching { LocalDate.parse(fechaTexto.trim()) }.getOrNull()
    val festivoAviso = fechaParsed?.let { ColombiaHolidays.nombreFestivo(it) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(32.dp),
        title = { Text("Programar Evaluación", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(TipoEventoAcademico.entries) { t ->
                        FilterChip(
                            selected = tipo == t,
                            onClick = {
                                tipo = t
                                if (titulo.startsWith("Parcial") || titulo.startsWith("Quiz") || titulo.startsWith("Proyecto")) {
                                    titulo = t.etiqueta
                                }
                            },
                            shape = CircleShape,
                            label = { Text(t.etiqueta, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                if (materiasSugeridas.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(materiasSugeridas) { asig ->
                            FilterChip(
                                selected = materia == asig.nombre,
                                onClick = { materia = asig.nombre },
                                shape = CircleShape,
                                label = { Text(asig.nombre, maxLines = 1, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = materia,
                    onValueChange = { materia = it },
                    label = { Text("Asignatura") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título (ej. Parcial 2, Quiz 3)") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fechaTexto,
                        onValueChange = { fechaTexto = it },
                        label = { Text("Fecha (AAAA-MM-DD)") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1.4f)
                    )
                    OutlinedTextField(
                        value = porcentajeTexto,
                        onValueChange = { porcentajeTexto = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Peso %") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(0.8f)
                    )
                }

                if (festivoAviso != null) {
                    Text(
                        text = "⚠ Atención: $fechaTexto es festivo en Colombia ($festivoAviso).",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (titulo.isNotBlank() && materia.isNotBlank() && fechaParsed != null) {
                        onGuardar(
                            EventoAcademico(
                                fechaIso = fechaParsed.toString(),
                                titulo = titulo.trim(),
                                materiaNombre = materia.trim(),
                                tipo = tipo,
                                porcentaje = porcentajeTexto.toDoubleOrNull()
                            )
                        )
                    }
                },
                enabled = fechaParsed != null && titulo.isNotBlank() && materia.isNotBlank(),
                shape = CircleShape
            ) { Text("Agendar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}