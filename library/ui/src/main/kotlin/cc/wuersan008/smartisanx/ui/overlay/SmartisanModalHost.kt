package cc.wuersan008.smartisanx.ui.overlay

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalContext
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonSkippableComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput

/**
 * Where [SmartisanModal] draws when a [SmartisanModalHost] is present: inside the
 * host's own window instead of a new dialog window. Opening a dialog window costs a
 * frame or more on every open (window creation and composition by the system); a
 * layer in the existing window does not. Null (the default): a dialog window.
 */
val LocalSmartisanModalHost = staticCompositionLocalOf<SmartisanModalHostState?> { null }

/** The modals shown by a [SmartisanModalHost], last on top. */
@Stable
class SmartisanModalHostState {
    internal val entries = mutableStateListOf<Entry>()

    /** Dims of closed modals, fading out as a removed dialog window's dim does. */
    internal val fading = mutableStateListOf<Fade>()

    internal class Fade(val dimAmount: Float, val from: Float)

    /** Whether a modal is showing (the app routes Back to [dismissTop] then). */
    val hasModal: Boolean get() = entries.isNotEmpty()

    /** Back on the top modal: its dismiss request, as a dialog window's Back. */
    fun dismissTop() {
        entries.lastOrNull()?.onDismissRequest?.invoke()
    }

    internal class Entry {
        var bottom by mutableStateOf(false)
        var dimAmount by mutableStateOf(0.54f)
        var onDismissRequest by mutableStateOf<() -> Unit>({})
        var locals by mutableStateOf<CompositionLocalContext?>(null)
        var modifier by mutableStateOf<Modifier>(Modifier)
        var content by mutableStateOf<@Composable ColumnScope.() -> Unit>({})

        /**
         * Bumped on every recomposition of the caller: its content lambda keeps its
         * identity while what it captured (its own enter/exit progress) changes, so the
         * layer reads this to draw it again with the new values.
         */
        var version by mutableIntStateOf(0)

        /** The window's enter animation: the whole layer fades in. */
        val shown = Animatable(0f)
    }
}

/**
 * Hosts [SmartisanModal]s over [content] in this window: each as a full-window
 * layer with the dialog window's dim ([SmartisanModal]'s dimAmount, black, over
 * everything the window draws), its placement (bottom: full width on the bottom
 * edge, under the navigation bar, below the status bar; centred: clear of the
 * system bars), a tap outside the content asking to dismiss. Back is the app's to
 * route to [SmartisanModalHostState.dismissTop] (the library has no activity).
 * [layerModifier] goes on each modal's content, where a dialog window's own would be (the app's focus and accessibility
 * handling for a modal in its window); none by default.
 */
@Composable
fun SmartisanModalHost(state: SmartisanModalHostState, layerModifier: Modifier = Modifier, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalSmartisanModalHost provides state) {
        Box(Modifier.fillMaxSize()) {
            content()
            for (entry in state.entries) key(entry) { Layer(entry, entry === state.entries.last(), layerModifier) }
            for (fade in state.fading) key(fade) { FadingDim(state, fade) }
        }
    }
}

@Composable
private fun Layer(entry: SmartisanModalHostState.Entry, top: Boolean, layerModifier: Modifier) {
    val locals = entry.locals ?: return
    entry.version // the caller recomposed: draw its content again
    LaunchedEffect(entry) { entry.shown.animateTo(1f, tween(WindowEnterMillis, easing = LinearEasing)) }
    // Everything a fitted dialog window hides from its content.
    val fitted = WindowInsets.systemBars.union(WindowInsets.displayCutout).union(WindowInsets.ime)
    CompositionLocalProvider(locals) {
        Box(Modifier.fillMaxSize().graphicsLayer { alpha = entry.shown.value }) {
            // The window's FLAG_DIM_BEHIND (only the top dialog window's is drawn: one dim under
            // it, over the windows below); a tap on it is a tap outside the dialog.
            Box(
                Modifier
                    .fillMaxSize()
                    .then(if (top && entry.dimAmount > 0f) Modifier.background(Color.Black.copy(alpha = entry.dimAmount)) else Modifier)
                    .pointerInput(entry) { detectTapGestures { entry.onDismissRequest() } },
            )
            Column(
                // Touches on the content stay there (a dialog window takes them all).
                entry.modifier
                    .align(if (entry.bottom) Alignment.BottomCenter else Alignment.Center)
                    // A centred dialog window is laid out clear of the system bars (and a cutout) and its content
                    // sees no insets at all (it fits them): padded by them, then all consumed.
                    .then(
                        if (entry.bottom) Modifier.statusBarsPadding()
                        else Modifier.windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout)).consumeWindowInsets(fitted),
                    )
                    .fillMaxWidth()
                    .pointerInput(Unit) { awaitEachGesture { awaitFirstDown(requireUnconsumed = false) } }
                    .then(layerModifier),
                horizontalAlignment = Alignment.CenterHorizontally,
                content = entry.content,
            )
        }
    }
}

/**
 * A dialog window's own animations, as measured on Android 16 (the platform's, on top of
 * the modal's): the window fades in linearly over about 110 ms; when it is removed (after
 * the modal's exit) its dim fades out linearly over about 85 ms.
 */
private const val WindowEnterMillis = 110
private const val WindowExitMillis = 85

/** A closed modal's dim fading out; it takes no touches, as a window on its way out. */
@Composable
private fun FadingDim(state: SmartisanModalHostState, fade: SmartisanModalHostState.Fade) {
    val alpha = remember(fade) { Animatable(fade.from) }
    LaunchedEffect(fade) {
        alpha.animateTo(0f, tween(WindowExitMillis, easing = LinearEasing))
        state.fading.remove(fade)
    }
    Box(Modifier.fillMaxSize().graphicsLayer { this.alpha = alpha.value }.background(Color.Black.copy(alpha = fade.dimAmount)))
}

/** [SmartisanModal] in [host]: registers itself while composed, updated on every recomposition. */
@NonSkippableComposable
@Composable
internal fun HostedModal(
    host: SmartisanModalHostState,
    locals: CompositionLocalContext,
    onDismissRequest: () -> Unit,
    modifier: Modifier,
    bottom: Boolean,
    dimAmount: Float,
    content: @Composable ColumnScope.() -> Unit,
) {
    val entry = remember { SmartisanModalHostState.Entry() }
    entry.bottom = bottom
    entry.dimAmount = dimAmount
    entry.onDismissRequest = onDismissRequest
    entry.locals = locals
    entry.modifier = modifier
    entry.content = content
    // Written without being read here, or this would recompose itself forever.
    Snapshot.withoutReadObservation { entry.version++ }
    DisposableEffect(host, entry) {
        host.entries.add(entry)
        onDispose {
            host.entries.remove(entry)
            // The window manager keeps one dim and moves it under the next dimming window: no fade
            // while a modal left below dims as much (two dims together flashed darker), only the rest.
            val below = host.entries.lastOrNull()?.dimAmount ?: 0f
            if (entry.dimAmount > below) {
                // Over the dim below, a fade from `from` composes to the closed modal's own dim at first.
                val from = (1f - (1f - entry.dimAmount * entry.shown.value) / (1f - below)) / entry.dimAmount
                host.fading.add(SmartisanModalHostState.Fade(entry.dimAmount, from.coerceIn(0f, 1f)))
            }
        }
    }
}
