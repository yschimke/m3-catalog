@file:CatalogGroup(name = "Time pickers", section = "Selection")
@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package ee.schimke.m3catalog.sections

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialogDefaults
import androidx.compose.material3.TimePickerDisplayMode
import androidx.compose.material3.TimePickerLayoutType
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ee.schimke.composeai.overrides.previewOverrideInt
import ee.schimke.composeai.preview.CatalogComponent
import ee.schimke.composeai.preview.CatalogGroup
import ee.schimke.composeai.preview.CatalogVariant
import ee.schimke.composeai.preview.FocusDirection
import ee.schimke.composeai.preview.FocusedPreview
import ee.schimke.composeai.preview.OverrideVariant
import ee.schimke.m3catalog.CatalogModes
import ee.schimke.m3catalog.CatalogModesDialog
import ee.schimke.m3catalog.InlineDialogHost
import ee.schimke.m3catalog.KeyboardNavigable
import ee.schimke.m3catalog.Sticker
import ee.schimke.m3catalog.catalogChoice
import ee.schimke.m3catalog.catalogText
import ee.schimke.m3catalog.counted
import ee.schimke.m3catalog.generated.resources.Res
import ee.schimke.m3catalog.generated.resources.action_cancel
import ee.schimke.m3catalog.generated.resources.action_ok
import ee.schimke.m3catalog.toggleable
import ee.schimke.m3catalog.uid.PickerDialogHost
import generated.uibuilder.KitTimePicker
import generated.uibuilder.KitTimePicker12Hour
import generated.uibuilder.KitTimePickerInput
import generated.uibuilder.KitTimePickerInput12Hour
import org.jetbrains.compose.resources.stringResource

// Pinned to the kit's 20:00 example so the baked capture is deterministic across renders.
//
// The clock face and the keyboard entry form are two composables, so two components. Inside each,
// the 12-hour / 24-hour axis is a state parameter; the dial additionally has the vertical and
// horizontal layouts the kit shows for portrait and landscape.

/**
 * The landscape dialog's width.
 *
 * `AlertDialog` clamps itself to Material's 560dp `DialogMaxWidth`, so the 572dp this used to ask
 * for was never granted — and 400dp was all the default harness offered anyway. The landscape
 * `TimePicker` lays out 216dp of clock display, a 36dp gutter and the 256dp dial: 508dp, which is
 * what the 560dp dialog leaves once its own padding is taken off.
 */
private val HorizontalDialogWidth = 560.dp

@Composable
private fun timeIs24Hour(): Boolean =
  catalogChoice("hours", "24", "24" to "24 hour", "12" to "12 hour") == "24"

@Composable
private fun initialTime(): Pair<Int, Int> {
  val hour = previewOverrideInt("hour", 20).takeIf { it in 0..23 } ?: 20
  val minute = previewOverrideInt("minute", 0).takeIf { it in 0..59 } ?: 0
  return hour to minute
}

/**
 * The dialog around a time picker, built from `AlertDialog` because material3's own
 * `TimePickerDialog` opens a platform window: it calls `androidx.compose.ui.window.Dialog` directly
 * rather than `BasicAlertDialog`, so [InlineDialogHost] — which overrides
 * `LocalBasicAlertDialogOverride` — cannot inline it, and a popup surface is not something this
 * renderer can capture. `TimePickerDialogLayout`, the window-less layout the dialog uses inside
 * that window, is `internal` to material3 and not callable from here.
 *
 * What IS public and now draws these two slots is the library's own header and mode toggle:
 * `TimePickerDialogDefaults.Title` and `.DisplayModeToggle`, in place of a hand-rolled `Text` and
 * `IconButton`. That is one less replica in a published comparison — the toggle in particular was
 * tinted `primary` where the kit's `Icon button - standard` draws `on-surface-variant`, and it
 * carries the library's own icon, tooltip and semantics for the mode it switches to.
 *
 * Two differences come with that and are deliberate. The library's headline reads `Select Time` /
 * `Enter Time` where the kit writes `Select time`; that capital is material3's own copy, and this
 * catalog would rather publish the library's string than a replica that happens to match the kit.
 * And the frame still cannot reproduce the node's height: the kit's dialog is 328x520 — a 40dp
 * header, 372dp of content, a 68dp action row — where `AlertDialog`'s own padding makes this 568dp
 * tall, and those measurements are internal to the component.
 */
