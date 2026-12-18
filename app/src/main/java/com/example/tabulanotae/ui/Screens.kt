package com.example.tabulanotae.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.tabulanotae.*

@Composable
fun PantallaSemestres(
    semestres: List<Semestre>,
    semestreActivo: Semestre?,
    resumenCarrera: ResumenAcademico,
    onSeleccionarSemestre: (String) -> Unit,
    onAbrirDialogoNuevoSemestre: () -> Unit,
    onEliminarSemestre: (String) -> Unit,
    onAbrirDialogoNuevaAsignatura: () -> Unit,
    onEditarAsignatura: (Asignatura) -> Unit,
    onEditarCorte: (Asignatura, CorteEvaluacion) -> Unit,
    onAgregarCorte: (Asignatura) -> Unit,
    onAbrirSimuladorMeta: () -> Unit,
    onAbrirImportarSia: () -> Unit
) {
    val resumenSemestre = remember(semestreActivo) {
        semestreActivo?.let { AcademicCalculator.calcularResumenSemestre(it) }
            ?: ResumenSemestre(0.0, 0.0, 0.0, 0, 0)
    }

    var busqueda by remember { mutableStateOf("") }
    var filtroTipologia by remember { mutableStateOf<TipologiaAsignatura?>(null) }

    val asignaturasFiltradas = remember(semestreActivo, busqueda, filtroTipologia) {
        val base = semestreActivo?.asignaturas ?: emptyList()
        base.filter { asig ->
            val coincideTexto = busqueda.isBlank() ||
                    asig.nombre.contains(busqueda, ignoreCase = true) ||
                    asig.codigo.contains(busqueda, ignoreCase = true)
            val coincideTipo = filtroTipologia == null || asig.tipologia == filtroTipologia
            coincideTexto && coincideTipo
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TarjetaHeroePromedios(
                resumenCarrera = resumenCarrera,
                resumenSemestre = resumenSemestre,
                periodoActual = semestreActivo?.periodo ?: "Sin periodo",
                onAbrirSimuladorMeta = onAbrirSimuladorMeta,
                onAbrirImportarSia = onAbrirImportarSia
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Periodos Académicos",
                        style = MaterialTheme.typography.titleMedium
                    )
                    FilledTonalButton(
                        onClick = onAbrirDialogoNuevoSemestre,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Nuevo periodo", style = MaterialTheme.typography.labelMedium)
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(semestres, key = { it.id }) { sem ->
                        val seleccionado = sem.id == semestreActivo?.id
                        FilterChip(
                            selected = seleccionado,
                            onClick = { onSeleccionarSemestre(sem.id) },
                            shape = CircleShape,
                            label = {
                                Text(
                                    text = sem.periodo,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                        )
                    }
                }
            }
        }

        if (semestreActivo != null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Asignaturas · ${semestreActivo.periodo}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${semestreActivo.asignaturas.size} materias · ${resumenSemestre.creditosInscritos} créditos",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (semestres.size > 1) {
                                IconButton(onClick = { onEliminarSemestre(semestreActivo.id) }) {
                                    Icon(
                                        Icons.Default.DeleteOutline,
                                        contentDescription = "Eliminar periodo",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            Button(
                                onClick = onAbrirDialogoNuevaAsignatura,
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Materia", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }

                    if (semestreActivo.asignaturas.size >= 3) {
                        OutlinedTextField(
                            value = busqueda,
                            onValueChange = { busqueda = it },
                            placeholder = { Text("Buscar materia o código...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            singleLine = true,
                            shape = CircleShape,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = filtroTipologia == null,
                                onClick = { filtroTipologia = null },
                                shape = CircleShape,
                                label = { Text("Todas", style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                        items(TipologiaAsignatura.entries) { tipo ->
                            FilterChip(
                                selected = filtroTipologia == tipo,
                                onClick = { filtroTipologia = if (filtroTipologia == tipo) null else tipo },
                                shape = CircleShape,
                                label = { Text(tipo.etiqueta, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }

            if (asignaturasFiltradas.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(30.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Sin materias que coincidan",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Ajusta los filtros o toca '+ Materia' para agregar una asignatura.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(asignaturasFiltradas, key = { it.id }) { asig ->
                    TarjetaAsignaturaExpressive(
                        asignatura = asig,
                        onEditarAsignatura = onEditarAsignatura,
                        onEditarCorte = onEditarCorte,
                        onAgregarCorte = onAgregarCorte
                    )
                }
            }
        }
    }
}

@Composable
fun PantallaMallaYPlanificador(
    semestresReales: List<Semestre>,
    semestresHipoteticos: List<Semestre>,
    resumenActual: ResumenAcademico,
    resumenProyectado: ResumenAcademico,
    requisitosMalla: List<RequisitoCreditos>,
    catalogoReforma: List<MateriaCatalogoReforma>,
    onAgregarSemestreHipotetico: (String) -> Unit,
    onEliminarSemestreHipotetico: (String) -> Unit,
    onAgregarMateriaHipotetica: (String, Asignatura) -> Unit,
    onActualizarNotaHipotetica: (String, String, Double) -> Unit,
    onEliminarMateriaHipotetica: (String, String) -> Unit
) {
    var mostrarNuevoSemestreHip by remember { mutableStateOf(false) }
    var semestreDestinoCatalogo by remember { mutableStateOf<String?>(null) }
    var vistaRequisitos by remember { mutableStateOf(false) }

    val codigosYaCursados = remember(semestresReales, semestresHipoteticos) {
        (semestresReales + semestresHipoteticos)
            .flatMap { it.asignaturas }
            .map { it.codigo.trim() }
            .filter { it.isNotEmpty() }
            .toSet()
    }

    val todasLasColumnas = remember(semestresReales, semestresHipoteticos) {
        val reales = semestresReales.sortedBy { it.ordenCronologico }.map { Pair(it, false) }
        val hip = semestresHipoteticos.sortedBy { it.ordenCronologico }.map { Pair(it, true) }
        reales + hip
    }

    val totalRequeridoPlan = remember(requisitosMalla) {
        requisitosMalla.sumOf { it.totalRequerido }.coerceAtLeast(1)
    }

    val creditosAvanceReal = remember(resumenActual, requisitosMalla) {
        requisitosMalla.sumOf { req ->
            (resumenActual.creditosPorTipologia[req.tipologia] ?: 0).coerceAtMost(req.totalRequerido)
        }
    }

    val creditosAvanceProy = remember(resumenProyectado, requisitosMalla) {
        requisitosMalla.sumOf { req ->
            (resumenProyectado.creditosPorTipologia[req.tipologia] ?: 0).coerceAtMost(req.totalRequerido)
        }
    }

    val avanceRealPct = (creditosAvanceReal.toDouble() / totalRequeridoPlan.toDouble()) * 100.0
    val avanceProyPct = (creditosAvanceProy.toDouble() / totalRequeridoPlan.toDouble()) * 100.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 10.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "PLAN DE ESTUDIOS PEP",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Malla Curricular",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilledTonalIconButton(
                            onClick = { vistaRequisitos = !vistaRequisitos }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = "Ver progreso por componente"
                            )
                        }
                        Button(
                            onClick = { mostrarNuevoSemestreHip = true },
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Semestre", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Real: ${AcademicCalculator.formatearNota(avanceRealPct, 1)}% ($creditosAvanceReal/$totalRequeridoPlan cr)",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(
                            text = "Proyectado: ${AcademicCalculator.formatearNota(avanceProyPct, 1)}% ($creditosAvanceProy/$totalRequeridoPlan cr)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.14f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((avanceProyPct.toFloat() / 100f).coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((avanceRealPct.toFloat() / 100f).coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.9f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("PAPA Proyectado", style = MaterialTheme.typography.labelSmall)
                            Text(
                                text = AcademicCalculator.formatearNota(resumenProyectado.papaSia, 2),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.9f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Avance Proyectado", style = MaterialTheme.typography.labelSmall)
                            Text(
                                text = "${AcademicCalculator.formatearNota(avanceProyPct, 1)}%",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LeyendaTipologiaItem("Fundam.", MaterialTheme.colorScheme.tertiary)
                    LeyendaTipologiaItem("Discipl.", MaterialTheme.colorScheme.primary)
                    LeyendaTipologiaItem("Libre E.", Color(0xFFFFB951))
                    LeyendaTipologiaItem("Nivelac.", MaterialTheme.colorScheme.outline)
                }
            }
        }

        if (vistaRequisitos) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(requisitosMalla) { req ->
                    val actual = resumenActual.creditosPorTipologia[req.tipologia] ?: 0
                    val proy = resumenProyectado.creditosPorTipologia[req.tipologia] ?: 0
                    val pct = (proy.toFloat() / req.totalRequerido.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(req.tipologia.etiqueta, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "$actual real · $proy / ${req.totalRequerido} cr",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { pct },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }
                }
            }
        } else {
            LazyRow(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(todasLasColumnas, key = { it.first.id }) { (semestre, esHipotetico) ->
                    ColumnaSemestreMalla(
                        semestre = semestre,
                        esHipotetico = esHipotetico,
                        onAgregarMateria = { semestreDestinoCatalogo = semestre.id },
                        onEliminarSemestre = { onEliminarSemestreHipotetico(semestre.id) },
                        onCambiarNota = { asigId, nuevaNota ->
                            onActualizarNotaHipotetica(semestre.id, asigId, nuevaNota)
                        },
                        onEliminarMateria = { asigId ->
                            onEliminarMateriaHipotetica(semestre.id, asigId)
                        }
                    )
                }

                item {
                    Surface(
                        onClick = { mostrarNuevoSemestreHip = true },
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .width(210.dp)
                            .fillMaxHeight()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Planear semestre",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }

    if (mostrarNuevoSemestreHip) {
        DialogoNuevoSemestre(
            onDismiss = { mostrarNuevoSemestreHip = false },
            onConfirmar = { periodo ->
                onAgregarSemestreHipotetico(periodo)
                mostrarNuevoSemestreHip = false
            }
        )
    }

    if (semestreDestinoCatalogo != null) {
        val semId = semestreDestinoCatalogo!!
        val semDestino = semestresHipoteticos.find { it.id == semId }
        val ordenDestino = semDestino?.ordenCronologico ?: Int.MAX_VALUE

        val asignaturasPreviasAprobadas = remember(semestresReales, semestresHipoteticos, ordenDestino) {
            val realesAprob = semestresReales.flatMap { it.asignaturas }
                .filter { AcademicCalculator.obtenerNotaSiaAsignatura(it) >= 3.0 }
            val hipPreviasAprob = semestresHipoteticos
                .filter { it.ordenCronologico < ordenDestino }
                .flatMap { it.asignaturas }
                .filter { AcademicCalculator.obtenerNotaSiaAsignatura(it) >= 3.0 }
            realesAprob + hipPreviasAprob
        }

        val todasLasAsignaturasPlan = remember(semestresReales, semestresHipoteticos) {
            (semestresReales + semestresHipoteticos).flatMap { it.asignaturas }
        }

        DialogoCatalogoReforma2025(
            catalogo = catalogoReforma,
            codigosYaCursados = codigosYaCursados,
            asignaturasPreviasAprobadas = asignaturasPreviasAprobadas,
            todasLasAsignaturas = todasLasAsignaturasPlan,
            onDismiss = { semestreDestinoCatalogo = null },
            onSeleccionarMateria = { mat ->
                onAgregarMateriaHipotetica(
                    semId,
                    Asignatura(
                        codigo = if (mat.codigo.startsWith("LE-")) "" else mat.codigo,
                        nombre = mat.nombre,
                        creditos = mat.creditos,
                        tipologia = mat.tipologia,
                        esOptativa = mat.tipologia == TipologiaAsignatura.LIBRE_ELECCION,
                        notaDefinitivaOficial = 4.0
                    )
                )
                semestreDestinoCatalogo = null
            }
        )
    }
}

@Composable
private fun ColumnaSemestreMalla(
    semestre: Semestre,
    esHipotetico: Boolean,
    onAgregarMateria: () -> Unit,
    onEliminarSemestre: () -> Unit,
    onCambiarNota: (String, Double) -> Unit,
    onEliminarMateria: (String) -> Unit
) {
    val resumenSem = remember(semestre) { AcademicCalculator.calcularResumenSemestre(semestre) }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = if (esHipotetico) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f)
        else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = 1.dp,
            color = if (esHipotetico) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        ),
        modifier = Modifier
            .width(245.dp)
            .fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = semestre.periodo,
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (!esHipotetico) {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = "Cursado",
                                modifier = Modifier.size(13.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = "${resumenSem.creditosInscritos} cr · PAPPI ${AcademicCalculator.formatearNota(resumenSem.pappiSia, 1)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (esHipotetico) {
                    Row {
                        IconButton(onClick = onAgregarMateria, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Add, contentDescription = "Añadir", modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = onEliminarSemestre, modifier = Modifier.size(28.dp)) {
                            Icon(
                                Icons.Default.DeleteOutline,
                                contentDescription = "Eliminar",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(semestre.asignaturas, key = { it.id }) { asig ->
                    TarjetaMateriaEnColumna(
                        asignatura = asig,
                        esHipotetica = esHipotetico,
                        onCambiarNota = { nueva -> onCambiarNota(asig.id, nueva.coerceIn(0.0, 5.0)) },
                        onEliminar = { onEliminarMateria(asig.id) }
                    )
                }

                if (esHipotetico) {
                    item {
                        OutlinedButton(
                            onClick = onAgregarMateria,
                            shape = CircleShape,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Agregar materia", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaMateriaEnColumna(
    asignatura: Asignatura,
    esHipotetica: Boolean,
    onCambiarNota: (Double) -> Unit,
    onEliminar: () -> Unit
) {
    val notaSia = AcademicCalculator.obtenerNotaSiaAsignatura(asignatura)
    val aprobada = notaSia >= 3.0
    val esTemaOscuro = isSystemInDarkTheme()

    val libreAcento = if (esTemaOscuro) Color(0xFFFFB951) else Color(0xFF825500)
    val libreContainer = if (esTemaOscuro) Color(0xFF452B00) else Color(0xFFFFDDB3)
    val onLibreContainer = if (esTemaOscuro) Color(0xFFFFDDB3) else Color(0xFF291800)

    val (colorAcento, colorFondoTarjeta, colorBadgeBg, colorBadgeFg, etiquetaCorto) = when (asignatura.tipologia) {
        TipologiaAsignatura.DISCIPLINAR -> Tuple5(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            "Discipl."
        )
        TipologiaAsignatura.FUNDAMENTACION -> Tuple5(
            MaterialTheme.colorScheme.tertiary,
            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.28f),
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
            "Fundam."
        )
        TipologiaAsignatura.LIBRE_ELECCION -> Tuple5(
            libreAcento,
            libreContainer.copy(alpha = 0.32f),
            libreContainer,
            onLibreContainer,
            "Libre E."
        )
        TipologiaAsignatura.NIVELACION -> Tuple5(
            MaterialTheme.colorScheme.outline,
            MaterialTheme.colorScheme.surfaceContainerLowest,
            MaterialTheme.colorScheme.surfaceContainerHighest,
            MaterialTheme.colorScheme.onSurfaceVariant,
            "Nivelac."
        )
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = colorFondoTarjeta,
        border = BorderStroke(1.dp, colorAcento.copy(alpha = 0.32f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(colorAcento)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = asignatura.nombre,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    if (!esHipotetica) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (aprobada) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer,
                            contentColor = if (aprobada) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer
                        ) {
                            Text(
                                text = AcademicCalculator.formatearNota(notaSia, 1),
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = colorBadgeBg,
                            contentColor = colorBadgeFg
                        ) {
                            Text(
                                text = etiquetaCorto,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = "${asignatura.creditos} cr",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (esHipotetica) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(
                                onClick = { onCambiarNota(notaSia - 0.1) },
                                modifier = Modifier.size(26.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Bajar", modifier = Modifier.size(14.dp))
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ) {
                                Text(
                                    text = AcademicCalculator.formatearNota(notaSia, 1),
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }

                            IconButton(
                                onClick = { onCambiarNota(notaSia + 0.1) },
                                modifier = Modifier.size(26.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Subir", modifier = Modifier.size(14.dp))
                            }

                            IconButton(
                                onClick = onEliminar,
                                modifier = Modifier.size(26.dp)
                            ) {
                                Icon(
                                    Icons.Default.DeleteOutline,
                                    contentDescription = "Quitar",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(14.dp)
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
private fun LeyendaTipologiaItem(
    etiqueta: String,
    color: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
        )
    }
}

private data class Tuple5<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E
)

@Composable
private fun DialogoCatalogoReforma2025(
    catalogo: List<MateriaCatalogoReforma>,
    codigosYaCursados: Set<String>,
    asignaturasPreviasAprobadas: List<Asignatura>,
    todasLasAsignaturas: List<Asignatura>,
    onDismiss: () -> Unit,
    onSeleccionarMateria: (MateriaCatalogoReforma) -> Unit
) {
    var filtro by remember { mutableStateOf("") }
    var filtroTipologia by remember { mutableStateOf<TipologiaAsignatura?>(null) }

    var nombreLE by remember { mutableStateOf("") }
    var creditosLE by remember { mutableStateOf("4") }

    val pymnAprobada = remember(todasLasAsignaturas, asignaturasPreviasAprobadas) {
        tienePymnRegistrada(todasLasAsignaturas + asignaturasPreviasAprobadas)
    }

    val clavesAprobadas = remember(asignaturasPreviasAprobadas, pymnAprobada) {
        buildSet {
            asignaturasPreviasAprobadas.forEach { asig ->
                if (asig.codigo.isNotBlank()) add("COD:${asig.codigo.trim().uppercase()}")
                add("NOM:${normalizarTextoMalla(asig.nombre)}")
            }
            if (pymnAprobada) {
                add("COD:2015703")
                add("NOM:${normalizarTextoMalla("Introducción a las Ciencias de la Computación y a la Programación")}")
            }
        }
    }

    val listaFiltrada = remember(catalogo, filtro, filtroTipologia) {
        catalogo.filter { item ->
            val okTip = filtroTipologia == null || item.tipologia == filtroTipologia
            val okTxt = filtro.isBlank() ||
                    item.nombre.contains(filtro, ignoreCase = true) ||
                    item.codigo.contains(filtro, ignoreCase = true) ||
                    item.agrupacion.contains(filtro, ignoreCase = true)
            okTip && okTxt
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(32.dp),
        title = { Text("Catálogo", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (filtroTipologia != TipologiaAsignatura.LIBRE_ELECCION) {
                    OutlinedTextField(
                        value = filtro,
                        onValueChange = { filtro = it },
                        label = { Text("Buscar por nombre, código o área") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = filtroTipologia == null,
                            onClick = { filtroTipologia = null },
                            shape = CircleShape,
                            label = { Text("Todas", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = filtroTipologia == TipologiaAsignatura.FUNDAMENTACION,
                            onClick = { filtroTipologia = TipologiaAsignatura.FUNDAMENTACION },
                            shape = CircleShape,
                            label = { Text("Fundamentación", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = filtroTipologia == TipologiaAsignatura.DISCIPLINAR,
                            onClick = { filtroTipologia = TipologiaAsignatura.DISCIPLINAR },
                            shape = CircleShape,
                            label = { Text("Disciplinar", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = filtroTipologia == TipologiaAsignatura.LIBRE_ELECCION,
                            onClick = { filtroTipologia = TipologiaAsignatura.LIBRE_ELECCION },
                            shape = CircleShape,
                            label = { Text("Libre Elección", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                if (filtroTipologia == TipologiaAsignatura.LIBRE_ELECCION) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Añadir Libre Elección al plan",
                                style = MaterialTheme.typography.titleSmall
                            )
                            OutlinedTextField(
                                value = nombreLE,
                                onValueChange = { nombreLE = it },
                                label = { Text("Nombre de la asignatura") },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = creditosLE,
                                    onValueChange = { creditosLE = it.filter { c -> c.isDigit() } },
                                    label = { Text("Créditos") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        if (nombreLE.isNotBlank()) {
                                            val cr = creditosLE.toIntOrNull()?.coerceIn(1, 20) ?: 4
                                            onSeleccionarMateria(
                                                MateriaCatalogoReforma(
                                                    codigo = "LE-${(100..999).random()}",
                                                    nombre = nombreLE.trim(),
                                                    creditos = cr,
                                                    tipologia = TipologiaAsignatura.LIBRE_ELECCION,
                                                    agrupacion = "Libre Elección",
                                                    esObligatoria = false
                                                )
                                            )
                                        }
                                    },
                                    enabled = nombreLE.isNotBlank(),
                                    shape = CircleShape
                                ) {
                                    Text("Añadir")
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 330.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(listaFiltrada, key = { it.codigo + it.nombre }) { item ->
                            val esIntroCC = item.codigo == "2015703" ||
                                    normalizarTextoMalla(item.nombre).contains("introduccion a las ciencias de la computacion")
                            val homologadaPorPymn = esIntroCC && pymnAprobada
                            val yaEnPlan = !homologadaPorPymn && (
                                    item.codigo in codigosYaCursados ||
                                            "NOM:${normalizarTextoMalla(item.nombre)}" in clavesAprobadas
                                    )

                            val faltantes = item.prerrequisitos.filter { req ->
                                val reqNorm = normalizarTextoMalla(req)
                                if (reqNorm.contains("80%") || reqNorm.contains("fundamentacion")) {
                                    val crTot = asignaturasPreviasAprobadas.sumOf { it.creditos }
                                    val crFund = asignaturasPreviasAprobadas
                                        .filter { it.tipologia == TipologiaAsignatura.FUNDAMENTACION }
                                        .sumOf { it.creditos }
                                    crTot < 112 || crFund < 52
                                } else {
                                    val matReq = catalogo.find { normalizarTextoMalla(it.nombre) == reqNorm }
                                    val okCod = matReq != null && "COD:${matReq.codigo.uppercase()}" in clavesAprobadas
                                    val okNom = "NOM:$reqNorm" in clavesAprobadas
                                    !(okCod || okNom)
                                }
                            }

                            Surface(
                                onClick = { onSeleccionarMateria(item) },
                                shape = RoundedCornerShape(18.dp),
                                color = when {
                                    homologadaPorPymn || yaEnPlan -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                                    faltantes.isNotEmpty() -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)
                                    else -> MaterialTheme.colorScheme.surfaceContainer
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "#${item.codigo} · ${item.tipologia.etiqueta}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ) {
                                            Text(
                                                text = "${item.creditos} cr",
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = item.nombre,
                                        style = MaterialTheme.typography.titleSmall
                                    )

                                    if (homologadaPorPymn || yaEnPlan) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.tertiaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                        ) {
                                            Text(
                                                text = if (homologadaPorPymn) "✓ Homologada (PyMN)" else "✓ En el plan",
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    if (faltantes.isNotEmpty()) {
                                        Text(
                                            text = "⚠️ Prerreq. pendiente: ${faltantes.joinToString(", ")}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    } else if (item.prerrequisitos.isNotEmpty()) {
                                        Text(
                                            text = "✓ Prerreq. cumplidos (${item.prerrequisitos.joinToString(", ")})",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        }
    )
}

private fun normalizarTextoMalla(texto: String): String {
    return texto.lowercase()
        .replace("á", "a")
        .replace("é", "e")
        .replace("í", "i")
        .replace("ó", "o")
        .replace("ú", "u")
        .replace("ü", "u")
        .replace("ñ", "n")
        .replace(Regex("[^a-z0-9 ]"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()
}