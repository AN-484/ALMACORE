package com.bateas.almacore.utils

data class GuiaQrResult(
    val ruc: String?,
    val serie: String?,
    val numero: String?,
    val numeroCompleto: String?
)

object GuiaQrParser {

    fun parsear(textoQr: String): GuiaQrResult {
        val texto = textoQr.trim().uppercase()

        val ruc = extraerRuc(texto)
        val serie = extraerSerie(texto)
        val numero = extraerNumero(texto, serie)

        val numeroCompleto =
            if (!serie.isNullOrBlank() && !numero.isNullOrBlank()) {
                "$serie-$numero"
            } else {
                null
            }

        return GuiaQrResult(
            ruc = ruc,
            serie = serie,
            numero = numero,
            numeroCompleto = numeroCompleto
        )
    }

    private fun extraerRuc(texto: String): String? {
        val regexRuc = Regex("""\b(10|20)\d{9}\b""")
        return regexRuc.find(texto)?.value
    }

    private fun extraerSerie(texto: String): String? {
        val regexSerie = Regex("""\b[A-Z]{1,3}\d{1,3}\b""")

        val candidatos = regexSerie.findAll(texto)
            .map { it.value }
            .filter { serie ->
                serie.matches(Regex("""[A-Z]{1,3}\d{1,3}"""))
            }
            .toList()

        return candidatos.firstOrNull { serie ->
            serie.startsWith("F") ||
                    serie.startsWith("B") ||
                    serie.startsWith("T") ||
                    serie.startsWith("E") ||
                    serie.startsWith("G") ||
                    serie.startsWith("FR") ||
                    serie.startsWith("TR")
        } ?: candidatos.firstOrNull()
    }

    private fun extraerNumero(texto: String, serie: String?): String? {
        if (!serie.isNullOrBlank()) {
            val patronConSerie = Regex("""$serie\s*[-|]?\s*(\d{1,10})""")
            val match = patronConSerie.find(texto)

            if (match != null) {
                return match.groupValues.getOrNull(1)
                    ?.padStart(8, '0')
            }
        }

        val partes = texto.split("|", ";", ",", " ", "\n", "\t")
            .map { it.trim() }
            .filter { it.isNotBlank() }

        val numeros = partes.filter { it.matches(Regex("""\d{1,10}""")) }

        return numeros.lastOrNull()?.padStart(8, '0')
    }
}