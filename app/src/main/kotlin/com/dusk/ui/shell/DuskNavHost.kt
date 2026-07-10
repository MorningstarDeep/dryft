package com.dusk.ui.shell

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.dusk.debug.DebugLedgerScreen
import com.dusk.debug.DebugViewModel
import com.dusk.ui.gallery.DesignGalleryScreen
import com.dusk.ui.merchants.MerchantsScaffold
import com.dusk.ui.profile.ProfileScreen
import com.dusk.ui.story.StoryScaffold
import com.dusk.ui.today.TodayScaffold

/** The app's destinations. Top-level ones show the glass bottom nav + avatar. */
object Route {
    const val TODAY = "today"
    const val MERCHANTS = "merchants"
    const val STORY = "story"
    const val PROFILE = "profile"
    const val YESTERDAY = "yesterday"
    const val DEBUG = "debug"
    const val GALLERY = "gallery"
    const val GALLERY_DETAIL = "gallery_detail"
    val topLevel = setOf(TODAY, MERCHANTS, STORY)
}

/** App-wide accessibility / frugality toggles, hoisted at the shell root and flipped in Profile/Gallery. */
class ShellPrefs {
    var reduceMotion by mutableStateOf(false)
    var reduceTransparency by mutableStateOf(false)
    var staticAccent by mutableStateOf(false)

    /** A full-screen moment (the statement story) is up → the shell hides the bottom nav. */
    var immersive by mutableStateOf(false)

    /** Dev-only: preview tonight's seal ritual + night statement without consuming the real 11 PM seal. */
    var previewSeal by mutableStateOf(false)
}

/** Tab switch that preserves each tab's back stack + scroll state. */
fun NavHostController.navigateTab(route: String) = navigate(route) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun DuskNavHost(
    nav: NavHostController,
    sharedScope: SharedTransitionScope,
    prefs: ShellPrefs,
    modifier: Modifier = Modifier,
) {
    NavHost(nav, startDestination = Route.TODAY, modifier = modifier) {
        composable(Route.TODAY) {
            TodayScaffold(
                prefs = prefs,
                onOpenProfile = { nav.navigate(Route.PROFILE) },
                onOpenYesterday = { nav.navigate(Route.YESTERDAY) },
            )
        }
        composable(Route.YESTERDAY) {
            com.dusk.ui.today.YesterdayScaffold(
                onOpenProfile = { nav.navigate(Route.PROFILE) },
                onBack = { nav.popBackStack() },
            )
        }
        composable(Route.MERCHANTS) { MerchantsScaffold() }
        composable(Route.STORY) { StoryScaffold() }
        composable(Route.PROFILE) {
            ProfileScreen(
                prefs = prefs,
                onOpenDebug = { nav.navigate(Route.DEBUG) },
                onOpenGallery = { nav.navigate(Route.GALLERY) },
                onBack = { nav.popBackStack() },
            )
        }
        composable(Route.DEBUG) {
            val vm = hiltViewModel<DebugViewModel>()
            // Re-check Usage Access + self-heal on each resume (e.g. returning from Settings).
            androidx.lifecycle.compose.LifecycleResumeEffect(Unit) {
                vm.refresh()
                onPauseOrDispose { }
            }
            DebugLedgerScreen(vm)
        }
        composable(Route.GALLERY) {
            DesignGalleryScreen(
                animatedScope = this,
                sharedScope = sharedScope,
                prefs = prefs,
                onBack = { nav.popBackStack() },
                onOpenDetail = { nav.navigate(Route.GALLERY_DETAIL) },
            )
        }
        composable(Route.GALLERY_DETAIL) {
            com.dusk.ui.gallery.GalleryDetailScreen(
                animatedScope = this,
                sharedScope = sharedScope,
                onBack = { nav.popBackStack() },
            )
        }
    }
}
