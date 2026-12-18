package com.example.tabulanotae

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tabulanotae.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TabulaNotaeTheme {
                TabulaNotaeApp()
            }
        }
    }
}

@Composable
fun TabulaNotaeApp(
    viewModel: TabulaViewModel = viewModel()
) {
    val semestres = viewModel.semestres
    val semestresHipoteticos = viewModel.semestresHipoteticos
    val semestreActivo = semestres.find { it.id == viewModel.semestreSeleccionadoId } ?: semestres.firstOrNull()
    val resumenCarrera = remember(semestres) { viewModel.obtenerResumenCarrera() }
    val resumenProyectado = remember(semestres, semestresHipoteticos) { viewModel.obtenerResumenProyectado() }

    val todasLasAsignaturas = remember(semestres) {
        semestres.flatMap { it.asignaturas }
    }

    val asignaturasAprobadasReales = remember(semestres) {
        semestres.flatMap { it.asignaturas }
            .filter { AcademicCalculator.obtenerNotaSiaAsignatura(it) >= 3.0 }
    }

    var tabSeleccionado by remember { mutableIntStateOf(0) }

    var mostrarNuevoSemestre by remember { mutableStateOf(false) }
    var mostrarCrearAsignatura by remember { mutableStateOf(false) }
    var mostrarSimuladorMeta by remember { mutableStateOf(false) }
    var mostrarImportarSia by remember { mutableStateOf(false) }
    var asignaturaAEditar by remember { mutableStateOf<Asignatura?>(null) }
    var corteEnEdicion by remember { mutableStateOf<Pair<Asignatura, CorteEvaluacion?>?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
        ) {
            when (tabSeleccionado) {
                0 -> PantallaSemestres(
                    semestres = semestres,
                    semestreActivo = semestreActivo,
                    resumenCarrera = resumenCarrera,
                    onSeleccionarSemestre = { viewModel.seleccionarSemestre(it) },
                    onAbrirDialogoNuevoSemestre = { mostrarNuevoSemestre = true },
                    onEliminarSemestre = { viewModel.eliminarSemestre(it) },
                    onAbrirDialogoNuevaAsignatura = { mostrarCrearAsignatura = true },
                    onEditarAsignatura = { asignaturaAEditar = it },
                    onEditarCorte = { asig, corte -> corteEnEdicion = Pair(asig, corte) },
                    onAgregarCorte = { asig -> corteEnEdicion = Pair(asig, null) },
                    onAbrirSimuladorMeta = { mostrarSimuladorMeta = true },
                    onAbrirImportarSia = { mostrarImportarSia = true }
                )
                1 -> PantallaMallaYPlanificador(
                    semestresReales = semestres,
                    semestresHipoteticos = semestresHipoteticos,
                    resumenActual = resumenCarrera,
                    resumenProyectado = resumenProyectado,
                    requisitosMalla = viewModel.requisitosMalla,
                    catalogoReforma = viewModel.catalogoReforma,
                    onAgregarSemestreHipotetico = { viewModel.agregarSemestreHipotetico(it) },
                    onEliminarSemestreHipotetico = { viewModel.eliminarSemestreHipotetico(it) },
                    onAgregarMateriaHipotetica = { semId, asig -> viewModel.agregarMateriaHipotetica(semId, asig) },
                    onActualizarNotaHipotetica = { semId, asigId, nota ->
                        viewModel.actualizarNotaMateriaHipotetica(semId, asigId, nota)
                    },
                    onEliminarMateriaHipotetica = { semId, asigId ->
                        viewModel.eliminarMateriaHipotetica(semId, asigId)
                    }
                )
                2 -> PantallaAnalitica(
                    semestresReales = semestres,
                    semestresHipoteticos = semestresHipoteticos,
                    resumenActual = resumenCarrera,
                    resumenProyectado = resumenProyectado,
                    requisitosMalla = viewModel.requisitosMalla,
                    onAbrirSimuladorMeta = { mostrarSimuladorMeta = true }
                )
                3 -> PantallaHorarioYAgenda(
                    materiasSemestreActual = semestreActivo?.asignaturas ?: emptyList(),
                    bloquesHorario = viewModel.bloquesHorario,
                    eventosAcademicos = viewModel.eventosAcademicos,
                    onAgregarBloque = { viewModel.agregarBloqueHorario(it) },
                    onEliminarBloque = { viewModel.eliminarBloqueHorario(it) },
                    onAgregarEvento = { viewModel.agregarEventoAcademico(it) },
                    onAlternarCompletadoEvento = { viewModel.alternarCompletadoEvento(it) },
                    onEliminarEvento = { viewModel.eliminarEventoAcademico(it) }
                )
            }

            FloatingTabulaNavPill(
                seleccionado = tabSeleccionado,
                papaTexto = AcademicCalculator.formatearNota(resumenCarrera.papaSia, 1),
                onSelect = { tabSeleccionado = it },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 14.dp)
            )
        }
    }

    if (mostrarNuevoSemestre) {
        DialogoNuevoSemestre(
            onDismiss = { mostrarNuevoSemestre = false },
            onConfirmar = { periodo ->
                viewModel.agregarSemestre(periodo)
                mostrarNuevoSemestre = false
            }
        )
    }

    if (mostrarSimuladorMeta) {
        DialogoSimuladorMetaPapa(
            semestres = semestres,
            onDismiss = { mostrarSimuladorMeta = false }
        )
    }

    if (mostrarImportarSia) {
        DialogoImportarHistoriaSia(
            onDismiss = { mostrarImportarSia = false },
            onImportar = { resultado ->
                viewModel.importarDesdeHistoriaSia(resultado)
                mostrarImportarSia = false
            }
        )
    }

    if (mostrarCrearAsignatura && semestreActivo != null) {
        DialogoCrearEditarAsignatura(
            asignaturaExistente = null,
            asignaturasAprobadasReales = asignaturasAprobadasReales,
            todasLasAsignaturas = todasLasAsignaturas,
            onDismiss = { mostrarCrearAsignatura = false },
            onGuardar = { nueva ->
                viewModel.agregarAsignatura(semestreActivo.id, nueva)
                mostrarCrearAsignatura = false
            }
        )
    }

    if (asignaturaAEditar != null && semestreActivo != null) {
        val asigActual = asignaturaAEditar!!
        DialogoCrearEditarAsignatura(
            asignaturaExistente = asigActual,
            asignaturasAprobadasReales = asignaturasAprobadasReales,
            todasLasAsignaturas = todasLasAsignaturas,
            onDismiss = { asignaturaAEditar = null },
            onEliminar = {
                viewModel.eliminarAsignatura(semestreActivo.id, asigActual.id)
                asignaturaAEditar = null
            },
            onGuardar = { actualizada ->
                viewModel.actualizarAsignatura(semestreActivo.id, actualizada)
                asignaturaAEditar = null
            }
        )
    }

    if (corteEnEdicion != null && semestreActivo != null) {
        val (asig, corteExistente) = corteEnEdicion!!
        DialogoEditarCorte(
            corteExistente = corteExistente,
            escala = asig.escala,
            onDismiss = { corteEnEdicion = null },
            onEliminarCorte = if (corteExistente != null) {
                {
                    val nuevosCortes = asig.cortes.filterNot { it.id == corteExistente.id }
                    viewModel.actualizarAsignatura(semestreActivo.id, asig.copy(cortes = nuevosCortes))
                    corteEnEdicion = null
                }
            } else null,
            onGuardar = { corteGuardado ->
                val nuevosCortes = if (corteExistente == null) {
                    asig.cortes + corteGuardado
                } else {
                    asig.cortes.map { if (it.id == corteExistente.id) corteGuardado else it }
                }
                viewModel.actualizarAsignatura(semestreActivo.id, asig.copy(cortes = nuevosCortes))
                corteEnEdicion = null
            }
        )
    }
}