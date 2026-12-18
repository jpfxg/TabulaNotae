package com.example.tabulanotae.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.tabulanotae.*

private data class PuntoEvolucionSemestre(
    val periodo: String,
    val pappi: Double,
    val papaAcumulado: Double,
    val esHipotetico: Boolean
)

@Composable
fun PantallaAnalitica(
    semestresReales: List<Semestre>,
    semestresHipoteticos: List<Semestre>,
    resumenActual: ResumenAcademico,
    resumenProyectado: ResumenAcademico,
    requisitosMalla: List<RequisitoCreditos>,
    onAbrirSimuladorMeta: () -> Unit
) {
    val puntosEvolucion = remember(semestresReales, semestresHipoteticos) {
        val realesOrd = semestresReales.sortedBy { it.ordenCronologico }
        val hipOrd = semestresHipoteticos.sortedBy { it.ordenCronologico }
        val todos = realesOrd + hipOrd

        val lista = mutableListOf<PuntoEvolucionSemestre>()
        val acumulados = mutableListOf<Semestre>()
        for (sem in todos) {
            acumulados.add(sem)
            val resSem = AcademicCalculator.calcularResumenSemestre(sem)
            val resAcum = AcademicCalculator.calcularResumenCarrera(acumulados)
            if (resSem.creditosInscritos > 0) {
                lista.add(
                    PuntoEvolucionSemestre(
                        periodo = sem.periodo.substringBefore(" "),
                        pappi = resSem.pappiExacto,
                        papaAcumulado = resAcum.papaExacto,
                        esHipotetico = sem.esHipotetico
                    )
                )
            }
        }
        lista
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Cabecera Expressive de Analítica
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "ESTADÍSTICAS Y PROYECCIÓN",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Analítica Académica",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }

                        FilledTonalButton(
                            onClick = onAbrirSimuladorMeta,
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.TrackChanges, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Meta PAPA", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Créditos Cursados", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = "${resumenActual.creditosCursadosPapa} cr",
                                    style = MaterialTheme.typography.headlineMedium
                                )
                                Text(
                                    text = "Aprobados plan: ${resumenActual.creditosAvancePlan}/140",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Diferencia PA vs PAPA", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                                val diff = resumenActual.paExacto - resumenActual.papaExacto
                                val signo = if (diff >= 0) "+" else ""
                                Text(
                                    text = "$signo${AcademicCalculator.formatearNota(diff, 2)}",
                                    style = MaterialTheme.typography.headlineMedium
                                )
                                Text(
                                    text = "PA ${AcademicCalculator.formatearNota(resumenActual.paSia, 1)} · PAPA ${AcademicCalculator.formatearNota(resumenActual.papaSia, 1)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Gráfica de Evolución de PAPPI vs PAPA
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
                        Column {
                            Text("Evolución PAPPI vs PAPA", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Tendencia por periodo (incluye plan proyectado)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ) {
                            Text(
                                text = "● PAPA Acumulado",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        ) {
                            Text(
                                text = "● PAPPI Semestral",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (puntosEvolucion.isEmpty()) {
                        Text(
                            text = "Registra asignaturas con créditos para visualizar tu tendencia histórica.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        GraficaTendenciaPromedios(
                            puntos = puntosEvolucion,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                        )
                    }
                }
            }
        }

        // Bolsa de Créditos por Componente (140 créditos PEP)
        item {
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column {
                        Text("Bolsa de Créditos por Componente", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Real aprobado vs proyectado en tu malla",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    requisitosMalla.forEach { req ->
                        val real = resumenActual.creditosPorTipologia[req.tipologia] ?: 0
                        val proy = resumenProyectado.creditosPorTipologia[req.tipologia] ?: 0
                        val total = req.totalRequerido.coerceAtLeast(1)
                        val faltantes = (req.totalRequerido - proy).coerceAtLeast(0)

                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = req.tipologia.etiqueta,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "$real real · $proy proy / ${req.totalRequerido} cr",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(CircleShape)
                            ) {
                                LinearProgressIndicator(
                                    progress = { (proy.toFloat() / total).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxSize(),
                                    color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f),
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                                )
                                LinearProgressIndicator(
                                    progress = { (real.toFloat() / total).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxSize(),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = androidx.compose.ui.graphics.Color.Transparent
                                )
                            }

                            Text(
                                text = if (faltantes == 0) "✓ Componente completo en tu proyección"
                                else "Faltan $faltantes créditos por programar",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GraficaTendenciaPromedios(
    puntos: List<PuntoEvolucionSemestre>,
    modifier: Modifier = Modifier
) {
    val colorPapa = MaterialTheme.colorScheme.primary
    val colorPappi = MaterialTheme.colorScheme.tertiary
    val colorLinea3 = MaterialTheme.colorScheme.error.copy(alpha = 0.55f)
    val colorGrid = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            val minNota = 2.0f
            val maxNota = 5.0f
            val rango = maxNota - minNota

            fun yParaNota(nota: Double): Float {
                val norm = ((nota.toFloat().coerceIn(minNota, maxNota) - minNota) / rango)
                return size.height * (1f - norm)
            }

            // Líneas guía horizontales (3.0, 4.0, 5.0)
            listOf(3.0, 4.0, 5.0).forEach { nivel ->
                val y = yParaNota(nivel)
                drawLine(
                    color = if (nivel == 3.0) colorLinea3 else colorGrid,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = if (nivel == 3.0) 3f else 1.5f,
                    pathEffect = if (nivel == 3.0) PathEffect.dashPathEffect(floatArrayOf(12f, 8f)) else null
                )
            }

            val pasoX = if (puntos.size > 1) size.width / (puntos.size - 1) else size.width / 2f

            if (puntos.size > 1) {
                val pathPappi = Path()
                val pathPapa = Path()

                puntos.forEachIndexed { idx, p ->
                    val x = pasoX * idx
                    val yPappi = yParaNota(p.pappi)
                    val yPapa = yParaNota(p.papaAcumulado)
                    if (idx == 0) {
                        pathPappi.moveTo(x, yPappi)
                        pathPapa.moveTo(x, yPapa)
                    } else {
                        pathPappi.lineTo(x, yPappi)
                        pathPapa.lineTo(x, yPapa)
                    }
                }

                drawPath(
                    path = pathPappi,
                    color = colorPappi,
                    style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = pathPapa,
                    color = colorPapa,
                    style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            puntos.forEachIndexed { idx, p ->
                val x = if (puntos.size > 1) pasoX * idx else size.width / 2f
                drawCircle(color = colorPappi, radius = 9f, center = Offset(x, yParaNota(p.pappi)))
                drawCircle(color = colorPapa, radius = 11f, center = Offset(x, yParaNota(p.papaAcumulado)))
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            puntos.forEach { p ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = AcademicCalculator.formatearNota(p.papaAcumulado, 1),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = p.periodo,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}