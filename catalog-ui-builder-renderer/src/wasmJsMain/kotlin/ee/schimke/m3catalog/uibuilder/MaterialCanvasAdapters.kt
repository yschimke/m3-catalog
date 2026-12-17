@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package ee.schimke.m3catalog.uibuilder

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DisplayMode
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.Slider
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerLayoutType
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.Posture
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.window.core.layout.WindowSizeClass
import ee.schimke.composeai.uibuilder.LocalUiBuilderFontFamilies
import ee.schimke.composeai.uibuilder.LocalUiBuilderFontRegistry
import ee.schimke.composeai.uibuilder.LocalUiBuilderFontVariants
import ee.schimke.composeai.uibuilder.export.FontSettings
import ee.schimke.composeai.uibuilder.export.VariableFontText
import ee.schimke.composeai.uibuilder.renderer.sdk.CanvasAdapterRegistry
import ee.schimke.composeai.uibuilder.renderer.sdk.CanvasNodeScope
import ee.schimke.composeai.uibuilder.renderer.sdk.canvasAdapterRegistry
import ee.schimke.composeai.uibuilder.renderer.sdk.googleMaterialIcon
import ee.schimke.composeai.uibuilder.renderer.sdk.rememberGoogleMaterialIconVector
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.drop

val materialCanvasAdapters = canvasAdapterRegistry {
  register("material3/Button") {
    when (string("style")) {
      "filledTonal" ->
        FilledTonalButton(::click, modifier, enabled = boolean("enabled", true)) { Slot("content") }
      "text" ->
        TextButton(::click, modifier, enabled = boolean("enabled", true)) { Slot("content") }
      "fab" -> FloatingActionButton(::click, modifier) { Slot("content") }
      else -> Button(::click, modifier, enabled = boolean("enabled", true)) { Slot("content") }
    }
  }
  card("material3/Card")
  register("material3/CenterAlignedTopAppBar") {
    CenterAlignedTopAppBar(
      title = { Slot("title") },
      modifier = modifier,
      navigationIcon = { Slot("navigationIcon") },
      actions = { Slot("actions") },
      colors =
        TopAppBarDefaults.topAppBarColors(
          containerColor = color("containerColor", Color.Transparent),
          scrolledContainerColor = color("scrolledContainerColor", Color.Transparent),
        ),
    )
  }
  register("material3/Checkbox") {
    Checkbox(
      checked = boolean("checked"),
      onCheckedChange = { changeBoundState("checked", it.toString()) },
      modifier = modifier,
      enabled = boolean("enabled", true),
    )
  }
  register("material3/DatePicker") {
    val initial = string("selectedDate").toEpochMillisOrNull()
    val mode = if (string("mode") == "input") DisplayMode.Input else DisplayMode.Picker
    key(initial, mode) {
      val state =
        rememberDatePickerState(
          initialSelectedDateMillis = initial,
          initialDisplayedMonthMillis = initial,
          initialDisplayMode = mode,
        )
      DatePicker(state, modifier, showModeToggle = boolean("showModeToggle", true))
    }
  }
  register("material3/AlertDialog") {
    AlertDialog(
      onDismissRequest = {},
      confirmButton = { Slot("confirmButton") },
      modifier = modifier,
      dismissButton = optional("dismissButton"),
      icon = optional("icon"),
      title = optional("title"),
      text = optional("text"),
      containerColor = color("containerColor", MaterialTheme.colorScheme.surfaceContainerHigh),
      tonalElevation = float("tonalElevationDp", 6f).dp,
    )
  }
  register("material3/FilterChip") {
    FilterChip(
      selected = boolean("selected"),
      onClick = ::click,
      label = { Slot("label") },
      modifier = modifier,
      enabled = boolean("enabled", true),
      leadingIcon = optional("leadingIcon"),
      trailingIcon = optional("trailingIcon"),
    )
  }
  register("material3/HorizontalDivider") {
    HorizontalDivider(
      modifier,
      thickness = float("thicknessDp", 1f).dp,
      color = color("color", MaterialTheme.colorScheme.outlineVariant),
    )
  }
  register("material3/HorizontalFloatingToolbar") {
    HorizontalFloatingToolbar(
      expanded = boolean("expanded", true),
      modifier = modifier,
      colors =
        FloatingToolbarDefaults.standardFloatingToolbarColors(
          toolbarContainerColor =
            color("containerColor", MaterialTheme.colorScheme.primaryContainer),
        ),
    ) {
      Slot("content")
    }
  }
  icon("material3/Icon")
  iconButton("material3/IconButton")
  register("material3/ListItem") {
    ListItem(
      headlineContent = { Slot("headline") },
      modifier = modifier,
      supportingContent = optional("supporting"),
      leadingContent = optional("leading"),
      trailingContent = optional("trailing"),
    )
  }
  register("material3/PrimaryTabRow") {
    PrimaryTabRow(integer("selectedIndex").coerceAtLeast(0), modifier) { Slot("tabs") }
  }
  register("material3/PrimaryScrollableTabRow") {
    PrimaryScrollableTabRow(
      integer("selectedIndex").coerceAtLeast(0),
      modifier,
      containerColor = color("containerColor", TabRowDefaults.primaryContainerColor),
      contentColor = color("contentColor", TabRowDefaults.primaryContentColor),
      edgePadding = float("edgePaddingDp", 52f).dp,
      minTabWidth = float("minTabWidthDp", 90f).dp,
    ) {
      Slot("tabs")
    }
  }
  register("material3/NavigationSuiteScaffold") {
    // The suite type is measured from the frame the design is drawn in, as the catalog's own
    // `NavigationSuiteScaffoldSticker` does: `currentWindowAdaptiveInfo()` would read the host
    // window, so a phone frame beside a tablet frame would draw the same navigation component.
    BoxWithConstraints(modifier) {
      val width = maxWidth
      val height = maxHeight
      val type =
        remember(width, height) {
          NavigationSuiteScaffoldDefaults.navigationSuiteType(
            WindowAdaptiveInfo(WindowSizeClass.compute(width.value, height.value), Posture()),
          )
        }
      CompositionLocalProvider(LocalNavigationSuiteType provides type) {
        NavigationSuiteScaffold(
          navigationItems = { Slot("navigationItems") },
          navigationSuiteType = type,
          containerColor = color("containerColor", MaterialTheme.colorScheme.surface),
          contentColor = color("contentColor", MaterialTheme.colorScheme.onSurface),
          primaryActionContent = { Slot("primaryAction") },
        ) {
          Slot("content")
        }
      }
    }
  }
  register("material3/NavigationSuiteItem") {
    // Styled for the type its scaffold resolved, not the default, which reads the host window.
    NavigationSuiteItem(
      selected = boolean("selected"),
      onClick = ::click,
      icon = { Slot("icon") },
      label = optional("label"),
      modifier = modifier,
      navigationSuiteType = LocalNavigationSuiteType.current,
      enabled = boolean("enabled", true),
    )
  }
  register("material3/LinearProgressIndicator") {
    val progress = float("progress").coerceIn(0f, 1f)
    if (boolean("indeterminate")) LinearProgressIndicator(modifier = modifier)
    else LinearProgressIndicator(progress = { progress }, modifier = modifier)
  }
  register("material3/CircularProgressIndicator") {
    val progress = float("progress").coerceIn(0f, 1f)
    if (boolean("indeterminate")) CircularProgressIndicator(modifier = modifier)
    else CircularProgressIndicator(progress = { progress }, modifier = modifier)
  }
  register("material3/RadioButton") {
    RadioButton(
      selected = boolean("selected"),
      onClick = ::click,
      modifier = modifier,
      enabled = boolean("enabled", true),
    )
  }
  register("material3/SearchBar") {
    val expanded = boolean("expanded")
    SearchBar(
      inputField = { Slot("inputField", Modifier.fillMaxSize()) },
      expanded = expanded,
      onExpandedChange = {},
      modifier = modifier,
    ) {
      Slot("expandedContent")
    }
  }
  register("material3/InputField") {
    val value = string("value")
    key(value) {
      val state = remember { androidx.compose.foundation.text.input.TextFieldState(value) }
      val searchState = rememberSearchBarState(SearchBarValue.Collapsed)
      LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }
          .drop(1)
          .collect { query ->
            updateBoundState("value", query)
            dispatch("queryChange")
          }
      }
      SearchBarDefaults.InputField(
        textFieldState = state,
        searchBarState = searchState,
        onSearch = { dispatch("search") },
        modifier = modifier,
        enabled = boolean("enabled", true),
        readOnly = boolean("readOnly"),
        placeholder = optional("placeholder"),
        leadingIcon = optional("leadingIcon"),
        trailingIcon = optional("trailingIcon"),
      )
    }
  }
  register("material3/Slider") {
    val from = float("valueFrom")
    val to = float("valueTo", 1f).coerceAtLeast(from)
    Slider(
      value = float("value").coerceIn(from, to),
      onValueChange = { updateBoundState("value", it.toString()) },
      modifier = modifier,
      enabled = boolean("enabled", true),
      valueRange = from..to,
      steps = integer("steps").coerceAtLeast(0),
    )
  }
  register("m3/snackbar-host") {
    // The host shows its snackbar or holds its place empty, as the editor's canvas draws it: a
    // design cannot drive a `SnackbarHostState`, so `visible` stands in for a snackbar being shown.
    // A snackbar authored into the slot is drawn as the host's content; otherwise the host draws
    // Material's own `Snackbar` from `message` and `actionLabel`.
    when {
      !boolean("visible") -> Box(modifier)
      itemCount("snackbar") > 0 -> Box(modifier) { Slot("snackbar") }
      else -> {
        val actionLabel = string("actionLabel")
        Snackbar(
          modifier = modifier,
          action =
            if (actionLabel.isEmpty()) null
            else {
              {
                TextButton(
                  onClick = {},
                  colors =
                    ButtonDefaults.textButtonColors(contentColor = SnackbarDefaults.actionColor),
                ) {
                  Text(actionLabel)
                }
              }
            },
        ) {
          Text(string("message"))
        }
      }
    }
  }
  register("material3/Surface") {
    Surface(
      modifier,
      color = color("containerColor", Color.Transparent),
      contentColor = color("contentColor", MaterialTheme.colorScheme.onSurface),
      tonalElevation = float("tonalElevationDp").dp,
    ) {
      Slot("content")
    }
  }
  register("material3/Switch") {
    Switch(
      checked = boolean("checked"),
      onCheckedChange = { changeBoundState("checked", it.toString()) },
      modifier = modifier,
      enabled = boolean("enabled", true),
      thumbContent = optional("thumbContent"),
    )
  }
  register("material3/Tab") {
    Tab(
      selected = boolean("selected"),
      onClick = ::click,
      modifier = modifier,
      enabled = boolean("enabled", true),
      text = optional("text"),
      icon = optional("icon"),
    )
  }
  text("material3/Text")
  variableFontText(VariableFontText.M3_ID)
  textField("material3/TextField", outlined = false)
  textField("material3/OutlinedTextField", outlined = true)
  register("material3/TimePicker") {
    val hour = integer("hour").coerceIn(0, 23)
    val minute = integer("minute").coerceIn(0, 59)
    val is24Hour = boolean("is24Hour")
    key(hour, minute, is24Hour) {
      val state =
        rememberTimePickerState(
          initialHour = hour,
          initialMinute = minute,
          is24Hour = is24Hour,
        )
      if (string("mode") == "input") TimeInput(state = state, modifier = modifier)
      else
        TimePicker(state = state, modifier = modifier, layoutType = TimePickerLayoutType.Vertical)
    }
  }
}

