package com.example.tabulanotae

import java.text.Normalizer
import java.util.Locale
import kotlin.math.round

data class ResultadoMetaPapa(
    val papaActualExacto: Double,
    val creditosActuales: Int,
    val papaObjetivo: Double,
    val creditosFuturos: Int,
    val promedioNecesario: Double,
    val esAlcanzable: Boolean
)

data class PuntoEvolucionSemestre(
    val periodo: String,
    val pappi: Double,
    val papaAcumulado: Double,
    val paAcumulado: Double,
    val esProyectado: Boolean
)

data class ResultadoImportacionSia(
    val semestresDetectados: Map<String, List<Asignatura>>,
    val totalMaterias: Int
)

object AcademicCalculator {

    fun normalizarTexto(texto: String): String {
        val sinAcentos = Normalizer.normalize(texto.trim().lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        return sinAcentos.replace(Regex("[^a-z0-9]"), "")
    }

    private fun esPyMN(asig: Asignatura): Boolean {
        val nom = normalizarTexto(asig.nombre)
        return nom == "programacionymetodosnumericos" || nom == "pymn"
    }

    private fun esIntroCC(codigo: String, nombre: String): Boolean {
        val cod = codigo.trim().uppercase()
        val nom = normalizarTexto(nombre)
        return cod == "2015703" ||
                nom == "introduccionalascienciasdelacomputacionyalaprogramacion" ||
                nom == "introacc"
    }

    fun expandirClavesConHomologacion(clavesBase: Set<String>): Set<String> {
        val resultado = clavesBase.toMutableSet()
        val tienePyMN = "NOM:programacionymetodosnumericos" in resultado || "NOM:pymn" in resultado
        if (tienePyMN) {
            resultado.add("COD:2015703")
            resultado.add("NOM:introduccionalascienciasdelacomputacionyalaprogramacion")
        }
        return resultado
    }

    fun obtenerEtiquetaHomologacion(
        itemCatalogo: MateriaCatalogoReforma,
        asignaturasAprobadas: List<Asignatura>
    ): String? {
        if (!esIntroCC(itemCatalogo.codigo, itemCatalogo.nombre)) return null

        val vistaDirecta = asignaturasAprobadas.any {
            normalizarTexto(it.nombre) == normalizarTexto(itemCatalogo.nombre)
        }
        if (vistaDirecta) return null

        val vioPyMN = asignaturasAprobadas.any { esPyMN(it) }
        return if (vioPyMN) "PyMN" else null
    }

    /**
     * Verifica qué prerrequisitos de una materia del PEP faltan por aprobar
     * (considerando materias reales aprobadas + materias en semestres previos del plan).
     */
    fun obtenerPrerrequisitosFaltantes(
        item: MateriaCatalogoReforma,
        clavesDisponibles: Set<String>,
        creditosAprobadosPlan: Int
    ): List<String> {
        if (item.prerrequisitos.isEmpty()) return emptyList()
        val faltantes = mutableListOf<String>()

        for (req in item.prerrequisitos) {
            val reqNorm = normalizarTexto(req)
            if (reqNorm.contains("80decreditos")) {
                if (creditosAprobadosPlan < 112) {
                    faltantes.add("80% créditos (112 cr)")
                }
                continue
            }
            val cumplido = "NOM:$reqNorm" in clavesDisponibles
            if (!cumplido) {
                faltantes.add(req)
            }
        }
        return faltantes
    }

    /**
     * Simulador de Meta de PAPA global:
     * Calcula qué promedio (PAPPI) se requiere en los próximos `creditosFuturos`
     * para alcanzar `papaObjetivo`.
     */
    fun calcularMetaPapa(
        semestres: List<Semestre>,
        papaObjetivo: Double,
        creditosFuturos: Int
    ): ResultadoMetaPapa {
        val ordenados = semestres.sortedBy { it.ordenCronologico }
        val todas = ordenados.flatMap { it.asignaturas }.filter { it.creditos > 0 }
        val creditosActuales = todas.sumOf { it.creditos }
        val puntosActuales = todas.sumOf { obtenerNotaSiaAsignatura(it) * it.creditos }
        val papaActualExacto = if (creditosActuales > 0) puntosActuales / creditosActuales else 0.0

        val crFut = creditosFuturos.coerceAtLeast(1)
        val puntosNecesariosTotales = papaObjetivo * (creditosActuales + crFut)
        val promedioNecesario = (puntosNecesariosTotales - puntosActuales) / crFut

        return ResultadoMetaPapa(
            papaActualExacto = papaActualExacto,
            creditosActuales = creditosActuales,
            papaObjetivo = papaObjetivo,
            creditosFuturos = crFut,
            promedioNecesario = promedioNecesario,
            esAlcanzable = promedioNecesario <= 5.0
        )
    }

    /**
     * Genera la serie cronológica de PAPPI, PAPA acumulado y PA acumulado
     * semestre a semestre (reales + proyectados).
     */
    fun calcularEvolucionPorSemestre(
        semestresReales: List<Semestre>,
        semestresHipoteticos: List<Semestre> = emptyList()
    ): List<PuntoEvolucionSemestre> {
        val todos = (semestresReales.sortedBy { it.ordenCronologico } +
                semestresHipoteticos.sortedBy { it.ordenCronologico })
            .filter { it.asignaturas.isNotEmpty() }

        val puntos = mutableListOf<PuntoEvolucionSemestre>()
        val acumulados = mutableListOf<Semestre>()

        for (sem in todos) {
            acumulados.add(sem)
            val resSem = calcularResumenSemestre(sem)
            val resAcum = calcularResumenCarrera(acumulados)
            puntos.add(
                PuntoEvolucionSemestre(
                    periodo = sem.periodo.replace(" (Plan)", "*"),
                    pappi = resSem.pappiExacto,
                    papaAcumulado = resAcum.papaExacto,
                    paAcumulado = resAcum.paExacto,
                    esProyectado = sem.esHipotetico
                )
            )
        }
        return puntos
    }

    /**
     * Parser inteligente para texto copiado directamente desde la Historia Académica del SIA UNAL.
     * Soporta líneas tabuladas o pegadas por bloques con formato SIA:
     * Código (7 dígitos o 1000xxx), Nombre, Créditos, Tipología (B/C/L/P), Periodo (2025-1), Nota (4.2 / AP / NA).
     */
    fun parsearTextoHistoriaSia(textoCrudo: String): ResultadoImportacionSia {
        val lineas = textoCrudo.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val porPeriodo = linkedMapOf<String, MutableList<Asignatura>>()
        var total = 0

        val regexPeriodo = Regex("\\b(20\\d{2}-[12])\\b")
        val regexCodigo = Regex("^(\\d{6,8}|[A-Z0-9]{6,8})\\b")

        for (linea in lineas) {
            val periodoMatch = regexPeriodo.find(linea) ?: continue
            val periodo = periodoMatch.groupValues[1]

            // Divide por tabulaciones o múltiples espacios
            val columnas = linea.split(Regex("\\t+|\\s{2,}")).map { it.trim() }.filter { it.isNotEmpty() }

            var codigo = ""
            var nombre = ""
            var creditos = 4
            var tipologia = TipologiaAsignatura.DISCIPLINAR
            var nota: Double? = null

            if (columnas.size >= 4) {
                val primera = columnas[0]
                val codM = regexCodigo.find(primera)
                if (codM != null) {
                    codigo = codM.groupValues[1]
                    val restoPrimera = primera.removePrefix(codigo).trim(' ', '-', ':')
                    nombre = if (restoPrimera.isNotBlank()) restoPrimera else columnas.getOrElse(1) { "" }
                } else {
                    nombre = primera
                }

                for (col in columnas) {
                    val colUpper = col.uppercase()
                    // Créditos (entero entre 1 y 12 solo en una celda)
                    if (col.matches(Regex("^([1-9]|1[0-2])$"))) {
                        creditos = col.toInt()
                    }
                    // Tipología SIA (B=Fundamentación, C=Disciplinar, L=Libre Elección, P=Nivelación)
                    when {
                        colUpper == "B" || colUpper.contains("FUNDAMENT") -> tipologia = TipologiaAsignatura.FUNDAMENTACION
                        colUpper == "C" || colUpper.contains("DISCIPLIN") -> tipologia = TipologiaAsignatura.DISCIPLINAR
                        colUpper == "L" || colUpper.contains("LIBRE") -> tipologia = TipologiaAsignatura.LIBRE_ELECCION
                        colUpper == "P" || colUpper.contains("NIVELAC") -> tipologia = TipologiaAsignatura.NIVELACION
                    }
                    // Nota numérica 0.0 - 5.0
                    val num = col.replace(",", ".").toDoubleOrNull()
                    if (num != null && num in 0.0..5.0 && (col.contains(".") || col.contains(","))) {
                        nota = redondearSia(num)
                    } else if (colUpper == "AP" || colUpper == "APROBADA") {
                        nota = 4.0
                    }
                }
            } else {
                // Fallback para texto separado por espacios simples
                val sinPeriodo = linea.replace(periodo, " ").trim()
                val codM = regexCodigo.find(sinPeriodo)
                codigo = codM?.groupValues?.get(1) ?: ""
                val resto = if (codigo.isNotEmpty()) sinPeriodo.removePrefix(codigo).trim() else sinPeriodo

                val notaMatch = Regex("\\b([0-4][.,]\\d|5[.,]0)\\b").findAll(resto).lastOrNull()
                if (notaMatch != null) {
                    nota = redondearSia(notaMatch.groupValues[1].replace(",", ".").toDouble())
                }

                val crMatch = Regex("\\b([1-9]|1[0-2])\\b").find(resto)
                if (crMatch != null) {
                    creditos = crMatch.groupValues[1].toInt()
                }

                nombre = resto
                    .replace(Regex("\\b([0-4][.,]\\d|5[.,]0)\\b"), " ")
                    .replace(Regex("\\b([1-9]|1[0-2])\\b"), " ")
                    .replace(Regex("\\b[BCLP]\\b"), " ")
                    .replace(Regex("\\s+"), " ")
                    .trim()
            }

            if (nombre.length >= 3) {
                val asig = Asignatura(
                    codigo = codigo,
                    nombre = nombre,
                    creditos = creditos,
                    tipologia = tipologia,
                    notaDefinitivaOficial = nota
                )
                porPeriodo.getOrPut(periodo) { mutableListOf() }.add(asig)
                total++
            }
        }

        return ResultadoImportacionSia(
            semestresDetectados = porPeriodo,
            totalMaterias = total
        )
    }

    fun redondearSia(valor: Double): Double {
        return round(valor * 10.0) / 10.0
    }

    fun normalizarA5(valor: Double, escala: EscalaNota): Double {
        return when (escala) {
            EscalaNota.ESCALA_5 -> valor.coerceIn(0.0, 5.0)
            EscalaNota.ESCALA_100 -> ((valor / 100.0) * 5.0).coerceIn(0.0, 5.0)
        }
    }

    fun obtenerIdsSubNotasDescartadas(rubro: CorteEvaluacion): Set<String> {
        val descartadas = mutableSetOf<String>()
        val activasConValor = mutableListOf<SubNota>()

        for (sub in rubro.subNotas) {
            if (sub.descartadaManual) {
                descartadas.add(sub.id)
            } else if (sub.valor != null) {
                activasConValor.add(sub)
            }
        }

        val nPeores = rubro.descartarPeores.coerceAtLeast(0)
        if (nPeores > 0 && activasConValor.size > 1) {
            val cantidadADescartar = nPeores.coerceAtMost(activasConValor.size - 1)
            val peores = activasConValor
                .sortedBy { it.valor ?: Double.MAX_VALUE }
                .take(cantidadADescartar)
            peores.forEach { descartadas.add(it.id) }
        }

        return descartadas
    }

    fun calcularPromedioCorteEscalaOriginal(rubro: CorteEvaluacion): Double? {
        val idsDescartadas = obtenerIdsSubNotasDescartadas(rubro)
        val validas = rubro.subNotas
            .filter { it.id !in idsDescartadas }
            .mapNotNull { it.valor }

        return if (validas.isNotEmpty()) {
            validas.average()
        } else {
            rubro.notaDirecta
        }
    }

    fun obtenerNotaCorteEn5(rubro: CorteEvaluacion, escala: EscalaNota): Double? {
        val raw = rubro.notaDirecta ?: calcularPromedioCorteEscalaOriginal(rubro) ?: return null
        return normalizarA5(raw, escala)
    }

    fun calcularPromedioRealAsignatura(asignatura: Asignatura): Double {
        if (asignatura.cortes.isEmpty()) {
            return asignatura.notaDefinitivaOficial ?: 0.0
        }
        var sumaPonderada = 0.0
        var sumaPesos = 0.0
        for (rubro in asignatura.cortes) {
            val nota5 = obtenerNotaCorteEn5(rubro, asignatura.escala)
            if (nota5 != null && rubro.porcentaje > 0.0) {
                sumaPonderada += nota5 * (rubro.porcentaje / 100.0)
                sumaPesos += (rubro.porcentaje / 100.0)
            }
        }
        return if (sumaPesos > 0.0) sumaPonderada else (asignatura.notaDefinitivaOficial ?: 0.0)
    }

    fun obtenerNotaSiaAsignatura(asignatura: Asignatura): Double {
        val base = asignatura.notaDefinitivaOficial ?: calcularPromedioRealAsignatura(asignatura)
        return redondearSia(base)
    }

    fun calcularNotaNecesariaParaObjetivo(
        asignatura: Asignatura,
        objetivo: Double = 3.0
    ): Pair<Double, Double>? {
        var acumulado = 0.0
        var porcentajePendiente = 0.0

        for (rubro in asignatura.cortes) {
            val nota5 = obtenerNotaCorteEn5(rubro, asignatura.escala)
            if (nota5 != null) {
                acumulado += nota5 * (rubro.porcentaje / 100.0)
            } else {
                porcentajePendiente += (rubro.porcentaje / 100.0)
            }
        }

        if (porcentajePendiente <= 0.0001) return null
        val faltante = (objetivo - acumulado) / porcentajePendiente
        return Pair(faltante, porcentajePendiente * 100.0)
    }

    fun calcularResumenSemestre(semestre: Semestre): ResumenSemestre {
        val validas = semestre.asignaturas.filter { it.creditos > 0 }
        if (validas.isEmpty()) {
            return ResumenSemestre(0.0, 0.0, 0.0, 0, 0)
        }

        val totalCreditos = validas.sumOf { it.creditos }
        val sumaSia = validas.sumOf { obtenerNotaSiaAsignatura(it) * it.creditos }
        val sumaReal = validas.sumOf { calcularPromedioRealAsignatura(it) * it.creditos }
        val aprobados = validas.filter { obtenerNotaSiaAsignatura(it) >= 3.0 }.sumOf { it.creditos }

        val pappiExacto = sumaSia / totalCreditos
        return ResumenSemestre(
            pappiSia = redondearSia(pappiExacto),
            pappiExacto = pappiExacto,
            promedioRealSemestre = sumaReal / totalCreditos,
            creditosInscritos = totalCreditos,
            creditosAprobados = aprobados
        )
    }

    fun calcularResumenCarrera(semestres: List<Semestre>): ResumenAcademico {
        val ordenados = semestres.sortedBy { it.ordenCronologico }
        val todasLasMaterias = ordenados.flatMap { sem ->
            sem.asignaturas.map { sem.ordenCronologico to it }
        }.filter { it.second.creditos > 0 }

        if (todasLasMaterias.isEmpty()) {
            return ResumenAcademico(0.0, 0.0, 0.0, 0.0, 0, 0, 0, 0.0, emptyMap())
        }

        val creditosPapa = todasLasMaterias.sumOf { it.second.creditos }
        val sumaPapa = todasLasMaterias.sumOf { obtenerNotaSiaAsignatura(it.second) * it.second.creditos }
        val papaExacto = if (creditosPapa > 0) sumaPapa / creditosPapa else 0.0

        val ultimasPorMateria = todasLasMaterias
            .groupBy { (_, asig) ->
                val codLimpio = asig.codigo.trim().uppercase()
                if (codLimpio.length >= 4 && codLimpio != "0000") {
                    codLimpio
                } else {
                    "${asig.nombre.trim().lowercase()}_${asig.id}"
                }
            }
            .mapValues { (_, lista) ->
                lista.maxBy { it.first }.second
            }
            .values

        val creditosPa = ultimasPorMateria.sumOf { it.creditos }
        val sumaPa = ultimasPorMateria.sumOf { obtenerNotaSiaAsignatura(it) * it.creditos }
        val paExacto = if (creditosPa > 0) sumaPa / creditosPa else 0.0

        val aprobadas = ultimasPorMateria.filter { obtenerNotaSiaAsignatura(it) >= 3.0 }
        val creditosAprobadosTotales = aprobadas.sumOf { it.creditos }
        val porTipologia = aprobadas
            .groupBy { it.tipologia }
            .mapValues { (_, lista) -> lista.sumOf { it.creditos } }

        val fundAprobados = (porTipologia[TipologiaAsignatura.FUNDAMENTACION] ?: 0).coerceAtMost(52)
        val discAprobados = (porTipologia[TipologiaAsignatura.DISCIPLINAR] ?: 0).coerceAtMost(60)
        val leAprobados = (porTipologia[TipologiaAsignatura.LIBRE_ELECCION] ?: 0).coerceAtMost(28)
        val creditosAvancePlan = fundAprobados + discAprobados + leAprobados
        val porcentajeAvancePlan = (creditosAvancePlan / 140.0) * 100.0

        return ResumenAcademico(
            papaSia = redondearSia(papaExacto),
            papaExacto = papaExacto,
            paSia = redondearSia(paExacto),
            paExacto = paExacto,
            creditosCursadosPapa = creditosPapa,
            creditosAprobadosTotales = creditosAprobadosTotales,
            creditosAvancePlan = creditosAvancePlan,
            porcentajeAvancePlan = porcentajeAvancePlan,
            creditosPorTipologia = porTipologia
        )
    }

    fun formatearNota(valor: Double, decimales: Int = 1): String {
        val factor = Math.pow(10.0, decimales.toDouble())
        val redondeado = round(valor * factor) / factor
        return String.format(Locale.US, "%.${decimales}f", redondeado)
    }

    fun obtenerCatalogoReforma2025(): List<MateriaCatalogoReforma> = listOf(
        MateriaCatalogoReforma("2015168", "Geometría Elemental", 4, TipologiaAsignatura.FUNDAMENTACION, "Matemáticas (Fund.)", true),
        MateriaCatalogoReforma("2015167", "Fundamentos de Matemáticas", 4, TipologiaAsignatura.FUNDAMENTACION, "Matemáticas (Fund.)", true),
        MateriaCatalogoReforma("2016377", "Cálculo Diferencial en una Variable", 4, TipologiaAsignatura.FUNDAMENTACION, "Matemáticas (Fund.)", true),
        MateriaCatalogoReforma("2015555", "Álgebra Lineal Básica", 4, TipologiaAsignatura.FUNDAMENTACION, "Matemáticas (Fund.)", true),
        MateriaCatalogoReforma("2015556", "Cálculo Integral en una Variable", 4, TipologiaAsignatura.FUNDAMENTACION, "Matemáticas (Fund.)", true, listOf("Cálculo Diferencial en una Variable")),
        MateriaCatalogoReforma("2025818", "Sistemas Numéricos", 4, TipologiaAsignatura.FUNDAMENTACION, "Matemáticas (Fund.)", true, listOf("Fundamentos de Matemáticas")),
        MateriaCatalogoReforma("2015162", "Cálculo Vectorial", 4, TipologiaAsignatura.FUNDAMENTACION, "Matemáticas (Fund.)", true, listOf("Cálculo Integral en una Variable", "Álgebra Lineal Básica")),
        MateriaCatalogoReforma("2016342", "Cálculo de Ecuaciones Diferenciales Ordinarias", 4, TipologiaAsignatura.FUNDAMENTACION, "Matemáticas (Fund.)", true, listOf("Cálculo Integral en una Variable", "Álgebra Lineal Básica")),
        MateriaCatalogoReforma("2025819", "Introducción a la Teoría de Conjuntos", 4, TipologiaAsignatura.FUNDAMENTACION, "Matemáticas (Fund.)", true, listOf("Sistemas Numéricos")),
        MateriaCatalogoReforma("2015703", "Introducción a las Ciencias de la Computación y a la Programación", 4, TipologiaAsignatura.FUNDAMENTACION, "Matemática Aplicada (Fund.)", true),
        MateriaCatalogoReforma("2015178", "Probabilidad", 4, TipologiaAsignatura.FUNDAMENTACION, "Matemática Aplicada (Fund.)", true, listOf("Cálculo Integral en una Variable")),

        MateriaCatalogoReforma("2015176", "Mecánica Newtoniana", 4, TipologiaAsignatura.FUNDAMENTACION, "Optativa Ciencias y Comp.", false, listOf("Cálculo Diferencial en una Variable")),
        MateriaCatalogoReforma("2015170", "Electricidad y Magnetismo", 3, TipologiaAsignatura.FUNDAMENTACION, "Optativa Ciencias y Comp.", false, listOf("Cálculo Vectorial")),
        MateriaCatalogoReforma("2026501", "Taller de Matemáticas y Ciencias", 3, TipologiaAsignatura.FUNDAMENTACION, "Optativa Ciencias y Comp.", false),
        MateriaCatalogoReforma("2026502", "Fundamentos de Física Experimental", 3, TipologiaAsignatura.FUNDAMENTACION, "Optativa Ciencias y Comp.", false),
        MateriaCatalogoReforma("2026503", "Fundamentos de Física Teórica", 3, TipologiaAsignatura.FUNDAMENTACION, "Optativa Ciencias y Comp.", false, listOf("Álgebra Lineal Básica")),
        MateriaCatalogoReforma("2026504", "Cadenas de Markov y Aplicaciones", 4, TipologiaAsignatura.FUNDAMENTACION, "Optativa Ciencias y Comp.", false, listOf("Probabilidad", "Cálculo Vectorial")),
        MateriaCatalogoReforma("2026505", "Teoría de la Información", 4, TipologiaAsignatura.FUNDAMENTACION, "Optativa Ciencias y Comp.", false, listOf("Probabilidad")),
        MateriaCatalogoReforma("2026506", "Álgebra Abstracta y Computacional", 4, TipologiaAsignatura.FUNDAMENTACION, "Optativa Ciencias y Comp.", false, listOf("Sistemas Numéricos")),
        MateriaCatalogoReforma("2015174", "Introducción a la Teoría de la Computación", 4, TipologiaAsignatura.FUNDAMENTACION, "Optativa Ciencias y Comp.", false, listOf("Sistemas Numéricos")),
        MateriaCatalogoReforma("2016379", "Estadística Descriptiva y Exploratoria", 4, TipologiaAsignatura.FUNDAMENTACION, "Optativa Ciencias y Comp.", false),
        MateriaCatalogoReforma("2026507", "Álgebra Matricial", 4, TipologiaAsignatura.FUNDAMENTACION, "Optativa Ciencias y Comp.", false, listOf("Álgebra Lineal Básica")),
        MateriaCatalogoReforma("2016380", "Inferencia Estadística", 4, TipologiaAsignatura.FUNDAMENTACION, "Optativa Ciencias y Comp.", false, listOf("Probabilidad")),
        MateriaCatalogoReforma("2016381", "Análisis de Regresión", 4, TipologiaAsignatura.FUNDAMENTACION, "Optativa Ciencias y Comp.", false, listOf("Inferencia Estadística")),

        MateriaCatalogoReforma("2015169", "Grupos y Anillos", 4, TipologiaAsignatura.DISCIPLINAR, "Álgebra y Lógica", true, listOf("Introducción a la Teoría de Conjuntos")),
        MateriaCatalogoReforma("2015175", "Lógica Matemática", 4, TipologiaAsignatura.DISCIPLINAR, "Álgebra y Lógica", true, listOf("Introducción a la Teoría de Conjuntos")),
        MateriaCatalogoReforma("2015156", "Álgebra Multilineal y Formas Canónicas", 4, TipologiaAsignatura.DISCIPLINAR, "Álgebra y Lógica", true, listOf("Grupos y Anillos")),
        MateriaCatalogoReforma("2015181", "Teoría de Cuerpos", 4, TipologiaAsignatura.DISCIPLINAR, "Álgebra y Lógica", true, listOf("Introducción a la Teoría de Conjuntos")),
        MateriaCatalogoReforma("2015172", "Introducción al Análisis Real", 4, TipologiaAsignatura.DISCIPLINAR, "Análisis y Topología", true, listOf("Cálculo Vectorial", "Introducción a la Teoría de Conjuntos")),
        MateriaCatalogoReforma("2015171", "Integración y Series", 4, TipologiaAsignatura.DISCIPLINAR, "Análisis y Topología", true, listOf("Introducción al Análisis Real")),
        MateriaCatalogoReforma("2015159", "Análisis Vectorial", 4, TipologiaAsignatura.DISCIPLINAR, "Análisis y Topología", true, listOf("Integración y Series", "Álgebra Multilineal y Formas Canónicas")),
        MateriaCatalogoReforma("2015185", "Variable Compleja", 4, TipologiaAsignatura.DISCIPLINAR, "Análisis y Topología", true, listOf("Introducción al Análisis Real")),
        MateriaCatalogoReforma("2015183", "Topología General", 4, TipologiaAsignatura.DISCIPLINAR, "Análisis y Topología", true, listOf("Introducción al Análisis Real")),
        MateriaCatalogoReforma("2015157", "Análisis Numérico I", 4, TipologiaAsignatura.DISCIPLINAR, "Matemática Aplicada (Disc.)", true, listOf("Introducción a las Ciencias de la Computación y a la Programación", "Introducción al Análisis Real")),
        MateriaCatalogoReforma("2015291", "Trabajo de Grado", 8, TipologiaAsignatura.DISCIPLINAR, "Trabajo de Grado", true, listOf("80% de créditos y Fundamentación completa")),

        MateriaCatalogoReforma("2015173", "Introducción a la Optimización", 4, TipologiaAsignatura.DISCIPLINAR, "Optativa Disciplinar", false, listOf("Introducción a las Ciencias de la Computación y a la Programación", "Cálculo Vectorial")),
        MateriaCatalogoReforma("2015177", "Modelos Matemáticos I", 4, TipologiaAsignatura.DISCIPLINAR, "Optativa Disciplinar", false, listOf("Análisis Numérico I")),
        MateriaCatalogoReforma("2027313", "Teoría de la Codificación", 4, TipologiaAsignatura.DISCIPLINAR, "Optativa Disciplinar", false, listOf("Probabilidad", "Cálculo Vectorial")),
        MateriaCatalogoReforma("2015182", "Teoría de Grafos", 4, TipologiaAsignatura.DISCIPLINAR, "Optativa Disciplinar", false, listOf("Introducción a la Teoría de Conjuntos")),
        MateriaCatalogoReforma("2015179", "Procesos Estocásticos", 4, TipologiaAsignatura.DISCIPLINAR, "Optativa Disciplinar", false, listOf("Introducción al Análisis Real")),
        MateriaCatalogoReforma("2015158", "Análisis Estocástico", 4, TipologiaAsignatura.DISCIPLINAR, "Optativa Disciplinar", false, listOf("Procesos Estocásticos")),
        MateriaCatalogoReforma("2015180", "Teoría de Conjuntos I", 4, TipologiaAsignatura.DISCIPLINAR, "Optativa Disciplinar", false, listOf("Lógica Matemática")),
        MateriaCatalogoReforma("2026601", "Teoría de Modelos I", 4, TipologiaAsignatura.DISCIPLINAR, "Optativa Disciplinar", false, listOf("Lógica Matemática")),
        MateriaCatalogoReforma("2026602", "Epistemología e Historia de la Matemática", 4, TipologiaAsignatura.DISCIPLINAR, "Optativa Disciplinar", false, listOf("Grupos y Anillos")),
        MateriaCatalogoReforma("2015160", "Anillos y Módulos", 4, TipologiaAsignatura.DISCIPLINAR, "Optativa Disciplinar", false, listOf("Grupos y Anillos")),
        MateriaCatalogoReforma("2026603", "Teoría de Números", 4, TipologiaAsignatura.DISCIPLINAR, "Optativa Disciplinar", false, listOf("Introducción a la Teoría de Conjuntos")),
        MateriaCatalogoReforma("2015165", "Ecuaciones Diferenciales Ordinarias", 4, TipologiaAsignatura.DISCIPLINAR, "Optativa Disciplinar", false, listOf("Integración y Series", "Cálculo de Ecuaciones Diferenciales Ordinarias")),
        MateriaCatalogoReforma("2019090", "Teoría de la Medida", 4, TipologiaAsignatura.DISCIPLINAR, "Optativa Disciplinar", false, listOf("Integración y Series")),
        MateriaCatalogoReforma("2015166", "Geometría Diferencial I", 4, TipologiaAsignatura.DISCIPLINAR, "Optativa Disciplinar", false, listOf("Análisis Vectorial")),
        MateriaCatalogoReforma("2026604", "Introducción al Análisis Combinatorio", 4, TipologiaAsignatura.DISCIPLINAR, "Optativa Disciplinar", false, listOf("Sistemas Numéricos")),
        MateriaCatalogoReforma("2019095", "Topología Algebraica", 4, TipologiaAsignatura.DISCIPLINAR, "Optativa Disciplinar", false, listOf("Topología General", "Grupos y Anillos"))
    )

    fun crearDatosInicialesExcel(): List<Semestre> {
        return listOf(
            Semestre(
                periodo = "2024-2",
                ordenCronologico = 1,
                esHipotetico = false,
                asignaturas = listOf(
                    Asignatura(
                        codigo = "1000001",
                        nombre = "Matemáticas Básicas",
                        creditos = 4,
                        tipologia = TipologiaAsignatura.NIVELACION,
                        notaDefinitivaOficial = 4.5,
                        cortes = listOf(
                            CorteEvaluacion(
                                nombre = "TQT",
                                porcentaje = 30.0,
                                notaDirecta = 5.0,
                                subNotas = listOf(
                                    SubNota(nombre = "Quiz 1", valor = 5.0),
                                    SubNota(nombre = "Taller 1", valor = 2.0),
                                    SubNota(nombre = "Tablero 1", valor = 3.6),
                                    SubNota(nombre = "Asistencia", valor = 5.0)
                                )
                            ),
                            CorteEvaluacion(nombre = "Parcial 1", porcentaje = 20.0, notaDirecta = 4.3),
                            CorteEvaluacion(nombre = "Parcial 2", porcentaje = 20.0, notaDirecta = 4.5),
                            CorteEvaluacion(nombre = "Examen final", porcentaje = 30.0, notaDirecta = 4.2)
                        )
                    ),
                    Asignatura(
                        codigo = "2015168",
                        nombre = "Geometría Elemental",
                        creditos = 4,
                        tipologia = TipologiaAsignatura.FUNDAMENTACION,
                        notaDefinitivaOficial = 3.6,
                        cortes = listOf(
                            CorteEvaluacion(
                                nombre = "TQT",
                                porcentaje = 25.0,
                                notaDirecta = 4.2,
                                subNotas = listOf(
                                    SubNota(nombre = "Quiz 1", valor = 5.0),
                                    SubNota(nombre = "Tarea 1", valor = 5.0),
                                    SubNota(nombre = "Tarea 2", valor = 5.0),
                                    SubNota(nombre = "Quiz 2", valor = 0.0),
                                    SubNota(nombre = "Quiz 3", valor = 1.0),
                                    SubNota(nombre = "Tarea 3", valor = 5.0),
                                    SubNota(nombre = "Quiz 4", valor = 1.0)
                                )
                            ),
                            CorteEvaluacion(nombre = "Parcial 1", porcentaje = 25.0, notaDirecta = 3.6),
                            CorteEvaluacion(nombre = "Parcial 2", porcentaje = 25.0, notaDirecta = 3.0),
                            CorteEvaluacion(nombre = "Parcial 3", porcentaje = 25.0, notaDirecta = 3.3)
                        )
                    ),
                    Asignatura(
                        codigo = "1000002",
                        nombre = "Lecto-Escritura",
                        creditos = 4,
                        tipologia = TipologiaAsignatura.NIVELACION,
                        notaDefinitivaOficial = 5.0,
                        cortes = listOf(
                            CorteEvaluacion(nombre = "Planeación ensayo", porcentaje = 10.0, notaDirecta = 5.0),
                            CorteEvaluacion(nombre = "Borrador ensayo", porcentaje = 30.0, notaDirecta = 5.0),
                            CorteEvaluacion(nombre = "Ensayo y presentación", porcentaje = 40.0, notaDirecta = 5.0),
                            CorteEvaluacion(nombre = "Asistencia y participación", porcentaje = 20.0, notaDirecta = 4.74)
                        )
                    )
                )
            ),
            Semestre(
                periodo = "2025-1",
                ordenCronologico = 2,
                esHipotetico = false,
                asignaturas = listOf(
                    Asignatura(
                        codigo = "2016377",
                        nombre = "Cálculo Diferencial en una Variable",
                        creditos = 4,
                        tipologia = TipologiaAsignatura.FUNDAMENTACION,
                        notaDefinitivaOficial = 3.4,
                        cortes = listOf(
                            CorteEvaluacion(
                                nombre = "TQT",
                                porcentaje = 25.0,
                                notaDirecta = 4.4,
                                subNotas = listOf(
                                    SubNota(nombre = "Quiz 1", valor = 5.0),
                                    SubNota(nombre = "Quiz 2", valor = 4.9),
                                    SubNota(nombre = "Quiz 3", valor = 3.0),
                                    SubNota(nombre = "Quiz 4", valor = 4.4),
                                    SubNota(nombre = "Quiz 5", valor = 4.7)
                                )
                            ),
                            CorteEvaluacion(nombre = "Parcial 1", porcentaje = 25.0, notaDirecta = 3.5),
                            CorteEvaluacion(nombre = "Parcial 2", porcentaje = 25.0, notaDirecta = 2.8),
                            CorteEvaluacion(nombre = "Parcial 3", porcentaje = 25.0, notaDirecta = 2.8)
                        )
                    ),
                    Asignatura(
                        codigo = "2015167",
                        nombre = "Fundamentos de Matemáticas",
                        creditos = 4,
                        tipologia = TipologiaAsignatura.FUNDAMENTACION,
                        notaDefinitivaOficial = 4.0,
                        cortes = listOf(
                            CorteEvaluacion(nombre = "TQT", porcentaje = 25.0, notaDirecta = 5.0),
                            CorteEvaluacion(nombre = "Parcial 1", porcentaje = 25.0, notaDirecta = 3.2),
                            CorteEvaluacion(nombre = "Parcial 2", porcentaje = 25.0, notaDirecta = 4.5),
                            CorteEvaluacion(nombre = "Parcial 3", porcentaje = 25.0, notaDirecta = 3.3)
                        )
                    )
                )
            ),
            Semestre(
                periodo = "2025-2",
                ordenCronologico = 3,
                esHipotetico = false,
                asignaturas = listOf(
                    Asignatura(
                        codigo = "2015555",
                        nombre = "Álgebra Lineal Básica",
                        creditos = 4,
                        tipologia = TipologiaAsignatura.FUNDAMENTACION,
                        notaDefinitivaOficial = 3.6,
                        cortes = listOf(
                            CorteEvaluacion(nombre = "Quices", porcentaje = 25.0, notaDirecta = 3.1),
                            CorteEvaluacion(nombre = "Parcial 1", porcentaje = 25.0, notaDirecta = 3.2),
                            CorteEvaluacion(nombre = "Parcial 2", porcentaje = 25.0, notaDirecta = 4.5),
                            CorteEvaluacion(nombre = "Parcial 3", porcentaje = 25.0, notaDirecta = 3.5)
                        )
                    ),
                    Asignatura(
                        codigo = "2015703",
                        nombre = "Programación y Métodos Numéricos",
                        creditos = 4,
                        tipologia = TipologiaAsignatura.FUNDAMENTACION,
                        escala = EscalaNota.ESCALA_100,
                        notaDefinitivaOficial = 4.5,
                        cortes = listOf(
                            CorteEvaluacion(nombre = "Quices", porcentaje = 50.0, notaDirecta = 89.6),
                            CorteEvaluacion(nombre = "Proyecto", porcentaje = 20.0, notaDirecta = 82.0),
                            CorteEvaluacion(nombre = "Tareas", porcentaje = 30.0, notaDirecta = 91.0)
                        )
                    ),
                    Asignatura(
                        codigo = "2025818",
                        nombre = "Sistemas Numéricos",
                        creditos = 4,
                        tipologia = TipologiaAsignatura.FUNDAMENTACION,
                        notaDefinitivaOficial = 3.8,
                        cortes = listOf(
                            CorteEvaluacion(nombre = "TQT", porcentaje = 10.0, notaDirecta = 5.0),
                            CorteEvaluacion(nombre = "Parcial 1", porcentaje = 30.0, notaDirecta = 5.0),
                            CorteEvaluacion(nombre = "Parcial 2", porcentaje = 30.0, notaDirecta = 5.0),
                            CorteEvaluacion(nombre = "Parcial 3", porcentaje = 30.0, notaDirecta = 1.0)
                        )
                    )
                )
            ),
            Semestre(
                periodo = "2026-2",
                ordenCronologico = 4,
                esHipotetico = false,
                asignaturas = listOf(
                    Asignatura(
                        codigo = "2016342",
                        nombre = "Cálculo de Ecuaciones Diferenciales Ordinarias",
                        creditos = 4,
                        tipologia = TipologiaAsignatura.FUNDAMENTACION,
                        notaDefinitivaOficial = null,
                        cortes = listOf(
                            CorteEvaluacion(nombre = "TQT", porcentaje = 25.0, notaDirecta = 4.5),
                            CorteEvaluacion(nombre = "Parcial 1", porcentaje = 25.0, notaDirecta = 3.1),
                            CorteEvaluacion(nombre = "Parcial 2", porcentaje = 25.0, notaDirecta = 0.0),
                            CorteEvaluacion(nombre = "Parcial 3", porcentaje = 25.0, notaDirecta = 4.2)
                        )
                    ),
                    Asignatura(
                        codigo = "2015162",
                        nombre = "Cálculo Vectorial",
                        creditos = 4,
                        tipologia = TipologiaAsignatura.FUNDAMENTACION,
                        notaDefinitivaOficial = null,
                        cortes = listOf(
                            CorteEvaluacion(
                                nombre = "TQT",
                                porcentaje = 25.0,
                                subNotas = listOf(
                                    SubNota(nombre = "Taller 1", valor = 4.2),
                                    SubNota(nombre = "Taller 2", valor = 4.3),
                                    SubNota(nombre = "Taller 3", valor = 4.8)
                                )
                            ),
                            CorteEvaluacion(nombre = "Parcial 1", porcentaje = 25.0, notaDirecta = 3.4),
                            CorteEvaluacion(nombre = "Parcial 2", porcentaje = 25.0, notaDirecta = null),
                            CorteEvaluacion(nombre = "Parcial 3", porcentaje = 25.0, notaDirecta = null)
                        )
                    ),
                    Asignatura(
                        codigo = "2015178",
                        nombre = "Probabilidad",
                        creditos = 4,
                        tipologia = TipologiaAsignatura.FUNDAMENTACION,
                        notaDefinitivaOficial = null,
                        cortes = listOf(
                            CorteEvaluacion(nombre = "Parcial 1", porcentaje = 20.0, notaDirecta = 2.3),
                            CorteEvaluacion(nombre = "Parcial 2", porcentaje = 60.0, notaDirecta = 4.2),
                            CorteEvaluacion(nombre = "Parcial 3", porcentaje = 20.0, notaDirecta = null)
                        )
                    )
                )
            )
        )
    }

    fun crearRequisitosMalla(): List<RequisitoCreditos> = listOf(
        RequisitoCreditos(TipologiaAsignatura.FUNDAMENTACION, obligatoriosRequeridos = 44, optativosRequeridos = 8),
        RequisitoCreditos(TipologiaAsignatura.DISCIPLINAR, obligatoriosRequeridos = 48, optativosRequeridos = 12),
        RequisitoCreditos(TipologiaAsignatura.LIBRE_ELECCION, obligatoriosRequeridos = 0, optativosRequeridos = 28),
        RequisitoCreditos(TipologiaAsignatura.NIVELACION, obligatoriosRequeridos = 20, optativosRequeridos = 0)
    )
}