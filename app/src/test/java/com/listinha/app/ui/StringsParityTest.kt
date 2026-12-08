package com.listinha.app.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

// ============================================================
//  StringsParityTest  —  inglês e português andam juntos
// ------------------------------------------------------------
//  Toda chave de texto precisa existir nos DOIS arquivos
//  (values/ = inglês, values-pt/ = português) e com os mesmos
//  marcadores (%s, %1$d...). Assim nenhuma tela fica pela metade
//  em um dos idiomas.
// ============================================================

class StringsParityTest {
    private val res = listOf(File("src/main/res"), File("app/src/main/res")).first { it.exists() }

    // Lê "nome -> texto" de <string> e de cada <item> dos <plurals>.
    private fun ler(pasta: String): Map<String, String> {
        val xml = File(res, "$pasta/strings.xml").readText()
        val mapa = mutableMapOf<String, String>()
        Regex("""<string name="(\w+)"(?![^>]*translatable="false")[^>]*>(.*?)</string>""", RegexOption.DOT_MATCHES_ALL)
            .findAll(xml).forEach { mapa[it.groupValues[1]] = it.groupValues[2] }
        Regex("""<plurals name="(\w+)">(.*?)</plurals>""", RegexOption.DOT_MATCHES_ALL).findAll(xml).forEach { p ->
            // "one" e "other" existem nas duas línguas; o português ainda tem "many" (milhões).
            Regex("""<item quantity="(one|other)">(.*?)</item>""").findAll(p.groupValues[2]).forEach {
                mapa["${p.groupValues[1]}#${it.groupValues[1]}"] = it.groupValues[2]
            }
        }
        return mapa
    }

    private val ingles = ler("values")
    private val portugues = ler("values-pt")

    @Test fun `as duas linguas tem as mesmas chaves`() {
        assertTrue("faltam no português: ${ingles.keys - portugues.keys}", (ingles.keys - portugues.keys).isEmpty())
        assertTrue("faltam no inglês: ${portugues.keys - ingles.keys}", (portugues.keys - ingles.keys).isEmpty())
    }

    @Test fun `os marcadores batem nas duas linguas`() {
        val marcador = Regex("""%(\d+\$)?[sd]""")
        for ((chave, en) in ingles) {
            val pt = portugues[chave] ?: continue
            assertEquals("marcadores de $chave", marcador.findAll(en).map { it.value }.toSet(), marcador.findAll(pt).map { it.value }.toSet())
        }
    }

    @Test fun `titulos com italico fecham o asterisco`() {
        for ((chave, texto) in ingles + portugues.mapKeys { it.key + " (pt)" }) {
            assertEquals("asteriscos em $chave", 0, texto.count { it == '*' } % 2)
        }
    }
}
