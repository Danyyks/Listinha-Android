package com.listinha.app.debug

import com.listinha.app.util.parseIngredients
import com.listinha.app.util.initMoney
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.listinha.app.R
import com.listinha.app.data.Item
import com.listinha.app.data.Recipe
import com.listinha.app.data.RecipeIngredient
import com.listinha.app.ui.screens.CookModeScreen
import com.listinha.app.ui.screens.ListScreen
import com.listinha.app.ui.screens.LoginScreen
import com.listinha.app.ui.screens.ProfileScreen
import com.listinha.app.ui.screens.RecipeDetailScreen
import com.listinha.app.ui.screens.RecipeFormScreen
import com.listinha.app.ui.screens.RecipesGridScreen
import com.listinha.app.ui.screens.TabBar
import com.listinha.app.ui.theme.Area
import com.listinha.app.ui.theme.AreaTheme
import com.listinha.app.ui.theme.ListinhaTheme
import java.io.ByteArrayOutputStream
import java.io.File

// ============================================================
//  PreviewActivity.kt  —  vitrine das telas com dados falsos
// ------------------------------------------------------------
//  Só existe na versão de desenvolvimento (pasta src/debug) e não
//  fala com o Firebase: serve para conferir o visual e testar sem
//  encostar em nenhuma conta real. Abra pelo adb:
//    adb shell am start -n com.danyks.listinha/com.listinha.app.debug.PreviewActivity \
//      --es tela lista --es tema claro
//  Telas: boasvindas, lista, vazia, compra, receitas, semreceitas,
//  detalhe, nova, escrita, cozinhar, perfil. Temas: claro, escuro.
//  Com --es dados en, os dados de exemplo vêm em inglês (prints en-US).
// ============================================================

class PreviewActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initMoney(applicationContext)
        enableEdgeToEdge()
        val tela = intent.getStringExtra("tela") ?: "lista"
        val escuro = intent.getStringExtra("tema") == "escuro"
        val en = intent.getStringExtra("dados") == "en"
        val foto = fotoDeExemplo()
        val fotosReais = fotosDosPrints()
        setContent {
            ListinhaTheme(darkTheme = escuro) { Vitrine(tela, foto, fotosReais, if (en) DADOS_EN else DADOS_PT) }
        }
    }

    // Fotos opcionais para os prints: JPEGs copiados para files/fotos com run-as.
    private fun fotosDosPrints(): Map<String, String> =
        (File(filesDir, "fotos").listFiles() ?: emptyArray()).associate {
            it.nameWithoutExtension to Base64.encodeToString(it.readBytes(), Base64.NO_WRAP)
        }

    // Reaproveita uma foto do app no mesmo formato em que as receitas guardam (base64).
    private fun fotoDeExemplo(): String {
        val bitmap = BitmapFactory.decodeResource(resources, R.drawable.empty_strawberry)
        val saida = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, saida)
        return Base64.encodeToString(saida.toByteArray(), Base64.NO_WRAP)
    }
}

// Textos de exemplo num idioma: a lista, as receitas e a receita escrita à mão.
private class Dados(
    val pessoa: String,
    val email: String,
    val itens: List<Item>,
    val receitas: (Map<String, String>) -> List<Recipe>,
    val escrita: Recipe,
)

private fun receita(id: String, nome: String, foto: String, minutos: Int, base: Recipe) =
    base.copy(id = id, name = nome, photo = foto, minutes = minutos)

// ---------- Português ----------
private val baseCarbonaraPt = Recipe(
    servings = 2,
    ingredients = listOf(
        RecipeIngredient("Espaguete", "mercearia", "200 g"),
        RecipeIngredient("Bacon em cubos", "carnes", "100 g"),
        RecipeIngredient("Gemas", "laticinios", "3 unidades"),
        RecipeIngredient("Parmesão ralado", "laticinios", "50 g"),
        RecipeIngredient("Pimenta-do-reino", "mercearia", "a gosto"),
    ),
    steps = listOf(
        "Cozinhe o espaguete em água fervente com sal por 10 minutos.",
        "Doure o bacon na frigideira até ficar crocante.",
        "Misture as gemas com o parmesão e junte à massa fora do fogo.",
    ),
)

