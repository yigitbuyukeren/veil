package chat.simplex.common.ui.theme

import chat.simplex.common.views.helpers.WallpaperType

// Veil: deduplicating stored themes does not need a running UI or the system night mode.
fun List<ThemeOverrides>.skipDuplicates(): List<ThemeOverrides> {
  val res = ArrayList<ThemeOverrides>()
  forEach { theme ->
    val themeType = WallpaperType.from(theme.wallpaper)
    if (res.none { it.themeId == theme.themeId || it.isSame(themeType, theme.base.themeName) }) {
      res.add(theme)
    }
  }
  return res
}
