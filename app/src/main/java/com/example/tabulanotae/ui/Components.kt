package com.example.tabulanotae.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ContentPasteGo
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.tabulanotae.*

@Composable
fun TarjetaHeroePromedios(
    resumenCarrera: ResumenAcademico,
    resumenSemestre: ResumenSemestre,
    periodoActual: String,
    onAbrirSimuladorMeta: () -> Unit,
    onAbrirImportarSia: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progresoPlan = (resumenCarrera.porcentajeAvancePlan.toFloat() / 100f).coerceIn(0f, 1f)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(34.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f)
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "TABULA NOTAE · UNAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = "Rendimiento Académico",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Text(
                            text = "${resumenCarrera.creditosAvancePlan}/140 Cr",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Avance plan de estudios",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                        Text(
                            text = "${AcademicCalculator.formatearNota(resumenCarrera.porcentajeAvancePlan, 1)}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progresoPlan },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.14f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricExpressiveTile(
                        titulo = "PAPA",
                        subtitulo = "Acumulado",
                        valor = AcademicCalculator.formatearNota(resumenCarrera.papaSia, 1),
                        valorExacto = AcademicCalculator.formatearNota(resumenCarrera.papaExacto, 3),
                        destacado = true,
                        modifier = Modifier.weight(1.1f)
                    )
                    MetricExpressiveTile(
                        titulo = "PAPPI",
                        subtitulo = periodoActual,
                        valor = AcademicCalculator.formatearNota(resumenSemestre.pappiSia, 1),
                        valorExacto = AcademicCalculator.formatearNota(resumenSemestre.pappiExacto, 3),
                        destacado = false,
                        modifier = Modifier.weight(1f)
                    )
                    MetricExpressiveTile(
                        titulo = "PA",
                        subtitulo = "Última nota",
                        valor = AcademicCalculator.formatearNota(resumenCarrera.paSia, 1),
                        valorExacto = AcademicCalculator.formatearNota(resumenCarrera.paExacto, 3),
                        destacado = false,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = onAbrirSimuladorMeta,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
                        contentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.TrackChanges, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Meta PAPA", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Surface(
                        onClick = onAbrirImportarSia,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
                        contentColor = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.ContentPasteGo, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Importar SIA", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricExpressiveTile(
    titulo: String,
    subtitulo: String,
    valor: String,
    valorExacto: String,
    destacado: Boolean,
    modifier: Modifier = Modifier
) {
    val bgColor = if (destacado) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f)
    }
    val fgColor = if (destacado) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(26.dp),
        color = bgColor,
        contentColor = fgColor,
        border = if (!destacado) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)) else null
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.labelMedium,
                color = if (destacado) fgColor.copy(alpha = 0.9f) else MaterialTheme.colorScheme.primary
            )
            Text(
                text = valor,
                style = MaterialTheme.typography.displaySmall
            )
            Surface(
                shape = CircleShape,
                color = if (destacado) fgColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Text(
                    text = valorExacto,
                    style = MaterialTheme.typography.labelSmall,
                    color = fgColor.copy(alpha = 0.85f),
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = fgColor.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
fun TarjetaAsignaturaExpressive(
    asignatura: Asignatura,
    onEditarAsignatura: (Asignatura) -> Unit,
    onEditarCorte: (Asignatura, CorteEvaluacion) -> Unit,
    onAgregarCorte: (Asignatura) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandida by remember { mutableStateOf(asignatura.notaDefinitivaOficial == null) }

    val promedioReal = AcademicCalculator.calcularPromedioRealAsignatura(asignatura)
    val notaSia = AcademicCalculator.obtenerNotaSiaAsignatura(asignatura)
    val notaOficial = asignatura.notaDefinitivaOficial
    val aprobada = notaSia >= 3.0
    val necesaria = AcademicCalculator.calcularNotaNecesariaParaObjetivo(asignatura, 3.0)

    val porcentajeEvaluado = remember(asignatura) {
        asignatura.cortes.sumOf { corte ->
            val tieneNota = AcademicCalculator.obtenerNotaCorteEn5(corte, asignatura.escala) != null
            if (tieneNota) corte.porcentaje else 0.0
        }.toFloat().coerceIn(0f, 100f)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
        shape = RoundedCornerShape(30.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandida = !expandida },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ) {
                            Text(
                                text = "${asignatura.creditos} Cr · ${asignatura.tipologia.etiqueta}",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        if (asignatura.codigo.isNotBlank()) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Text(
                                    text = "#${asignatura.codigo}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = asignatura.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                val badgeBg = when {
                    notaOficial == null && promedioReal == 0.0 -> MaterialTheme.colorScheme.surfaceContainerHighest
                    aprobada -> MaterialTheme.colorScheme.tertiaryContainer
                    else -> MaterialTheme.colorScheme.errorContainer
                }
                val badgeFg = when {
                    notaOficial == null && promedioReal == 0.0 -> MaterialTheme.colorScheme.onSurface
                    aprobada -> MaterialTheme.colorScheme.onTertiaryContainer
                    else -> MaterialTheme.colorScheme.onErrorContainer
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = badgeBg,
                        contentColor = badgeFg
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = AcademicCalculator.formatearNota(notaSia, 1),
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Text(
                                text = if (notaOficial != null) "SIA" else "Est.",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (expandida) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (notaOficial == null) {
                LinearProgressIndicator(
                    progress = { porcentajeEvaluado / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    color = if (aprobada) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Exacta: ${AcademicCalculator.formatearNota(promedioReal, 3)} (${porcentajeEvaluado.toInt()}% eval.)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (notaOficial == null && necesaria != null) {
                    val (falta, pctRestante) = necesaria
                    val textoSim = if (falta <= 0.0) {
                        "✓ Ya aprobada"
                    } else {
                        "Req. ${AcademicCalculator.formatearNota(falta, 2)} en ${pctRestante.toInt()}%"
                    }
                    Surface(
                        shape = CircleShape,
                        color = if (falta <= 0.0) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer,
                        contentColor = if (falta <= 0.0) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Text(
                            text = textoSim,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (expandida) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    asignatura.cortes.forEach { corte ->
                        FilaCorteEvaluacion(
                            corte = corte,
                            escala = asignatura.escala,
                            onClick = { onEditarCorte(asignatura, corte) }
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledTonalButton(
                            onClick = { onEditarAsignatura(asignatura) },
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Editar materia", style = MaterialTheme.typography.labelMedium)
                        }

                        Button(
                            onClick = { onAgregarCorte(asignatura) },
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Agregar corte", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Rubro", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilaCorteEvaluacion(
    corte: CorteEvaluacion,
    escala: EscalaNota,
    onClick: () -> Unit
) {
    val notaOriginal = corte.notaDirecta ?: AcademicCalculator.calcularPromedioCorteEscalaOriginal(corte)
    val promSub = AcademicCalculator.calcularPromedioCorteEscalaOriginal(corte)
    val idsDescartadas = remember(corte) { AcademicCalculator.obtenerIdsSubNotasDescartadas(corte) }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = corte.nombre,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ) {
                        Text(
                            text = "${corte.porcentaje.toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    if (idsDescartadas.isNotEmpty()) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        ) {
                            Text(
                                text = "-${idsDescartadas.size} baja${if (idsDescartadas.size > 1) "s" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                if (corte.subNotas.isNotEmpty()) {
                    val resumenSubs = corte.subNotas.joinToString(" · ") { sub ->
                        val marca = if (sub.id in idsDescartadas) "✕" else ""
                        "${sub.nombre}: ${sub.valor?.let { AcademicCalculator.formatearNota(it, 1) } ?: "-"}$marca"
                    }
                    Text(
                        text = resumenSubs,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (notaOriginal != null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest,
                contentColor = if (notaOriginal != null) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = notaOriginal?.let {
                            if (escala == EscalaNota.ESCALA_100) "${it.toInt()}/100"
                            else AcademicCalculator.formatearNota(it, 2)
                        } ?: "Pend.",
                        style = MaterialTheme.typography.titleSmall
                    )
                    if (corte.subNotas.isNotEmpty() && promSub != null && corte.notaDirecta != null) {
                        Text(
                            text = "Prom ${AcademicCalculator.formatearNota(promSub, 2)}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FloatingTabulaNavPill(
    seleccionado: Int,
    papaTexto: String,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.padding(horizontal = 16.dp),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TabulaNavItem(
                activo = seleccionado == 0,
                iconoActivo = Icons.Filled.School,
                iconoInactivo = Icons.Outlined.School,
                etiqueta = "Notas",
                onClick = { onSelect(0) }
            )
            TabulaNavItem(
                activo = seleccionado == 1,
                iconoActivo = Icons.Filled.Calculate,
                iconoInactivo = Icons.Outlined.Calculate,
                etiqueta = "Malla",
                onClick = { onSelect(1) }
            )
            TabulaNavItem(
                activo = seleccionado == 2,
                iconoActivo = Icons.Filled.Insights,
                iconoInactivo = Icons.Outlined.Insights,
                etiqueta = "Analítica",
                onClick = { onSelect(2) }
            )
            TabulaNavItem(
                activo = seleccionado == 3,
                iconoActivo = Icons.Filled.CalendarMonth,
                iconoInactivo = Icons.Outlined.CalendarMonth,
                etiqueta = "Agenda",
                onClick = { onSelect(3) }
            )
        }
    }
}

@Composable
private fun TabulaNavItem(
    activo: Boolean,
    iconoActivo: ImageVector,
    iconoInactivo: ImageVector,
    etiqueta: String,
    onClick: () -> Unit
) {
    val bgColor = if (activo) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent
    val iconColor = if (activo) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    val labelColor = if (activo) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = bgColor
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (activo) iconoActivo else iconoInactivo,
                        contentDescription = etiqueta,
                        tint = iconColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (activo) FontWeight.Bold else FontWeight.Medium,
                color = labelColor,
                maxLines = 1
            )
        }
    }
}