// Demais receitas da grade: só nome, foto e tempo aparecem; 4 ingredientes = "4 itens".
private val baseGradePt = baseCarbonaraPt.copy(servings = 4, ingredients = baseCarbonaraPt.ingredients.take(4))

private val DADOS_PT = Dados(
    pessoa = "Ana Souza",
    email = "ana@exemplo.com",
    itens = listOf(
        Item("1", "Espaguete", "mercearia", 12.90, 1.0),
        Item("2", "Bacon em cubos", "carnes", 18.50, 1.0, bought = true),
        Item("3", "Ovos caipira", "laticinios", 16.0, 2.0),
        Item("4", "Parmesão ralado", "laticinios", 14.90, 1.0),
        Item("5", "Morango", "frutas", 9.90, 2.0, bought = true),
    ),
    // A carbonara abre o detalhe e o modo cozinhar.
    receitas = { f ->
        listOf(
            receita("carbonara", "Carbonara", f["carbonara"].orEmpty(), 25, baseCarbonaraPt),
            receita("sorvete", "Sorvete de 2 ingredientes", f["sorvete"].orEmpty(), 10, baseGradePt),
            receita("donuts", "Donut de air fryer", f["donuts"].orEmpty(), 25, baseGradePt),
            receita("pastel", "Pastel de air fryer", f["pastel"].orEmpty(), 20, baseGradePt),
            receita("lasanha", "Lasanha de frigideira", f["lasanha"].orEmpty(), 30, baseGradePt),
            receita("cookies", "Cookie de frigideira", f["cookies"].orEmpty(), 20, baseGradePt),
        )
    },
    // Receita nova sendo escrita à mão (print "um ingrediente por linha"): sem id, abre como "Nova receita".
    escrita = Recipe(
        name = "Pastel de air fryer",
        servings = 4,
        minutes = 20,
        ingredients = parseIngredients(
            "1 pacote de massa de pastel\n300 g de carne moída\n1 cebola picada\n" +
                "200 g de muçarela ralada\nAzeite para pincelar",
        ),
        steps = listOf(
            "Refogue a carne com a cebola.",
            "Recheie a massa e feche com um garfo.",
            "Pincele azeite e asse a 200 °C por 12 minutos.",
        ),
    ),
)

// ---------- English ----------
private val baseCarbonaraEn = Recipe(
    servings = 2,
    ingredients = listOf(
        RecipeIngredient("Spaghetti", "mercearia", "200 g"),
        RecipeIngredient("Diced bacon", "carnes", "100 g"),
        RecipeIngredient("Egg yolks", "laticinios", "3"),
        RecipeIngredient("Grated parmesan", "laticinios", "50 g"),
        RecipeIngredient("Black pepper", "mercearia", "to taste"),
    ),
    steps = listOf(
        "Cook the spaghetti in salted boiling water for 10 minutes.",
        "Fry the bacon in a skillet until crispy.",
        "Mix the yolks with the parmesan and stir into the pasta off the heat.",
    ),
)

private val baseGradeEn = baseCarbonaraEn.copy(servings = 4, ingredients = baseCarbonaraEn.ingredients.take(4))