/** The type the enclosing `material3/NavigationSuiteScaffold` resolved for its frame. */
private val LocalNavigationSuiteType = compositionLocalOf {
  NavigationSuiteType.ShortNavigationBarCompact
}

/** `m3/card` in the style its `style` names: `filled` (the default), `elevated` or `outlined`. */
private fun CanvasAdapterRegistry.Builder.card(id: String) {
  register(id) {
    // Unset is negative, not zero: a flat (0dp) elevated card is a real choice.
    val elevationDp = float("elevationDp", -1f)
    when (string("style")) {
      "elevated" ->
        ElevatedCard(
          modifier = modifier,
          colors =
            CardDefaults.elevatedCardColors(
              containerColor =
                color("containerColor", MaterialTheme.colorScheme.surfaceContainerLow),
            ),
          elevation =
            if (elevationDp < 0f) CardDefaults.elevatedCardElevation()
            else CardDefaults.elevatedCardElevation(defaultElevation = elevationDp.dp),
        ) {
          Slot("content")
        }
      "outlined" ->
        OutlinedCard(
          modifier = modifier,
          colors =
            CardDefaults.outlinedCardColors(
              containerColor = color("containerColor", MaterialTheme.colorScheme.surface),
            ),
          elevation =
            if (elevationDp < 0f) CardDefaults.outlinedCardElevation()
            else CardDefaults.outlinedCardElevation(defaultElevation = elevationDp.dp),
        ) {
          Slot("content")
        }
      else ->
        Card(
          modifier = modifier,
          colors =
            CardDefaults.cardColors(
              containerColor = color("containerColor", MaterialTheme.colorScheme.surfaceContainer),
            ),
          elevation =
            if (elevationDp < 0f) CardDefaults.cardElevation()
            else CardDefaults.cardElevation(defaultElevation = elevationDp.dp),
        ) {
          Slot("content")
        }
    }
  }
}

