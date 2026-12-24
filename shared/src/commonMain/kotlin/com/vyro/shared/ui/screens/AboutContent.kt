/**
 * Vyro Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.vyro.shared.ui.screens

import androidx.compose.runtime.Composable
import com.vyro.shared.generated.resources.Res
import com.vyro.shared.generated.resources.about
import com.vyro.shared.generated.resources.credits_license_desc
import com.vyro.shared.generated.resources.credits_license_name
import org.jetbrains.compose.resources.stringResource

@Composable
fun rememberAboutScreenText(): AboutScreenText =
    AboutScreenText(
        title = stringResource(Res.string.about),
        license = stringResource(Res.string.credits_license_name),
        licenseDescription = stringResource(Res.string.credits_license_desc),
    )

data class AboutScreenText(
    val title: String,
    val license: String,
    val licenseDescription: String,
)
