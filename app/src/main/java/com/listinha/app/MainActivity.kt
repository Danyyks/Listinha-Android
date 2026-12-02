package com.listinha.app

import android.animation.ValueAnimator
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.SystemClock
import android.provider.Settings
import android.view.View
import android.view.ViewAnimationUtils
import android.view.animation.PathInterpolator
import android.widget.Toast
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreenViewProvider
import kotlin.math.hypot
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.listinha.app.auth.AuthViewModel
import com.listinha.app.ui.screens.HomeScreen
import com.listinha.app.ui.screens.LoginScreen
import com.listinha.app.ui.theme.ListinhaTheme

// ============================================================
//  MainActivity.kt  —  o ponto de entrada do app
// ------------------------------------------------------------
//  Decide o TEMA (claro/escuro/automático) e qual tela mostrar:
//    - ninguém logado  -> tela de Login
//    - alguém logado   -> HomeScreen (Lista + Receitas + Perfil)
//  Também recebe texto do "Compartilhar" de outros apps (uma
//  receita do Instagram, de um site...) e manda para Receitas.
// ============================================================

class MainActivity : ComponentActivity() {

    // Texto que chegou pelo "Compartilhar" de outro app (null = nenhum).
    private var sharedText by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        // Mostra a tela de abertura (splash) antes de tudo. Precisa vir
        // ANTES do super.onCreate para o Android exibi-la corretamente.
        installSplashScreen().setOnExitAnimationListener(::animarSaidaDaAbertura)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Só na 1ª abertura: ao girar a tela o Android recria a Activity com o
        // MESMO intent, e não queremos abrir a receita compartilhada de novo.
        if (savedInstanceState == null) readSharedText(intent)

        setContent {
            // Tema escolhido pelo usuário. Fica AQUI em cima para valer no app
            // inteiro. Começa em "auto" e é sincronizado com o perfil ao logar.
            var themeMode by rememberSaveable { mutableStateOf("auto") }

            // Converte a escolha em "está escuro?":
            //  light -> claro | dark -> escuro | auto -> segue o sistema do celular
            val darkTheme = when (themeMode) {
                "light" -> false
                "dark" -> true
                else -> isSystemInDarkTheme()
            }

            // Ícones da barra de status (hora, bateria) seguem o tema DO APP, e
            // não o do celular: com o celular claro e o app em "Escuro", eles
            // ficavam escuros sobre fundo escuro (quase invisíveis).
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                )
                onDispose { }
            }

            ListinhaTheme(darkTheme = darkTheme) {
                val authViewModel: AuthViewModel = viewModel()
                val context = LocalContext.current
                val webClientId = stringResource(R.string.default_web_client_id)

                val user = authViewModel.currentUser

                if (user == null) {
                    LoginScreen(
                        isLoading = authViewModel.isLoading,
                        errorMessage = authViewModel.errorMessage,
                        onSignIn = { authViewModel.signInWithGoogle(context, webClientId) },
                    )
                } else {
                    // Logado, a tela de login não aparece: o erro de excluir a conta vira aviso aqui.
                    LaunchedEffect(authViewModel.errorMessage) {
                        authViewModel.errorMessage?.let { erro ->
                            Toast.makeText(context, erro, Toast.LENGTH_LONG).show()
                            authViewModel.clearError()
                        }
                    }
                    HomeScreen(
                        userId = user.uid,
                        userName = user.displayName,
                        userEmail = user.email,
                        photoUrl = user.photoUrl?.toString(),
                        themeMode = themeMode,
                        onThemeModeChange = { themeMode = it },
                        onSignOut = { authViewModel.signOut(context) },
                        onDeleteAccount = { authViewModel.deleteAccount(context, webClientId) },
                        sharedText = sharedText,
                        onSharedTextConsumed = { sharedText = null },
                    )
                }
            }
        }
    }

    /**
     * A saída da abertura ("Escreve e morde"): espera o ícone animado terminar
     * (ele acaba exatamente no ícone do app), e então o ícone cresce e some
     * enquanto a Lista se abre num círculo a partir do centro. Fora do círculo
     * aparece o fundo ameixa da janela. Com as animações desligadas no celular
     * (acessibilidade), a abertura só sai, sem movimento.
     */
    private fun animarSaidaDaAbertura(abertura: SplashScreenViewProvider) {
        if (!ValueAnimator.areAnimatorsEnabled()) {
            abertura.remove()
            return
        }
        // No Android 12+ o ícone animado pode ainda estar tocando quando o app fica
        // pronto: esperamos o fim dele. Do 8 ao 11 o ícone é parado e a espera é zero.
        // A duração informada não conta a escala de animação do sistema (opções do
        // desenvolvedor): multiplicamos por ela para a saída não cortar a mordida.
        val escala = Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        val fimDoIcone = abertura.iconAnimationStartMillis + (abertura.iconAnimationDurationMillis * escala).toLong()
        val espera = (fimDoIcone - SystemClock.uptimeMillis()).coerceIn(0L, (1000 * escala).toLong()) + PAUSA_NA_LOGO_MS
        val conteudo = findViewById<View>(android.R.id.content)

        abertura.view.postDelayed({
            // O ícone cresce até 1,35 e some (220 ms).
            abertura.iconView.animate()
                .scaleX(1.35f).scaleY(1.35f).alpha(0f)
                .setDuration(220)
                .setInterpolator(PathInterpolator(0.5f, 0f, 0.75f, 0f))
                .start()

            // 30 ms depois, a Lista se abre num círculo do centro até as bordas (260 ms).
            abertura.view.postDelayed({
                val raio = hypot(conteudo.width.toFloat(), conteudo.height.toFloat()) / 2f
                val circulo = ViewAnimationUtils.createCircularReveal(
                    conteudo, conteudo.width / 2, conteudo.height / 2, 0f, raio,
                ).apply {
                    duration = 260
                    interpolator = PathInterpolator(0.6f, 0f, 0.2f, 1f)
                    doOnEnd { abertura.remove() }
                }
                circulo.start()
                // Sem o fundo da abertura, o círculo mostra a Lista por baixo.
                abertura.view.setBackgroundColor(Color.TRANSPARENT)
            }, 30)
        }, espera)
    }

    // App já aberto e chegou outro compartilhamento.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        readSharedText(intent)
    }

    // Lê o texto compartilhado. Muitos sites mandam o TÍTULO da página no
    // "assunto" e só o link no texto — juntamos os dois (o título vira o
    // nome da receita).
    private fun readSharedText(intent: Intent?) {
        if (intent?.action != Intent.ACTION_SEND) return
        if (intent.type?.startsWith("text/") != true) return
        val text = intent.getStringExtra(Intent.EXTRA_TEXT)?.trim().orEmpty()
        val subject = intent.getStringExtra(Intent.EXTRA_SUBJECT)?.trim().orEmpty()
        val full = if (subject.isNotEmpty() && !text.contains(subject)) "$subject\n$text" else text
        if (full.isNotBlank()) sharedText = full
    }

    private companion object {
        // A logo fica parada um instante, já certinha, antes de a abertura sair.
        const val PAUSA_NA_LOGO_MS = 40L
    }
}