/**
 * `m3/icon-button` in the style its `style` names: `standard` (the default), `filled`, `tonal` or
 * `outlined`.
 */
private fun CanvasAdapterRegistry.Builder.iconButton(id: String) {
  register(id) {
    val size = modifier.size(float("sizeDp", 48f).dp)
    val content: @Composable () -> Unit = { Slot("content") }
    when (string("style")) {
      "filled" -> FilledIconButton(::click, size, boolean("enabled", true), content = content)
      "tonal" -> FilledTonalIconButton(::click, size, boolean("enabled", true), content = content)
      "outlined" -> OutlinedIconButton(::click, size, boolean("enabled", true), content = content)
      else -> IconButton(::click, size, boolean("enabled", true), content = content)
    }
  }
}

private fun CanvasAdapterRegistry.Builder.icon(id: String) {
  register(id) {
    val key = string("iconKey")
    // In the browser an icon's vector is fetched from `icons/` on first use, so the synchronous
    // lookup answers null until then: wait for it rather than drawing "?" for every known icon.
    val vector = rememberGoogleMaterialIconVector(key)
    if (vector == null) {
      if (googleMaterialIcon(key) == null) Text("?", modifier.size(float("sizeDp", 24f).dp))
      else Box(modifier.size(float("sizeDp", 24f).dp))
    } else
      Icon(
        vector,
        string("contentDescription").ifEmpty { null },
        modifier.size(float("sizeDp", 24f).dp),
        tint = color("color", MaterialTheme.colorScheme.onSurface),
      )
  }
}

