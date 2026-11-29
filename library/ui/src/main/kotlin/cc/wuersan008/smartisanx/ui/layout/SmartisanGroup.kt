package cc.wuersan008.smartisanx.ui.layout

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cc.wuersan008.smartisanx.core.theme.LocalSmartisanColors
import cc.wuersan008.smartisanx.core.theme.LocalSmartisanShapes
import cc.wuersan008.smartisanx.core.theme.LocalSmartisanTypography
import cc.wuersan008.smartisanx.core.theme.SmartisanColors
import cc.wuersan008.smartisanx.core.theme.SmartisanDimens
import cc.wuersan008.smartisanx.core.utils.smartisanDrawableBackground
import cc.wuersan008.smartisanx.core.utils.smartisanShadowBackground
import cc.wuersan008.smartisanx.ui.asset.SmartisanDrawables
import cc.wuersan008.smartisanx.ui.basic.SmartisanRowDivider
import cc.wuersan008.smartisanx.ui.basic.SmartisanText

/**
 * 分组标题。
 *
 * 照抄原版设置的 `SettingItemTitleStyle`：13.5sp 粗体、50% 黑（[SmartisanColors.textSectionTitle]）、
 * 白色 2px 浮雕投影，距屏幕左沿 30dp（与行文字左沿对齐）、右 16dp，上下各 3dp。
 *
 * **标题只带自己的小留白，不带分组间距**，与原版一致：R2 设置「声音与振动」页
 * （`headset_category`）里，标题 TextView 上下各留 3dp 就是卡片；
 * 分组之间、页面顶部的 14dp 一律是那段独立的 `list_item_vertical_gap`
 * （[SmartisanListVerticalGap] / 列表的 contentPadding）。
 *
 * 所以「有标题的分组」和「没标题的分组」排法完全一样：前面都是 14dp 留白，
 * 有标题时标题框的上沿正好落在无标题卡片上沿的位置（原版实测两者都在标题栏下 14dp）。
 *
 * [fontWeight] 默认粗体（原版）；想要常规字重的应用可传 [FontWeight.Normal]，留白不变。
 */
@Composable
fun SmartisanSectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    startIndent: Dp = SmartisanDimens.SectionTitleStart,
    fontWeight: FontWeight = FontWeight.Bold,
) {
    val colors = LocalSmartisanColors.current
    val typography = LocalSmartisanTypography.current
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(
                    start = startIndent,
                    end = SmartisanDimens.SectionTitleEnd,
                    top = SmartisanDimens.SectionTitleVerticalMargin,
                    bottom = SmartisanDimens.SectionTitleVerticalMargin,
                )
                .heightIn(min = SmartisanDimens.SectionTitleMinHeight),
        contentAlignment = Alignment.CenterStart,
    ) {
        SmartisanText(
            text = text,
            style =
                typography.sectionTitle.copy(
                    fontWeight = fontWeight,
                    // 原版 shadowColor #2dffffff、shadowDy 2px：白色浮雕，只在浅色底上有意义。
                    shadow = if (colors.isLight) SectionTitleEmboss else null,
                ),
            color = colors.textSectionTitle,
            maxLines = 1,
        )
    }
}

private val SectionTitleEmboss = Shadow(color = Color(0x2DFFFFFF), offset = Offset(0f, 2f), blurRadius = 0.1f)

/**
 * 分组容器。
 *
 * **默认是透明的**，这一点很关键：原版的分组本身不画底色，
 * 卡片的白底、圆角与投影全部由每一行自己的 nine-patch 提供，
 * 分组之间露出的正是页面的细条纹底纹。
 *
 * 如果给分组画上一层不透明底色，会出现两个问题：
 * 条纹底纹被盖住；行的圆角与白底混在一起，看上去就没有圆角了。
 *
 * 需要整块底色时显式传 [color]。
 *
 * **分组自己不占纵向间距**：原版的 `list_item_vertical_gap`(14dp) 是一个插在
 * 两个分组之间的空白 View（`group_list_item_vertical_gap_layout`），不是分组
 * 自己的内边距 —— 两张卡片的投影（9-patch 上下各向外扩 14dp）正好落在这段留白里
 * 互相重叠。所以相邻两个分组之间请显式插一个 [SmartisanListVerticalGap]，
 * 有标题的分组也一样：留白插在标题前面（见 [SmartisanSectionTitle]）。
 *
 * [position] 是给「内容不是列表行」的分组用的（比如演示用的控件排排站）：
 * 这类分组里的内容自己不会画卡片，传 [position] 后由分组统一画上原版的
 * 分组卡片底图与向外投影，`color` / `shape` 随即失效。
 */
@Composable
fun SmartisanGroup(
    modifier: Modifier = Modifier,
    shape: Shape = LocalSmartisanShapes.current.none,
    color: Color = Color.Transparent,
    horizontalMargin: Dp = SmartisanDimens.ListItemHorizontalMargin,
    position: SmartisanGroupRowPosition? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                // 只有左右外边距；纵向间距由 [SmartisanListVerticalGap] 显式提供。
                .padding(horizontal = horizontalMargin)
                .then(
                    when {
                        position != null ->
                            Modifier.smartisanShadowBackground(
                                backgroundRes = smartisanGroupRowBackground(position),
                                shadowRes = smartisanGroupRowShadow(position),
                            )

                        color != Color.Transparent -> Modifier.background(color = color, shape = shape)
                        else -> Modifier
                    },
                ),
        content = content,
    )
}

