/*
 * Vyro Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.vyro.shared.api.lyrics.romanizer

import com.vyro.shared.utils.XdgUtils
import java.io.File

internal actual fun glyphmindStorageDirectory(): String = File(XdgUtils.getXdgDataHome(), "vyro/glyphmind").absolutePath

internal actual fun removeLegacyJapaneseDictionary() {
    File(XdgUtils.getXdgDataHome(), "vyro/japanese-dictionary").deleteRecursively()
}