private fun CanvasAdapterRegistry.Builder.text(id: String) {
  register(id) {
    Text(
      text = string("text"),
      modifier = modifier,
      color = color("color", Color.Unspecified),
      style = textStyle(),
      fontWeight = fontWeight(),
      fontStyle = fontStyle(),
      fontSize = float("fontSizeSp").takeIf { it > 0f }?.sp ?: TextUnit.Unspecified,
      lineHeight = float("lineHeightSp").takeIf { it > 0f }?.sp ?: TextUnit.Unspecified,
      letterSpacing =
        float("letterSpacingSp").takeIf { "letterSpacingSp" in node.properties }?.sp
          ?: TextUnit.Unspecified,
      textDecoration = textDecoration(),
      textAlign = textAlign(),
      minLines = integer("minLines", 1).coerceAtLeast(1),
      maxLines = integer("maxLines", Int.MAX_VALUE).coerceAtLeast(1),
      softWrap = boolean("softWrap", true),
      overflow = textOverflow(),
      onTextLayout = ::recordTextLayout,
    )
  }
}

/**
 * flexpress's `VariableFontText`, stood in for by Material's `Text` as the editor's canvas does
 * (`variableFontTextStyle` in compose-ui-builder). flexpress draws from the font's outlines and
 * runs on the JVM only, so the canvas sets the same vendored file — this runtime's `fonts/`, copied
 * from compose-ui-builder's `assets/rc-fonts` — through the platform text stack, instanced at the
 * node's axes. Until the family loads, `wght` is the text weight.
 */
