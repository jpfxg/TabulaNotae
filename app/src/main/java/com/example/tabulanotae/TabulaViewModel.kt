package com.example.tabulanotae

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel

class TabulaViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = LocalStorage(application.applicationContext)

    var semestres by mutableStateOf<List<Semestre>>(emptyList())
        private set

    var semestresHipoteticos by mutableStateOf<List<Semestre>>(emptyList())
        private set

    var semestreSeleccionadoId by mutableStateOf<String?>(null)
        private set

    var bloquesHorario by mutableStateOf<List<BloqueHorario>>(emptyList())
        private set

    var eventosAcademicos by mutableStateOf<List<EventoAcademico>>(emptyList())
        private set

    val requisitosMalla: List<RequisitoCreditos> = AcademicCalculator.crearRequisitosMalla()
    val catalogoReforma: List<MateriaCatalogoReforma> = AcademicCalculator.obtenerCatalogoReforma2025()

    init {
        cargarDatos()
    }

    private fun cargarDatos() {
        val lista = storage.cargarSemestres().sortedByDescending { it.ordenCronologico }
        semestres = lista
        if (semestreSeleccionadoId == null || lista.none { it.id == semestreSeleccionadoId }) {
            semestreSeleccionadoId = lista.firstOrNull()?.id
        }
        semestresHipoteticos = storage.cargarSemestresHipoteticos().sortedBy { it.ordenCronologico }
        bloquesHorario = storage.cargarHorario().sortedWith(compareBy({ it.dia.codigo }, { it.horaInicio }))
        eventosAcademicos = storage.cargarEventosAcademicos().sortedBy { it.fechaIso }
    }

    private fun persistir(nuevaLista: List<Semestre>) {
        val ordenada = nuevaLista.sortedByDescending { it.ordenCronologico }
        semestres = ordenada
        storage.guardarSemestres(ordenada)
    }

    private fun persistirHipoteticos(nuevaLista: List<Semestre>) {
        val ordenada = nuevaLista.sortedBy { it.ordenCronologico }
        semestresHipoteticos = ordenada
        storage.guardarSemestresHipoteticos(ordenada)
    }

    fun seleccionarSemestre(id: String) {
        semestreSeleccionadoId = id
    }

    fun obtenerResumenCarrera(): ResumenAcademico {
        return AcademicCalculator.calcularResumenCarrera(semestres)
    }

    fun obtenerResumenProyectado(): ResumenAcademico {
        return AcademicCalculator.calcularResumenCarrera(semestres + semestresHipoteticos)
    }

    fun agregarSemestre(periodo: String) {
        val maxOrden = semestres.maxOfOrNull { it.ordenCronologico } ?: 0
        val nuevo = Semestre(
            periodo = periodo.trim(),
            ordenCronologico = maxOrden + 1,
            esHipotetico = false,
            asignaturas = emptyList()
        )
        persistir(semestres + nuevo)
        semestreSeleccionadoId = nuevo.id
    }

    fun eliminarSemestre(semestreId: String) {
        val filtrada = semestres.filterNot { it.id == semestreId }
        persistir(filtrada)
        if (semestreSeleccionadoId == semestreId) {
            semestreSeleccionadoId = filtrada.firstOrNull()?.id
        }
    }

    fun agregarAsignatura(semestreId: String, asignatura: Asignatura) {
        val actualizada = semestres.map { sem ->
            if (sem.id == semestreId) sem.copy(asignaturas = sem.asignaturas + asignatura) else sem
        }
        persistir(actualizada)
    }

    fun actualizarAsignatura(semestreId: String, asignaturaActualizada: Asignatura) {
        val actualizada = semestres.map { sem ->
            if (sem.id == semestreId) {
                sem.copy(
                    asignaturas = sem.asignaturas.map { asig ->
                        if (asig.id == asignaturaActualizada.id) asignaturaActualizada else asig
                    }
                )
            } else sem
        }
        persistir(actualizada)
    }

    fun eliminarAsignatura(semestreId: String, asignaturaId: String) {
        val actualizada = semestres.map { sem ->
            if (sem.id == semestreId) {
                sem.copy(asignaturas = sem.asignaturas.filterNot { it.id == asignaturaId })
            } else sem
        }
        persistir(actualizada)
    }

    fun importarDesdeHistoriaSia(resultado: ResultadoImportacionSia) {
        if (resultado.semestresDetectados.isEmpty()) return

        val mapaActual = semestres.associateBy { it.periodo.trim() }.toMutableMap()
        var ordenBase = (semestres.maxOfOrNull { it.ordenCronologico } ?: 0) + 1

        for ((periodo, nuevasMaterias) in resultado.semestresDetectados) {
            val existente = mapaActual[periodo]
            if (existente != null) {
                val nombresExistentes = existente.asignaturas
                    .map { AcademicCalculator.normalizarTexto(it.nombre) }
                    .toSet()
                val sinDuplicar = nuevasMaterias.filter {
                    AcademicCalculator.normalizarTexto(it.nombre) !in nombresExistentes
                }
                mapaActual[periodo] = existente.copy(asignaturas = existente.asignaturas + sinDuplicar)
            } else {
                val ordenPeriodo = periodo.replace("-", "").toIntOrNull() ?: ordenBase++
                mapaActual[periodo] = Semestre(
                    periodo = periodo,
                    ordenCronologico = ordenPeriodo,
                    esHipotetico = false,
                    asignaturas = nuevasMaterias
                )
            }
        }

        val listaFinal = mapaActual.values.toList()
        persistir(listaFinal)
        if (semestreSeleccionadoId == null) {
            semestreSeleccionadoId = semestres.firstOrNull()?.id
        }
    }

    // --- Semestres Hipotéticos (Malla Reforma 2025) ---

    fun agregarSemestreHipotetico(periodo: String) {
        val maxOrden = (semestresHipoteticos.maxOfOrNull { it.ordenCronologico } ?: 100) + 1
        val nuevo = Semestre(
            periodo = periodo.trim(),
            ordenCronologico = maxOrden,
            esHipotetico = true,
            asignaturas = emptyList()
        )
        persistirHipoteticos(semestresHipoteticos + nuevo)
    }

    fun eliminarSemestreHipotetico(semestreId: String) {
        persistirHipoteticos(semestresHipoteticos.filterNot { it.id == semestreId })
    }

    fun agregarMateriaHipotetica(semestreId: String, asignatura: Asignatura) {
        val actualizada = semestresHipoteticos.map { sem ->
            if (sem.id == semestreId) sem.copy(asignaturas = sem.asignaturas + asignatura) else sem
        }
        persistirHipoteticos(actualizada)
    }

    fun actualizarNotaMateriaHipotetica(semestreId: String, asignaturaId: String, nuevaNota: Double) {
        val redondeada = AcademicCalculator.redondearSia(nuevaNota.coerceIn(0.0, 5.0))
        val actualizada = semestresHipoteticos.map { sem ->
            if (sem.id == semestreId) {
                sem.copy(
                    asignaturas = sem.asignaturas.map { asig ->
                        if (asig.id == asignaturaId) asig.copy(notaDefinitivaOficial = redondeada) else asig
                    }
                )
            } else sem
        }
        persistirHipoteticos(actualizada)
    }

    fun eliminarMateriaHipotetica(semestreId: String, asignaturaId: String) {
        val actualizada = semestresHipoteticos.map { sem ->
            if (sem.id == semestreId) {
                sem.copy(asignaturas = sem.asignaturas.filterNot { it.id == asignaturaId })
            } else sem
        }
        persistirHipoteticos(actualizada)
    }

    // --- Horario Semanal y Eventos Académicos ---

    fun agregarBloqueHorario(bloque: BloqueHorario) {
        val nueva = (bloquesHorario + bloque).sortedWith(compareBy({ it.dia.codigo }, { it.horaInicio }))
        bloquesHorario = nueva
        storage.guardarHorario(nueva)
    }

    fun eliminarBloqueHorario(bloqueId: String) {
        val nueva = bloquesHorario.filterNot { it.id == bloqueId }
        bloquesHorario = nueva
        storage.guardarHorario(nueva)
    }

    fun agregarEventoAcademico(evento: EventoAcademico) {
        val nueva = (eventosAcademicos + evento).sortedBy { it.fechaIso }
        eventosAcademicos = nueva
        storage.guardarEventosAcademicos(nueva)
    }

    fun alternarCompletadoEvento(eventoId: String) {
        val nueva = eventosAcademicos.map {
            if (it.id == eventoId) it.copy(completado = !it.completado) else it
        }
        eventosAcademicos = nueva
        storage.guardarEventosAcademicos(nueva)
    }

    fun eliminarEventoAcademico(eventoId: String) {
        val nueva = eventosAcademicos.filterNot { it.id == eventoId }
        eventosAcademicos = nueva
        storage.guardarEventosAcademicos(nueva)
    }
}