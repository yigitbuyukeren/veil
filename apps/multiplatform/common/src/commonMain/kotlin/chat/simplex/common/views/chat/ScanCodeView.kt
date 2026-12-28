package chat.simplex.common.views.chat

import SectionBottomSpacer
import androidx.compose.foundation.layout.*
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import chat.simplex.common.platform.ColumnWithScrollBar
import chat.simplex.common.ui.theme.DEFAULT_PADDING
import chat.simplex.common.views.helpers.*
import chat.simplex.common.views.newchat.QRCodeScanner
import chat.simplex.res.MR
import dev.icerock.moko.resources.compose.stringResource

@Composable
fun ScanCodeView(verifyCode: suspend (String?) -> Boolean, close: () -> Unit) {
  ColumnWithScrollBar {
    AppBarTitle(stringResource(MR.strings.scan_code))
    QRCodeScanner(onBarcode = securityCodeHandler(verifyCode, close))
    Text(stringResource(MR.strings.scan_code_from_contacts_app), Modifier.padding(horizontal = DEFAULT_PADDING))
    SectionBottomSpacer()
  }
}

// Both frames use the same scanner result contract. A rejected scan leaves the camera open.
internal fun securityCodeHandler(verifyCode: suspend (String?) -> Boolean, close: () -> Unit): suspend (String) -> Boolean = { text ->
  val success = verifyCode(text)
  if (success) close() else AlertManager.shared.showAlertMsg(title = generalGetString(MR.strings.incorrect_code))
  success
}