private fun CanvasAdapterRegistry.Builder.variableFontText(id: String) {
  register(id) {
    val font = VariableFontText.Font.fromWire(string("font")) ?: VariableFontText.Font.RobotoFlex
    val axes =
      font.axes
        .filter { it.property in node.properties }
        .map { FontSettings.Axis(it.tag, float(it.property, it.default)) }
    val weight = axes.firstOrNull { it.tag == "wght" }?.value
    val registry = LocalUiBuilderFontRegistry.current
    LaunchedEffect(registry, font) { registry?.request(font.family) }
    val families = LocalUiBuilderFontFamilies.current
    val variants = LocalUiBuilderFontVariants.current
    val instance =
      families[font.family]?.let { loaded ->
        if (axes.isEmpty()) loaded else variants?.variant(font.family, axes)
      }
    // A fresh style, as `M3VariableFontText` uses: the theme's body style would carry its line
    // height and letter spacing onto large variable text.
    val base =
      TextStyle(fontSize = float("fontSizeSp").takeIf { it > 0f }?.sp ?: VARIABLE_FONT_TEXT_SIZE)
    val style =
      when {
        // The axis is the weight: a synthesised bold over `wght` 800 would be two bolds.
        instance != null && weight != null ->
          base.copy(fontFamily = instance, fontSynthesis = base.fontSynthesis.withoutWeight())
        instance != null -> base.copy(fontFamily = instance)
        weight != null -> base.copy(fontWeight = FontWeight(weight.roundToInt().coerceIn(1, 1000)))
        else -> base
      }
    Text(
      text = string("text"),
      modifier = modifier,
      color = color("color", Color.Unspecified),
      style = style,
      onTextLayout = ::recordTextLayout,
    )
  }
}

private val VARIABLE_FONT_TEXT_SIZE = 32.sp

/** Weight synthesis off, style synthesis as it was; unset is Compose's default, both. */
private fun FontSynthesis?.withoutWeight(): FontSynthesis =
  if (this == null || this == FontSynthesis.All || this == FontSynthesis.Style) FontSynthesis.Style
  else FontSynthesis.None

private fun CanvasAdapterRegistry.Builder.textField(id: String, outlined: Boolean) {
  register(id) {
    val content: @Composable (String, (String) -> Unit) -> Unit = { value, change ->
      if (outlined) {
        OutlinedTextField(
          value,
          change,
          modifier,
          enabled = boolean("enabled", true),
          readOnly = boolean("readOnly"),
          label = optional("label"),
          placeholder = optional("placeholder"),
          supportingText = optional("supportingText"),
          leadingIcon = optional("leadingIcon"),
          trailingIcon = optional("trailingIcon"),
          isError = boolean("isError"),
          singleLine = boolean("singleLine", true),
        )
      } else {
        TextField(
          value,
          change,
          modifier,
          enabled = boolean("enabled", true),
          readOnly = boolean("readOnly"),
          label = optional("label"),
          placeholder = optional("placeholder"),
          supportingText = optional("supportingText"),
          leadingIcon = optional("leadingIcon"),
          trailingIcon = optional("trailingIcon"),
          isError = boolean("isError"),
          singleLine = boolean("singleLine", true),
        )
      }
    }
    content(string("value")) { updateBoundState("value", it) }
  }
}

private fun CanvasNodeScope.click() = dispatch("click")

