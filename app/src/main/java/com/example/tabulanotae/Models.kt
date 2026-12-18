package com.example.tabulanotae

import java.util.UUID

enum class TipologiaAsignatura(val etiqueta: String) {
    FUNDAMENTACION("Fundamentación"),
    DISCIPLINAR("Disciplinar"),
    LIBRE_ELECCION("Libre Elección"),
    NIVELACION("Nivelación")
}

enum class EscalaNota(val etiqueta: String, val maxValor: Double) {
    ESCALA_5("0.0 - 5.0", 5.0),
    ESCALA_100("0 - 100", 100.0)
}

data class SubNota(
    val id: String = UUID.randomUUID().toString(),
    val nombre: String,
    val valor: Double?, // null representa "-" o pendiente
    val descartadaManual: Boolean = false
)

// Representa un Rubro de Evaluación de la asignatura (ej. TQT, Parcial 1, Proyecto)
data class CorteEvaluacion(
    val id: String = UUID.randomUUID().toString(),
    val nombre: String,
    val porcentaje: Double,
    val notaDirecta: Double? = null,
    val subNotas: List<SubNota> = emptyList(),
    val descartarPeores: Int = 0
)

data class Asignatura(
    val id: String = UUID.randomUUID().toString(),
    val codigo: String,
    val nombre: String,
    val creditos: Int,
    val tipologia: TipologiaAsignatura = TipologiaAsignatura.DISCIPLINAR,
    val esOptativa: Boolean = false,
    val escala: EscalaNota = EscalaNota.ESCALA_5,
    val cortes: List<CorteEvaluacion> = emptyList(),
    val notaDefinitivaOficial: Double? = null
)

data class Semestre(
    val id: String = UUID.randomUUID().toString(),
    val periodo: String,
    val ordenCronologico: Int,
    val esHipotetico: Boolean = false,
    val asignaturas: List<Asignatura> = emptyList()
)

data class MateriaCatalogoReforma(
    val codigo: String,
    val nombre: String,
    val creditos: Int,
    val tipologia: TipologiaAsignatura,
    val agrupacion: String,
    val esObligatoria: Boolean,
    val prerrequisitos: List<String> = emptyList()
)

data class RequisitoCreditos(
    val tipologia: TipologiaAsignatura,
    val obligatoriosRequeridos: Int,
    val optativosRequeridos: Int
) {
    val totalRequerido: Int get() = obligatoriosRequeridos + optativosRequeridos
}

data class ResumenAcademico(
    val papaSia: Double,               // Redondeado a 1 decimal (SIA)
    val papaExacto: Double,            // Exacto para referencia
    val paSia: Double,                 // Redondeado a 1 decimal (SIA)
    val paExacto: Double,              // Exacto para referencia
    val creditosCursadosPapa: Int,
    val creditosAprobadosTotales: Int, // Incluye nivelación (para historial)
    val creditosAvancePlan: Int,       // Solo los que cuentan para los 140 cr del plan (sin nivelación)
    val porcentajeAvancePlan: Double,  // (creditosAvancePlan / 140.0) * 100
    val creditosPorTipologia: Map<TipologiaAsignatura, Int>
)

data class ResumenSemestre(
    val pappiSia: Double,              // Redondeado a 1 decimal (SIA)
    val pappiExacto: Double,
    val promedioRealSemestre: Double,
    val creditosInscritos: Int,
    val creditosAprobados: Int
)

enum class DiaSemanaUnal(val codigo: Int, val corto: String, val completo: String) {
    LUNES(1, "Lun", "Lunes"),
    MARTES(2, "Mar", "Martes"),
    MIERCOLES(3, "Mié", "Miércoles"),
    JUEVES(4, "Jue", "Jueves"),
    VIERNES(5, "Vie", "Viernes"),
    SABADO(6, "Sáb", "Sábado")
}

enum class TipoEventoAcademico(val etiqueta: String) {
    PARCIAL("Parcial"),
    QUIZ("Quiz / Taller"),
    ENTREGA("Proyecto / Entrega"),
    OTRO("Otro")
}

data class BloqueHorario(
    val id: String = UUID.randomUUID().toString(),
    val dia: DiaSemanaUnal,
    val materiaNombre: String,
    val salon: String = "",
    val horaInicio: Int, // Ej: 7 para 7:00
    val horaFin: Int,    // Ej: 9 para 9:00
    val colorIndex: Int = 0
)

data class EventoAcademico(
    val id: String = UUID.randomUUID().toString(),
    val fechaIso: String, // Formato "YYYY-MM-DD"
    val titulo: String,
    val materiaNombre: String,
    val tipo: TipoEventoAcademico = TipoEventoAcademico.PARCIAL,
    val porcentaje: Double? = null,
    val completado: Boolean = false
)

