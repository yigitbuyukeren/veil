package chat.simplex.common.veil.screens.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import chat.simplex.common.model.ChatInfo
import chat.simplex.common.model.FeatureAllowed
import chat.simplex.common.views.call.CallMediaType
import chat.simplex.common.model.ChatController.appPrefs
import chat.simplex.common.model.VeilNetworkPolicy
import chat.simplex.common.platform.chatModel
import chat.simplex.common.platform.BackHandler
import chat.simplex.common.views.helpers.fontSizeSqrtMultiplier
import chat.simplex.common.veil.data.rememberTorRingState
import chat.simplex.common.veil.design.*
import chat.simplex.common.veil.screens.chatlist.VeilIcon
import chat.simplex.common.veil.screens.chatlist.veilAvatarName
import chat.simplex.common.views.helpers.AppBarHeight
import chat.simplex.common.views.chat.ContentFilter
import chat.simplex.common.views.helpers.DefaultDropdownMenu
import chat.simplex.common.views.helpers.SearchTextField
import chat.simplex.res.MR
import dev.icerock.moko.resources.compose.stringResource

/**
 * Top bar of the Veil chat: back, mask avatar, name with verification / member chips, search, Tor ring.
 * Same height as upstream's app bar (the message list's top padding is computed from it).
 * Calls use the existing opt-in, contact permissions and confirmation flow.
 *
 * Tapping the name area runs [VeilChatHooks.onChatInfo], which by default calls [openInfo] (upstream's chat info).
 */