@Composable
private fun TimePickerFrame(
  displayMode: TimePickerDisplayMode,
  onSwitch: () -> Unit,
  modifier: Modifier,
  content: @Composable () -> Unit,
) {
  val cancel = counted(catalogText("dismissButton", stringResource(Res.string.action_cancel)))
  val ok = counted(catalogText("confirmButton", stringResource(Res.string.action_ok)))
  InlineDialogHost {
    AlertDialog(
      onDismissRequest = {},
      modifier = modifier,
      title = { TimePickerDialogDefaults.Title(displayMode = displayMode) },
      text = { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { content() } },
      dismissButton = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          // `AlertDialog` tints everything in its button slots `primary`, which is right for the
          // text buttons beside it and wrong for the toggle: the kit draws that as an
          // `Icon button - standard` in `on-surface-variant`, and so does material3's own
          // `TimePickerDialog`, where the toggle sits outside the button row. Restoring the
          // colour here is the host's imposition being undone, not a tint picked by hand.
          CompositionLocalProvider(
            LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant,
          ) {
            TimePickerDialogDefaults.DisplayModeToggle(
              onDisplayModeChange = onSwitch,
              displayMode = displayMode,
            )
          }
          TextButton(onClick = cancel.onClick) { Text(cancel.label) }
        }
      },
      confirmButton = { TextButton(onClick = ok.onClick) { Text(ok.label) } },
    )
  }
}

/**
 * The landscape dial, which is a `@CatalogVariant` rather than another `@OverrideVariant` for one
 * reason: **`widthDp` belongs to the `@Preview`, not to the seed.**
 *
 * The landscape layout needs 508dp of content — 216dp of clock display, a 36dp gutter and the 256dp
 * dial — where the portrait one needs 328dp, and the default harness caps a wrap-content sticker at
 * 400dp. Seeded onto the portrait sticker the layout had no way to ask for more room, so the dial
 * overflowed the display and clipped at the dialog edge (#146). A variant is a composable of its
 * own, so it carries [CatalogModesDialog] and leaves the portrait cells on their own footprint. The
 * `layout` knob still exists and still flips on the live lane; this sticker only starts it on the
 * other value.
 */
@CatalogVariant(
  of = "TimePicker/Dial",
  props = ["layout=horizontal"],
  kitAxis = "Orientation",
  kitValue = "Horizontal",
  caption = "The landscape dial the kit pairs with the portrait one. 12-hour folds in.",
)
@CatalogModesDialog
@OverrideVariant(name = "12-hour", strings = ["hours=12"])
@Composable
fun TimePickerHorizontalSticker() = Sticker {
  TimePickerDialogFrame(seedInput = false, seedHorizontal = true)
}

/**
 * The dial and the keyboard form publish as two components — two composables, two kit nodes — but
 * inside the dialog the icon button between them is the *mode switch*, not decoration. So the frame
 * owns the mode rather than handing that button the [counted] tally, whose only effect there was on
 * a `contentDescription` nothing paints: the baked capture stays frozen on the form its component
 * publishes, and on the live lane the switch really swaps dial for keyboard, carrying the title,
 * the icon and the dialog's own footprint with it. The entered time is hoisted alongside it, so
 * switching modes keeps the time the way the real dialog does instead of resetting to the seed.
 */
@Composable
private fun TimePickerDialogFrame(seedInput: Boolean, seedHorizontal: Boolean = false) {
  val is24Hour = timeIs24Hour()
  val horizontal =
    catalogChoice(
      "layout",
      if (seedHorizontal) "horizontal" else "vertical",
      "vertical",
      "horizontal",
    ) == "horizontal"
  val (initialHour, initialMinute) = initialTime()
  var input by toggleable(seedInput)
  // `rememberTimePickerState` saves through a keyless `rememberSaveable`, so a knob that moves
  // under a live re-render — the preview server's `?themeProvider=` lane recomposes a held session
  // rather than building a fresh one — never reaches the state, and the 12-hour cells came back
  // rendering the 24-hour dial (#146, #147). `key` rebuilds the state when the seed does.
  val state =
    key(is24Hour, initialHour, initialMinute) {
      rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = is24Hour,
      )
    }
  TimePickerFrame(
    displayMode = if (input) TimePickerDisplayMode.Input else TimePickerDisplayMode.Picker,
    onSwitch = { input = !input },
    modifier =
      if (input) Modifier.width(if (is24Hour) 264.dp else 328.dp)
      else if (horizontal) Modifier.width(HorizontalDialogWidth) else Modifier.width(328.dp),
  ) {
    if (input) {
      TimeInput(state = state)
    } else {
      TimePicker(
        state = state,
        layoutType =
          if (horizontal) TimePickerLayoutType.Horizontal else TimePickerLayoutType.Vertical,
      )
    }
  }
}

