package chat.simplex.common.veil.screens.chat

import androidx.compose.runtime.*
import chat.simplex.common.views.chat.ContentFilter
import kotlinx.coroutines.*

/** One request per visible chat. The list supplies a restore action before the first search replaces its rows. */
internal class VeilChatSearchState(
  private val scope: CoroutineScope,
  private val query: MutableState<String>,
  private val filter: MutableState<ContentFilter?>,
  private val isCurrent: () -> Boolean,
  private val find: suspend (String, ContentFilter?) -> Boolean,
) {
  var capturePosition: () -> (suspend () -> Unit)? = { null }
  private var restore: (suspend () -> Unit)? = null
  private var request: Job? = null
  var noMatches by mutableStateOf(false)
    private set

  fun cancel() {
    request?.cancel()
    restore = null
    noMatches = false
  }

  fun change(text: String, option: ContentFilter?) {
    if (!isCurrent() || (text == query.value && option == filter.value)) return
    if (query.value.isEmpty() && filter.value == null && restore == null) restore = capturePosition()
    request?.cancel()
    noMatches = false
    query.value = text
    filter.value = option
    request = scope.launch {
      val found = find(text, option)
      if (!isActive || !isCurrent()) return@launch
      if (text.isEmpty() && option == null) {
        restore?.invoke()
        restore = null
      } else {
        noMatches = !found
      }
    }
  }
}
