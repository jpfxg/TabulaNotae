package com.example.tabulanotae

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

object ColombiaHolidays {

    /**
     * Calcula el domingo de Pascua para un año dado (algoritmo de Meeus/Jones/Butcher).
     */
    private fun calcularDomingoPascua(year: Int): LocalDate {
        val a = year % 19
        val b = year / 100
        val c = year % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val i = c / 4
        val k = c % 4
        val l = (32 + 2 * e + 2 * i - h - k) % 7
        val m = (a + 11 * h + 22 * l) / 451
        val month = (h + l - 7 * m + 114) / 31
        val day = ((h + l - 7 * m + 114) % 31) + 1
        return LocalDate.of(year, month, day)
    }

    /**
     * Traslada una fecha al siguiente lunes si no cae en lunes (Ley Emiliani).
     */
    private fun trasladarALunes(fecha: LocalDate): LocalDate {
        return if (fecha.dayOfWeek == DayOfWeek.MONDAY) fecha
        else fecha.with(TemporalAdjusters.next(DayOfWeek.MONDAY))
    }

    /**
     * Devuelve un mapa de LocalDate -> Nombre del festivo oficial en Colombia para el año dado.
     */
    fun obtenerFestivosColombia(year: Int): Map<LocalDate, String> {
        val pascua = calcularDomingoPascua(year)
        val festivos = mutableMapOf<LocalDate, String>()

        // Festivos fijos
        festivos[LocalDate.of(year, 1, 1)] = "Año Nuevo"
        festivos[LocalDate.of(year, 5, 1)] = "Día del Trabajo"
        festivos[LocalDate.of(year, 7, 20)] = "Día de la Independencia"
        festivos[LocalDate.of(year, 8, 7)] = "Batalla de Boyacá"
        festivos[LocalDate.of(year, 12, 8)] = "Inmaculada Concepción"
        festivos[LocalDate.of(year, 12, 25)] = "Navidad"

        // Semana Santa (relativos a Pascua)
        festivos[pascua.minusDays(3)] = "Jueves Santo"
        festivos[pascua.minusDays(2)] = "Viernes Santo"

        // Festivos trasladables al lunes (Ley Emiliani)
        festivos[trasladarALunes(LocalDate.of(year, 1, 6))] = "Reyes Magos"
        festivos[trasladarALunes(LocalDate.of(year, 3, 19))] = "San José"
        festivos[trasladarALunes(pascua.plusDays(43))] = "Ascensión del Señor"
        festivos[trasladarALunes(pascua.plusDays(64))] = "Corpus Christi"
        festivos[trasladarALunes(pascua.plusDays(71))] = "Sagrado Corazón"
        festivos[trasladarALunes(LocalDate.of(year, 6, 29))] = "San Pedro y San Pablo"
        festivos[trasladarALunes(LocalDate.of(year, 8, 15))] = "Asunción de la Virgen"
        festivos[trasladarALunes(LocalDate.of(year, 10, 12))] = "Día de la Raza"
        festivos[trasladarALunes(LocalDate.of(year, 11, 1))] = "Todos los Santos"
        festivos[trasladarALunes(LocalDate.of(year, 11, 11))] = "Independencia de Cartagena"

        return festivos
    }

    fun nombreFestivo(fecha: LocalDate): String? {
        return obtenerFestivosColombia(fecha.year)[fecha]
    }
}