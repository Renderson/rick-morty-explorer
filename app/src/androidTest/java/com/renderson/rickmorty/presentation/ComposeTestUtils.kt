package com.renderson.rickmorty.presentation

import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.test.platform.app.InstrumentationRegistry

private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

fun str(@StringRes id: Int, vararg args: Any): String = context.getString(id, *args)

fun plural(@PluralsRes id: Int, count: Int): String = context.resources.getQuantityString(id, count, count)

fun hasClickLabel(label: String) = SemanticsMatcher("rótulo de clique = $label") {
    it.config.getOrNull(SemanticsActions.OnClick)?.label == label
}

fun hasStateDescription(state: String) =
    SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, state)

fun hasLiveRegion() = SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion)

/** Executa a ação customizada de acessibilidade com o [label] (como o menu de ações do TalkBack). */
fun SemanticsNodeInteraction.performCustomAction(label: String) {
    val action = fetchSemanticsNode().config[SemanticsActions.CustomActions].single { it.label == label }
    action.action()
}