// --- Generated sticker bodies, from uid-stickers/TimePickers.kt ---

@Composable
private fun TimePickerDialogFrameGenerated(seedInput: Boolean) {
  val is24Hour = catalogChoice("hours", "24", "24" to "24 hour", "12" to "12 hour") == "24"
  // Read for its knob key only: the landscape layout is `TimePickerHorizontalSticker`'s, and the
  // builder cannot yet spell `TimePickerLayoutType.Horizontal`.
  catalogChoice("layout", "vertical", "vertical", "horizontal")
  val hour = previewOverrideInt("hour", 20).takeIf { it in 0..23 } ?: 20
  val minute = previewOverrideInt("minute", 0).takeIf { it in 0..59 } ?: 0
  var input by toggleable(seedInput)
  val cancel = counted(catalogText("dismissButton", stringResource(Res.string.action_cancel)))
  val ok = counted(catalogText("confirmButton", stringResource(Res.string.action_ok)))
  val toggle = { input = !input }
  key(is24Hour, hour, minute) {
    PickerDialogHost {
      when {
        input && is24Hour ->
          KitTimePickerInput(
            Modifier,
            dismissButton = cancel.label,
            confirmButton = ok.label,
            onToggleClick = toggle,
            onCancelClick = cancel.onClick,
            onOkClick = ok.onClick,
          )
        input ->
          KitTimePickerInput12Hour(
            Modifier,
            dismissButton = cancel.label,
            confirmButton = ok.label,
            onToggleClick = toggle,
            onCancelClick = cancel.onClick,
            onOkClick = ok.onClick,
          )
        is24Hour ->
          KitTimePicker(
            Modifier,
            dismissButton = cancel.label,
            confirmButton = ok.label,
            onToggleClick = toggle,
            onCancelClick = cancel.onClick,
            onOkClick = ok.onClick,
          )
        else ->
          KitTimePicker12Hour(
            Modifier,
            dismissButton = cancel.label,
            confirmButton = ok.label,
            onToggleClick = toggle,
            onCancelClick = cancel.onClick,
            onOkClick = ok.onClick,
          )
      }
    }
  }
}

@CatalogComponent(
  id = "TimePicker/Dial",
  reference = "figma:ocdacdEsnHipMJD3egzxKb/52949:27946",
  caption = "Clock dial for picking an hour and minute. 12-hour and the landscape layout fold in.",
)
@CatalogModes
@OverrideVariant(name = "12-hour", strings = ["hours=12"])
@Composable
fun TimePickerSticker() = Sticker { TimePickerDialogFrameGenerated(seedInput = false) }

@CatalogComponent(
  id = "TimePicker/Input",
  reference = "figma:ocdacdEsnHipMJD3egzxKb/52949:28069",
  caption = "Keyboard entry instead of the dial. 12-hour folds in.",
)
@CatalogModes
@OverrideVariant(name = "12-hour", strings = ["hours=12"])
// The baked half of the question `KeyboardNavigable` answers live: four `moveFocus(Next)` steps,
// one PNG per stop, so a reviewer can see which control each Tab lands on and what the focus
// treatment draws when it gets there. The annotation flips the input mode for its own captures, so
// the knob is not what drives these — and because a fan-out of more than one step now keeps the
// undriven capture too (compose-ai-tools#5088), the resting sticker is still published beside them.
@FocusedPreview(
  traverse =
    [
      FocusDirection.Next,
      FocusDirection.Next,
      FocusDirection.Next,
      FocusDirection.Next,
    ],
)
@Composable
fun TimeInputSticker() = Sticker {
  KeyboardNavigable { TimePickerDialogFrameGenerated(seedInput = true) }
}
