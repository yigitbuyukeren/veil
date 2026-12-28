package chat.simplex.common.veil.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import chat.simplex.common.model.CoreVersionInfo
import chat.simplex.common.platform.appVersionInfo
import chat.simplex.common.platform.chatModel
import chat.simplex.common.veil.design.*
import chat.simplex.common.views.usersettings.DeveloperView
import chat.simplex.common.views.usersettings.doWithAuth
import chat.simplex.res.MR
import dev.icerock.moko.resources.compose.stringResource

/** The app build is available offline even when the chat controller is stopped. */
@Composable
internal fun VeilVersionScreen(close: () -> Unit) {
  val (version, build) = appVersionInfo
  val core by produceState<CoreVersionInfo?>(null) { value = chatModel.controller.apiGetVersion() }
  val colors = VeilTheme.colors
  val type = VeilTheme.type
  VeilSettingsScaffold(stringResource(MR.strings.veil_adv_row_version), close) {
    VeilCard(Modifier.fillMaxWidth()) {
      BasicText(stringResource(MR.strings.veil_about_title), style = type.sheetTitle.copy(color = colors.ink))
      Spacer(Modifier.height(8.dp))
      BasicText(String.format(stringResource(MR.strings.app_version_name), version), style = type.bodyLarge.copy(color = colors.ink))
      if (build != null) {
        BasicText(String.format(stringResource(MR.strings.app_version_code), build), style = type.body.copy(color = colors.ink2))
      }
      core?.let { info ->
        Spacer(Modifier.height(14.dp))
        BasicText(String.format(stringResource(MR.strings.core_version), info.version), style = type.body.copy(color = colors.ink))
        BasicText(
          String.format(stringResource(MR.strings.core_simplexmq_version), info.simplexmqVersion, info.simplexmqCommit.take(7)),
          style = type.body.copy(color = colors.ink2),
        )
      }
    }
    Spacer(Modifier.height(16.dp))
    VeilGroup {
      VeilNavRow(
        MR.images.ic_code, stringResource(MR.strings.veil_adv_row_dev), stringResource(MR.strings.veil_set_sum_advanced),
        onClick = { showUpstreamSettings { DeveloperView(withAuth = ::doWithAuth) } }
      )
    }
  }
}
