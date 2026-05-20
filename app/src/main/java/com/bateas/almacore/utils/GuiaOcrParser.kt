package com.bateas.almacore.utils

data class GuiaOcrResult(
    val ruc: String?,
    val numeroCompleto: String?
)

object GuiaOcrParser {

    fun parsear(textoOcr: String): GuiaOcrResult {
        val texto = textoOcr
            .uppercase()
            .replace("N°", "N ")
            .replace("Nº", "N ")
            .replace("NO.", "N ")
            .replace("NRO.", "N ")
            .replace("NRO", "N ")
            .replace("SERIE", " ")
            .replace("NUMERO", " ")
            .replace("NÚMERO", " ")

        val ruc = extraerRuc(texto)
        val numeroCompleto = extraerNumeroDocumento(texto)

        return GuiaOcrResult(
            ruc = ruc,
            numeroCompleto = numeroCompleto
        )
    }

    private fun extraerRuc(texto: String): String? {
        val regexRuc = Regex("""\b(10|20)\d{9}\b""")
        return regexRuc.find(texto)?.value
    }

    private fun extraerNumeroDocumento(texto: String): String? {
        val patrones = listOf(
            Regex("""\b([A-Z]{1,3}\d{1,3})\s*[- ]\s*(\d{1,10})\b"""),
            Regex("""\b([FTBEG]\d{3})\s*[- ]\s*(\d{1,10})\b"""),
            Regex("""\b(TR\d{2}|FR\d{2})\s*[- ]\s*(\d{1,10})\b""")
        )

        for (regex in patrones) {
            val match = regex.find(texto)

            if (match != null) {
                val serie = match.groupValues[1]
                val numero = match.groupValues[2].padStart(8, '0')
                return "$serie-$numero"
            }
        }

        return null
    }
}