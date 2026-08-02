/* Copyright 2026. Licensed under the Apache License, Version 2.0. */
package androidx.compose.ui.draganddrop

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.geometry.Offset

@ExperimentalComposeUiApi
actual class DragAndDropTransferData(
    val text: String? = null,
    val files: List<String> = emptyList(),
)

@ExperimentalComposeUiApi
actual class DragAndDropEvent(
    internal val rootPosition: Offset,
    val transferData: DragAndDropTransferData,
)

internal actual val DragAndDropEvent.positionInRoot: Offset
    get() = rootPosition
