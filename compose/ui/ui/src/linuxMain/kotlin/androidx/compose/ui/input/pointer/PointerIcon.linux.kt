/* Copyright 2026. Licensed under the Apache License, Version 2.0. */
package androidx.compose.ui.input.pointer

enum class LinuxPointerIcon : PointerIcon { Default, Crosshair, Text, Hand }

internal actual val pointerIconDefault: PointerIcon = LinuxPointerIcon.Default
internal actual val pointerIconCrosshair: PointerIcon = LinuxPointerIcon.Crosshair
internal actual val pointerIconText: PointerIcon = LinuxPointerIcon.Text
internal actual val pointerIconHand: PointerIcon = LinuxPointerIcon.Hand
