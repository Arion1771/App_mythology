package com.example.app_mythology.background

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import com.example.app_mythology.R

/**
 * Charge le fond depuis `assets/background/<asset>.png` (ou `.jpg`), comme
 * PrimaryButtons.kt charge les boutons depuis `assets/button/` et
 * AchievementsFragment charge les succès depuis `assets/achievements/`.
 * Tant que le fichier n'est pas déposé, se rabat sur bg_theme_default (halo
 * discret proche de l'ancien fond uni), à la manière du blason générique de
 * secours des succès.
 */
object BackgroundAssets {

    fun load(context: Context, theme: BackgroundTheme): Drawable? {
        val fromAsset = loadAsset(context, "${theme.asset}.png")
            ?: loadAsset(context, "${theme.asset}.jpg")
        return fromAsset ?: ContextCompat.getDrawable(context, R.drawable.bg_theme_default)
    }

    /**
     * Fond numéroté `assets/background/background_<n>.jpg` (ou `.png`), ou null
     * si le fichier n'est pas encore déposé (l'appelant se rabat alors sur le
     * fond du thème choisi).
     */
    fun loadNumbered(context: Context, number: Int): Drawable? =
        loadAsset(context, "background_$number.jpg")
            ?: loadAsset(context, "background_$number.png")

    private fun loadAsset(context: Context, fileName: String): Drawable? = try {
        context.assets.open("background/$fileName").use {
            Drawable.createFromStream(it, fileName)
        }
    } catch (e: Exception) {
        null
    }
}
