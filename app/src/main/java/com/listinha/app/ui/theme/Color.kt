package com.listinha.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// ============================================================
//  Color.kt  —  os SABORES do Listinha (Estilo Dany, paleta 3.0)
// ------------------------------------------------------------
//  Paleta pastel retrô, com cara de embalagem antiga. Cada área
//  do app tem uma DUPLA de contraste: um fundo pastel chapado e
//  uma tinta funda para o título, com nome de comida:
//    Lista         gema e ameixa      (amarelo com roxo)
//    Mercado       pistache e abóbora (verde com laranja queimado)
//    Receitas      anil e tomate      (azul com vermelho)
//    Nova receita  pêssego e marinho
//    Perfil        goiaba e petróleo  (também na tela de entrada)
//    Cozinhar      cacau e damasco    (sempre escuro)
//  No tema escuro a dupla se inverte: o fundo fica profundo e o
//  pastel vira o título. Por cima dos sabores fica o "papel de
//  pão" da notinha, o mesmo em todas as áreas.
// ============================================================

/** As áreas do app; cada uma usa um sabor. */
enum class Area { LISTA, MERCADO, RECEITAS, NOVA_RECEITA, PERFIL, COZINHAR }

/**
 * Um sabor: as cores de uma área.
 *
 * @property bg fundo chapado da tela
 * @property title título e botões sobre o fundo
 * @property titleOnPaper cor de destaque quando o elemento fica sobre o papel
 * @property secondary texto de apoio sobre o fundo
 * @property text texto de leitura sobre o fundo
 * @property on texto e ícone sobre um botão da cor [title]
 * @property soft tom suave para chips e superfícies leves
 */
@Immutable
data class Flavor(
    val bg: Color,
    val title: Color,
    val titleOnPaper: Color,
    val secondary: Color,
    val text: Color,
    val on: Color,
    val soft: Color,
)

/** O papel da notinha e as cores neutras que acompanham todas as áreas. */
@Immutable
data class Paper(
    val paper: Color,
    val ink: Color,
    val muted: Color,
    val line: Color,
    val field: Color,
    val shadow: Color,
    val brand: Color,
    val danger: Color,
    val onDanger: Color,
    val ok: Color,
    val bad: Color,
)

// Cores fixas da marca, iguais em qualquer tema (ícone, tela de entrada, avisos).
val Ameixa = Color(0xFF4A2C6E)        // a tinta da marca: ícone, números e destaques
val AmeixaFunda = Color(0xFF2A1A40)   // título da entrada, sobre o céu da foto
val Gema = Color(0xFFF6E2A6)          // o amarelo da marca (avatar, migalhas do ícone)
val Goiaba = Color(0xFFF4CBC6)        // fundo da entrada e do perfil
val Petroleo = Color(0xFF1D4B4F)      // a marca "Listinha" sobre a goiaba
val GoiabaApoio = Color(0xFF6B3F3F)   // texto de apoio sobre a goiaba
val PapelDePao = Color(0xFFFBF3E0)    // o papel da notinha no tema claro
val TostText = Color(0xFFF1E6D6)      // texto dos avisos (snackbar)
val TostBg = Color(0xFF231B1A)        // fundo dos avisos: cacau

private fun c(hex: Long) = Color(hex or 0xFF000000)

val LightPaper = Paper(
    paper = c(0xFBF3E0), ink = c(0x2E2430), muted = c(0x6C6070), line = c(0xE4D5B8), field = c(0xF1E6CC),
    shadow = Color(0x294A2C1E), brand = c(0x4A2C6E), danger = c(0xA8322A), onDanger = c(0xFBF3E0),
    ok = c(0x3C6A2E), bad = c(0xA8322A),
)

val DarkPaper = Paper(
    paper = c(0x2C2530), ink = c(0xF2E9DA), muted = c(0xBFB3C2), line = c(0x4A3F4F), field = c(0x382F3D),
    shadow = Color(0x73000000), brand = c(0xF6E2A6), danger = c(0xF0B3AA), onDanger = c(0x2A0D0A),
    ok = c(0xB5DCA2), bad = c(0xF5B0A6),
)

// Ordem de cada sabor: fundo, título, título no papel, apoio, texto, sobre o botão, suave.
private val LightFlavors = mapOf(
    Area.LISTA to Flavor(c(0xF6E2A6), c(0x4A2C6E), c(0x4A2C6E), c(0x5C4A2A), c(0x33204F), c(0xFBF3E0), c(0xFAEDC4)),
    Area.MERCADO to Flavor(c(0xD9E6B8), c(0x8F3A12), c(0x8F3A12), c(0x4A5A33), c(0x3B2A14), c(0xFBF3E0), c(0xEAF1D5)),
    Area.RECEITAS to Flavor(c(0xCADCEC), c(0xB0302A), c(0xB0302A), c(0x3E5670), c(0x1E2F45), c(0xFBF3E0), c(0xE2ECF5)),
    Area.NOVA_RECEITA to Flavor(c(0xF6D5BC), c(0x1F3A5F), c(0x1F3A5F), c(0x6A4A35), c(0x1F3A5F), c(0xFBF3E0), c(0xFBE6D6)),
    Area.PERFIL to Flavor(c(0xF4CBC6), c(0x1D4B4F), c(0x1D4B4F), c(0x6B3F3F), c(0x2A3B3C), c(0xFBF3E0), c(0xF9E0DC)),
    Area.COZINHAR to Flavor(c(0x231B1A), c(0xF2B98A), c(0xF2B98A), c(0xCDBFAE), c(0xF1E6D6), c(0x231B1A), c(0x3C302C)),
)

private val DarkFlavors = mapOf(
    Area.LISTA to Flavor(c(0x251A36), c(0xF6E2A6), c(0xF6E2A6), c(0xCDBFDD), c(0xFBF0D2), c(0x251A36), c(0x382A4F)),
    Area.MERCADO to Flavor(c(0x2B1B0E), c(0xD9E6B8), c(0xD9E6B8), c(0xD2C2A8), c(0xEEF3DD), c(0x2B1B0E), c(0x42301E)),
    Area.RECEITAS to Flavor(c(0x321518), c(0xCADCEC), c(0xCADCEC), c(0xE0BDBA), c(0xF6E6E4), c(0x321518), c(0x4A2327)),
    Area.NOVA_RECEITA to Flavor(c(0x142238), c(0xF6D5BC), c(0xF6D5BC), c(0xB4C1D4), c(0xF3E9DF), c(0x142238), c(0x213453)),
    Area.PERFIL to Flavor(c(0x123033), c(0xF4CBC6), c(0xF4CBC6), c(0xB5CFCC), c(0xEEE6DF), c(0x123033), c(0x1E4549)),
    Area.COZINHAR to Flavor(c(0x231B1A), c(0xF2B98A), c(0xF2B98A), c(0xCDBFAE), c(0xF1E6D6), c(0x231B1A), c(0x3C302C)),
)

/** Devolve o sabor de uma área no tema pedido. */
fun flavorOf(area: Area, dark: Boolean): Flavor =
    (if (dark) DarkFlavors else LightFlavors).getValue(area)