/** 分组内的分隔线，左右缩进与内容对齐。 */
@Composable
fun SmartisanGroupDivider(
    modifier: Modifier = Modifier,
    startIndent: Dp = SmartisanDimens.RowContentStart,
) {
    SmartisanRowDivider(modifier = modifier, startIndent = startIndent)
}

/**
 * 卡片容器。
 *
 * 用于天气卡片、专辑卡片这类有描边和圆角的块。
 *
 * 传 [backgroundRes] + [shadowRes] 时使用原版的「内容底图 + 向外投影」两层结构
 * （见 `Modifier.smartisanShadowBackground`），此时 [color] 与 [shape] 不再生效；
 * 投影会画在卡片边界之外，所以调用方要留出外边距。
 */
@Composable
fun SmartisanCard(
    modifier: Modifier = Modifier,
    shape: Shape = LocalSmartisanShapes.current.medium,
    color: Color = LocalSmartisanColors.current.surface,
    @DrawableRes backgroundRes: Int? = null,
    @DrawableRes shadowRes: Int? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val backgroundModifier =
        if (backgroundRes != null && shadowRes != null) {
            Modifier.smartisanShadowBackground(backgroundRes, shadowRes)
        } else if (backgroundRes != null) {
            Modifier.smartisanDrawableBackground(backgroundRes)
        } else {
            Modifier.background(color = color, shape = shape)
        }
    Column(
        modifier = modifier.fillMaxWidth().then(backgroundModifier),
        content = content,
    )
}

/**
 * 分组行在分组里的位置。
 *
 * 原版把分组卡片拆成 top / middle / bottom / single 四张底图，
 * 每张都带自己的圆角、描边与按压态，所以行必须知道自己的位置。
 */
enum class SmartisanGroupRowPosition {
    /** 分组里唯一的一行（带完整描边）。 */
    Single,

    /** 分组第一行。 */
    Top,

    /** 分组中间行。 */
    Middle,

    /** 分组最后一行。 */
    Bottom,
}

/**
 * 取该位置对应的原版卡片投影 9-patch。
 *
 * 与 [smartisanGroupRowBackground] 配对使用，还原原版「底图 + 向外投影」的卡片质感。
 */
@DrawableRes
fun smartisanGroupRowShadow(position: SmartisanGroupRowPosition): Int =
    when (position) {
        SmartisanGroupRowPosition.Single -> SmartisanDrawables.GroupRowSingleShadow
        SmartisanGroupRowPosition.Top -> SmartisanDrawables.GroupRowTopShadow
        SmartisanGroupRowPosition.Middle -> SmartisanDrawables.GroupRowMiddleShadow
        SmartisanGroupRowPosition.Bottom -> SmartisanDrawables.GroupRowBottomShadow
    }

/** 取该位置对应的原版分组底图。 */
@DrawableRes
fun smartisanGroupRowBackground(position: SmartisanGroupRowPosition): Int =
    when (position) {
        SmartisanGroupRowPosition.Single -> SmartisanDrawables.GroupRowSingle
        SmartisanGroupRowPosition.Top -> SmartisanDrawables.GroupRowTop
        SmartisanGroupRowPosition.Middle -> SmartisanDrawables.GroupRowMiddle
        SmartisanGroupRowPosition.Bottom -> SmartisanDrawables.GroupRowBottom
    }

/**
 * 分组里的列表行：自动使用对应位置的原版分组底图。
 *
 * 这是 [SmartisanListItem] 的便捷包装：参数完全一致，只多了一个必须传的 [position]
 * —— 位置决定取上 / 中 / 下 / 单张哪一段卡片底图（圆角只出现在首尾）。
 *
 * **什么时候用它**：内容要拼成**一张**卡片时（原版设置页、列表页的分组）。
 * 分组里的每一行都按自己的位置取底图，`SmartisanGroup` 本身保持透明：
 *
 * ```kotlin
 * SmartisanGroup {
 *     SmartisanGroupItem(SmartisanGroupRowPosition.Top, "第一行")
 *     SmartisanGroupItem(SmartisanGroupRowPosition.Middle, "第二行", showDivider = true)
 *     SmartisanGroupItem(SmartisanGroupRowPosition.Bottom, "最后一行")
 * }
 * ```
 *
 * **什么时候不用它**：只想单独放一行（自带整张卡片底图）时用 [SmartisanListItem]；
 * 需要「一 / 二 / 三行」自适应版式时用 [SmartisanListRow]。
 */
@Composable
fun SmartisanGroupItem(
    position: SmartisanGroupRowPosition,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    selected: Boolean = false,
    showDivider: Boolean = false,
    dividerStartIndent: Dp = SmartisanDimens.RowContentStart,
    minHeight: Dp = SmartisanDimens.ListItemMinHeight,
    contentPadding: Dp = SmartisanDimens.RowContentStart,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
) {
    SmartisanListItem(
        title = title,
        modifier = modifier,
        summary = summary,
        leading = leading,
        trailing = trailing,
        enabled = enabled,
        selected = selected,
        showDivider = showDivider,
        dividerStartIndent = dividerStartIndent,
        minHeight = minHeight,
        contentPadding = contentPadding,
        rowBackgroundRes = smartisanGroupRowBackground(position),
        rowShadowRes = smartisanGroupRowShadow(position),
        onClick = onClick,
        onLongClick = onLongClick,
    )
}
