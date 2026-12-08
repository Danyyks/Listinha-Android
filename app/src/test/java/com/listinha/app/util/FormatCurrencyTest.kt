package com.listinha.app.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class FormatCurrencyTest {
    // O Java usa espaço rígido (U+00A0) depois do "R$"; normaliza para comparar.
    private fun f(v: Double) = formatCurrency(v).replace('\u00A0', ' ')

    @Test fun `deve formatar zero em reais`() = assertEquals("R$ 0,00", f(0.0))
    @Test fun `deve usar virgula nos centavos`() = assertEquals("R$ 12,50", f(12.5))
    @Test fun `deve usar ponto nos milhares`() = assertEquals("R$ 1.234,56", f(1234.56))
    @Test fun `deve arredondar fracao de centavo`() = assertEquals("R$ 0,11", f(0.105 + 0.0049))
    @Test fun `deve formatar valor negativo`() = assertEquals("-R$ 5,00", f(-5.0))
    @Test fun `deve formatar milhoes sem perder digitos`() = assertEquals("R$ 1.000.000,00", f(1_000_000.0))
    @Test fun `soma de centavos de ponto flutuante nao vaza para a tela`() = assertEquals("R$ 0,30", f(0.1 + 0.2))

    // Outros países: a moeda e a pontuação seguem o país do celular.
    private val eua = Locale("en", "US")
    private val portugal = Locale("pt", "PT")
    private val reinoUnido = Locale("en", "GB")

    @Test fun `nos EUA usa dolar e ponto nos centavos`() = assertEquals("$12.50", formatCurrency(12.5, eua))
    @Test fun `no Reino Unido usa libra`() = assertEquals("£1,234.56", formatCurrency(1234.56, reinoUnido))
    @Test fun `em Portugal usa euro`() = assertEquals("12,50 €", formatCurrency(12.5, portugal).replace(' ', ' '))
    // Celular em inglês com chip do Brasil: continua em reais.
    @Test fun `ingles com chip do Brasil mostra reais`() =
        assertEquals(true, formatCurrency(12.5, Locale("en", "BR")).contains("R$"))
    @Test fun `simbolo da moeda do pais`() {
        assertEquals("$", currencySymbol(eua))
        assertEquals("£", currencySymbol(reinoUnido))
    }
    @Test fun `valor redondo sai sem centavos`() {
        assertEquals("$150", formatCurrencyShort(150.0, eua))
        assertEquals("$150.50", formatCurrencyShort(150.5, eua))
    }

    // Leitura do preço digitado: vírgula ou ponto, com ou sem milhar.
    @Test fun `le preco com virgula`() = assertEquals(12.5, parseMoney("12,50")!!, 1e-9)
    @Test fun `le preco com ponto`() = assertEquals(12.5, parseMoney("12.50")!!, 1e-9)
    @Test fun `le milhar brasileiro`() = assertEquals(1234.56, parseMoney("1.234,56")!!, 1e-9)
    @Test fun `le milhar americano`() = assertEquals(1234.56, parseMoney("1,234.56")!!, 1e-9)
    @Test fun `ignora simbolo e espacos`() = assertEquals(9.9, parseMoney("R$ 9,90")!!, 1e-9)
    @Test fun `texto sem numero devolve null`() = assertEquals(null, parseMoney("abc"))
    @Test fun `preco no campo sem casas inuteis`() {
        assertEquals("15", moneyToInput(15.0))
        assertEquals("12.5", moneyToInput(12.5))
    }
}
