package com.listinha.app.util

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import java.util.Locale

// ============================================================
//  AppLanguage.kt  —  o idioma do app (Auto, Português, English)
// ------------------------------------------------------------
//  "Auto" segue o idioma do celular. Escolher um idioma vale só
//  para o Listinha:
//   • Android 13+: o próprio sistema guarda a escolha (ela também
//     aparece em Configurações > Apps > Listinha > Idioma);
//   • Android 8 a 12: guardamos a escolha e a MainActivity aplica
//     no attachBaseContext.
// ============================================================

object AppLanguage {
    /** Segue o idioma do celular. */
    const val AUTO = ""
    const val PORTUGUESE = "pt"
    const val ENGLISH = "en"

    private const val PREFS = "app_language"
    private const val KEY = "tag"

    /** O idioma escolhido agora: [AUTO], [PORTUGUESE] ou [ENGLISH]. */
    fun current(context: Context): String {
        val tag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager::class.java).applicationLocales.toLanguageTags()
        } else {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, AUTO) ?: AUTO
        }
        return when {
            tag.startsWith(PORTUGUESE) -> PORTUGUESE
            tag.startsWith(ENGLISH) -> ENGLISH
            else -> AUTO
        }
    }

    /** Troca o idioma e redesenha a tela já no idioma novo. */
    fun set(activity: Activity, tag: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // O sistema guarda e recria a tela sozinho.
            activity.getSystemService(LocaleManager::class.java).applicationLocales =
                if (tag == AUTO) LocaleList.getEmptyLocaleList() else LocaleList.forLanguageTags(tag)
        } else {
            activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, tag).apply()
            activity.recreate()
        }
    }

    /**
     * Android 8 a 12: devolve um contexto com o idioma escolhido, para a
     * MainActivity usar no attachBaseContext. No 13+ não faz nada (o sistema cuida).
     */
    fun wrap(base: Context): Context {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return base
        val tag = base.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, AUTO) ?: AUTO
        if (tag == AUTO) return base
        val config = Configuration(base.resources.configuration)
        config.setLocale(Locale.forLanguageTag(tag))
        return base.createConfigurationContext(config)
    }
}