@Composable
fun VeilChatTopBar(
  chatInfo: ChatInfo,
  back: () -> Unit,
  openInfo: () -> Unit,
  openSearch: () -> Unit,
  startCall: (CallMediaType) -> Unit,
  endCall: () -> Unit,
) {
  val colors = VeilTheme.colors
  val type = VeilTheme.type
  BackHandler(onBack = back)
  val ring = rememberTorRingState()
  val isDirect = chatInfo is ChatInfo.Direct
  val contactCallsOff = (chatInfo as? ChatInfo.Direct)?.contact?.mergedPreferences?.calls?.contactPreference?.allow == FeatureAllowed.NO
  val group = (chatInfo as? ChatInfo.Group)?.groupInfo
  val subtitles = remember(chatInfo) {
    barSubtitles(
      isDirect = isDirect,
      isGroup = group != null,
      verified = (chatInfo as? ChatInfo.Direct)?.contact?.verified == true,
      memberCount = group?.groupSummary?.currentMembers ?: 0L,
      incognito = chatInfo.incognito,
    )
  }
  val callsOptIn = remember { appPrefs.veilCallsOptIn.state }
  val activeCall = remember { chatModel.activeCall }.value
  val contact = (chatInfo as? ChatInfo.Direct)?.contact
  val canStartCall = VeilNetworkPolicy.callsAllowed(callsOptIn.value) && contact != null &&
    contact.mergedPreferences.calls.enabled.forUser && contact.ready && contact.active && activeCall == null
  val hasInfo = chatInfo !is ChatInfo.Local
  Row(
    Modifier
      .fillMaxWidth()
      .background(colors.night.copy(alpha = 0.94f))
      .statusBarsPadding()
      .height(AppBarHeight * fontSizeSqrtMultiplier)
      .padding(horizontal = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    VeilIconButton(onClick = back, contentDescription = stringResource(MR.strings.veil_chat_back)) {
      VeilIcon(MR.images.ic_arrow_back_ios_new, colors.ink2, size = 20.dp)
    }
    val infoDescription = stringResource(MR.strings.veil_chat_open_info)
    Row(
      Modifier
        .weight(1f)
        .then(
          if (hasInfo) Modifier
            .clickable(role = Role.Button) { VeilChatHooks.onChatInfo(openInfo) }
            .semantics { contentDescription = infoDescription }
          else Modifier
        ),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
      MaskAvatar(
        seed = chatAvatarSeed(chatInfo.id, veilAvatarName(chatInfo)),
        size = 38.dp,
        incognito = chatInfo.incognito,
        modifier = Modifier.padding(end = if (chatInfo.incognito) 3.dp else 0.dp),
      )
      Column(Modifier.weight(1f)) {
        BasicText(
          chatInfo.displayName,
          style = type.title.copy(color = colors.ink, fontSize = 18.sp),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        // The bar has a fixed height (the list's top padding depends on it): at large font scales the chip row is left out
        // instead of being clipped. The same facts are in the chat info.
        if (contactCallsOff) {
          BasicText(
            stringResource(MR.strings.veil_calls_contact_disabled),
            style = type.caption.copy(color = colors.ink2),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        } else if (subtitles.isNotEmpty() && LocalDensity.current.fontScale <= 1.3f) {
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            for (s in subtitles) when (s) {
              is VeilBarSubtitle.Verified ->
                if (s.verified) VeilChip(stringResource(MR.strings.veil_chat_verified), style = VeilChipStyle.Gradient, onClick = { VeilChatHooks.onVerifyCode(chatInfo, openInfo) })
                else VeilChip(stringResource(MR.strings.veil_chat_unverified), onClick = { VeilChatHooks.onVerifyCode(chatInfo, openInfo) })
              is VeilBarSubtitle.Members ->
                BasicText(
                  stringResource(MR.strings.veil_chat_members, s.count.toInt()),
                  style = type.caption.copy(color = colors.ink2),
                  maxLines = 1,
                )
              VeilBarSubtitle.Incognito -> VeilChip(stringResource(MR.strings.veil_chat_incognito), style = VeilChipStyle.Dashed)
            }
          }
        }
      }
    }
    if (contact != null && activeCall?.contact?.id == chatInfo.id) {
      VeilIconButton(onClick = endCall, contentDescription = stringResource(MR.strings.call_service_notification_end_call)) {
        VeilIcon(MR.images.ic_call_end_filled, colors.errText, size = 22.dp)
      }
    } else if (canStartCall) {
      VeilIconButton(onClick = { startCall(CallMediaType.Audio) }, contentDescription = stringResource(MR.strings.icon_descr_audio_call)) {
        VeilIcon(MR.images.ic_call_500, colors.ink2, size = 22.dp)
      }
      VeilIconButton(onClick = { startCall(CallMediaType.Video) }, contentDescription = stringResource(MR.strings.icon_descr_video_call)) {
        VeilIcon(MR.images.ic_videocam, colors.ink2, size = 22.dp)
      }
    }
    VeilIconButton(onClick = openSearch, contentDescription = stringResource(MR.strings.veil_chat_search)) {
      VeilIcon(MR.images.ic_search, colors.ink2, size = 22.dp)
    }
    Box(Modifier.padding(horizontal = 8.dp)) { TorRing(ring, 26.dp) }
  }
}

/** Keeps the same insets as the chat bar. Text input and keyboard handling are shared with the other chat views. */
@Composable
internal fun VeilChatSearchBar(
  chatId: String,
  query: String,
  filter: ContentFilter?,
  available: List<ContentFilter>,
  change: (String, ContentFilter?) -> Unit,
  close: () -> Unit,
) {
  val colors = VeilTheme.colors
  val menu = remember(chatId) { mutableStateOf(false) }
  val text = rememberSaveable(chatId, stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue(query)) }
  BackHandler(onBack = close)
  Row(
    Modifier.fillMaxWidth().background(colors.night).statusBarsPadding()
      .height(AppBarHeight * fontSizeSqrtMultiplier).padding(horizontal = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    VeilIconButton(close, stringResource(MR.strings.veil_chat_back)) {
      VeilIcon(MR.images.ic_arrow_back_ios_new, colors.ink2, size = 20.dp)
    }
    SearchTextField(
      Modifier.weight(1f).padding(vertical = 4.dp)
        .background(colors.night2, VeilTheme.shapes.input)
        .border(1.dp, colors.gradient, VeilTheme.shapes.input).padding(horizontal = 12.dp),
      alwaysVisible = false,
      searchText = text,
      placeholder = stringResource(filter?.searchPlaceholder ?: MR.strings.veil_chat_search),
      onValueChange = { change(it, filter) },
    )
    if (available.isNotEmpty() || filter != null) {
      Box {
        val label = stringResource(MR.strings.content_filter_menu_item)
        val description = if (filter == null) label else label + ", " + stringResource(filter.label)
        VeilIconButton({ menu.value = true }, description) {
          VeilIcon(filter?.iconFilled ?: MR.images.ic_photo_library, if (filter == null) colors.ink2 else colors.accent, size = 22.dp)
        }
        DefaultDropdownMenu(menu) {
          for (option in listOf(null) + available) {
            val active = filter == option
            val tint = if (active) colors.accent else colors.ink
            Row(
              Modifier.fillMaxWidth().heightIn(min = 48.dp)
                .clickable(role = Role.Button) {
                  menu.value = false
                  if (!active) change(text.value.text, option)
                }.semantics { selected = active }.padding(horizontal = 18.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              VeilIcon(if (option == null) MR.images.ic_forum else if (active) option.iconFilled else option.icon, tint, size = 22.dp)
              BasicText(stringResource(option?.label ?: MR.strings.content_filter_all_messages), style = VeilTheme.type.body.copy(color = tint))
            }
          }
        }
      }
    }
  }
}
