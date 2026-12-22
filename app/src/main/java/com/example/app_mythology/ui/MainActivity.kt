package com.example.app_mythology.ui

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import com.example.app_mythology.R
import com.example.app_mythology.achievements.Achievement
import com.example.app_mythology.achievements.AchievementManager
import com.example.app_mythology.background.BackgroundAssets
import com.example.app_mythology.background.BackgroundThemeManager
import java.util.LinkedList

class MainActivity : AppCompatActivity() {

    private val bannerQueue = LinkedList<Achievement>()
    private var bannerShowing = false
    private val bannerHandler = Handler(Looper.getMainLooper())

    /**
     * Écrans qui gèrent eux-mêmes le coin supérieur gauche, sans décalage du
     * contenu : menus à trois boutons principaux centrés (coin libre) et
     * listes de consultation (champ de recherche aligné à droite du bouton),
     * écrans dont le bouton d'aide « ? » doit rester sur la même ligne que le
     * bouton retour, et écran des succès (titre à droite du bouton).
     */
    private val selfInsetDestinations = setOf(
        R.id.browseChoiceFragment,
        R.id.quizChoiceFragment,
        R.id.qcmDomainChoiceFragment,
        R.id.classicDomainChoiceFragment,
        R.id.quizPlaceChoiceFragment,
        R.id.duelModeChoiceFragment,
        R.id.duelPlaceChoiceFragment,
        R.id.duelPlayerCountFragment,
        R.id.achievementsFragment,
        R.id.entityListFragment,
        R.id.artifactListFragment,
        R.id.placeListFragment,
    )

    /**
     * Numéro du fond `assets/background/background_<n>.jpg` de chaque écran.
     * 1 : écrans dont les boutons (principaux ou de 200 dp) tiennent dans la
     * dalle centrale. 2 à 7 : un fond par famille d'écrans dont la disposition
     * ne tient pas dans la dalle. Tant qu'un fichier n'est pas déposé, l'écran
     * garde le fond du thème choisi.
     */
    private val backgroundNumbers: Map<Int, Int> = buildMap {
        listOf(
            R.id.homeFragment, R.id.browseChoiceFragment, R.id.quizChoiceFragment,
            R.id.qcmDomainChoiceFragment, R.id.classicDomainChoiceFragment,
            R.id.quizPlaceChoiceFragment, R.id.duelModeChoiceFragment,
            R.id.duelPlaceChoiceFragment,
        ).forEach { put(it, 1) }
        // Listes de consultation (recherche + filtre + liste).
        listOf(R.id.entityListFragment, R.id.artifactListFragment, R.id.placeListFragment)
            .forEach { put(it, 2) }
        // Fiches détail.
        listOf(R.id.entityDetailFragment, R.id.placeDetailFragment, R.id.artifactDetailFragment)
            .forEach { put(it, 3) }
        // Succès.
        put(R.id.achievementsFragment, 4)
        // Questions (QCM et Classique, quiz et duel).
        listOf(
            R.id.quizEntityQcmFragment, R.id.quizArtifactQcmFragment, R.id.quizEntityFragment,
            R.id.quizArtifactFragment, R.id.duelQuestionClassicFragment, R.id.duelQuestionQcmFragment,
        ).forEach { put(it, 5) }
        // Jeux de lieux et de liste en cours (grille/liste + champ de saisie).
        listOf(
            R.id.quizYggdrasilFragment, R.id.quizRiversFragment, R.id.quizUnderworldFragment,
            R.id.duelPlaceFragment, R.id.quizListFragment,
        ).forEach { put(it, 6) }
        // Choix à boutons classiques de 200 dp (difficulté, joueurs, questions,
        // annonce) : tiennent dans la dalle, donc même fond que les menus.
        listOf(
            R.id.duelPlayerCountFragment, R.id.duelPoolChoiceFragment, R.id.duelAnnounceFragment,
            R.id.duelDifficultyChoiceFragment, R.id.quizEntityQcmChoiceFragment,
            R.id.quizArtifactQcmChoiceFragment, R.id.quizEntityChoiceFragment,
            R.id.quizArtifactChoiceFragment,
        ).forEach { put(it, 1) }
        // Pages de lecture à défilement (résultats, noms, aides, thèmes Liste).
        listOf(
            R.id.duelPlayerNamesFragment, R.id.duelRecapFragment, R.id.quizEntityQcmResultFragment,
            R.id.quizArtifactQcmResultFragment, R.id.quizEntityResultFragment,
            R.id.quizArtifactResultFragment, R.id.duelResultFragment, R.id.duelHelpFragment,
            R.id.quizHelpFragment, R.id.quizListChoiceFragment,
        ).forEach { put(it, 7) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Fond appliqué ici pour tous les écrans (les fragments restent
        // transparents) : le thème choisi, sauf sur les écrans à trois boutons
        // principaux qui reçoivent la dalle de pierre.
        val mainRoot = findViewById<View>(R.id.main_root)
        val selectedBackground = BackgroundAssets.load(this, BackgroundThemeManager.getSelected())
        val numberedBackgrounds = HashMap<Int, android.graphics.drawable.Drawable?>()
        mainRoot.background = selectedBackground

        // Bouton retour (plus d'ActionBar depuis V4.3.1) : passe par le
        // dispatcher système pour respecter les retours personnalisés des
        // fragments, et reste masqué sur l'accueil. Sur les menus à trois
        // boutons principaux il se superpose au coin vide (les boutons restent
        // au même pixel que sur l'accueil), sur les listes il partage la ligne
        // du champ de recherche ; ailleurs, le contenu est décalé sous le
        // bouton pour ne pas masquer les titres.
        val backButton = findViewById<View>(R.id.btn_back)
        backButton.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        val navHostView = findViewById<View>(R.id.nav_host_fragment)
        val backInset = (72 * resources.displayMetrics.density).toInt()
        val navHost = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navHost.navController.addOnDestinationChangedListener { _, destination, _ ->
            val isHome = destination.id == R.id.homeFragment
            val number = backgroundNumbers[destination.id]
            val wantedBackground = if (number == null) selectedBackground
            else numberedBackgrounds.getOrPut(number) {
                BackgroundAssets.loadNumbered(this, number) ?: selectedBackground
            }
            if (mainRoot.background !== wantedBackground) mainRoot.background = wantedBackground
            backButton.visibility = if (isHome) View.GONE else View.VISIBLE
            val inset = if (isHome || destination.id in selfInsetDestinations) 0 else backInset
            navHostView.setPadding(0, inset, 0, 0)
        }

        AchievementManager.bannerListener = { achievement -> enqueueBanner(achievement) }
    }

    override fun onDestroy() {
        AchievementManager.bannerListener = null
        bannerHandler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    /** File d'attente : si plusieurs succès se débloquent d'un coup, les bandeaux s'enchaînent. */
    private fun enqueueBanner(achievement: Achievement) {
        bannerQueue.add(achievement)
        if (!bannerShowing) showNextBanner()
    }

    private fun showNextBanner() {
        val next = bannerQueue.poll()
        if (next == null) {
            bannerShowing = false
            return
        }
        bannerShowing = true
        val banner = findViewById<View>(R.id.layout_achievement_banner)
        banner.findViewById<TextView>(R.id.tv_achievement_banner_text).text =
            "Succès débloqué : ${next.name}"
        banner.visibility = View.VISIBLE
        bannerHandler.postDelayed({
            banner.visibility = View.GONE
            showNextBanner()
        }, 3000)
    }
}
