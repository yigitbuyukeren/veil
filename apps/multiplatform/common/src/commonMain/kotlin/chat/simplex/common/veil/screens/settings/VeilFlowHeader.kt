package chat.simplex.common.veil.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import chat.simplex.common.veil.design.*
import chat.simplex.common.veil.screens.chatlist.VeilIcon
import chat.simplex.common.views.helpers.AppBarTitle
import dev.icerock.moko.resources.ImageResource

/** A header inside the existing scroll container. The host modal retains its close and back rules. */
@Composable
internal fun VeilFlowHeader(title: String, icon: ImageResource, help: String) {
  val colors = VeilTheme.colors
  Box(Modifier.semantics(mergeDescendants = true) { heading() }) {
    AppBarTitle(title, bottomPadding = 12.dp, overrideTitleColor = colors.ink)
  }
  VeilCard(Modifier.fillMaxWidth().padding(horizontal = VeilGutter).padding(bottom = 16.dp)) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      VeilIcon(icon, colors.accent, Modifier.padding(top = 2.dp), size = 20.dp)
      BasicText(help, Modifier.weight(1f), style = VeilTheme.type.body.copy(color = colors.ink2))
    }
  }
}
