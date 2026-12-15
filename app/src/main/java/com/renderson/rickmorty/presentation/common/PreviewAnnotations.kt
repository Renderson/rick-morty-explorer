package com.renderson.rickmorty.presentation.common

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview

/** Preview em tema claro e escuro. */
@Preview(name = "Claro", group = "Tema", showBackground = true)
@Preview(
    name = "Escuro",
    group = "Tema",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL,
)
annotation class ThemePreviews

/** Preview em celular (retrato e paisagem), tablet e com fonte ampliada. */
@Preview(name = "Celular", group = "Tela", showBackground = true, device = "spec:width=411dp,height=891dp")
@Preview(
    name = "Celular paisagem",
    group = "Tela",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
)
@Preview(name = "Tablet", group = "Tela", showBackground = true, device = "spec:width=1280dp,height=800dp,dpi=240")
@Preview(name = "Fonte 1.5x", group = "Tela", showBackground = true, fontScale = 1.5f)
annotation class ScreenPreviews
