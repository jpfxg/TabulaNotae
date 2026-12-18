package com.example.tabulanotae.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.tabulanotae.*

@Composable
fun DialogoNuevoSemestre(
    onDismiss: () -> Unit,
    onConfirmar: (String) -> Unit
) {
    var periodo by remember { mutableStateOf("2027-1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text("Nuevo periodo académico", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Ingresa el identificador del semestre (ej. 2027-1, 2027-2).",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = periodo,
                    onValueChange = { periodo = it },
                    label = { Text("Periodo") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (periodo.isNotBlank()) onConfirmar(periodo) },
                shape = CircleShape
            ) {
                Text("Crear")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DialogoCrearEditarAsignatura(
    asignaturaExistente: Asignatura?,
    asignaturasAprobadasReales: List<Asignatura> = emptyList(),
    todasLasAsignaturas: List<Asignatura> = asignaturasAprobadasReales,
    onDismiss: () -> Unit,
    onGuardar: (Asignatura) -> Unit,
    onEliminar: (() -> Unit)? = null
) {
    var codigo by remember(asignaturaExistente?.id) {
        mutableStateOf(asignaturaExistente?.codigo ?: "")
    }
    var nombre by remember(asignaturaExistente?.id) {
        mutableStateOf(asignaturaExistente?.nombre ?: "")
    }
    var creditosTexto by remember(asignaturaExistente?.id) {
        mutableStateOf((asignaturaExistente?.creditos ?: 4).toString())
    }
    var tipologia by remember(asignaturaExistente?.id) {
        mutableStateOf(asignaturaExistente?.tipologia ?: TipologiaAsignatura.FUNDAMENTACION)
    }
    var escala by remember(asignaturaExistente?.id) {
        mutableStateOf(asignaturaExistente?.escala ?: EscalaNota.ESCALA_5)
    }
    var definitivaTexto by remember(asignaturaExistente?.id) {
        mutableStateOf(
            asignaturaExistente?.notaDefinitivaOficial?.let {
                AcademicCalculator.formatearNota(it, 1)
            } ?: ""
        )
    }

    // Si es nueva asignatura, abre directamente con el catálogo cohesivo; si es edición, muestra el formulario
    var modoCatalogo by remember(asignaturaExistente?.id) {
        mutableStateOf(asignaturaExistente == null)
    }
    var filtroTextoPep by remember { mutableStateOf("") }
    var filtroTipologiaPep by remember { mutableStateOf<TipologiaAsignatura?>(null) }

    // Campos rápidos para Libre Elección
    var nombreLE by remember { mutableStateOf("") }
    var creditosLE by remember { mutableStateOf("4") }

    val catalogoPep = remember { AcademicCalculator.obtenerCatalogoReforma2025() }

    val pymnRegistrada = remember(todasLasAsignaturas, asignaturasAprobadasReales) {
        tienePymnRegistrada(todasLasAsignaturas + asignaturasAprobadasReales)
    }

    val aprobadasNormalizadas = remember(asignaturasAprobadasReales, pymnRegistrada) {
        buildSet {
            asignaturasAprobadasReales.forEach { asig ->
                if (asig.codigo.isNotBlank()) add("COD:${asig.codigo.trim().uppercase()}")
                add("NOM:${normalizarNombreMateria(asig.nombre)}")
            }
            if (pymnRegistrada) {
                add("COD:2015703")
                add("NOM:${normalizarNombreMateria("Introducción a las Ciencias de la Computación y a la Programación")}")
            }
        }
    }

    val materiaPepSeleccionada = remember(codigo, nombre, catalogoPep) {
        val codLimpio = codigo.trim().uppercase()
        val nomNorm = normalizarNombreMateria(nombre)
        catalogoPep.find { item ->
            (codLimpio.isNotEmpty() && item.codigo.equals(codLimpio, ignoreCase = true)) ||
                    (nomNorm.isNotEmpty() && normalizarNombreMateria(item.nombre) == nomNorm)
        }
    }

    val prerrequisitosFaltantes = remember(materiaPepSeleccionada, aprobadasNormalizadas, asignaturasAprobadasReales) {
        val mat = materiaPepSeleccionada ?: return@remember emptyList()
        mat.prerrequisitos.filter { req ->
            val reqNorm = normalizarNombreMateria(req)
            if (reqNorm.contains("80%") || reqNorm.contains("fundamentacion")) {
                val creditosAprob = asignaturasAprobadasReales.sumOf { it.creditos }
                val creditosFund = asignaturasAprobadasReales
                    .filter { it.tipologia == TipologiaAsignatura.FUNDAMENTACION }
                    .sumOf { it.creditos }
                creditosAprob < 112 || creditosFund < 52
            } else {
                val itemReq = catalogoPep.find { normalizarNombreMateria(it.nombre) == reqNorm }
                val vistaPorCodigo = itemReq != null && "COD:${itemReq.codigo.uppercase()}" in aprobadasNormalizadas
                val vistaPorNombre = "NOM:$reqNorm" in aprobadasNormalizadas
                !(vistaPorCodigo || vistaPorNombre)
            }
        }
    }

    val listaPepFiltrada = remember(catalogoPep, filtroTextoPep, filtroTipologiaPep) {
        catalogoPep.filter { item ->
            val cumpleTipologia = filtroTipologiaPep == null || item.tipologia == filtroTipologiaPep
            val cumpleTexto = filtroTextoPep.isBlank() ||
                    item.nombre.contains(filtroTextoPep, ignoreCase = true) ||
                    item.codigo.contains(filtroTextoPep, ignoreCase = true) ||
                    item.agrupacion.contains(filtroTextoPep, ignoreCase = true)
            cumpleTipologia && cumpleTexto
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(32.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        asignaturaExistente != null -> "Editar Asignatura"
                        modoCatalogo -> "Catálogo"
                        else -> "Nueva Asignatura"
                    },
                    style = MaterialTheme.typography.titleLarge
                )
                if (asignaturaExistente == null) {
                    TextButton(onClick = { modoCatalogo = !modoCatalogo }) {
                        Text(
                            text = if (modoCatalogo) "Manual" else "Catálogo",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        },
        text = {
            if (modoCatalogo) {
                // Diseño idéntico y cohesivo con el Planificador
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (filtroTipologiaPep != TipologiaAsignatura.LIBRE_ELECCION) {
                        OutlinedTextField(
                            value = filtroTextoPep,
                            onValueChange = { filtroTextoPep = it },
                            label = { Text("Buscar por nombre, código o área") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = filtroTipologiaPep == null,
                                onClick = { filtroTipologiaPep = null },
                                shape = CircleShape,
                                label = { Text("Todas", style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                        item {
                            FilterChip(
                                selected = filtroTipologiaPep == TipologiaAsignatura.FUNDAMENTACION,
                                onClick = { filtroTipologiaPep = TipologiaAsignatura.FUNDAMENTACION },
                                shape = CircleShape,
                                label = { Text("Fundamentación", style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                        item {
                            FilterChip(
                                selected = filtroTipologiaPep == TipologiaAsignatura.DISCIPLINAR,
                                onClick = { filtroTipologiaPep = TipologiaAsignatura.DISCIPLINAR },
                                shape = CircleShape,
                                label = { Text("Disciplinar", style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                        item {
                            FilterChip(
                                selected = filtroTipologiaPep == TipologiaAsignatura.LIBRE_ELECCION,
                                onClick = { filtroTipologiaPep = TipologiaAsignatura.LIBRE_ELECCION },
                                shape = CircleShape,
                                label = { Text("Libre Elección", style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    if (filtroTipologiaPep == TipologiaAsignatura.LIBRE_ELECCION) {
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
                                    text = "Nueva asignatura de Libre Elección",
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
                                                onGuardar(
                                                    Asignatura(
                                                        codigo = "",
                                                        nombre = nombreLE.trim(),
                                                        creditos = cr,
                                                        tipologia = TipologiaAsignatura.LIBRE_ELECCION,
                                                        esOptativa = true,
                                                        cortes = listOf(
                                                            CorteEvaluacion(nombre = "TQT", porcentaje = 25.0),
                                                            CorteEvaluacion(nombre = "Parcial 1", porcentaje = 25.0),
                                                            CorteEvaluacion(nombre = "Parcial 2", porcentaje = 25.0),
                                                            CorteEvaluacion(nombre = "Parcial 3", porcentaje = 25.0)
                                                        )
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
                            modifier = Modifier.heightIn(max = 340.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(listaPepFiltrada, key = { it.codigo + it.nombre }) { item ->
                                val esIntroCC = item.codigo == "2015703" ||
                                        normalizarNombreMateria(item.nombre).contains("introduccion a las ciencias de la computacion")
                                val homologadaPorPymn = esIntroCC && pymnRegistrada
                                val yaVista = !homologadaPorPymn && (
                                        "COD:${item.codigo.uppercase()}" in aprobadasNormalizadas ||
                                                "NOM:${normalizarNombreMateria(item.nombre)}" in aprobadasNormalizadas
                                        )

                                val faltantesItem = item.prerrequisitos.filter { req ->
                                    val reqNorm = normalizarNombreMateria(req)
                                    if (reqNorm.contains("80%") || reqNorm.contains("fundamentacion")) {
                                        val crTot = asignaturasAprobadasReales.sumOf { it.creditos }
                                        val crFund = asignaturasAprobadasReales
                                            .filter { it.tipologia == TipologiaAsignatura.FUNDAMENTACION }
                                            .sumOf { it.creditos }
                                        crTot < 112 || crFund < 52
                                    } else {
                                        val itemReq = catalogoPep.find { normalizarNombreMateria(it.nombre) == reqNorm }
                                        val okCod = itemReq != null && "COD:${itemReq.codigo.uppercase()}" in aprobadasNormalizadas
                                        val okNom = "NOM:$reqNorm" in aprobadasNormalizadas
                                        !(okCod || okNom)
                                    }
                                }

                                Surface(
                                    onClick = {
                                        nombre = item.nombre
                                        codigo = item.codigo
                                        creditosTexto = item.creditos.toString()
                                        tipologia = item.tipologia
                                        modoCatalogo = false
                                    },
                                    shape = RoundedCornerShape(18.dp),
                                    color = when {
                                        homologadaPorPymn || yaVista -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                                        faltantesItem.isNotEmpty() -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.22f)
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

                                        if (homologadaPorPymn || yaVista) {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                            ) {
                                                Text(
                                                    text = if (homologadaPorPymn) "✓ Homologada (PyMN)" else "✓ Vista",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                                )
                                            }
                                        }

                                        if (faltantesItem.isNotEmpty()) {
                                            Text(
                                                text = "⚠️ Prerreq. pendiente: ${faltantesItem.joinToString(", ")}",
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
            } else {
                // Formulario manual / confirmación de datos de la materia elegida
                Column(
                    modifier = Modifier
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val esIntroCCActual = codigo.trim() == "2015703" ||
                            normalizarNombreMateria(nombre).contains("introduccion a las ciencias de la computacion")
                    if (esIntroCCActual && pymnRegistrada) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Homologada automáticamente por Programación y Métodos Numéricos (PyMN).",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    if (prerrequisitosFaltantes.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    Icons.Default.WarningAmber,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Advertencia de prerrequisitos",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Text(
                                        text = "Aún no aparecen aprobados: ${prerrequisitosFaltantes.joinToString(", ")}.",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre de la asignatura") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = codigo,
                            onValueChange = { codigo = it },
                            label = { Text("Código SIA") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1.2f)
                        )
                        OutlinedTextField(
                            value = creditosTexto,
                            onValueChange = { creditosTexto = it.filter { c -> c.isDigit() } },
                            label = { Text("Créditos") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(0.8f)
                        )
                    }

                    Text("Componente / Tipología", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TipologiaAsignatura.entries.forEach { tipo ->
                            FilterChip(
                                selected = tipologia == tipo,
                                onClick = { tipologia = tipo },
                                shape = CircleShape,
                                label = { Text(tipo.etiqueta, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Text("Escala de calificación", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        EscalaNota.entries.forEach { esc ->
                            FilterChip(
                                selected = escala == esc,
                                onClick = { escala = esc },
                                shape = CircleShape,
                                label = { Text(esc.etiqueta, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = definitivaTexto,
                        onValueChange = { definitivaTexto = it },
                        label = { Text("Definitiva oficial SIA (opcional, 0.0 - 5.0)") },
                        placeholder = { Text("Vacío = calcular con cortes") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (asignaturaExistente != null && onEliminar != null) {
                        TextButton(
                            onClick = onEliminar,
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Eliminar esta asignatura")
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (!modoCatalogo) {
                Button(
                    onClick = {
                        if (nombre.isNotBlank()) {
                            val cr = creditosTexto.toIntOrNull()?.coerceIn(1, 20) ?: 4
                            val defOficial = definitivaTexto
                                .replace(",", ".")
                                .trim()
                                .toDoubleOrNull()
                                ?.let { AcademicCalculator.redondearSia(it.coerceIn(0.0, 5.0)) }

                            val cortesIniciales = asignaturaExistente?.cortes ?: listOf(
                                CorteEvaluacion(nombre = "TQT", porcentaje = 25.0),
                                CorteEvaluacion(nombre = "Parcial 1", porcentaje = 25.0),
                                CorteEvaluacion(nombre = "Parcial 2", porcentaje = 25.0),
                                CorteEvaluacion(nombre = "Parcial 3", porcentaje = 25.0)
                            )

                            val resultado = if (asignaturaExistente != null) {
                                asignaturaExistente.copy(
                                    codigo = codigo.trim(),
                                    nombre = nombre.trim(),
                                    creditos = cr,
                                    tipologia = tipologia,
                                    escala = escala,
                                    notaDefinitivaOficial = defOficial
                                )
                            } else {
                                Asignatura(
                                    codigo = codigo.trim(),
                                    nombre = nombre.trim(),
                                    creditos = cr,
                                    tipologia = tipologia,
                                    escala = escala,
                                    cortes = cortesIniciales,
                                    notaDefinitivaOficial = defOficial
                                )
                            }
                            onGuardar(resultado)
                        }
                    },
                    shape = CircleShape
                ) {
                    Text("Guardar")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (modoCatalogo) "Cerrar" else "Cancelar")
            }
        }
    )
}

@Composable
fun DialogoEditarCorte(
    corteExistente: CorteEvaluacion?,
    escala: EscalaNota,
    onDismiss: () -> Unit,
    onGuardar: (CorteEvaluacion) -> Unit,
    onEliminarCorte: (() -> Unit)? = null
) {
    var nombre by remember(corteExistente?.id) {
        mutableStateOf(corteExistente?.nombre ?: "Nuevo Corte")
    }
    var porcentajeTexto by remember(corteExistente?.id) {
        mutableStateOf((corteExistente?.porcentaje ?: 25.0).toInt().toString())
    }
    var notaDirectaTexto by remember(corteExistente?.id) {
        mutableStateOf(corteExistente?.notaDirecta?.toString() ?: "")
    }
    var subNotas by remember(corteExistente?.id) {
        mutableStateOf(corteExistente?.subNotas ?: emptyList())
    }

    var nuevoSubNombre by remember { mutableStateOf("") }
    var nuevoSubValor by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(30.dp),
        title = {
            Text(
                text = if (corteExistente == null) "Nuevo Corte" else "Editar ${corteExistente.nombre}",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1.3f)
                    )
                    OutlinedTextField(
                        value = porcentajeTexto,
                        onValueChange = { porcentajeTexto = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Peso %") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(0.7f)
                    )
                }

                OutlinedTextField(
                    value = notaDirectaTexto,
                    onValueChange = { notaDirectaTexto = it },
                    label = { Text("Nota directa del corte (${escala.etiqueta})") },
                    placeholder = { Text("Vacío = promedio de sub-notas") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider()
                Text("Sub-notas (Quices / Talleres)", style = MaterialTheme.typography.labelLarge)

                subNotas.forEachIndexed { index, sub ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${sub.nombre}: ${sub.valor?.toString() ?: "Pendiente"}",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                subNotas = subNotas.filterIndexed { i, _ -> i != index }
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                Icons.Default.DeleteOutline,
                                contentDescription = "Borrar subnota",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = nuevoSubNombre,
                        onValueChange = { nuevoSubNombre = it },
                        label = { Text("Actividad") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1.2f)
                    )
                    OutlinedTextField(
                        value = nuevoSubValor,
                        onValueChange = { nuevoSubValor = it },
                        label = { Text("Nota") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(0.8f)
                    )
                    FilledIconButton(
                        onClick = {
                            if (nuevoSubNombre.isNotBlank()) {
                                val valNum = nuevoSubValor.replace(",", ".").trim().toDoubleOrNull()
                                subNotas = subNotas + SubNota(nombre = nuevoSubNombre.trim(), valor = valNum)
                                nuevoSubNombre = ""
                                nuevoSubValor = ""
                            }
                        }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Agregar subnota")
                    }
                }

                if (corteExistente != null && onEliminarCorte != null) {
                    TextButton(
                        onClick = onEliminarCorte,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Eliminar corte")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val pct = porcentajeTexto.toDoubleOrNull()?.coerceIn(0.0, 100.0) ?: 0.0
                    val directa = notaDirectaTexto.replace(",", ".").trim().toDoubleOrNull()
                    val guardado = (corteExistente ?: CorteEvaluacion(nombre = nombre, porcentaje = pct)).copy(
                        nombre = nombre.trim().ifEmpty { "Corte" },
                        porcentaje = pct,
                        notaDirecta = directa,
                        subNotas = subNotas
                    )
                    onGuardar(guardado)
                },
                shape = CircleShape
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
fun DialogoSimuladorMetaPapa(
    semestres: List<Semestre>,
    onDismiss: () -> Unit
) {
    var papaObjetivoTexto by remember { mutableStateOf("3.8") }
    var creditosFuturosTexto by remember { mutableStateOf("16") }

    val objetivoNum = papaObjetivoTexto.replace(",", ".").toDoubleOrNull()?.coerceIn(0.0, 5.0) ?: 3.8
    val creditosNum = creditosFuturosTexto.toIntOrNull()?.coerceIn(1, 140) ?: 16

    val resultado = remember(semestres, objetivoNum, creditosNum) {
        AcademicCalculator.calcularMetaPapa(semestres, objetivoNum, creditosNum)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(32.dp),
        title = {
            Column {
                Text("Simulador de Meta PAPA", style = MaterialTheme.typography.titleLarge)
                Text(
                    "PAPA actual: ${AcademicCalculator.formatearNota(resultado.papaActualExacto, 3)} (${resultado.creditosActuales} cr)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = papaObjetivoTexto,
                        onValueChange = { papaObjetivoTexto = it },
                        label = { Text("PAPA meta") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = creditosFuturosTexto,
                        onValueChange = { creditosFuturosTexto = it.filter { c -> c.isDigit() } },
                        label = { Text("Cr. futuros") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(12, 16, 20, 32).forEach { cr ->
                        FilterChip(
                            selected = creditosNum == cr,
                            onClick = { creditosFuturosTexto = cr.toString() },
                            shape = CircleShape,
                            label = { Text("$cr cr", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = if (resultado.esAlcanzable) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.errorContainer,
                    contentColor = if (resultado.esAlcanzable) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (resultado.esAlcanzable) "PROMEDIO (PAPPI) NECESARIO" else "META NO ALCANZABLE EN $creditosNum CR",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(
                            text = if (resultado.promedioNecesario <= 0.0) "0.00 (Ya superado)"
                            else AcademicCalculator.formatearNota(resultado.promedioNecesario, 2),
                            style = MaterialTheme.typography.displaySmall
                        )
                        Text(
                            text = if (resultado.esAlcanzable) {
                                "Necesitas promediar ${AcademicCalculator.formatearNota(resultado.promedioNecesario.coerceAtLeast(0.0), 2)} en los próximos $creditosNum créditos para llegar a ${AcademicCalculator.formatearNota(objetivoNum, 2)}."
                            } else {
                                "Incluso sacando 5.0 en $creditosNum créditos no alcanzas ${AcademicCalculator.formatearNota(objetivoNum, 2)}. Prueba aumentando los créditos futuros."
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        }
    )
}

@Composable
fun DialogoImportarHistoriaSia(
    onDismiss: () -> Unit,
    onImportar: (ResultadoImportacionSia) -> Unit
) {
    var textoSia by remember { mutableStateOf("") }

    val vistaPrevia = remember(textoSia) {
        if (textoSia.isBlank()) ResultadoImportacionSia(emptyMap(), 0)
        else AcademicCalculator.parsearTextoHistoriaSia(textoSia)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(32.dp),
        title = {
            Column {
                Text("Importar desde el SIA", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Copia y pega las filas de tu Historia Académica del portal SIA UNAL",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = textoSia,
                    onValueChange = { textoSia = it },
                    label = { Text("Pega aquí la tabla del SIA...") },
                    placeholder = { Text("Ej: 2015556  Cálculo Integral  4  B  2026-1  4.1") },
                    minLines = 5,
                    maxLines = 8,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (vistaPrevia.totalMaterias > 0) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "✓ Detectadas ${vistaPrevia.totalMaterias} materias en ${vistaPrevia.semestresDetectados.size} periodo(s):",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            vistaPrevia.semestresDetectados.forEach { (periodo, lista) ->
                                Text(
                                    text = "• $periodo: ${lista.joinToString(", ") { "${it.nombre} (${it.notaDefinitivaOficial ?: "-"})" }}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (vistaPrevia.totalMaterias > 0) {
                        onImportar(vistaPrevia)
                    }
                },
                enabled = vistaPrevia.totalMaterias > 0,
                shape = CircleShape
            ) {
                Text("Importar (${vistaPrevia.totalMaterias})")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

internal fun tienePymnRegistrada(asignaturas: List<Asignatura>): Boolean {
    return asignaturas.any { asig ->
        val nom = normalizarNombreMateria(asig.nombre)
        val cod = asig.codigo.trim()
        cod == "2015703" ||
                nom == "pymn" ||
                (nom.contains("prog") && nom.contains("metodos")) ||
                nom.contains("metodos numericos")
    }
}

private fun normalizarNombreMateria(texto: String): String {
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