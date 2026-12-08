package com.listinha.app.util

import android.app.LocaleManager
import android.content.Context
import android.content.res.Resources
import android.os.Build
import android.telephony.TelephonyManager
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

// ============================================================
//  FormatCurrency.kt  —  dinheiro na moeda do país do celular
// ------------------------------------------------------------
//  No Brasil: 12.5 -> "R$ 12,50". Nos EUA: "$12.50". Em Portugal:
//  "12,50 €". O PAÍS vem do chip do celular (ou, sem chip, da
//  região do aparelho) e NUNCA do idioma escolhido no app: quem está
//  no Brasil com o app em inglês continua vendo reais.
// ============================================================

// Locale = "conjunto de regras" de um país (moeda, vírgula ou ponto).
// Até o initMoney rodar (e nos testes), vale o Brasil.
private val BRASIL = Locale("pt", "BR")

@Volatile
private var moneyLocale: Locale = BRASIL

/**
 * Descobre o país e a língua do APARELHO. Chamado uma vez na abertura
 * (MainActivity), antes de qualquer tela mostrar preço.
 */
fun initMoney(context: Context) {
    // Idioma e região do sistema, ignorando o idioma escolhido só para o Listinha.
    val sistema: Locale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        context.getSystemService(LocaleManager::class.java).systemLocales[0]
    } else {
        Resources.getSystem().configuration.locales[0]
    }
    // País: o do chip primeiro (o de casa, mesmo viajando), depois o da rede, depois a região.
    val tel = context.getSystemService(TelephonyManager::class.java)
    val pais = listOf(tel?.simCountryIso, tel?.networkCountryIso, sistema.country)
        .firstOrNull { it != null && it.length == 2 }
        ?.uppercase(Locale.ROOT)
    moneyLocale = try {
        Locale(sistema.language, pais ?: "BR").also { Currency.getInstance(it) }
    } catch (e: IllegalArgumentException) {
        BRASIL // país sem moeda conhecida
    }
}

/** Formata um valor na moeda do país, ex.: "R$ 12,50" ou "$12.50". */
fun formatCurrency(value: Double, locale: Locale = moneyLocale): String =
    NumberFormat.getCurrencyInstance(locale).format(value)

/** Igual a [formatCurrency], mas sem os centavos quando o valor é redondo ("R$ 150"). */
fun formatCurrencyShort(value: Double, locale: Locale = moneyLocale): String {
    val fmt = NumberFormat.getCurrencyInstance(locale)
    if (value % 1.0 == 0.0) {
        fmt.minimumFractionDigits = 0
        fmt.maximumFractionDigits = 0
    }
    return fmt.format(value)
}

/** Símbolo da moeda para os campos de preço ("R$", "$", "£", "€"). */
fun currencySymbol(locale: Locale = moneyLocale): String =
    Currency.getInstance(locale).getSymbol(locale)

/** Exemplo de valor vazio no formato do país ("0,00" ou "0.00"). */
fun zeroMoneyHint(locale: Locale = moneyLocale): String =
    NumberFormat.getNumberInstance(locale).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }.format(0)

/**
 * Lê um preço digitado, aceitando vírgula ou ponto: "12,50", "12.50",
 * "1.234,56" e "1,234.56" viram números. Texto inválido devolve null.
 */
fun parseMoney(text: String): Double? {
    val t = text.filter { it.isDigit() || it == ',' || it == '.' }
    if (t.isEmpty()) return null
    val ultimaVirgula = t.lastIndexOf(',')
    val ultimoPonto = t.lastIndexOf('.')
    // O separador que aparece por último é o dos centavos; o outro é de milhar.
    val normal = when {
        ultimaVirgula >= 0 && ultimoPonto >= 0 ->
            if (ultimaVirgula > ultimoPonto) t.replace(".", "").replace(',', '.')
            else t.replace(",", "")
        ultimaVirgula >= 0 -> t.replace(',', '.')
        else -> t
    }
    return normal.toDoubleOrNull()
}

/** O preço como texto para preencher um campo ("15.0" vira "15"; "12.5" fica "12.5"). */
fun moneyToInput(value: Double): String =
    if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
