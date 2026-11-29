# Component overview

All public APIs grouped by package. Every component must be wrapped in `SmartisanTheme`.

[中文](组件总览.md) · **English**

- [Theme and core capabilities](#theme-and-core-capabilities)
- [Basic components](#basic-components-basic)
- [Controls](#controls-control)
- [Input](#input-input)
- [Layout](#layout-layout)
- [List interaction](#list-interaction-list)
- [Overlays](#overlays-overlay)
- [Clock](#clock-clock)
- [Icons](#icons)

---

## Theme and core capabilities

### `cc.wuersan008.smartisanx.core.theme`

| API | Description |
| --- | --- |
| `SmartisanTheme(colors, typography, shapes, content)` | Provides the theme, **light by default** |
| `SmartisanTheme(controller, typography, shapes, content)` | Controller-based, switchable at runtime |
| `rememberSmartisanThemeController(mode)` | Creates a `SmartisanThemeController`, defaults to `Light` |
| `SmartisanThemeController.colorSchemeMode` | `System` / `Light` / `Dark` (**dark is experimental** — the original had no dark mode) |
| `SmartisanThemeController.isDark()` / `colors()` | Current state |
| `lightSmartisanColors()` / `darkSmartisanColors()` | Default palettes (dark is experimental) |
| `SmartisanColors` | 31 semantic colors (see [Theme.md](Theme.md)) |
| `SmartisanTypography` | 12 text styles |
| `SmartisanShapes` | 7 shapes |
| `SmartisanDimens` | Dimension tokens |

### `cc.wuersan008.smartisanx.core.anim`

| API | Description |
| --- | --- |
| `SmartisanMotion.EaseInOut` | The original cosine ease-in-out |
| `SmartisanMotion.easeInOut(durationMillis)` | Convenience `TweenSpec` |
| `SmartisanMotion.PressSpring` / `SettleSpring` / `OffsetSpring` | Spring specs |
| `SmartisanMotion.switchSettleMillis(position, target)` | Switch knob settle duration |
| `SmartisanMotionSpec` / `LocalSmartisanMotion` | Replace the motion specs wholesale |

### `cc.wuersan008.smartisanx.core.interaction`

```kotlin
@Composable fun InteractionSource.collectSmartisanPressedAsState(): State<Boolean>
@Composable fun smartisanClick(onClick: () -> Unit): () -> Unit
@Composable fun smartisanHaptic(): () -> Unit
@Composable fun rememberSmartisanInteractionSource(): MutableInteractionSource
@Composable fun Modifier.smartisanClickable(
    interactionSource: MutableInteractionSource? = null,
    enabled: Boolean = true,
    role: Role? = Role.Button,
    onClickLabel: String? = null,
    onClick: () -> Unit,
): Modifier
```

`collectSmartisanPressedAsState` keeps a "press and release within the same frame" tap visible, and
uses the same duration as the platform's `ViewConfiguration.getPressedStateDuration()`.

### `cc.wuersan008.smartisanx.core.utils`

```kotlin
@Composable fun rememberSmartisanDrawablePainter(
    @DrawableRes drawableRes: Int,
    enabled: Boolean = true, pressed: Boolean = false, selected: Boolean = false,
    focused: Boolean = false, checked: Boolean = false, activated: Boolean = false,
): Painter

fun Modifier.smartisanPainterBackground(painter: Painter): Modifier
@Composable fun Modifier.smartisanDrawableBackground(...): Modifier
fun Modifier.smartisanProjectedShadow(elevation: Dp = 1.dp, shape: Shape = RectangleShape): Modifier
fun Modifier.smartisanTopMargin(margin: Dp): Modifier
fun smartisanDrawableState(...): IntArray
```

Use these to draw your own selectors / NinePatches on the Compose canvas. State mapping and layout
direction handling match the original `View` behaviour.

---

## Basic components (`basic`)

```kotlin
@Composable fun SmartisanSurface(
    modifier: Modifier = Modifier, shape: Shape = RectangleShape,
    color: Color = LocalSmartisanColors.current.surface,
    contentColor: Color = smartisanContentColorFor(color),
    border: BorderStroke? = null, content: @Composable () -> Unit,
)

@Composable fun SmartisanText(
    text: String, modifier: Modifier = Modifier,
    style: TextStyle = LocalSmartisanTypography.current.body,
    color: Color = Color.Unspecified, fontWeight: FontWeight? = null,
    fontSize: TextUnit = TextUnit.Unspecified, textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE, minLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
)

@Composable fun SmartisanPixelText(text: String, size: Dp, ...)

@Composable fun SmartisanIcon(
    imageVector: ImageVector, contentDescription: String?,
    modifier: Modifier = Modifier, tint: Color = Color.Unspecified, size: Dp = 24.dp,
)

@Composable fun SmartisanIconButton(
    onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    size: Dp = SmartisanDimens.IconSize, contentDescription: String? = null,
    pressedScale: Float = SmartisanMotion.PressedScale, content: @Composable () -> Unit,
)

@Composable fun SmartisanDivider(modifier, color, thickness, startIndent, endIndent)
@Composable fun SmartisanRowDivider(modifier, startIndent, endIndent)
```

`SmartisanText` has both `String` and `AnnotatedString` overloads. Its color defaults to
`LocalSmartisanContentColor` (written by `SmartisanSurface`) and falls back to `textPrimary` when
unset. `SmartisanPixelText` reproduces the original `TextView` behaviour of rounding a dp font size
to whole physical pixels.

### Page transitions (`SmartisanPageTransition` / `SmartisanModalPageTransition`)

```kotlin
@Composable fun SmartisanPageTransition(
    secondary: Boolean, modifier: Modifier = Modifier,
    primary: @Composable () -> Unit, secondaryContent: @Composable () -> Unit,
)

@Composable fun SmartisanModalPageTransition(
    visible: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit,
)
```

- Durations and easings are copied from the Music revival's `SmartisanNavigationDuration` and
  `PageStackTransition`: opening uses `Smooth` = `(1 - cos(t*pi)) / 2` and closing uses
  `Decelerate` = `1 - (1-t)^2`. The original XML interpolators are exposed as well:
  `decelerate_cubic` (page-level push up / slide down), `decelerate_interpolator` (dialog scale-in)
  and `accelerate_interpolator` (bottom menu exit).
- `SmartisanPageTransition` reproduces `PageStackTransition` — the incoming page slides in from the
  right while the outgoing one steps aside to the left, with `secondary` selecting the page;
  `SmartisanModalPageTransition` reproduces the dialog-style scale + fade enter/exit.

---

## Controls (`control`)

```kotlin
@Composable fun SmartisanSwitch(
    checked: Boolean, onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier, enabled: Boolean = true, hapticsEnabled: Boolean = true,
)

@Composable fun SmartisanSwitchRow(
    text: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier, enabled: Boolean = true, summary: String? = null,
)

@Composable fun SmartisanCheckbox(
    checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier, enabled: Boolean = true,
    selectorRes: Int = CheckboxSelector, markSize: Dp = CheckboxMarkSize,
)
@Composable fun Modifier.smartisanCheckboxBounds(onBounds: (Rect?) -> Unit): Modifier

@Composable fun SmartisanRadioButton(selected: Boolean, onClick: (() -> Unit)?, modifier, enabled)
@Composable fun SmartisanRadioRow(text: String, selected: Boolean, onClick: () -> Unit, modifier, enabled)

enum class SmartisanButtonStyle { Accent, Neutral, Text }

@Composable fun SmartisanButton(
    text: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    enabled: Boolean = true, style: SmartisanButtonStyle = SmartisanButtonStyle.Accent,
    loading: Boolean = false,
)
@Composable fun SmartisanTextButton(text, onClick, modifier, enabled, color)

@Composable fun SmartisanRatingBar(
    rating: Int, onRatingChange: ((Int) -> Unit)?, modifier: Modifier = Modifier,
    starCount: Int = 5, enabled: Boolean = true, starSize: Dp = 24.dp,
)
fun smartisanRatingAt(x: Float, width: Float, starCount: Int = 5): Int

data class SmartisanButtonTabGroupItem(val text: String, val iconRes: Int? = null)

@Composable fun SmartisanButtonTabGroup(
    items: List<SmartisanButtonTabGroupItem>, selectedIndex: Int, onSelectedChange: (Int) -> Unit,
    modifier: Modifier = Modifier, hasGap: Boolean = false, alwaysKeepClickListen: Boolean = false,
    itemWidth: Dp? = null, disabledIndices: Set<Int> = emptySet(), contentColor: Color = Color.Unspecified,
)
@Composable fun SmartisanButtonTabGroup(items: List<String>, ...same, without icons...)

enum class SmartisanCalculatorButtonStyle { White, Grey, Black, GreyFocus, BlackFocus, DigitZero, Equal }

@Composable fun SmartisanCalculatorButton(
    iconRes: Int, onClick: () -> Unit, modifier: Modifier = Modifier,
    style: SmartisanCalculatorButtonStyle = SmartisanCalculatorButtonStyle.White,
    highlighted: Boolean = false, onRepeat: (() -> Unit)? = null,
    contentDescription: String? = null,
    iconPadding: PaddingValues = rememberSmartisanDrawablePadding(style.backgroundRes(highlighted)),
)

object SmartisanCalculatorDrawables {
    val InputCell: Int; val ResultCell: Int; val Error: Int; val Comma: Int; val Point: Int
    val InputMinus: Int; val InputNegative: Int; val MoreDigit: Int
    val InputGlyphs: Map<Char, Int>; val ResultGlyphs: Map<Char, Int>
}

object SmartisanCalculatorDisplayDefaults {
    val InputHorizontalMargin: Dp; val ResultHorizontalMargin: Dp
    val InputBottomMargin: Dp; val ResultBottomMargin: Dp
    val InputGlyphGap: Dp; val CommaMargin: Dp
    val TypeBoxHorizontalMargin: Dp; val TypeBoxTopMargin: Dp; val TypeBoxHeight: Dp
}

@Composable fun SmartisanCalculatorDisplay(
    expression: String, result: String, modifier: Modifier = Modifier,
    isError: Boolean = false, contentDescription: String? = null,
)

@Composable fun SmartisanNumberPicker(
    value: Int, onValueChange: (Int) -> Unit, modifier: Modifier = Modifier,
    minValue: Int = 0, maxValue: Int = 9, wrap: Boolean = true,
    formatter: (Int) -> String = { it.toString() }, unit: String? = null,
    visibleCount: Int = 5, itemHeight: Dp = 40.dp, showSelectionLines: Boolean = true,
    unitColor: Color = Color.Unspecified, hapticFeedbackOnChange: Boolean = true,
)

data class SmartisanPageIndicatorIcon(val normalRes: Int, val selectedRes: Int)

@Composable fun SmartisanPageIndicator(
    pageCount: Int, currentPage: Int, modifier: Modifier = Modifier, radius: Dp = 2.dp,
    pageColor: Color = Color.Unspecified, selectedColor: Color = Color.Unspecified,
    icons: List<SmartisanPageIndicatorIcon> = emptyList(), contentDescription: String? = null,
)

enum class SmartisanProgressState { Download, Pause, Retry, Processing }

@Composable fun SmartisanProgressIndicator(
    progress: Int, modifier: Modifier = Modifier,
    state: SmartisanProgressState = SmartisanProgressState.Download,
    size: Dp = 36.dp, innerCircleRadius: Dp = 15.dp,
    backRingWidth: Dp = 2.dp, foreRingWidth: Dp = 1.3333334.dp,
    backProgressStartColor: Color = Color.Unspecified, backProgressEndColor: Color = Color.Unspecified,
    foreProgressStartColor: Color = Color.Unspecified, foreProgressEndColor: Color = Color.Unspecified,
    failedProgressColor: Color = Color.Unspecified,
)

@Composable fun SmartisanTips(
    text: String, modifier: Modifier = Modifier,
    color: Color = Color.Unspecified, showShadow: Boolean = true,
)

@Composable fun SmartisanSpinner(
    text: String, modifier: Modifier = Modifier, style: SmartisanSpinnerStyle = SmartisanSpinnerStyle.Drop,
    subText: String? = null, leftIconRes: Int? = null, enabled: Boolean = true,
    textColor: Color = Color.Unspecified, textSize: TextUnit = TextUnit.Unspecified,
)

@Composable fun SmartisanMarqueeText(
    title: String, modifier: Modifier = Modifier, subTitle: String? = null,
    titleColor: Color = ..., subTitleColor: Color = ..., titleTextSize: TextUnit = ..., ...
)

@Composable fun SmartisanSelectionMark(
    selected: Boolean, modifier: Modifier = Modifier,
    enabled: Boolean = true, pressed: Boolean = false, size: Dp = 28.dp,
)

@Composable fun SmartisanCircleProgress(
    progress: Float?, modifier: Modifier = Modifier, size: Dp = ...,
    arcColor: Color = ..., state: SmartisanCircleProgressState? = null, stateIconSize: Dp = ...,
)
@Composable fun SmartisanCircleProgressIndeterminate(modifier, size, arcColor, durationMillis, state, ...)
@Composable fun SmartisanCircleProgressLarge(modifier, size: Dp = 72.dp, durationMillis: Int = 1000, contentDescription)
@Composable fun SmartisanCircleProgressPopup(visible: Boolean, modifier, size, arcColor, durationMillis, contentDescription)

@Composable fun SmartisanDatePicker(
    year: Int, month: Int, day: Int, onDateChange: (year: Int, month: Int, day: Int) -> Unit,
    modifier: Modifier = Modifier, minYear: Int = ..., maxYear: Int = ...,
    variant: SmartisanPickerVariant = SmartisanPickerVariant.Enhanced,
)
@Composable fun SmartisanDatePickerDialog(
    year, month, day, onDateChange, onDismissRequest, modifier,
    onConfirm: (year: Int, month: Int, day: Int) -> Unit = ..., minYear, maxYear, variant,
)
@Composable fun SmartisanDateTimePicker(timeMillis, onDateTimeChange, modifier, minTimeMillis, maxTimeMillis, variant, visibleCount)
@Composable fun SmartisanDateTimePickerDialog(timeMillis, onDateTimeChange, onDismissRequest, modifier, onConfirm, minTimeMillis, maxTimeMillis, title, visibleCount)
@Composable fun SmartisanTimePickerDialog(
    hour: Int, minute: Int, onTimeChange: (hour: Int, minute: Int) -> Unit, onDismissRequest,
    modifier, onConfirm: (hour: Int, minute: Int) -> Unit = ..., is24Hour: Boolean = ...,
)

@Composable fun SmartisanCalendar(
    selectedDate: LocalDate, onDateSelected: (LocalDate) -> Unit, modifier: Modifier = Modifier,
    minDate: LocalDate = SmartisanCalendarDefaults.MinDate, maxDate: LocalDate = ...MaxDate,
    firstDayOfWeek: DayOfWeek? = null, singleWeek: Boolean = false,
    today: LocalDate = LocalDate.now(), showTitleBar: Boolean = true, hasFocus: Boolean = true,
    onTitleClick: (() -> Unit)? = null, enabled: Boolean = true,
)
object SmartisanCalendarDefaults   // title bar 48dp / title 174.6dp / arrows 57dp inset + 51dp / weekday row 29.3dp / row 44dp / single week 67.6dp / baseline 30dp -> 38dp ...

data class SmartisanPreviewOption(@DrawableRes previewRes: Int, title: String? = null)
const val SmartisanPreviewOptionsInvalid = -1

data class SmartisanActionButton(
    text: String? = null, @DrawableRes iconRes: Int? = null, enabled: Boolean = true,
    contentDescription: String? = null, onClick: () -> Unit,
)
@Composable fun SmartisanActionButtonGroup(
    actions: List<SmartisanActionButton>, modifier: Modifier = Modifier,
    leftAction: SmartisanActionButton? = null, rightAction: SmartisanActionButton? = null,
    showShadow: Boolean = true, includeNavigationBar: Boolean = true,
    @DrawableRes barRes: Int = SmartisanDrawables.SecondaryBarBackground,
    @DrawableRes shadowRes: Int = SmartisanDrawables.ActionButtonGroupShadow,
)
object SmartisanActionButtonGroupDefaults   // bar 48dp / text button as tall as the bar (48dp), min 66dp / icon button 60x48dp / gaps 6dp / text 13.5sp ...

@Composable fun SmartisanDialogAppInfo(title, summary: String? = null, modifier, @DrawableRes iconRes: Int? = null)
@Composable fun SmartisanDialogSectionGroup(primaryTitle, modifier, subtitle: String? = null, message: String? = null)
@Composable fun SmartisanDialogSingleChoiceRow(
    title: String, selected: Boolean, modifier: Modifier = Modifier, summary: String? = null,
    onClick: (() -> Unit)? = null, @DrawableRes checkRes: Int = R.drawable.selector_radio_choice,
)
object SmartisanDialogPatternDefaults   // icon 36dp / single-choice row 60dp / section gap 18dp / 15sp + 12.5sp + 16sp ...

enum class SmartisanProgressBarState { Normal, Failed, Unfocused, Disabled }
@Composable fun SmartisanProgressBar(
    progress: Float, modifier: Modifier = Modifier, secondaryProgress: Float = 0f,
    state: SmartisanProgressBarState = SmartisanProgressBarState.Normal, thin: Boolean = false,
)
object SmartisanProgressBarDefaults   // 8.67dp tall (thin 6.67dp) / 1dp inset on the progress layer ...

@Composable fun SmartisanPreviewOptions(
    left: SmartisanPreviewOption, right: SmartisanPreviewOption,
    checkedIndex: Int, onCheckedChange: (Int) -> Unit, modifier: Modifier = Modifier,
    headTitle: String? = null, enabled: Boolean = true,
    @DrawableRes backgroundRes: Int? = SmartisanDrawables.PreviewOptionsTwo,
    @DrawableRes checkRes: Int = SmartisanDrawables.PreviewCheckSelector,
)
@Composable fun SmartisanPreviewOptionCell(option, checked, modifier, enabled, checkRes, onClick)
```

`SmartisanSwitch` reproduces all the behaviour of the original switch: a shadow appears on press and
fades out along a cosine curve on release, the knob can be dragged after pressing, the settle
duration scales with the travel distance, and a haptic fires on release.

`SmartisanSwitchRow` binds the row and the switch to a single state, so tapping the row and tapping
the switch each fire exactly one callback.

### Ported original controls

These components come straight from the custom views of the stock APKs; the bitmaps, shadows, animation
durations and interpolators are copied from the originals:

| Component | Original class | Apps using it |
| --- | --- | --- |
| `SmartisanButtonTabGroup` | `smartisanos.widget.ButtonTabGroup` | Calendar, Messages, Music, Notes, Recorder (5) |
| `SmartisanNumberPicker` | `SmartisanNumberPicker` / `SmartisanNumberPickerEx` | Clock, Music (2) |
| `SmartisanPageIndicator` | `smartisanos.app.IndicatorView` | Calendar, Notes (2) |
| `SmartisanProgressIndicator` | `smartisanos.widget.DownloadProgressView` | Calendar, Mail (2) |
| `SmartisanTips` | `smartisanos.widget.TipsView` | Calendar, Mail (2) |
| `SmartisanCalculatorButton` | `com.smartisanos.calculator.HammerButton` | Calculator (1) |
| `SmartisanCalculatorDisplay` | `com.smartisanos.calculator.DisplayInputView` / `DisplayResultView` | Calculator (dot-matrix input line + segmented result line) |
| `SmartisanSelectionMark` | The original radio check bitmap (`btn_selected_on_smartisanos_light` / `ringtone_picker_radio_normal`, the same 80x80 blue tick in this library) | Music, Clock (2) |
| `SmartisanSpinner` | `smartisanos.widget.SmartisanSpinnerView` | framework dropdown (Settings etc.; no layout file, the original builds it in code) |
| the `SmartisanCircleProgress` family | `smartisanos.widget.CircleProgressView` / `CircleProgressPopup` | framework circular progress (download, pause, retry, processing) |
| `SmartisanChips` / `SmartisanChip` | `smartisanos.widget.ChipsView` / `ShadowChipsView` | framework chips (contact tags, search history, hot words) |
| `SmartisanMarqueeText` | `smartisanos.widget.SmartisanMarqueeView` | framework (title/subtitle marquee in title bars and the player) |
| the `SmartisanDatePicker` family | `SmartisanDatePicker[Ex]` / `SmartisanDatePicker[Ex]Dialog` / `SmartisanDateTimePicker[Dialog]` | Calendar, Settings, Notes, Clock (including "jump to date") |
| `SmartisanTimePickerDialog` | `smartisanos.widget.SmartisanTimePickerDialog` / `SmartisanTimePickerExDialog` | Clock, Calendar |
| `SmartisanPreviewOptions` / `SmartisanPreviewOptionCell` | `smartisanos.widget.PreviewOptionsCheckView` / `PreviewOptionView` | framework-wide (the two-column preview options in Settings) |
| `SmartisanCalendar` | `smartisanos.widget.calendar.CalendarView` / `MonthWeekEventsView` / `MonthByWeekAdapter` / `DragViewSwitcher` / `NormalDayCellDrawer` | Calendar, Notes / Reminders (framework-wide) |
| `SmartisanActionButtonGroup` | `smartisanos.widget.ActionButtonGroup` / `ButtonGroup` / `ShadowButton` / `ShadowComponent` | Settings, File Manager, Notes (the multi-select / batch-action bar at the bottom) |
| `SmartisanDialogAppInfo` / `SmartisanDialogSectionGroup` / `SmartisanDialogSingleChoiceRow` | `smartisanos.widget.DialogPatternAppInfoLayout` / `DialogPatternSectionGroup` / `DialogPatternTwoLineSingleChoice` | framework-wide dialog content patterns (app info / three-part note / two-line single choice) |
| `SmartisanProgressBar` | `drawable/progress_horizontal_drawable_*` + `progress_*_smartisanos` (File Manager `FileManagerSmartisan.apk`) | Horizontal progress bar (normal / failed / unfocused / disabled plus a thin variant, with a secondary track) |
| `SmartisanSmoothSeekBar` | `smartisanos.widget.SmoothSeekBar` | Settings and others (framework-wide slider) |
| `SmartisanIconSlider` | `smartisanos.widget.SliderWithIcons` | Settings and others (slider with end icons) |

`SmartisanNumberPicker` does not reimplement the wheel: it reuses `SmartisanWheelPicker` (which gained the
original's cyclic scrolling `wrap` in this change) and only adds the original's min/max range, formatter and
highlighted unit suffix semantics.

`SmartisanButtonTabGroup` uses the original `selector_small_btn_filter_left / _middle / _right` and
`selector_small_btn_standard` bitmaps, overlaps adjacent segments by the original
`button_tab_group_each_gap = 6dp`, and takes its text shadow from `color/filter_button_text_shadow_colors`.

`SmartisanCalculatorButton` gets its press offset from the original selectors themselves (the pressed bitmap is
inset by about 1dp), draws the highlight badge at the original `highlight_padding_right / top` (portrait and
landscape differ), and repeats on long press at the original `500ms` delay then `150ms` intervals.
The key faces are drawn `fitCenter` (the default `scaleType` of the original
`HammerButton extends ImageButton`), and before drawing they eat the padding the background 9-patch declares
(`btn_white_n.9.png` is 6px left/right, 1px top, 20px bottom) — that is how the original `ImageButton` uses a
background padding, and that bottom 20px is exactly why the original digits sit **slightly above the key's
centre** (measured at 560dpi: 74dp keys, the digit ink's centre is 10.3dp above the key's centre, i.e. 13.9%
of the key height).

`SmartisanCalculatorDisplay` is the original calculator's **dot-matrix display**: the original draws every
character as a small bitmap instead of using text. The input line comes from `DisplayInputView` and uses
`dot_array_*` (53 assets, 38x46px each) — the whole row is first tiled with the dot cell background
`dot_array_bg`, then the glyphs are drawn right to left with a `display_input_gap = 3dp` gap; the result line
comes from `DisplayResultView` and uses `pic*` (18 assets, 90x114px each) — every cell is filled with `pic_bg`
before the segmented glyph goes on top, a `comma` is inserted every three digits, the decimal `point` is drawn
at the cell's bottom right corner without taking a cell, the remaining space to the left keeps being tiled with
`pic_bg`, and the error state draws the five-cell-wide `pic_error`. Line heights are the assets' own heights
(the original's `onMeasure` is `setMeasuredDimension(width, glyphHeight)`) and the spacing is copied from the
original dimens: `input_field_bottom = 20dp` between the lines, `result_field_bottom = 26dp` below the result,
`display_input_view_margin_right = 19dp` and `display_result_view_margin_right = 16dp` on the sides.
Both asset sets are pixel-identical in `drawable-400dpi` and `drawable-xxhdpi` (this library copies both), so
the same glyph yields a different dp size per density bucket (90px is 30dp in the xxhdpi bucket and 36dp in the
400dpi bucket), exactly like the original. The original input line can be dragged left and right
(`movePosition`); this component is always right-aligned and clips the left overflow (the original's `an = 0`
initial state).

Some colours and radii of `SmartisanPageIndicator` and `SmartisanProgressIndicator` live in the
**Smartisan private framework** (not available here), so they fall back to theme semantic colours and a 2dp
radius, all overridable per parameter.

### Horizontal progress bar (`SmartisanProgressBar`)

```kotlin
@Composable fun SmartisanProgressBar(
    progress: Float, secondaryProgress: Float = 0f,
    state: SmartisanProgressBarState = Normal, thin: Boolean = false, modifier: Modifier = Modifier,
)
```

- The original ships no custom view here: it uses the platform `ProgressBar` with a whole set of
  9-patch layer-lists (`progress_horizontal_drawable_{normal,failed,unfocus}` plus thin variants) — a
  `progress_track_smartisanos` track (26px = 8.67dp intrinsic, thin 20px = 6.67dp), a
  `progress_smartisanos` fill (one bitmap each for failed / unfocused / disabled) and a
  `secondary_progress_smartisanos` secondary track, with the fill inset 1dp on each side (the original
  layer-lists hard-code `android:left/right="1dp"`).
- The assets come from the File Manager (the dump's `FileManagerSmartisan.apk`) and the library draws
  the same three layers.

### Dialog content patterns (`SmartisanDialogAppInfo` / `SmartisanDialogSectionGroup` / `SmartisanDialogSingleChoiceRow`)

```kotlin
@Composable fun SmartisanDialogAppInfo(title, summary: String? = null, modifier, iconRes: Int? = null)
@Composable fun SmartisanDialogSectionGroup(primaryTitle, modifier, subtitle: String? = null, message: String? = null)
@Composable fun SmartisanDialogSingleChoiceRow(title, selected, modifier, summary, onClick, checkRes)
```

- The framework turned three kinds of dialog content into fixed custom views plus layouts and styles
  (app info / three-part note / two-line single choice), and every app's dialogs use them, so the
  layouts are identical across the system. All three are copied here: app info is a 36dp icon, a 12dp
  gap and two lines (16sp bold `#9a000000` over 12.5sp `#66000000`, both single-line ellipsised); the
  three-part note is a 15sp bold primary title, a 12.5sp subtitle and a 16sp message with 20dp / 18dp
  side padding and an 18dp gap (`dlg_section_vertical_space`); the two-line single-choice row is 60dp
  tall (`dlg_single_choice_height_has_summary`) with 20dp / 6dp padding and a `selector_radio_choice`
  mark on the end that takes no space when unselected.
- Differences from the original: the row's text colour comes from the theme here (the original reads the
  system theme's `?android:textColorAlertDialogListItem`), and the check mark defaults to the same
  `selector_radio_choice` asset but can be swapped for `SmartisanSelectionMark`.

### Action button group (`SmartisanActionButtonGroup`)

```kotlin
@Composable fun SmartisanActionButtonGroup(
    actions: List<SmartisanActionButton>,       // 1-4 text buttons, background picked by position
    modifier: Modifier = Modifier,
    leftAction: SmartisanActionButton? = null,  // 60x48dp icon button at the start
    rightAction: SmartisanActionButton? = null, // 60x48dp icon button at the end
    showShadow: Boolean = true,                 // the shadow above the bar
    includeNavigationBar: Boolean = true,       // navigation bar height as the bar's own padding (bar background reaches the screen bottom)
    barRes: Int = SmartisanDrawables.SecondaryBarBackground,     // bar background
    shadowRes: Int = SmartisanDrawables.ActionButtonGroupShadow, // shadow asset
)
```

- This is the 48dp bar that Settings and File Manager pin to the bottom while multi-selecting
  (`secondary_bar` plus `smartisan_secondary_bar_shadow` above it): text buttons are as tall as the bar
  (the `filter_btn_*` asset is 92x146px = 30.7x48.7dp) and at least 66dp wide with 13.5sp bold
  single-line ellipsised text, and when there is more than one the
  background is picked by position from `selector_small_btn_filter_left` / `_middle` / `_right` (the
  same assets and text shadow as the segmented button group), while a single button uses
  `selector_small_btn_standard`. Icon buttons are a fixed 60x48dp with the icon inset 9dp from the
  start and 7dp from the end.
- Spacing: 6dp of bar padding at either end (`button_group_left_right_padding`), 6dp between buttons
  (`button_group_btn_gap`) and 12dp between an icon button and the text buttons
  (`action_button_left_margin`).
- The original's two layouts (icon on the left with up to four text buttons, or two text buttons with
  an icon on the right) are one API here; passing `rightAction` also left-aligns the text, which is
  what the original's `ACTION_MODE_BOTH` does with `setGravity(start|center)`. Disabled buttons use an
  overall alpha of 0.3, matching the original `ShadowButton`'s disabled bitmap plus 0.3 alpha.
- **System navigation bar**: `includeNavigationBar` (default `true`) takes the navigation bar height as
  the bar's own padding, so the bar background (the `secondary_bar` 9-patch stretches along its middle
  row) reaches the very bottom of the screen and stays visible under a transparent navigation bar while
  the buttons stay above it. Used as the `bottomBar` of `SmartisanScaffold` the scaffold adds no inset
  of its own; pass `false` when the bar is shown in the **middle** of a page instead.

### Calendar (`SmartisanCalendar`)

```kotlin
@Composable fun SmartisanCalendar(
    selectedDate: LocalDate, onDateSelected: (LocalDate) -> Unit, modifier: Modifier = Modifier,
    minDate: LocalDate = LocalDate.of(1970, 1, 1), maxDate: LocalDate = LocalDate.of(2037, 12, 31),
    firstDayOfWeek: DayOfWeek? = null,   // null = the original's country rule (US / Indonesia start on Sunday, everyone else on Monday)
    singleWeek: Boolean = false,         // the original adapter's single_week: keep only the selected week
    today: LocalDate = LocalDate.now(), showTitleBar: Boolean = true, hasFocus: Boolean = true,
    onTitleClick: (() -> Unit)? = null, enabled: Boolean = true,
)
```

- This is the month calendar from Notes / Reminders' "pick a reminder time" screen (every asset is named
  `remind_` something), and the whole drawing rule set is copied: **cells outside the displayed month are an
  8% grey block plus a white day number**, the white number being invisible on the grey block so that a
  glance shows only the shape of the month; **today's cell spells "today"** (14sp, while day numbers are
  18sp) with a blue pill when today is also the selected day and a light grey pill otherwise; the selected
  day gets its own blue pill, 1dp wider than the cell on each side and 1.4dp taller on top and bottom; the
  hairline between weeks comes from the row background asset itself (1.33dp of 10% black at its top and
  bottom).
- Metrics: 48dp title bar, 174.6dp-wide title (14dp bold, `#9a000000`), month arrows 51dp large inset 57dp
  from either edge, a 1dp separator below, a 29.3dp weekday row (10sp, 12.3dp side margins), 44dp rows and
  cells `(grid width + 0.8dp) / 7` wide; the grid's 12.3dp side padding comes from the content frame
  9-patch's own padding, the same number as the weekday row's margin, so the two line up exactly (verified
  pixel by pixel on device, see [ComponentVerification](ComponentVerification.md)).
- Switching months slides the whole block over 300ms (the four `anim/remind_week_*` files say 400ms but
  `SequenceAnimUtils` overrides it to 300ms). Pressing an arrow also moves the selection: it keeps the same
  day of month when it returns to the selected date's month and lands on the 1st otherwise (the original's
  `getMonthCalendarByOffset`).
- Known differences from the original: `java.time` instead of `Time` plus Julian days; **the vertical
  "month <-> single week" collapse gesture is not ported** — the original's `prepareFollowingView` returns
  false for the vertical direction (`changeKind == 2`), so it is a no-op there and the single-week view was
  only ever opened by the host changing an adapter parameter; this library exposes it as the explicit
  `singleWeek` parameter. The title uses the system time zone (the original reads Notes / Calendar's "home
  time zone" preference), and dead code (the `drawToday()` outline highlight, `mAnimateToday`, the unused
  `remind_today_blue_week_holo_light` asset) was not ported.

### framework sliders (`SmartisanSmoothSeekBar` / `SmartisanIconSlider`)

```kotlin
@Composable fun SmartisanSmoothSeekBar(
    value: Float, onValueChange: (Float) -> Unit, modifier: Modifier = Modifier,
    enabled: Boolean = true, steps: Int = 0,
    trackColor: Color = LocalSmartisanColors.current.divider,
    progressColor: Color = LocalSmartisanColors.current.accent,
    thumbRes: Int = R.drawable.progress_control,
    thumbDisabledRes: Int = R.drawable.progress_control_disabled,
    height: Dp = 48.dp, contentDescription: String? = null,
)

@Composable fun SmartisanIconSlider(
    value: Float, onValueChange: (Float) -> Unit, modifier: Modifier = Modifier,
    enabled: Boolean = true, steps: Int = 0,
    leading: (@Composable () -> Unit)? = null, trailing: (@Composable () -> Unit)? = null,
)

@Composable fun SmartisanSliderIcon(
    @DrawableRes res: Int, contentDescription: String?, modifier: Modifier = Modifier,
    size: Dp? = null, tint: Color = Color.Unspecified,
)
```

Notes:

- `SmartisanSmoothSeekBar` ports the framework's `smartisanos.widget.SmoothSeekBar` (Settings uses it for
  brightness, volume and font size); the library had **no slider at all** before this one. The thumb is the
  original `progress_control` / `progress_control_disabled` bitmap (the two states of
  `seekbar_scrubber_control_selector`) and the track is drawn by the control at 2dp.
- `SmartisanIconSlider` ports `SliderWithIcons` + `slider_with_icons_layout.xml`: the original layout holds
  only three layout rules (left icon `alignParentLeft` + centred, right icon `alignParentRight` + centred,
  slider `match_parent` between the two) and **no dimension constants**, so no `SmartisanDimens` entries
  were added; the slider itself is the `SeekBarStyle.Thin.LargeThumb.Actived` style, the thickest thumb of
  the `SeekBarStyle` family.
- The original end icons are `wrap_content` (drawn at their intrinsic bitmap size), which is what
  `SmartisanSliderIcon(size = null)` does; pass an explicit size (for example 26dp) to normalise them.
- The original quirk "show both icons or neither" (the constructor only calls `setImageResource` when
  `leftIconRes > 0 && rightIconRes > 0`) was not carried over: the Compose version has two optional slots
  and draws whichever you provide.
- Label, slider and both end icons are vertically centred; the result was verified pixel by pixel on a real
  device (see `ComponentVerification.md`).
- Icons do not grey out when disabled: the original only swaps the thumb for the disabled bitmap, and the
  caller decides how the icons look.
- `SmartisanPreviewOptions` ports the framework's `PreviewOptionsCheckView` (layout
  `preview_options_view_layout.xml`; each column is a `PreviewOptionView` built from
  `preview_single_option_layout.xml`): the head title is 13.5sp `#80000000` with a 30dp start indent and a
  307dp `maxWidth`, the two columns sit on the original 9-patch `preview_options_two` (**the divider
  between them comes from that 9-patch itself**, there is no separate divider view), and inside a column
  the preview image has an 11.5dp top margin, the title is 15sp and centred and the check badge sits at
  the image's top-right corner.
- Clicking follows the original `onClick`: clicking the column that is **already selected** does not fire
  the callback at all; when disabled the image, the title and the badge all go disabled (the badge turns
  into `preview_picture_selected_disable_solid` and the title becomes `#BABABA`). The original's
  `setAutoCheck(false)` is not needed in Compose: the caller owns the selection state and decides inside
  the callback.

---

## Input (`input`)

```kotlin
@Composable fun SmartisanSearchBar(
    query: String, onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier, expanded: Boolean = false,
    onExpandedChange: (Boolean) -> Unit = {}, placeholder: String = "",
    onCancel: () -> Unit = {}, onSearchIconClick: () -> Unit = {}, onSearch: () -> Unit = {},
    filterIconRes: Int? = null, onFilterClick: () -> Unit = {},
    secondaryFilterText: String? = null, onSecondaryFilterClick: () -> Unit = {},
    showLeftIcon: Boolean = true, showShadow: Boolean = true, enabled: Boolean = true,
    autoFocus: Boolean = true, withAnimation: Boolean = true,
    onAnimationStart: (() -> Unit)? = null, onAnimationEnd: (() -> Unit)? = null,
    fieldHeight: Dp = SmartisanInputDefaults.FieldHeight,
    keyboardOptions: KeyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
    keyboardActions: KeyboardActions? = null,
)

@Composable fun SmartisanAutoFitText(
    text: String, modifier: Modifier = Modifier,
    style: TextStyle = LocalSmartisanTypography.current.body, color: Color = Color.Unspecified,
    minFontSize: TextUnit = 12.sp, maxFontSize: TextUnit = TextUnit.Unspecified,
    maxLines: Int = 1, overflow: TextOverflow = TextOverflow.Clip, textAlign: TextAlign? = null,
)

@Composable fun SmartisanJustifyText(
    text: String, modifier: Modifier = Modifier,
    style: TextStyle = LocalSmartisanTypography.current.body, color: Color = Color.Unspecified,
    indentFirstLine: Boolean = true,
)

@Composable fun SmartisanPasswordField(
    value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier,
    placeholder: String = "", enabled: Boolean = true, revealPassword: Boolean = false,
    onRevealPasswordChange: (Boolean) -> Unit = {}, singleLine: Boolean = true,
    textStyle: TextStyle = LocalSmartisanTypography.current.body.copy(fontSize = 15.sp),
    keyboardOptions: KeyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Password, imeAction = ImeAction.Done,
    ),
    keyboardActions: KeyboardActions? = null,
    eyePaddingEnd: Dp = SmartisanInputDefaults.EyePaddingEnd,
)

@Composable fun SmartisanClearableField(
    value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier,
    placeholder: String = "", enabled: Boolean = true, singleLine: Boolean = true,
    showClearOnlyWhenFocused: Boolean = true, onClear: (() -> Unit)? = null,
    textStyle: TextStyle = LocalSmartisanTypography.current.body.copy(fontSize = 15.sp),
    keyboardOptions: KeyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
    keyboardActions: KeyboardActions? = null,
    clearIconRes: Int = R.drawable.quick_icon_delete,
    clearIconSize: Dp = SmartisanInputDefaults.QuickDeleteIconSize,
    clearPaddingEnd: Dp = SmartisanInputDefaults.QuickDeletePaddingEnd,
    animateClearIcon: Boolean = true,
)

@Composable fun SmartisanShadedField(
    value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier,
    enabled: Boolean = true,
)

object SmartisanInputDefaults
```

`SmartisanShadedField` is the inset single-line editor from the Messages Quick Reply dialog. It uses the framework NinePatches for its focused, unfocused, and disabled states.

### Ported original input components

| Component | Original class | Apps in the original |
| --- | --- | --- |
| `SmartisanSearchBar` | `smartisanos.widget.SearchBar` | Messages, Calendar, Clock, Gallery, Music, Notes, Recorder (7) |
| `SmartisanAutoFitText` | `smartisanos.widget.FontFitTextView` | Calendar, Messages, Notes (3) |
| `SmartisanJustifyText` | `smartisanos.tablet.widget.SmartisanJustifyTextView` | Music (1) |
| `SmartisanPasswordField` | `smartisanos.widget.PasswordEditText` | Calendar, Mail, Music (3) |
| `SmartisanClearableField` | `smartisanos.widget.QuickDeleteEditText` | Calendar, Mail (2) |
| `SmartisanMessageField` | `smartisanos.widget.MessageField` | Message input bar (no caller inside the framework; a shared component for apps) |

### Message input bar (`SmartisanMessageField`)

```kotlin
@Composable fun SmartisanMessageField(
    value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier,
    onSend: () -> Unit = {}, enabled: Boolean = true, hint: String? = null,
    maxLength: Int = 2000, maxLines: Int = 1,
    @DrawableRes leftIconRes: Int? = SmartisanDrawables.MessageFieldAddIcon,
    onLeftIconClick: (() -> Unit)? = null,
    @DrawableRes emojiIconRes: Int? = null, onEmojiClick: (() -> Unit)? = null,
    showShadow: Boolean = true,
    @DrawableRes backgroundRes: Int = SmartisanDrawables.MessageFieldBackground,
    @DrawableRes sendIconRes: Int = SmartisanDrawables.MessageFieldSendIcon,
    textStyle: TextStyle = LocalSmartisanTypography.current.body.copy(fontSize = 13.5.sp),
    keyboardOptions: KeyboardOptions = ...,
    keyboardActions: KeyboardActions = ...,
)
```

- Ported from the framework's `smartisanos.widget.MessageField` (layout `message_field.xml`, a `merge`):
  a 36dp leading icon (`standard_icon_size`), the input area (background `message_field.9.png`,
  32dp intrinsic height) and a 36dp send button (`selector_small_icon_send`, the green arrow), with
  `bar_margin_edge` (6dp) at both ends.
- Three rules copied straight out of the original code: the send button is **disabled while the field is
  empty** (the selector then picks `icon_send_disabled`); hiding the leading icon moves the input area's
  start margin from 12dp to 6dp (`adjustMessageFiledLayoutParams`); showing the emoji icon moves the
  editor's end padding from 6dp to 5dp (`updateEditorPaddingRight`).
- The length cap defaults to 2000 (the original's `integer/message_field_editor_max_length`) and extra
  input is rejected outright; with more lines the input area grows (the original's `editorMaxLine`).
- The framework's `bottom_bar_shadow` sits on the bar's top edge
  (`sos_smartisanos_drawable_bottom_bar_shadow`, 33px asset ⇒ 11dp, matching
  `bottom_bar_shadow_height`) together with a 0.67dp divider; both hug the top edge and the shadow is
  translated up by its own height (the original's `BarsHelper` `SHADOW_BOTTOM_TYPE`).
- Differences: the original `Listener`'s `beforeTextChanged` / `onTextChanged` have no Compose
  counterpart, so they collapse into `onValueChange`; text and hint colours use the theme's
  `textPrimary` / `textHint`; navigation-bar insets are left to the caller.

Notes:

- `SmartisanSearchBar` is 48dp tall (the original `title_bar_height`) with a 32dp edit area backed by the original NinePatch `search_field` (`search_bar_edit_bg_selector`, disabled `search_field_disabled`); the leading icon is `search_bar_left_icon` (24×30dp), the clear button `text_clear_btn` (30dp) and the cancel / filter buttons 36dp (the original `standard_icon_size`); the gaps come from `bar_margin_edge` 6dp, `search_bar_margin_search_view` 6dp and `search_bar_margin_each` 12dp.
- The expand / collapse animation copies the original `SearchBar.startAnimation(boolean)`: the edit area yields over 300ms when expanding and after a 100ms delay over 200ms when collapsing; the cancel button moves by `search_bar_anim_distance` (10dp) and fades in after 100ms when expanding, with no delay when collapsing — 200ms each, using the original `DecelerateInterpolator(1.5f)`; the filter container does the opposite.
- `SmartisanAutoFitText` reproduces the original `refitText` binary search with `TextMeasurer`: measure the line, and if it does not fit, bisect between `mFitMinSize` (12sp) and the current size with a 0.5px tolerance, then shrink once more against the available height.
- `SmartisanJustifyText` redraws line by line: every line except the last one, empty lines and lines ending in a newline is spread by `(line width − natural width) / (characters − 1)`; a two-space paragraph indent is never stretched.
- `SmartisanPasswordField` uses the original one-shot frame animation `pwd_eye_open_close_anim` (16 frames × 16ms, taken from Music); the total duration follows the original formula and the plain text / mask switch happens at **half** the animation.
- `SmartisanClearableField` keeps the original `quick_icon_delete` icon and shows it only when the text is non-empty **and** the field is focused (the original `updateDrawableVisibility`).
- The clear button is drawn by a single shared implementation, `SmartisanClearIcon`, used by both the search bar and the clearable field.
- The original cursor is the 9-patch `edittext_cursor_bbackground`; Compose's `cursorBrush` only accepts a `Brush`, so the theme `accent` color is used instead. The original text / hint colors are `editor_text_color` (#cc000000) and `editor_hint_text_color` (#26000000); the theme `textPrimary` / `textHint` semantic colors are used instead.

---

## Layout (`layout`)

```kotlin
@Composable fun SmartisanScaffold(
    modifier: Modifier = Modifier,
    titleBar: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    containerColor: Color = LocalSmartisanColors.current.pageBackground,
    @DrawableRes backgroundRes: Int? = SmartisanDrawables.PageBackground,
    contentScrollable: Boolean = false,        // scrolling content: reaches the screen bottom, the inset moves to the end of the scroll
    applyNavigationBarInset: Boolean = true,   // the scaffold owns the navigation bar inset (pass false to handle insets yourself)
    content: @Composable () -> Unit,
)

class SmartisanTitleBarAction private constructor(
    val contentDescription: String, val onClick: () -> Unit, val enabled: Boolean = true,
    @DrawableRes val iconRes: Int?, val imageVector: ImageVector?,
) {
    companion object {
        // original bitmap (recommended — the selector carries the pressed / disabled states)
        operator fun invoke(iconRes: Int, contentDescription: String, onClick: () -> Unit, enabled: Boolean = true): SmartisanTitleBarAction
        // your own vector icon
        operator fun invoke(imageVector: ImageVector, contentDescription: String, onClick: () -> Unit, enabled: Boolean = true): SmartisanTitleBarAction
    }
}

@Composable fun SmartisanTitleBar(
    title: String, modifier: Modifier = Modifier,
    navigationIcon: SmartisanTitleBarAction? = null,
    action: SmartisanTitleBarAction? = null,
    navigationActions: List<SmartisanTitleBarAction> = emptyList(),
    actions: List<SmartisanTitleBarAction> = emptyList(),
    includeStatusBar: Boolean = true, showShadow: Boolean = true,
    shadowRes: Int = SmartisanDrawables.TitleBarShadow,
    contentHeight: Dp = SmartisanDimens.TitleBarHeight,
    backgroundRes: Int? = SmartisanDrawables.TitleBarBackground,   // gradient by default; pass null for the theme's flat titleBarBackground (the R2 system apps' pure white)
    centerContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
)

// The 14dp shadow is drawn *outside* the bar and on top of the content, exactly like the original
// (`BarsHelper` translates the shadow view by its own height, turns off `clipChildren` on the bar's
// parent and raises the bar with `setElevation(0.1f)`). The bar is therefore only status bar + 48dp
// tall, and the content starts flush under it with the shadow falling on its first row — there is no
// empty band between bar and content.
@Composable fun SmartisanTitleBarSurface(modifier, includeStatusBar, showShadow, shadowRes, contentHeight, backgroundRes, content)
// In-flow 14dp shadow band, for the rare case where the content is a different surface.
@Composable fun SmartisanTitleBarShadow(modifier, height, shadowRes)
// The R2 framework BarsHelper top-bar shadow (14dp light shadow title_bar_shadow_standard + 0.67dp divider_bg), laid over
// the top of the content without taking space. R2 Contacts' search row and the Messages secondary bar use it;
// showShadow = false draws only the divider.
@Composable fun SmartisanBarShadow(modifier: Modifier = Modifier, showShadow: Boolean = true)
@Composable fun SmartisanBarDivider(modifier: Modifier = Modifier)

@Composable fun SmartisanListItem(
    title: String, modifier: Modifier = Modifier, summary: String? = null,
    leading: (@Composable () -> Unit)? = null, trailing: (@Composable () -> Unit)? = null,
    enabled: Boolean = true, selected: Boolean = false, showDivider: Boolean = false,
    dividerStartIndent: Dp = SmartisanDimens.RowContentStart,
    minHeight: Dp = SmartisanDimens.ListItemMinHeight,
    contentPadding: Dp = SmartisanDimens.RowContentStart,
    onClick: (() -> Unit)? = null, onLongClick: (() -> Unit)? = null,
    titleStyle: TextStyle = listRowPrimary, summaryStyle: TextStyle = listItemSecondary,   // per-app row text sizes, e.g. the Messages conversation row 16sp / 13.5sp
)

@Composable fun SmartisanGroup(modifier, shape, color, horizontalMargin, content)
@Composable fun SmartisanGroupDivider(modifier, startIndent)
@Composable fun SmartisanGroupItem(position, title, modifier, summary, leading, trailing, enabled, selected, showDivider, dividerStartIndent, minHeight, contentPadding, ...)   // SmartisanListItem + the original group background per position
@Composable fun SmartisanSectionTitle(text: String, modifier: Modifier = Modifier, startIndent: Dp, fontWeight: FontWeight = FontWeight.Bold)
@Composable fun SmartisanCard(modifier, shape, color, content)

@Composable fun SmartisanTabRow(tabs: List<String>, selectedIndex: Int, onSelected: (Int) -> Unit, modifier, scrollable: Boolean = false)   // library-original; the original has no counterpart

data class SmartisanBottomBarItem(val icon: ImageVector, val label: String, val selectedIcon: ImageVector = icon)
@Composable fun SmartisanBottomBar(items, selectedIndex, onSelected, modifier, includeNavigationBar = true, showTopDivider = true, backgroundRes = SmartisanDrawables.BottomBarBackground, selectedColor, unselectedColor, unselectedIconColor, tintResourceIcons)
// The R2 firmware bottom bar (framework smartisanos.widget.BottomBar, scalable style, used by Contacts): white 54dp,
// each item screen width / 5 wide and centred, an 11dp shadow + 0.67dp divider drawn above the bar; 30dp tinted icons
// (selected #99000000 / others #33000000), 9sp bold labels; unselected items scale to 0.9, selected 1.0, pressed 1.1
// with a spring (damping 0.55, stiffness 800). Icons and labels are within 2px of R2 Contacts, colours identical.
@Composable fun SmartisanBottomTabBar(items: List<SmartisanBottomBarItem>, selectedIndex: Int, onSelected: (Int) -> Unit, modifier: Modifier = Modifier, includeNavigationBar: Boolean = true)
// Structure = the original sb_tab_bar.xml: a standalone tab_bar_shadow strip (26.7dp whose last two
// rows are the dividing line) sits above the 54dp bar itself; do not draw another divider, or the
// line lands in the middle of the bar.

@Composable fun Modifier.smartisanVerticalScrollbar(state: ScrollState, width, margin, color): Modifier   // library-original; the original ships no bitmap
@Composable fun Modifier.smartisanVerticalScrollbar(state: LazyListState, width, margin, color): Modifier

@Composable fun SmartisanEmptyHint(
    title: String, modifier: Modifier = Modifier, description: String? = null, icon: ImageVector? = null,
    action: (@Composable () -> Unit)? = null, iconRes: Int? = null, iconResSize: Dp = 120.dp,
    blankStyle: SmartisanBlankStyle = SmartisanBlankStyle.Normal, actionText: String? = null,
    onActionClick: (() -> Unit)? = null, actionBackgroundRes: Int = SmartisanDrawables.BlankOptionButton,
)
@Composable fun SmartisanEmptyActionButton(
    modifier: Modifier = Modifier, text: String? = null, onClick: (() -> Unit)? = null,
    backgroundRes: Int = SmartisanDrawables.BlankOptionButton, enabled: Boolean = true,
)

@Composable fun SmartisanFlowLayout(
    modifier: Modifier = Modifier, itemSpacing: Dp = 0.dp, lineSpacing: Dp = 0.dp,
    content: @Composable () -> Unit,
)
```

Notes:

- `SmartisanListItem` with `selected = true` uses the original pale blue multi-select background
  `selectionBackground`, and `surfacePressed` while pressed. Neither uses a ripple.
- `SmartisanTitleBar` reserves the status bar by default; pass `includeStatusBar = false` if the
  surrounding layout already handles insets.
- `SmartisanListItem`'s `onLongClick` is meant for entering multi-select mode (as the original
  library screen did on long press).
- `SmartisanFlowLayout` is ported from the original `smartisanos.widget.letters.SurnameFlowLayout`
  (the surname picker popup in Calendar, Clock, Messages and Music): children are laid out left to
  right and wrap once the container width is exceeded, with each row as tall as its tallest child.
  The original spaced children with their own margins, so `itemSpacing` / `lineSpacing` default to `0.dp`.
- `SmartisanEmptyHint`'s `actionText` button uses the original `blank_option_btn_selector`, whose bitmap
  **bakes in a gear glyph** (the original used it as an icon button such as "go to settings"), so the text
  lands right on top of that gear. Pass a different `actionBackgroundRes` for a text button, or lay the
  button out yourself with `SmartisanEmptyActionButton` (the demo app's empty-state page uses the icon-only
  form).

### framework list-row matrix (the `SmartisanListRow` family)

```kotlin
enum class SmartisanListRowLines { TwoLine, TwoLineAlt, ThreeLine, ThreeLineAlt }

@Composable fun SmartisanListRow(
    title: String, modifier: Modifier = Modifier,
    summary: String? = null, tertiary: String? = null,
    lines: SmartisanListRowLines = SmartisanListRowLines.TwoLine,
    leading: (@Composable () -> Unit)? = null, trailing: (@Composable () -> Unit)? = null,
    enabled: Boolean = true, selected: Boolean = false, showDivider: Boolean = false,
    dividerStartIndent: Dp = SmartisanDimens.RowContentStart,
    minHeight: Dp = SmartisanDimens.ListRowMinHeight,
    contentPadding: Dp = SmartisanDimens.ListRowFlexibleSpace,
    @DrawableRes rowBackgroundRes: Int? = SmartisanDrawables.ListRowSelector,
    @DrawableRes rowShadowRes: Int? = null,
    onClick: (() -> Unit)? = null, onLongClick: (() -> Unit)? = null,
)

@Composable fun SmartisanListRowArrow(subtitle: String? = null, modifier, enabled, subtitleMaxWidth)
@Composable fun SmartisanListSectionTitle(text: String, modifier, startIndent)   // light: original list_section_title bitmap (2px bottom line) + #4C000000 text
@Composable fun SmartisanLetterSectionTitle(text: String, modifier, startIndent)
@Composable fun SmartisanListBoardSectionTitle(text: String, modifier, enabled, onClick)
@Composable fun SmartisanAboutStaticItem(title: String, modifier, summary, showArrow)
```

Notes:

- This is the **master** list row of the framework (`list_content_item_layout` plus
  `smartisanos.widget.ListContentItem`), with a 17sp / 16sp primary line. `SmartisanListItem` is the
  other line (from the three re-implemented apps); both are kept, pick by source.
  `SmartisanListItem` / `SmartisanGroupItem` / `SmartisanSwitchRow` titles also use 17sp: that is what the
  R2 Settings app measures (they used to keep the revival apps' 15sp, which looked mismatched next to
  framework rows in the same card).
  **They share the same horizontal geometry** (fixed 60dp left slot, 6dp right slot, 18dp indent when
  there is no leading icon), so titles inside one card always line up — `SmartisanListItem` used to
  size the left slot from the icon's intrinsic width, so the 36dp calendar icon pushed its title 12dp right.
- `lines` picks the middle text layout: `TwoLine` (17/13.5sp), `TwoLineAlt` (16/12.5sp),
  `ThreeLine` (17/15/13.5sp), `ThreeLineAlt` (16/13.5/12sp) — type sizes copied from the framework dimens.
- The left slot is a fixed 60dp square (`left_icon_area_width`) whose content is centred and capped at
  36dp; the right slot keeps the original `right_container_margin` (6dp), with
  `SmartisanListRowArrow` for the subtitle + arrow pair.
- Divider indent: 18dp (`flexible_space`) without a left slot, 60dp with one.
- Section titles are 30dp (`SmartisanListSectionTitle`); the board title is a 40dp bar drawn with the
  original selector bitmap plus a 1px divider (`SmartisanListBoardSectionTitle`). Sizes and colours
  were verified pixel by pixel on a real device.
- The letter section title is 18dp plus a 1dp shadow (`SmartisanLetterSectionTitle`) and comes from the
  **Contacts** app (`layout/list_section.xml`), not the framework: 10sp bold, 8dp start indent, drawn
  from `letter_seperater` (`#f5f5f5`, 2px `#ebebeb` bottom edge) and `letter_seperater_shadow`
  (black at roughly 10% → 3%). Contacts uses it as the header above each A–Z group.
- The read-only info rows (`SmartisanAboutStaticItem`) come from the **Settings** app's About-phone
  page (`com.android.settings.AboutStaticItem` + `about_static_item_layout.xml`): a 13.5sp title and
  a 12sp value in the same colour, a 1px `#14000000` separator, 30dp / 15dp side insets, a
  7dp + 3dp + 7dp vertical rhythm and a 5dp gap between rows. They draw **no card background** — in
  the original they sit straight on the page texture. The sample's own About page (which describes
  the library, not the phone) borrows that layout. Sizes were verified pixel by pixel on a real
  device.

### framework editor rows (the `SmartisanEditorRow` family)

```kotlin
@DrawableRes fun smartisanEditorRowBackground(position: SmartisanGroupRowPosition): Int

@Composable fun SmartisanEditorRow(
    modifier: Modifier = Modifier, label: String? = null,
    position: SmartisanGroupRowPosition = SmartisanGroupRowPosition.Single,
    leading: (@Composable () -> Unit)? = null, trailing: (@Composable () -> Unit)? = null,
    enabled: Boolean = true, value: String = "", onValueChange: ((String) -> Unit)? = null,
    placeholder: String? = null, singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    content: (@Composable () -> Unit)? = null,
)

@Composable fun SmartisanEditorLabel(
    text: String, modifier: Modifier = Modifier, iconRes: Int? = null,
    iconContainerBackground: Int? = null, showDivider: Boolean = false,
    showArrow: Boolean = false, enabled: Boolean = true, onClick: (() -> Unit)? = null,
)

@Composable fun SmartisanEditorRightIcon(
    modifier: Modifier = Modifier, text: String? = null, iconRes: Int? = null,
    showDivider: Boolean = false, enabled: Boolean = true, onClick: (() -> Unit)? = null,
)
```

Notes:

- Ported from the framework's `AbsEditor` family (`abs_editor_layout` + `editor_left_label_layout` +
  `editor_right_icon_widget_layout`): the master row behind every Settings line made of
  "label + field + trailing caption/icon".
- The row background is the original 9-patch for its position (`editor_bg_single` / `_top` /
  `_middle` / `_bottom`, i.e. the four `EditorStyle` variants); 6dp side padding, 44dp min height.
- The leading slot defaults to `SmartisanEditorLabel`: 12sp label with a 12dp start margin, an
  optional 40dp × 44dp icon container (26dp icon centred), a 2px divider on its right edge and an
  optional arrow after the label.
- The trailing slot can use `SmartisanEditorRightIcon`: caption capped at 150dp and ellipsized, with
  the icon 6dp away (0dp when the 2px divider is shown).
- Pass `content` to take over the middle: the framework's other two field variants map to
  `SmartisanPasswordField` (`pwd_edit_text`) and `SmartisanClearableField` (`quick_del_edit_text`).
- As in the original, a row with just the field (no leading/trailing slot) is clickable and hands
  focus to the field.

### Snackbars (`SmartisanSnackbar`)

```kotlin
@Composable fun SmartisanSnackbarHost(
    state: SmartisanSnackbarState, modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.BottomCenter,
)

@Composable fun SmartisanSnackbar(
    message: String, modifier: Modifier = Modifier, actionText: String? = null,
    onAction: (() -> Unit)? = null, iconRes: Int? = null,
    durationMillis: Int = SmartisanSnackbarDefaults.DurationShort,
    onDismiss: () -> Unit = {},
)

object SmartisanSnackbarDefaults
```

- Ported from the framework's `smartisanos.widget.SnackbarWithButton` and `SnackbarWithDrawable`
  (layouts `snackbar_with_btn_layout.xml` / `snackbar_with_drawable_layout.xml`); both share the
  `toast_frame_smartisanos` background and the default `CustomToast.SNACKBAR_DURATION` of 2000ms.
- The message style is copied from `values/styles.xml`'s `SnackbarMessageStyle`: bold, `#996b3d`,
  single line, ellipsised, 18dp / 10dp margins. With an action it shows the golden
  `toast_action_btn_selector` button (40dp tall); with an icon it adds a 2px vertical divider and a
  40dp icon button.
- **The bar hugs its content, it is not full width**: the original `CustomToast.TN` window is
  `params.width/height = -2` (`WRAP_CONTENT`), so it is only slightly wider than "message + button".
  Also, the nine-patch's content insets (41px left/right, 25px top, 57px bottom @3x ≈
  13.4 / 8 / 13.4 / 18.6dp) are applied **automatically** as View padding on Android but not in
  Compose — read them once with `rememberSmartisanDrawablePadding`, or the transparent margins of
  the artwork swallow the whole bar and squash it flat.
- Tapping the action dismisses the bar first and then fires the callback, exactly like the original
  `CustomToast`; `SmartisanSnackbarHost` mounts a state-driven bar at the bottom of the page.

### framework combination title bar (`SmartisanComboTitleBar`)

```kotlin
enum class SmartisanComboTitleShadow { Normal, Short }

@Composable fun SmartisanComboTitleBar(
    modifier: Modifier = Modifier, title: String? = null, subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null, trailing: (@Composable () -> Unit)? = null,
    center: (@Composable () -> Unit)? = null, secondaryBar: (@Composable () -> Unit)? = null,
    includeStatusBar: Boolean = true, showTitleShadow: Boolean = true,
    showSecondaryShadow: Boolean = true, titleShadow: SmartisanComboTitleShadow? = null,
    titleColor: Color = Color.Unspecified, subtitleColor: Color = Color.Unspecified,
    contentHeight: Dp = SmartisanDimens.TitleBarHeight,
    centerMargin: Dp = SmartisanDimens.ComboTitleCenterMargin,
    @DrawableRes backgroundRes: Int? = SmartisanDrawables.TitleBarBackground,
)
```

Notes:

- Ported from the framework's `smartisanos.widget.SmartisanComboTitleBar`
  (`combo_title_layout.xml` + `primary_title_layout.xml`): a 48dp main bar (`titlebar_height`,
  background `titlebar_bg`), its shadow, a secondary bar and a secondary shadow. **The shadow shares a
  slot with the secondary bar**: with a secondary bar the shadow becomes `title_bar_shadow_short` and
  sits on top of the secondary bar; without one it is `title_bar_shadow` showing below the main bar
  (the original's `setWithSecondaryLayout` / `setWithOutSecondaryLayout`).
- The centre slot follows the original `adjustContainerParams()`: when
  `2 × max(left, right) + centre < bar width - 2 × 12dp` the centre is centred in the whole bar,
  otherwise centring is dropped, the centre is placed after the leading content and its width becomes
  "what is left between the two sides"; the 12dp is `mid_container_margin`. The natural width comes from
  `maxIntrinsicWidth()` (Compose allows only one measure per `Measurable`); custom layouts without
  intrinsic measurements are always treated as "does not fit".
- The original's six centre `styles` (plain text / radio tabs / drop-down / range / marquee / separator)
  collapse into one `center` slot: put whichever library component you need in it. Supplying only
  `title` / `subtitle` gives the plain-text variant (20sp + 10sp, per `title_bar_title_text_size` and
  `item_sub_title_size`).
- Title and subtitle colours default to the theme's `textSecondary` (≈ the original
  `title_or_btn_text_color` `#99000000`) and `textTertiary`, and can be overridden individually;
  the 12dp gaps and the vertical centring of both side slots were verified pixel by pixel on a device.
- Deliberately different: the original packs up to ten trailing buttons with a `-6dp` right margin;
  this library does not ship that button container, so lay the row out yourself using
  `SmartisanDimens.ComboTitleActionSpacing` (6dp) if you want the same overlap.

---

## List interaction (`list`)

```kotlin
@Composable fun <T> SmartisanReorderableColumn(
    items: List<T>, onMove: (from: Int, to: Int) -> Unit,
    modifier: Modifier = Modifier, dragEnabled: Boolean = true,
    onDragIndexChange: (Int?) -> Unit = {},
    dragBackgroundRes: Int? = SmartisanDrawables.ListDragBackground,
    dragHandleWidth: Dp? = null,
    content: @Composable (index: Int, item: T, dragging: Boolean) -> Unit,
)

@Composable fun SmartisanSwipeToDelete(
    onDelete: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    directReveal: Dp = 65.dp, maximumTravel: Dp = 360.dp, threshold: Dp = 120.dp,
    deleteLabel: String = "Delete", content: @Composable () -> Unit,
)

@Composable fun SmartisanLetterIndexBar(
    letters: List<Char>, onLetterSelected: (Char) -> Unit, modifier: Modifier = Modifier,
    activeLetter: Char? = null, showOverlay: Boolean = true,
    minLetterHeight: Dp = SmartisanDimens.LetterIndexMinLetterHeight,   // 12dp
    backgroundRes: Int? = SmartisanDrawables.LetterBarBackground,       // shown only while held
    symbols: List<SmartisanLetterSymbol> = emptyList(),                 // icon entries before the letters (Contacts' "me")
)
data class SmartisanLetterSymbol(key: Char, iconRes: Int, holderIconRes: Int = iconRes, touchedIconRes: Int? = null)

@Composable fun SmartisanQuickBar(
    letters: List<Char>, onLetterSelected: (Char) -> Unit, modifier: Modifier = Modifier,
    symbols: List<SmartisanLetterSymbol> = emptyList(),
    gridLetters: List<Char> = ('A'..'Z').toList(),
    state: SmartisanQuickBarState = rememberSmartisanQuickBarState(),
    onGridVisibleChange: (Boolean) -> Unit = {},
)
class SmartisanQuickBarState { val fraction: Float; val isDragging: Boolean; val isGridHidden: Boolean; val isGridShown: Boolean
    suspend fun showGrid(); suspend fun hideGrid() }
@Composable fun rememberSmartisanQuickBarState(): SmartisanQuickBarState
fun smartisanDefaultLetterIndex(): List<Char>   // A–Z + '#'
fun smartisanIndexLetter(name: String): Char

@Composable fun SmartisanHiddenRowActions(
    actions: List<SmartisanHiddenRowAction>, modifier: Modifier = Modifier,
    iconSize: Dp? = null,                     // null = intrinsic bitmap size (the original's wrap_content)
    spacing: Dp = SmartisanDimens.HiddenActionIconGap,        // 6dp
    sidePadding: Dp = SmartisanDimens.HiddenActionSidePadding, // 12dp
)

data class SmartisanHiddenRowAction(
    @DrawableRes val iconRes: Int, val contentDescription: String? = null,
    val enabled: Boolean = true, val onClick: () -> Unit = {},
)
```

- `SmartisanReorderableColumn` uses a plain `Column`, which suits bounded lists such as settings or
  world clocks. Long-press to start dragging; other rows spring out of the way and the new order is
  committed once on release.
- `SmartisanSwipeToDelete`'s physics come from the Clock revival: the first 65dp move 1:1, further
  travel is damped to 1/5 speed, and the maximum is 360dp.
- `SmartisanLetterIndexBar` reproduces the framework `LettersBar`: it **fills the list height**
  (`quickbar_ex.xml` uses `match_parent`), letters are spread over "available height / visible letter
  count" with 3dp at the top and bottom (`smartisan_quickbar_letterbar_margin`), and each letter takes
  at least 12dp; when they do not fit, the original **draws every n-th one**
  (`calculateVisibleLettersIndexes()`, always including the first and last). The finger position is
  mapped **linearly across the whole bar onto the whole alphabet** (`y / bar height * count`), not per
  cell; the `letters_bar_background` shows **only while held**, and the held letter turns white and
  bold inside the 20dp `letters_bar_highlight_icon` (drawn inside the bar, behind the letter).
  Letters are opaque `#9A9A9A` (`no_chosen_letter_font_color`, i.e. `textTertiary`; R2 measures grey 153,
  original 154). Pressing **only highlights**; the callback fires on a cell change or on release (original
  `dispatchTouchEvent`), so touching the bar or dragging the grid out does not make the list jump.
- `SmartisanQuickBar` reproduces the framework `QuickBarEx` (Contacts / Music library / World clock): shadow +
  letter bar + a 3-column A–Z grid move as one panel. Once the finger drags left past the bar's left edge the
  panel follows it; on release it opens if the last move was leftward and the panel's left edge is more than
  150px from the right edge of the screen, otherwise it closes, animating over 200ms with AccelerateDecelerate;
  when open, dragging right by more than 4dp grabs it again. The grid has 60dp columns, 3px gaps and 9 equal
  rows alternating `#F5F5F5` / `#F0F0F0`; the 27th cell is the fold button, and tapping a letter reports it and
  folds. Hosts call `state.hideGrid()` on back. The Chinese surname grid shown on long-pressing a letter
  (`SurnameGridView`) is **not ported**.
- `SmartisanHiddenRowActions` ports the framework's `smartisanos.widget.HiddenListActionLayout`: a
  horizontal strip of icon buttons with 12dp on both sides (`hidden_list_action_left_right_padding`),
  6dp between icons (`hidden_list_action_icon_gap`), icons at `wrap_content` and vertically centred,
  and `enabled` driving the selector's disabled state. The original sets icon / listener / enabled by
  index and throws on out-of-range indices; here it is a `List<SmartisanHiddenRowAction>` instead.
  Note the original **only ships the strip itself** — nothing in the dump inflates or instantiates it,
  the reveal container is written per app — so this library also only provides the strip; wrap it in
  your own gesture if you need the swipe.

---

## Overlays (`overlay`)

```kotlin
@Composable fun SmartisanModal(
    onDismissRequest: () -> Unit, modifier: Modifier = Modifier,
    bottom: Boolean = false, dimAmount: Float = 0.54f,
    content: @Composable ColumnScope.() -> Unit,
)

@Composable fun SmartisanModalWindow(
    onDismissRequest: () -> Unit, modifier: Modifier = Modifier,
    dimAmount: Float = 0.54f, content: @Composable ColumnScope.() -> Unit,
)

@Composable fun SmartisanDialogTitleBar(
    title: String, onDismiss: () -> Unit, onConfirm: (() -> Unit)? = null,
    confirmEnabled: Boolean = true, modifier: Modifier = Modifier,
)

@Composable fun SmartisanDialogButton(
    text: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    enabled: Boolean = true, accent: Boolean = true,
)

@Composable fun SmartisanDialog(
    onDismissRequest: () -> Unit, title: String, modifier: Modifier = Modifier,
    confirmText: String = "OK", dismissText: String? = null,
    confirmEnabled: Boolean = true, confirmColor: Color = Color.Unspecified,
    onConfirm: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
)

@Composable fun SmartisanConfirmDialog(
    onDismissRequest: () -> Unit, title: String, message: String,
    confirmText: String = "OK", dismissText: String = "Cancel", confirmColor: Color = Color.Unspecified,
    onConfirm: () -> Unit,
)

@Composable fun SmartisanMenuDialog(
    onDismissRequest: () -> Unit, title: String? = null,
    modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit,
)

@Composable fun SmartisanMenuItem(
    text: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    enabled: Boolean = true, showDivider: Boolean = false, danger: Boolean = false,
    backgroundRes: Int? = SmartisanDrawables.MenuDialogItemSelector,   // rounded 9-patch
)

@Composable fun SmartisanBottomSheet(
    onDismissRequest: () -> Unit, modifier: Modifier = Modifier,
    title: String? = null, content: @Composable ColumnScope.() -> Unit,
)

@Composable fun SmartisanSheetScaffold(
    visible: Boolean, onDismissRequest: () -> Unit, modifier: Modifier = Modifier,
    title: String? = null, scrimColor: Color = LocalSmartisanColors.current.scrim,
    content: @Composable ColumnScope.() -> Unit,
)
@Composable fun SmartisanProgressDialog(
    onDismissRequest: () -> Unit, modifier: Modifier = Modifier,
    title: String? = null, message: String? = null,
    showProgress: Boolean = true, dark: Boolean = false, dimAmount: Float = 0.54f,
    spinnerRes: Int = R.drawable.spinner_48_outer_smartisanos_light,
    backgroundRes: Int? = null, titleColor: Color = Color.Unspecified,
    messageColor: Color = Color.Unspecified,
    spinDurationMillis: Int = SmartisanProgressDialogDefaults.SpinDurationMillis,
)

@Composable fun SmartisanProgressDialogCard(/* same, without the window */)
object SmartisanProgressDialogDefaults   // 246dp card / 48dp spinner / 18sp title / 13sp message ...

@Composable fun SmartisanBhmSheet(
    onDismissRequest: () -> Unit, title: String, modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null, pageKey: Any = Unit,
    maxHeightFraction: Float = SmartisanBhmDefaults.MaxHeightFraction,   // 2/3
    dimAmount: Float = 0.54f, titleBarBackgroundRes: Int? = ...,
    content: @Composable () -> Unit,
)

@Composable fun SmartisanBhmRow(item: SmartisanBhmItem, modifier: Modifier = Modifier, selected: Boolean = false)
@Composable fun SmartisanBhmHeader(text: String, modifier: Modifier = Modifier)

data class SmartisanBhmItem(
    title: String, iconRes: Int? = null, subtitle: String? = null,
    count: String? = null, countColor: SmartisanBhmCountColor = Blue,
    showProgress: Boolean = false, showAlert: Boolean = false,
    enabled: Boolean = true, titleColor: Color = Color.Unspecified,
    onClick: (() -> Unit)? = null,
)

enum class SmartisanBhmCountColor { Blue, Red, Grey }
object SmartisanBhmDefaults   // row 48dp / icon 18dp / title 16sp bold / header 24dp / page switch 400ms ...

@Composable fun SmartisanTwistGuide(
    visible: Boolean, onDismiss: () -> Unit, modifier: Modifier = Modifier,
    title: String = the original "提示", body: String = the original paragraph,
    titleTextSize: TextUnit = 16.sp, bodyTextSize: TextUnit = 13.sp,
    dimColor: Color = 0x98000000,
    portraitBackgroundRes: Int = SmartisanDrawables.TwistGuideBackgroundPortrait,
    landscapeBackgroundRes: Int = SmartisanDrawables.TwistGuideBackgroundLandscape,
    closeIconRes: Int = SmartisanDrawables.TwistGuideCloseButton,
)
```

- The scrim defaults to 0.54, matching the original.
- The window is only removed after the exit animation finishes, avoiding the original's problem of
  the window being destroyed while the animation was still running.
- `SmartisanSheetScaffold` is for sheets hosted inside the page rather than in their own window
  (for example a side panel or an embedded surface).
- The action rows of `SmartisanMenuDialog` (`SmartisanMenuItem`) use the original
  `menu_dialog_item_selector` as their background: a **rounded** 9-patch (white / `#F8F8F8` pressed /
  30% white disabled), 48dp tall, 17sp bold, text colour from the original `normal_btn_text_color`
  (`#9A000000`); there is **no divider** between action rows — the original list's `divider` is
  transparent and only the 18dp `dividerHeight` separates them (this library uses
  `Arrangement.spacedBy`). Note it is *not* the same asset as the square, 1px-stroked
  `menu_item_selector` used by the original grid menu (`menu_list_item.xml`).
- `SmartisanTwistGuide` ports the framework's `smartisanos.widget.TwistGuideView` (the "you just
  activated rotate-by-gesture" hint): the original is a `WindowManager`-level full-screen overlay with
  a `0x98000000` dim and a panel sized 303x453dp in portrait and 453x297dp in landscape (inset by
  another 16dp for the 9-patch background), with **the close button pinned to the panel's top-right
  corner rather than the background's**. All three exit animations are copied from the original:
  the panel plays `anim/shrink_to_right_top` (300ms, shrinking towards the top-right corner while
  fading), the close button plays `anim/rotate` (400ms to 320 degrees, shrinking over the last 300ms)
  and the dim plays `anim/fade_out` (400ms); `onDismiss` only fires once they all finish. The portrait
  layout uses the `_land` illustration and the landscape layout the `_port` one, exactly as the
  original does, and the close-button selector is copied verbatim (its pressed state draws `_norm`).
- `SmartisanProgressDialog` comes from the framework's `smartisanos.app.SmartisanProgressDialog`: a
  centred 246dp card (`smartisan_progress_dialog_bg`, shipped in a light and a dark variant), an 18sp
  title, a 48dp spinner and a 13sp single-line ellipsised message — all three optional. The layout
  itself writes no padding at all: the insets come from the background 9-patch's own padding (this
  library reads the very same numbers through `rememberSmartisanDrawablePadding`). `dark = true`
  mirrors the original `setDarkTheme`, swapping in the dark asset and white text.
- `SmartisanBhmSheet` is the framework's `smartisanos.widget.BHM` (the file manager's bottom-half menu):
  it sits at the bottom, has a 48dp title bar (`bottom_sheet_title_bar_bg` with 36dp back / cancel
  icons) and a hairline of 0.67dp at 8% black at the top of the list (the original inserts
  `bhm_list_header_separator` as a list header, so it scrolls away with the content); the sheet is
  capped at two thirds of the screen height. Rows are 48dp with an 18dp icon, a 16sp bold title,
  a `bhm_num_blue/red/grey` count badge and optional 30dp progress ring or alert icon; section
  headers are 24dp tall with 13.5sp bold text.
- Changing `pageKey` slides between pages (the original runs a 400ms `decelerate_interpolator`
  animation on each of its two ListViews) and the sheet itself reuses the same 300ms slide-up entry
  as the original `bhm_dialog_in`.

---

## Clock (`clock`)

```kotlin
@Composable fun SmartisanAnalogClock(
    modifier: Modifier = Modifier, time: LocalTime = LocalTime.now(),
    showSecondHand: Boolean = true, showEars: Boolean = false, showNumerals: Boolean = true,
    darkHands: Boolean = !LocalSmartisanColors.current.isLight, size: Dp = 240.dp,
)

@Composable fun SmartisanCompactClock(
    modifier: Modifier = Modifier, hour: Int, minute: Int, second: Int = 0,
    showSecondHand: Boolean = false, size: Dp = 40.dp,
    night: Boolean = hour >= 18 || hour < 6,
)

@Composable fun SmartisanTimePicker(
    hour: Int, minute: Int, onTimeChange: (hour: Int, minute: Int) -> Unit,
    modifier: Modifier = Modifier, use24Hour: Boolean = true, minuteStep: Int = 1,
)

@Composable fun SmartisanWheelPicker(
    items: List<String>, selectedIndex: Int, onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier, visibleCount: Int = 5, itemHeight: Dp = 40.dp,
)

@Composable fun SmartisanRulerPicker(
    minutes: Int, onMinutesChange: (Int) -> Unit, modifier: Modifier = Modifier,
    range: IntRange = 0..180, enabled: Boolean = true,
)

@Composable fun SmartisanPullRingRuler(
    minutes: Int, onMinutesChange: (Int) -> Unit, modifier: Modifier = Modifier,
    range: IntRange = 0..180, enabled: Boolean = true,
)

@Composable fun SmartisanWeekdayPicker(
    selectedDays: Set<DayOfWeek>, onSelectedDaysChange: (Set<DayOfWeek>) -> Unit,
    modifier: Modifier = Modifier,
    labels: List<String> = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
)

@Composable fun SmartisanWeekdayChips(
    selectedDays: Set<DayOfWeek>, onSelectedDaysChange: (Set<DayOfWeek>) -> Unit,
    modifier: Modifier = Modifier,
)

@Composable fun SmartisanWorldClockCard(
    city: String, zone: ZoneId, modifier: Modifier = Modifier,
    now: Instant = Instant.now(), localZone: ZoneId = ZoneId.systemDefault(),
    showSecondHand: Boolean = false, onClick: (() -> Unit)? = null,
    endInset: Dp = 0.dp,
)

@Composable fun SmartisanFlipCard(
    value: Int, modifier: Modifier = Modifier, digitWidth: Dp? = null,
    animate: Boolean = true, durationMillis: Int = SmartisanFlipDurationMillis,
    backingColor: Color = Color.Black,
)

@Composable fun SmartisanFlipClock(
    hour: Int, minute: Int, modifier: Modifier = Modifier, use24Hour: Boolean = true,
    digitWidth: Dp? = null, animate: Boolean = true,
    durationMillis: Int = SmartisanFlipDurationMillis,
    amPmColor: Color = SmartisanFlipAmPmColor, backingColor: Color = Color.Black,
)
```

- `SmartisanAnalogClock`'s second hand has the original slight rebound (it overshoots, then
  converges with a spring).
- `SmartisanRulerPicker` is the horizontal caliper (the 7.1.1 `TimerRulerView`) and
  `SmartisanPullRingRuler` is the vertical pull ring (the 6.8.0 `Classic680RulerView`); both timer
  feels are preserved.
- `SmartisanWeekdayPicker` supports not only tapping but also "hold the checkbox column and drag
  vertically to sweep the same state across every row you cross".
- `SmartisanWorldClockCard` computes local time and the offset from the current device zone using
  the city's `ZoneId`.
- `SmartisanFlipCard` / `SmartisanFlipClock` are the **flip clock** from the lock screen's wireless-charging
  canvas (the original `FlipNumber` + `WirelessChargingTime`): one card holds two digits (tens + units) with an
  upper and a lower fold, hinges on both sides and three cover layers, and the flip uses the original 1000ms
  ease-out-elastic curve. By default it renders at the assets' intrinsic size (= the original's real pixels at
  the same density); pass `digitWidth` to scale it down. The original draws onto a pure black landscape charging
  canvas, so the component paints a black backing via `backingColor` (each half asset keeps a 6px transparent
  strip along the fold, so without the backing the host page's colour would show through).

---

## Icons

There is **no hand-drawn vector set**: every icon comes from the original assets, through three
indices under `cc.wuersan008.smartisanx.ui.asset`:

| Object | Contents |
| --- | --- |
| `SmartisanOriginalIcons` | Commonly used icons named by purpose (`Back` / `More` / `Search` / `Play` / `Settings` …); each constant points at an original selector with pressed / disabled states |
| `SmartisanDrawables` | The original artwork the components use by default (title bar, dialogs, list rows, group cards, dials, tab bar, calculator keys, …) |
| `SmartisanIconSet` | The full index of the 3617 icons extracted from the factory APKs, in 9 groups (title bar 72 / tab bar 51 / list 158 / **list rows 49** / select 10 / media 25 / clock 30 / editor 30 / other 3192); the demo app's "original icons" page walks through them. Look one up by name with `SmartisanIconSet.find("name")` or `SmartisanIconSet.listRow.find("name")` |

See the asset index below for usage; for a custom vector icon, both
`SmartisanIcon(imageVector = ...)` and `SmartisanTitleBarAction(imageVector, ...)` accept any
`ImageVector`.

## Asset index

Original graphic assets are referenced through three objects, all in
`cc.wuersan008.smartisanx.ui.asset`:

| Object | Contents |
| --- | --- |
| `SmartisanDrawables` | Title bar, dialogs, menus, list rows, group cards, checkbox, rating, switch, letter bar, tab bar, search field, segmented button group, calculator keys, circular download progress |
| `SmartisanClockDrawables` | Large/small dials, hands and shadows, ticks and numerals, alarm ears, ringing-card clock, time wheels |
| `SmartisanTimerDrawables` | Timer caliper, 6.8.0 pull-ring frame sequence, stopwatch buttons, repeat-day switch, clock list rows |

Usage matches the vector icons, except the assets carry their own pressed/disabled states:

```kotlin
// Title bar icon (the selector handles its own states)
SmartisanIcon(res = SmartisanDrawables.IconBack, contentDescription = "Back")

// As a background (NinePatch stretches automatically)
Modifier.smartisanDrawableBackground(SmartisanDrawables.GroupRowSingle)

// Assets that must be drawn at their intrinsic size, like dials
SmartisanIntrinsicImage(res = SmartisanClockDrawables.Face)
```

Every `@DrawableRes` parameter is replaceable — pass your own resource id to swap the artwork.

## Gallery layout and Messages components

Use the `topBar` overload of `SmartisanScaffold` to draw content behind the bars. Pass the supplied `PaddingValues` to the scrolling content and give the optional `snackbarHost` slot a wrap-content host. A custom bottom bar owns its navigation inset.

Place `SmartisanTitleBarTextAction` in the title bar's `trailingContent`. Ordinary text titles are measured against the space taken by the actions. `SmartisanSwitchRow` can use the same 60dp leading icon slot as grouped rows. Asset-backed `SmartisanIcon` accepts an optional `tint`; use it with monochrome artwork. Bottom navigation defaults to primary text color for the selected item and tertiary text color for inactive items, including resource icons. Set `tintResourceIcons = false` to use the artwork’s own colors.

Put `SmartisanDropdownMenu` inside the same Box as its trigger. The parent controls its expanded state and can supply menu items that close it after a selection.

`SmartisanMessageBubble` renders the incoming and outgoing text bubbles from the stock Messages app. `SmartisanMessageTimestamp` takes a formatted timestamp label. Both can be combined with `SmartisanMessageField` to build a thread. Open the Messages demo from either sample launcher.

`SmartisanClearableField` also accepts a Compose `TextFieldState`, `InputTransformation`, and `TextFieldLineLimits`. Wrap a vertically scrollable child in `SmartisanPullToRefresh` to show the Smartisan progress ring and run a refresh after pulling past the threshold. The caller owns `isRefreshing`.

`SmartisanCleanerDial(scanning, modifier, content)` draws the stock Cleaner dial and animates its scan needle. Use the centered content slot for your scan status.

`SmartisanCleanerProgress(progress, modifier, content)` uses the stock Cleaner half-dials and mask to display determinate progress. `SmartisanPhotoSelectionTile` uses the stock Notes square thumbnail, selection artwork, and optional separate preview action.

`SmartisanMessageAvatar` draws the stock avatar frame and accepts a photo, with single-contact and group fallbacks. Supply it in the `avatar` slot of `SmartisanMessageBubble`. The bubble also accepts an attachment slot. `SmartisanMessageAttachments` provides the stock emoji pages and tool strip; the caller handles camera, quick reply, contact, and delete actions. Use `SmartisanMessageAttachmentPreview` for staged and sent attachments, and `SmartisanMessageDeliveryRow` for the 60dp delivery report. `SmartisanMessageField.sendEnabled` supports attachment-only sends. The Messages sample opens into an inbox with individual, group, and notification threads. It reuses `SmartisanSearchBar`, `SmartisanButtonTabGroup`, and `SmartisanCheckbox` for message search, category filtering, and batch read/unread and delete actions.

`SmartisanRecordingCountdown` uses the Screen Recorder APK’s three numeral bitmaps and overlapping scale/fade animations. It starts on composition and invokes the completion callback after three seconds.

`SmartisanMessageRecipients` uses the stock inset recipient bar, inline chips, and green contact-picker button. Pass `onPickContact` to open a picker and `editorModifier` to control focus on the address field. The Messages sample uses local demo contacts for suggestions and selection. Pass recent selections to `SmartisanMessageAttachments.recentEmoji` to populate the history page.

`SmartisanSearchSuggestion` renders the stock Quick Search app result row, with a 30dp icon inside a 60dp slot, optional subtitle and detail, and the original light pressed artwork. Gallery search uses this row.

`SmartisanMessageQuickReplyRow` uses the stock Quick Reply card and glyphs. Set `addRow` for the centered add action. In edit mode, pass `onRemove`, `onEdit`, and `reorderDescription` to show the minus, pencil, and drag grip. The sample disables row selection and the add action during editing, and uses a 42dp end handle in `SmartisanReorderableColumn` for reordering.

`SmartisanRecorderWaveform(samples, positionMillis, modifier, waveformColor)` displays Sound Recorder playback peaks. Pass one unsigned amplitude byte per 20ms; the waveform scrolls under the original fixed playhead.

`SmartisanRecorderTimeline(positionMillis, modifier)` uses the original scale bitmap and 50dp one-second spacing. Pass the same playback position as the waveform to keep ticks aligned.

`SmartisanPhotoPreviewStrip` is the horizontal Notes share thumbnail strip. It uses the original 56 × 57dp frame with a 5dp image inset and 10dp gap.