@Composable
private fun CanvasNodeScope.optional(name: String): (@Composable () -> Unit)? {
  if (itemCount(name) == 0) return null
  return { Slot(name) }
}

@Composable
private fun CanvasNodeScope.color(name: String, fallback: Color): Color =
  materialColor(string(name), fallback)

@Composable
private fun CanvasNodeScope.textStyle(): TextStyle =
  when (string("style")) {
    "displayLarge" -> MaterialTheme.typography.displayLarge
    "displayMedium" -> MaterialTheme.typography.displayMedium
    "displaySmall" -> MaterialTheme.typography.displaySmall
    "headlineLarge" -> MaterialTheme.typography.headlineLarge
    "headlineMedium" -> MaterialTheme.typography.headlineMedium
    "headlineSmall" -> MaterialTheme.typography.headlineSmall
    "titleLarge" -> MaterialTheme.typography.titleLarge
    "titleMedium" -> MaterialTheme.typography.titleMedium
    "titleSmall" -> MaterialTheme.typography.titleSmall
    "bodyLarge" -> MaterialTheme.typography.bodyLarge
    "bodyMedium" -> MaterialTheme.typography.bodyMedium
    "bodySmall" -> MaterialTheme.typography.bodySmall
    "labelLarge" -> MaterialTheme.typography.labelLarge
    "labelMedium" -> MaterialTheme.typography.labelMedium
    "labelSmall" -> MaterialTheme.typography.labelSmall
    else -> TextStyle.Default
  }

private fun CanvasNodeScope.fontWeight(): FontWeight? =
  when (string("fontWeight")) {
    "thin" -> FontWeight.Thin
    "extraLight" -> FontWeight.ExtraLight
    "light" -> FontWeight.Light
    "medium" -> FontWeight.Medium
    "semiBold" -> FontWeight.SemiBold
    "bold" -> FontWeight.Bold
    "extraBold" -> FontWeight.ExtraBold
    "black" -> FontWeight.Black
    "normal" -> FontWeight.Normal
    else -> null
  }

private fun CanvasNodeScope.fontStyle(): FontStyle? =
  when (string("fontStyle")) {
    "italic" -> FontStyle.Italic
    "normal" -> FontStyle.Normal
    else -> null
  }

private fun CanvasNodeScope.textOverflow(): TextOverflow =
  when (string("overflow")) {
    "ellipsis" -> TextOverflow.Ellipsis
    "visible" -> TextOverflow.Visible
    else -> TextOverflow.Clip
  }

private fun CanvasNodeScope.textAlign(): TextAlign? =
  when (string("textAlign")) {
    "left" -> TextAlign.Left
    "right" -> TextAlign.Right
    "center" -> TextAlign.Center
    "justify" -> TextAlign.Justify
    "start" -> TextAlign.Start
    "end" -> TextAlign.End
    else -> null
  }

private fun CanvasNodeScope.textDecoration(): TextDecoration? =
  when (string("textDecoration")) {
    "underline" -> TextDecoration.Underline
    "lineThrough" -> TextDecoration.LineThrough
    else -> null
  }

/** Gregorian civil date to Unix epoch milliseconds, without a JVM-only date dependency. */
private fun String.toEpochMillisOrNull(): Long? {
  val parts = split('-')
  if (parts.size != 3) return null
  var year = parts[0].toIntOrNull() ?: return null
  val month = parts[1].toIntOrNull()?.takeIf { it in 1..12 } ?: return null
  val day = parts[2].toIntOrNull()?.takeIf { it in 1..31 } ?: return null
  year -= if (month <= 2) 1 else 0
  val era = if (year >= 0) year / 400 else (year - 399) / 400
  val yearOfEra = year - era * 400
  val shiftedMonth = month + if (month > 2) -3 else 9
  val dayOfYear = (153 * shiftedMonth + 2) / 5 + day - 1
  val dayOfEra = yearOfEra * 365 + yearOfEra / 4 - yearOfEra / 100 + dayOfYear
  return (era * 146097L + dayOfEra - 719468L) * 86_400_000L
}
