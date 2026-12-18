package com.example.tabulanotae

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class LocalStorage(context: Context) {
    private val prefs = context.getSharedPreferences("tabula_notae_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun guardarSemestres(semestres: List<Semestre>) {
        prefs.edit().putString("semestres_data", gson.toJson(semestres)).apply()
    }

    fun cargarSemestres(): List<Semestre> {
        val json = prefs.getString("semestres_data", null)
        return if (json.isNullOrBlank()) {
            val iniciales = AcademicCalculator.crearDatosInicialesExcel()
            guardarSemestres(iniciales)
            iniciales
        } else {
            try {
                val type = object : TypeToken<List<Semestre>>() {}.type
                gson.fromJson(json, type) ?: AcademicCalculator.crearDatosInicialesExcel()
            } catch (e: Exception) {
                AcademicCalculator.crearDatosInicialesExcel()
            }
        }
    }

    fun guardarSemestresHipoteticos(semestres: List<Semestre>) {
        prefs.edit().putString("semestres_hipoteticos_data", gson.toJson(semestres)).apply()
    }

    fun cargarSemestresHipoteticos(): List<Semestre> {
        val json = prefs.getString("semestres_hipoteticos_data", null)
        return if (json.isNullOrBlank()) {
            val iniciales = crearPlanHipoteticoInicial()
            guardarSemestresHipoteticos(iniciales)
            iniciales
        } else {
            try {
                val type = object : TypeToken<List<Semestre>>() {}.type
                gson.fromJson(json, type) ?: crearPlanHipoteticoInicial()
            } catch (e: Exception) {
                crearPlanHipoteticoInicial()
            }
        }
    }

    private fun crearPlanHipoteticoInicial(): List<Semestre> {
        return listOf(
            Semestre(
                periodo = "2027-1 (Plan)",
                ordenCronologico = 101,
                esHipotetico = true,
                asignaturas = listOf(
                    Asignatura(
                        codigo = "2025819",
                        nombre = "Introducción a la Teoría de Conjuntos",
                        creditos = 4,
                        tipologia = TipologiaAsignatura.FUNDAMENTACION,
                        notaDefinitivaOficial = 4.0
                    ),
                    Asignatura(
                        codigo = "2015556",
                        nombre = "Cálculo Integral en una Variable",
                        creditos = 4,
                        tipologia = TipologiaAsignatura.FUNDAMENTACION,
                        notaDefinitivaOficial = 4.0
                    )
                )
            )
        )
    }

    fun guardarHorario(bloques: List<BloqueHorario>) {
        prefs.edit().putString("horario_data", gson.toJson(bloques)).apply()
    }

    fun cargarHorario(): List<BloqueHorario> {
        val json = prefs.getString("horario_data", null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<BloqueHorario>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun guardarEventosAcademicos(eventos: List<EventoAcademico>) {
        prefs.edit().putString("eventos_academicos_data", gson.toJson(eventos)).apply()
    }

    fun cargarEventosAcademicos(): List<EventoAcademico> {
        val json = prefs.getString("eventos_academicos_data", null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<EventoAcademico>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}