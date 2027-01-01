package com.vyro.shared.ui.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.vyro.shared.settings.Settings
import com.vyro.shared.ui.theme.AppWallpapers
import com.vyro.shared.ui.theme.CustomBackgroundPrefix
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun AppBackgroundSetting(onChanged: () -> Unit) {
    val selected = Settings.shared.appBackground

    fun select(value: String) {
        Settings.shared.appBackground = value
        onChanged()
    }
    val pick = rememberBackgroundImagePicker { select(CustomBackgroundPrefix + it) }

    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("خلفية التطبيق (الوضع الداكن)", style = MaterialTheme.typography.titleMedium)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Tile(selected.isEmpty(), { select("") }) { Label("أسود أملس") }
            }
            items(AppWallpapers.size) { index ->
                val value = (index + 1).toString()
                Tile(selected == value, { select(value) }) {
                    Image(
                        painter = painterResource(AppWallpapers[index]),
                        contentDescription = "خلفية $value",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            if (pick != null) {
                item {
                    Tile(selected.startsWith(CustomBackgroundPrefix), pick) { Label("من الملفات +") }
                }
            }
        }
    }
}

@Composable
private fun Tile(
    selected: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier =
            Modifier
                .size(width = 72.dp, height = 128.dp)
                .clip(shape)
                .background(Color.Black)
                .border(if (selected) 3.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Gray, shape)
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun Label(text: String) {
    Text(text, color = Color.White, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(6.dp))
}