private val DADOS_EN = Dados(
    pessoa = "Emma Carter",
    email = "emma@example.com",
    itens = listOf(
        Item("1", "Spaghetti", "mercearia", 12.90, 1.0),
        Item("2", "Diced bacon", "carnes", 18.50, 1.0, bought = true),
        Item("3", "Free-range eggs", "laticinios", 16.0, 2.0),
        Item("4", "Grated parmesan", "laticinios", 14.90, 1.0),
        Item("5", "Strawberries", "frutas", 9.90, 2.0, bought = true),
    ),
    receitas = { f ->
        listOf(
            receita("carbonara", "Carbonara", f["carbonara"].orEmpty(), 25, baseCarbonaraEn),
            receita("sorvete", "2-ingredient ice cream", f["sorvete"].orEmpty(), 10, baseGradeEn),
            receita("donuts", "Air fryer donuts", f["donuts"].orEmpty(), 25, baseGradeEn),
            receita("pastel", "Air fryer empanadas", f["pastel"].orEmpty(), 20, baseGradeEn),
            receita("lasanha", "Skillet lasagna", f["lasanha"].orEmpty(), 30, baseGradeEn),
            receita("cookies", "Skillet cookie", f["cookies"].orEmpty(), 20, baseGradeEn),
        )
    },
    escrita = Recipe(
        name = "Air fryer empanadas",
        servings = 4,
        minutes = 20,
        ingredients = parseIngredients(
            "1 pack of empanada dough\n300 g ground beef\n1 onion, chopped\n" +
                "200 g shredded mozzarella\nOlive oil for brushing",
        ),
        steps = listOf(
            "Brown the beef with the onion.",
            "Fill the dough and seal the edges with a fork.",
            "Brush with olive oil and air fry at 400 °F for 12 minutes.",
        ),
    ),
)

@Composable
private fun Vitrine(tela: String, foto: String, fotosReais: Map<String, String>, dados: Dados) {
    var itens by remember { mutableStateOf(if (tela == "vazia") emptyList() else dados.itens) }
    var compra by remember { mutableStateOf(tela == "compra") }
    val receitas = remember {
        // Sem fotos copiadas para o aparelho, todas usam a foto de exemplo do app.
        dados.receitas(fotosReais.ifEmpty { mapOf("carbonara" to foto, "pastel" to foto, "sorvete" to foto) })
    }

    when (tela) {
        "boasvindas" -> LoginScreen(isLoading = false, errorMessage = null, onSignIn = {})
        "detalhe" -> RecipeDetailScreen(receitas[0], {}, {}, {}, {}, {})
        "nova" -> AreaTheme(Area.NOVA_RECEITA) { RecipeFormScreen(null, {}, {}) }
        "escrita" -> AreaTheme(Area.NOVA_RECEITA) { RecipeFormScreen(null, {}, {}, draft = dados.escrita) }
        "cozinhar" -> CookModeScreen(receitas[0].name, receitas[0].ingredients, receitas[0].steps, {})
        else -> Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                when (tela) {
                    "receitas" -> AreaTheme(Area.RECEITAS) { RecipesGridScreen(receitas, {}, {}, {}) }
                    "semreceitas" -> AreaTheme(Area.RECEITAS) { RecipesGridScreen(emptyList(), {}, {}, {}) }
                    "perfil" -> ProfileScreen(dados.pessoa, dados.email, null, 12, 150.0, "auto", {}, {}, {}, {})
                    else -> ListScreen(
                        userName = dados.pessoa,
                        items = itens,
                        priceHistory = emptyMap(),
                        budget = 150.0,
                        shoppingMode = compra,
                        onShoppingModeChange = { compra = it },
                        onAddItem = { _, _, _, _ -> },
                        onToggle = { alvo -> itens = itens.map { if (it.id == alvo.id) it.copy(bought = !it.bought) else it } },
                        onDelete = { alvo -> itens = itens - alvo },
                        onEditItem = { _, _, _, _, _ -> },
                        onSetBudget = {},
                        onClearBought = {},
                        onClearAll = {},
                        onOpenRecipes = {},
                    )
                }
            }
            val area = when (tela) {
                "receitas", "semreceitas" -> Area.RECEITAS
                "perfil" -> Area.PERFIL
                else -> if (compra && itens.isNotEmpty()) Area.MERCADO else Area.LISTA
            }
            val aba = when (tela) {
                "receitas", "semreceitas" -> 1
                "perfil" -> 2
                else -> 0
            }
            AreaTheme(area) { TabBar(aba) {} }
        }
    }
}
