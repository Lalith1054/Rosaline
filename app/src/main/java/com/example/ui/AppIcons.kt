package com.example.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.vector.ImageVector
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Bold
import com.adamglin.phosphoricons.Fill
import com.adamglin.phosphoricons.Light
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.Thin
import com.adamglin.phosphoricons.bold.AppWindow as BoldAppWindow
import com.adamglin.phosphoricons.bold.ArrowLeft as BoldArrowLeft
import com.adamglin.phosphoricons.bold.ArrowsClockwise as BoldArrowsClockwise
import com.adamglin.phosphoricons.bold.Broom as BoldBroom
import com.adamglin.phosphoricons.bold.CalendarBlank as BoldCalendarBlank
import com.adamglin.phosphoricons.bold.CaretDown as BoldCaretDown
import com.adamglin.phosphoricons.bold.CaretLeft as BoldCaretLeft
import com.adamglin.phosphoricons.bold.CheckCircle as BoldCheckCircle
import com.adamglin.phosphoricons.bold.CloudArrowDown as BoldCloudArrowDown
import com.adamglin.phosphoricons.bold.CloudArrowUp as BoldCloudArrowUp
import com.adamglin.phosphoricons.bold.CloudCheck as BoldCloudCheck
import com.adamglin.phosphoricons.bold.Drop as BoldDrop
import com.adamglin.phosphoricons.bold.EnvelopeSimple as BoldEnvelopeSimple
import com.adamglin.phosphoricons.bold.Export as BoldExport
import com.adamglin.phosphoricons.bold.ForkKnife as BoldForkKnife
import com.adamglin.phosphoricons.bold.Gear as BoldGear
import com.adamglin.phosphoricons.bold.X as BoldX
import com.adamglin.phosphoricons.bold.HandSoap as BoldHandSoap
import com.adamglin.phosphoricons.bold.Heart as BoldHeart
import com.adamglin.phosphoricons.bold.HourglassHigh as BoldHourglassHigh
import com.adamglin.phosphoricons.bold.Info as BoldInfo
import com.adamglin.phosphoricons.bold.Moon as BoldMoon
import com.adamglin.phosphoricons.bold.Palette as BoldPalette
import com.adamglin.phosphoricons.bold.PencilSimple as BoldPencilSimple
import com.adamglin.phosphoricons.bold.Plus as BoldPlus
import com.adamglin.phosphoricons.bold.Rows as BoldRows
import com.adamglin.phosphoricons.bold.Shower as BoldShower
import com.adamglin.phosphoricons.bold.Smiley as BoldSmiley
import com.adamglin.phosphoricons.bold.Sparkle as BoldSparkle
import com.adamglin.phosphoricons.bold.SprayBottle as BoldSprayBottle
import com.adamglin.phosphoricons.bold.SquaresFour as BoldSquaresFour
import com.adamglin.phosphoricons.bold.Stop as BoldStop
import com.adamglin.phosphoricons.bold.Tag as BoldTag
import com.adamglin.phosphoricons.bold.TextAa as BoldTextAa
import com.adamglin.phosphoricons.bold.Tooth as BoldTooth
import com.adamglin.phosphoricons.bold.Trash as BoldTrash
import com.adamglin.phosphoricons.fill.AppWindow as FillAppWindow
import com.adamglin.phosphoricons.fill.ArrowLeft as FillArrowLeft
import com.adamglin.phosphoricons.fill.ArrowsClockwise as FillArrowsClockwise
import com.adamglin.phosphoricons.fill.Broom as FillBroom
import com.adamglin.phosphoricons.fill.CalendarBlank as FillCalendarBlank
import com.adamglin.phosphoricons.fill.CaretDown as FillCaretDown
import com.adamglin.phosphoricons.fill.CaretLeft as FillCaretLeft
import com.adamglin.phosphoricons.fill.CheckCircle as FillCheckCircle
import com.adamglin.phosphoricons.fill.CloudArrowDown as FillCloudArrowDown
import com.adamglin.phosphoricons.fill.CloudArrowUp as FillCloudArrowUp
import com.adamglin.phosphoricons.fill.CloudCheck as FillCloudCheck
import com.adamglin.phosphoricons.fill.Drop as FillDrop
import com.adamglin.phosphoricons.fill.EnvelopeSimple as FillEnvelopeSimple
import com.adamglin.phosphoricons.fill.Export as FillExport
import com.adamglin.phosphoricons.fill.ForkKnife as FillForkKnife
import com.adamglin.phosphoricons.fill.Gear as FillGear
import com.adamglin.phosphoricons.fill.X as FillX
import com.adamglin.phosphoricons.fill.HandSoap as FillHandSoap
import com.adamglin.phosphoricons.fill.Heart as FillHeart
import com.adamglin.phosphoricons.fill.HourglassHigh as FillHourglassHigh
import com.adamglin.phosphoricons.fill.Info as FillInfo
import com.adamglin.phosphoricons.fill.Moon as FillMoon
import com.adamglin.phosphoricons.fill.Palette as FillPalette
import com.adamglin.phosphoricons.fill.PencilSimple as FillPencilSimple
import com.adamglin.phosphoricons.fill.Plus as FillPlus
import com.adamglin.phosphoricons.fill.Rows as FillRows
import com.adamglin.phosphoricons.fill.Shower as FillShower
import com.adamglin.phosphoricons.fill.Smiley as FillSmiley
import com.adamglin.phosphoricons.fill.Sparkle as FillSparkle
import com.adamglin.phosphoricons.fill.SprayBottle as FillSprayBottle
import com.adamglin.phosphoricons.fill.SquaresFour as FillSquaresFour
import com.adamglin.phosphoricons.fill.Stop as FillStop
import com.adamglin.phosphoricons.fill.Tag as FillTag
import com.adamglin.phosphoricons.fill.TextAa as FillTextAa
import com.adamglin.phosphoricons.fill.Tooth as FillTooth
import com.adamglin.phosphoricons.fill.Trash as FillTrash
import com.adamglin.phosphoricons.light.AppWindow as LightAppWindow
import com.adamglin.phosphoricons.light.ArrowLeft as LightArrowLeft
import com.adamglin.phosphoricons.light.ArrowsClockwise as LightArrowsClockwise
import com.adamglin.phosphoricons.light.Broom as LightBroom
import com.adamglin.phosphoricons.light.CalendarBlank as LightCalendarBlank
import com.adamglin.phosphoricons.light.CaretDown as LightCaretDown
import com.adamglin.phosphoricons.light.CaretLeft as LightCaretLeft
import com.adamglin.phosphoricons.light.CheckCircle as LightCheckCircle
import com.adamglin.phosphoricons.light.CloudArrowDown as LightCloudArrowDown
import com.adamglin.phosphoricons.light.CloudArrowUp as LightCloudArrowUp
import com.adamglin.phosphoricons.light.CloudCheck as LightCloudCheck
import com.adamglin.phosphoricons.light.Drop as LightDrop
import com.adamglin.phosphoricons.light.EnvelopeSimple as LightEnvelopeSimple
import com.adamglin.phosphoricons.light.Export as LightExport
import com.adamglin.phosphoricons.light.ForkKnife as LightForkKnife
import com.adamglin.phosphoricons.light.Gear as LightGear
import com.adamglin.phosphoricons.light.X as LightX
import com.adamglin.phosphoricons.light.HandSoap as LightHandSoap
import com.adamglin.phosphoricons.light.Heart as LightHeart
import com.adamglin.phosphoricons.light.HourglassHigh as LightHourglassHigh
import com.adamglin.phosphoricons.light.Info as LightInfo
import com.adamglin.phosphoricons.light.Moon as LightMoon
import com.adamglin.phosphoricons.light.Palette as LightPalette
import com.adamglin.phosphoricons.light.PencilSimple as LightPencilSimple
import com.adamglin.phosphoricons.light.Plus as LightPlus
import com.adamglin.phosphoricons.light.Rows as LightRows
import com.adamglin.phosphoricons.light.Shower as LightShower
import com.adamglin.phosphoricons.light.Smiley as LightSmiley
import com.adamglin.phosphoricons.light.Sparkle as LightSparkle
import com.adamglin.phosphoricons.light.SprayBottle as LightSprayBottle
import com.adamglin.phosphoricons.light.SquaresFour as LightSquaresFour
import com.adamglin.phosphoricons.light.Stop as LightStop
import com.adamglin.phosphoricons.light.Tag as LightTag
import com.adamglin.phosphoricons.light.TextAa as LightTextAa
import com.adamglin.phosphoricons.light.Tooth as LightTooth
import com.adamglin.phosphoricons.light.Trash as LightTrash
import com.adamglin.phosphoricons.regular.AppWindow as RegularAppWindow
import com.adamglin.phosphoricons.regular.ArrowLeft as RegularArrowLeft
import com.adamglin.phosphoricons.regular.ArrowsClockwise as RegularArrowsClockwise
import com.adamglin.phosphoricons.regular.Broom as RegularBroom
import com.adamglin.phosphoricons.regular.CalendarBlank as RegularCalendarBlank
import com.adamglin.phosphoricons.regular.CaretDown as RegularCaretDown
import com.adamglin.phosphoricons.regular.CaretLeft as RegularCaretLeft
import com.adamglin.phosphoricons.regular.CheckCircle as RegularCheckCircle
import com.adamglin.phosphoricons.regular.CloudArrowDown as RegularCloudArrowDown
import com.adamglin.phosphoricons.regular.CloudArrowUp as RegularCloudArrowUp
import com.adamglin.phosphoricons.regular.CloudCheck as RegularCloudCheck
import com.adamglin.phosphoricons.regular.Drop as RegularDrop
import com.adamglin.phosphoricons.regular.EnvelopeSimple as RegularEnvelopeSimple
import com.adamglin.phosphoricons.regular.Export as RegularExport
import com.adamglin.phosphoricons.regular.ForkKnife as RegularForkKnife
import com.adamglin.phosphoricons.regular.Gear as RegularGear
import com.adamglin.phosphoricons.regular.X as RegularX
import com.adamglin.phosphoricons.regular.HandSoap as RegularHandSoap
import com.adamglin.phosphoricons.regular.Heart as RegularHeart
import com.adamglin.phosphoricons.regular.HourglassHigh as RegularHourglassHigh
import com.adamglin.phosphoricons.regular.Info as RegularInfo
import com.adamglin.phosphoricons.regular.Moon as RegularMoon
import com.adamglin.phosphoricons.regular.Palette as RegularPalette
import com.adamglin.phosphoricons.regular.PencilSimple as RegularPencilSimple
import com.adamglin.phosphoricons.regular.Plus as RegularPlus
import com.adamglin.phosphoricons.regular.Rows as RegularRows
import com.adamglin.phosphoricons.regular.Shower as RegularShower
import com.adamglin.phosphoricons.regular.Smiley as RegularSmiley
import com.adamglin.phosphoricons.regular.Sparkle as RegularSparkle
import com.adamglin.phosphoricons.regular.SprayBottle as RegularSprayBottle
import com.adamglin.phosphoricons.regular.SquaresFour as RegularSquaresFour
import com.adamglin.phosphoricons.regular.Stop as RegularStop
import com.adamglin.phosphoricons.regular.Tag as RegularTag
import com.adamglin.phosphoricons.regular.TextAa as RegularTextAa
import com.adamglin.phosphoricons.regular.Tooth as RegularTooth
import com.adamglin.phosphoricons.regular.Trash as RegularTrash
import com.adamglin.phosphoricons.thin.AppWindow as ThinAppWindow
import com.adamglin.phosphoricons.thin.ArrowLeft as ThinArrowLeft
import com.adamglin.phosphoricons.thin.ArrowsClockwise as ThinArrowsClockwise
import com.adamglin.phosphoricons.thin.Broom as ThinBroom
import com.adamglin.phosphoricons.thin.CalendarBlank as ThinCalendarBlank
import com.adamglin.phosphoricons.thin.CaretDown as ThinCaretDown
import com.adamglin.phosphoricons.thin.CaretLeft as ThinCaretLeft
import com.adamglin.phosphoricons.thin.CheckCircle as ThinCheckCircle
import com.adamglin.phosphoricons.thin.CloudArrowDown as ThinCloudArrowDown
import com.adamglin.phosphoricons.thin.CloudArrowUp as ThinCloudArrowUp
import com.adamglin.phosphoricons.thin.CloudCheck as ThinCloudCheck
import com.adamglin.phosphoricons.thin.Drop as ThinDrop
import com.adamglin.phosphoricons.thin.EnvelopeSimple as ThinEnvelopeSimple
import com.adamglin.phosphoricons.thin.Export as ThinExport
import com.adamglin.phosphoricons.thin.ForkKnife as ThinForkKnife
import com.adamglin.phosphoricons.thin.Gear as ThinGear
import com.adamglin.phosphoricons.thin.X as ThinX
import com.adamglin.phosphoricons.thin.HandSoap as ThinHandSoap
import com.adamglin.phosphoricons.thin.Heart as ThinHeart
import com.adamglin.phosphoricons.thin.HourglassHigh as ThinHourglassHigh
import com.adamglin.phosphoricons.thin.Info as ThinInfo
import com.adamglin.phosphoricons.thin.Moon as ThinMoon
import com.adamglin.phosphoricons.thin.Palette as ThinPalette
import com.adamglin.phosphoricons.thin.PencilSimple as ThinPencilSimple
import com.adamglin.phosphoricons.thin.Plus as ThinPlus
import com.adamglin.phosphoricons.thin.Rows as ThinRows
import com.adamglin.phosphoricons.thin.Shower as ThinShower
import com.adamglin.phosphoricons.thin.Smiley as ThinSmiley
import com.adamglin.phosphoricons.thin.Sparkle as ThinSparkle
import com.adamglin.phosphoricons.thin.SprayBottle as ThinSprayBottle
import com.adamglin.phosphoricons.thin.SquaresFour as ThinSquaresFour
import com.adamglin.phosphoricons.thin.Stop as ThinStop
import com.adamglin.phosphoricons.thin.Tag as ThinTag
import com.adamglin.phosphoricons.thin.TextAa as ThinTextAa
import com.adamglin.phosphoricons.thin.Tooth as ThinTooth
import com.adamglin.phosphoricons.thin.Trash as ThinTrash
import com.example.data.AppIconStyle

val LocalIconStyle = compositionLocalOf { AppIconStyle.REGULAR }

enum class AppIconId {
    Plus,
    Gear,
    X,
    PencilSimple,
    Trash,
    Stop,
    ArrowsClockwise,
    CaretDown,
    CaretLeft,
    CalendarBlank,
    HourglassHigh,
    CheckCircle,
    ArrowLeft,
    Moon,
    Palette,
    Export,
    Broom,
    Info,
    CloudCheck,
    CloudArrowUp,
    CloudArrowDown,
    EnvelopeSimple,
    AppWindow,
    TextAa,
    Heart,
    Shower,
    SprayBottle,
    Sparkle,
    Tooth,
    Smiley,
    Drop,
    HandSoap,
    ForkKnife,
    Tag
}

@Composable
fun appIconVector(
    id: AppIconId,
    style: AppIconStyle = LocalIconStyle.current
): ImageVector = resolvePhosphorIcon(id, style)

fun resolvePhosphorIcon(
    id: AppIconId,
    style: AppIconStyle
): ImageVector = when (style) {
    AppIconStyle.REGULAR -> when (id) {
        AppIconId.Plus -> PhosphorIcons.Regular.RegularPlus
        AppIconId.Gear -> PhosphorIcons.Regular.RegularGear
        AppIconId.X -> PhosphorIcons.Regular.RegularX
        AppIconId.PencilSimple -> PhosphorIcons.Regular.RegularPencilSimple
        AppIconId.Trash -> PhosphorIcons.Regular.RegularTrash
        AppIconId.Stop -> PhosphorIcons.Regular.RegularStop
        AppIconId.ArrowsClockwise -> PhosphorIcons.Regular.RegularArrowsClockwise
        AppIconId.CaretDown -> PhosphorIcons.Regular.RegularCaretDown
        AppIconId.CaretLeft -> PhosphorIcons.Regular.RegularCaretLeft
        AppIconId.CalendarBlank -> PhosphorIcons.Regular.RegularCalendarBlank
        AppIconId.HourglassHigh -> PhosphorIcons.Regular.RegularHourglassHigh
        AppIconId.CheckCircle -> PhosphorIcons.Regular.RegularCheckCircle
        AppIconId.ArrowLeft -> PhosphorIcons.Regular.RegularArrowLeft
        AppIconId.Moon -> PhosphorIcons.Regular.RegularMoon
        AppIconId.Palette -> PhosphorIcons.Regular.RegularPalette
        AppIconId.Export -> PhosphorIcons.Regular.RegularExport
        AppIconId.Broom -> PhosphorIcons.Regular.RegularBroom
        AppIconId.Info -> PhosphorIcons.Regular.RegularInfo
        AppIconId.CloudCheck -> PhosphorIcons.Regular.RegularCloudCheck
        AppIconId.CloudArrowUp -> PhosphorIcons.Regular.RegularCloudArrowUp
        AppIconId.CloudArrowDown -> PhosphorIcons.Regular.RegularCloudArrowDown
        AppIconId.EnvelopeSimple -> PhosphorIcons.Regular.RegularEnvelopeSimple
        AppIconId.AppWindow -> PhosphorIcons.Regular.RegularAppWindow
        AppIconId.TextAa -> PhosphorIcons.Regular.RegularTextAa
        AppIconId.Heart -> PhosphorIcons.Regular.RegularHeart
        AppIconId.Shower -> PhosphorIcons.Regular.RegularShower
        AppIconId.SprayBottle -> PhosphorIcons.Regular.RegularSprayBottle
        AppIconId.Sparkle -> PhosphorIcons.Regular.RegularSparkle
        AppIconId.Tooth -> PhosphorIcons.Regular.RegularTooth
        AppIconId.Smiley -> PhosphorIcons.Regular.RegularSmiley
        AppIconId.Drop -> PhosphorIcons.Regular.RegularDrop
        AppIconId.HandSoap -> PhosphorIcons.Regular.RegularHandSoap
        AppIconId.ForkKnife -> PhosphorIcons.Regular.RegularForkKnife
        AppIconId.Tag -> PhosphorIcons.Regular.RegularTag
    }

    AppIconStyle.FILLED -> when (id) {
        AppIconId.Plus -> PhosphorIcons.Fill.FillPlus
        AppIconId.Gear -> PhosphorIcons.Fill.FillGear
        AppIconId.X -> PhosphorIcons.Fill.FillX
        AppIconId.PencilSimple -> PhosphorIcons.Fill.FillPencilSimple
        AppIconId.Trash -> PhosphorIcons.Fill.FillTrash
        AppIconId.Stop -> PhosphorIcons.Fill.FillStop
        AppIconId.ArrowsClockwise -> PhosphorIcons.Fill.FillArrowsClockwise
        AppIconId.CaretDown -> PhosphorIcons.Fill.FillCaretDown
        AppIconId.CaretLeft -> PhosphorIcons.Fill.FillCaretLeft
        AppIconId.CalendarBlank -> PhosphorIcons.Fill.FillCalendarBlank
        AppIconId.HourglassHigh -> PhosphorIcons.Fill.FillHourglassHigh
        AppIconId.CheckCircle -> PhosphorIcons.Fill.FillCheckCircle
        AppIconId.ArrowLeft -> PhosphorIcons.Fill.FillArrowLeft
        AppIconId.Moon -> PhosphorIcons.Fill.FillMoon
        AppIconId.Palette -> PhosphorIcons.Fill.FillPalette
        AppIconId.Export -> PhosphorIcons.Fill.FillExport
        AppIconId.Broom -> PhosphorIcons.Fill.FillBroom
        AppIconId.Info -> PhosphorIcons.Fill.FillInfo
        AppIconId.CloudCheck -> PhosphorIcons.Fill.FillCloudCheck
        AppIconId.CloudArrowUp -> PhosphorIcons.Fill.FillCloudArrowUp
        AppIconId.CloudArrowDown -> PhosphorIcons.Fill.FillCloudArrowDown
        AppIconId.EnvelopeSimple -> PhosphorIcons.Fill.FillEnvelopeSimple
        AppIconId.AppWindow -> PhosphorIcons.Fill.FillAppWindow
        AppIconId.TextAa -> PhosphorIcons.Fill.FillTextAa
        AppIconId.Heart -> PhosphorIcons.Fill.FillHeart
        AppIconId.Shower -> PhosphorIcons.Fill.FillShower
        AppIconId.SprayBottle -> PhosphorIcons.Fill.FillSprayBottle
        AppIconId.Sparkle -> PhosphorIcons.Fill.FillSparkle
        AppIconId.Tooth -> PhosphorIcons.Fill.FillTooth
        AppIconId.Smiley -> PhosphorIcons.Fill.FillSmiley
        AppIconId.Drop -> PhosphorIcons.Fill.FillDrop
        AppIconId.HandSoap -> PhosphorIcons.Fill.FillHandSoap
        AppIconId.ForkKnife -> PhosphorIcons.Fill.FillForkKnife
        AppIconId.Tag -> PhosphorIcons.Fill.FillTag
    }

    AppIconStyle.BOLD -> when (id) {
        AppIconId.Plus -> PhosphorIcons.Bold.BoldPlus
        AppIconId.Gear -> PhosphorIcons.Bold.BoldGear
        AppIconId.X -> PhosphorIcons.Bold.BoldX
        AppIconId.PencilSimple -> PhosphorIcons.Bold.BoldPencilSimple
        AppIconId.Trash -> PhosphorIcons.Bold.BoldTrash
        AppIconId.Stop -> PhosphorIcons.Bold.BoldStop
        AppIconId.ArrowsClockwise -> PhosphorIcons.Bold.BoldArrowsClockwise
        AppIconId.CaretDown -> PhosphorIcons.Bold.BoldCaretDown
        AppIconId.CaretLeft -> PhosphorIcons.Bold.BoldCaretLeft
        AppIconId.CalendarBlank -> PhosphorIcons.Bold.BoldCalendarBlank
        AppIconId.HourglassHigh -> PhosphorIcons.Bold.BoldHourglassHigh
        AppIconId.CheckCircle -> PhosphorIcons.Bold.BoldCheckCircle
        AppIconId.ArrowLeft -> PhosphorIcons.Bold.BoldArrowLeft
        AppIconId.Moon -> PhosphorIcons.Bold.BoldMoon
        AppIconId.Palette -> PhosphorIcons.Bold.BoldPalette
        AppIconId.Export -> PhosphorIcons.Bold.BoldExport
        AppIconId.Broom -> PhosphorIcons.Bold.BoldBroom
        AppIconId.Info -> PhosphorIcons.Bold.BoldInfo
        AppIconId.CloudCheck -> PhosphorIcons.Bold.BoldCloudCheck
        AppIconId.CloudArrowUp -> PhosphorIcons.Bold.BoldCloudArrowUp
        AppIconId.CloudArrowDown -> PhosphorIcons.Bold.BoldCloudArrowDown
        AppIconId.EnvelopeSimple -> PhosphorIcons.Bold.BoldEnvelopeSimple
        AppIconId.AppWindow -> PhosphorIcons.Bold.BoldAppWindow
        AppIconId.TextAa -> PhosphorIcons.Bold.BoldTextAa
        AppIconId.Heart -> PhosphorIcons.Bold.BoldHeart
        AppIconId.Shower -> PhosphorIcons.Bold.BoldShower
        AppIconId.SprayBottle -> PhosphorIcons.Bold.BoldSprayBottle
        AppIconId.Sparkle -> PhosphorIcons.Bold.BoldSparkle
        AppIconId.Tooth -> PhosphorIcons.Bold.BoldTooth
        AppIconId.Smiley -> PhosphorIcons.Bold.BoldSmiley
        AppIconId.Drop -> PhosphorIcons.Bold.BoldDrop
        AppIconId.HandSoap -> PhosphorIcons.Bold.BoldHandSoap
        AppIconId.ForkKnife -> PhosphorIcons.Bold.BoldForkKnife
        AppIconId.Tag -> PhosphorIcons.Bold.BoldTag
    }

    AppIconStyle.LIGHT -> when (id) {
        AppIconId.Plus -> PhosphorIcons.Light.LightPlus
        AppIconId.Gear -> PhosphorIcons.Light.LightGear
        AppIconId.X -> PhosphorIcons.Light.LightX
        AppIconId.PencilSimple -> PhosphorIcons.Light.LightPencilSimple
        AppIconId.Trash -> PhosphorIcons.Light.LightTrash
        AppIconId.Stop -> PhosphorIcons.Light.LightStop
        AppIconId.ArrowsClockwise -> PhosphorIcons.Light.LightArrowsClockwise
        AppIconId.CaretDown -> PhosphorIcons.Light.LightCaretDown
        AppIconId.CaretLeft -> PhosphorIcons.Light.LightCaretLeft
        AppIconId.CalendarBlank -> PhosphorIcons.Light.LightCalendarBlank
        AppIconId.HourglassHigh -> PhosphorIcons.Light.LightHourglassHigh
        AppIconId.CheckCircle -> PhosphorIcons.Light.LightCheckCircle
        AppIconId.ArrowLeft -> PhosphorIcons.Light.LightArrowLeft
        AppIconId.Moon -> PhosphorIcons.Light.LightMoon
        AppIconId.Palette -> PhosphorIcons.Light.LightPalette
        AppIconId.Export -> PhosphorIcons.Light.LightExport
        AppIconId.Broom -> PhosphorIcons.Light.LightBroom
        AppIconId.Info -> PhosphorIcons.Light.LightInfo
        AppIconId.CloudCheck -> PhosphorIcons.Light.LightCloudCheck
        AppIconId.CloudArrowUp -> PhosphorIcons.Light.LightCloudArrowUp
        AppIconId.CloudArrowDown -> PhosphorIcons.Light.LightCloudArrowDown
        AppIconId.EnvelopeSimple -> PhosphorIcons.Light.LightEnvelopeSimple
        AppIconId.AppWindow -> PhosphorIcons.Light.LightAppWindow
        AppIconId.TextAa -> PhosphorIcons.Light.LightTextAa
        AppIconId.Heart -> PhosphorIcons.Light.LightHeart
        AppIconId.Shower -> PhosphorIcons.Light.LightShower
        AppIconId.SprayBottle -> PhosphorIcons.Light.LightSprayBottle
        AppIconId.Sparkle -> PhosphorIcons.Light.LightSparkle
        AppIconId.Tooth -> PhosphorIcons.Light.LightTooth
        AppIconId.Smiley -> PhosphorIcons.Light.LightSmiley
        AppIconId.Drop -> PhosphorIcons.Light.LightDrop
        AppIconId.HandSoap -> PhosphorIcons.Light.LightHandSoap
        AppIconId.ForkKnife -> PhosphorIcons.Light.LightForkKnife
        AppIconId.Tag -> PhosphorIcons.Light.LightTag
    }

    AppIconStyle.THIN -> when (id) {
        AppIconId.Plus -> PhosphorIcons.Thin.ThinPlus
        AppIconId.Gear -> PhosphorIcons.Thin.ThinGear
        AppIconId.X -> PhosphorIcons.Thin.ThinX
        AppIconId.PencilSimple -> PhosphorIcons.Thin.ThinPencilSimple
        AppIconId.Trash -> PhosphorIcons.Thin.ThinTrash
        AppIconId.Stop -> PhosphorIcons.Thin.ThinStop
        AppIconId.ArrowsClockwise -> PhosphorIcons.Thin.ThinArrowsClockwise
        AppIconId.CaretDown -> PhosphorIcons.Thin.ThinCaretDown
        AppIconId.CaretLeft -> PhosphorIcons.Thin.ThinCaretLeft
        AppIconId.CalendarBlank -> PhosphorIcons.Thin.ThinCalendarBlank
        AppIconId.HourglassHigh -> PhosphorIcons.Thin.ThinHourglassHigh
        AppIconId.CheckCircle -> PhosphorIcons.Thin.ThinCheckCircle
        AppIconId.ArrowLeft -> PhosphorIcons.Thin.ThinArrowLeft
        AppIconId.Moon -> PhosphorIcons.Thin.ThinMoon
        AppIconId.Palette -> PhosphorIcons.Thin.ThinPalette
        AppIconId.Export -> PhosphorIcons.Thin.ThinExport
        AppIconId.Broom -> PhosphorIcons.Thin.ThinBroom
        AppIconId.Info -> PhosphorIcons.Thin.ThinInfo
        AppIconId.CloudCheck -> PhosphorIcons.Thin.ThinCloudCheck
        AppIconId.CloudArrowUp -> PhosphorIcons.Thin.ThinCloudArrowUp
        AppIconId.CloudArrowDown -> PhosphorIcons.Thin.ThinCloudArrowDown
        AppIconId.EnvelopeSimple -> PhosphorIcons.Thin.ThinEnvelopeSimple
        AppIconId.AppWindow -> PhosphorIcons.Thin.ThinAppWindow
        AppIconId.TextAa -> PhosphorIcons.Thin.ThinTextAa
        AppIconId.Heart -> PhosphorIcons.Thin.ThinHeart
        AppIconId.Shower -> PhosphorIcons.Thin.ThinShower
        AppIconId.SprayBottle -> PhosphorIcons.Thin.ThinSprayBottle
        AppIconId.Sparkle -> PhosphorIcons.Thin.ThinSparkle
        AppIconId.Tooth -> PhosphorIcons.Thin.ThinTooth
        AppIconId.Smiley -> PhosphorIcons.Thin.ThinSmiley
        AppIconId.Drop -> PhosphorIcons.Thin.ThinDrop
        AppIconId.HandSoap -> PhosphorIcons.Thin.ThinHandSoap
        AppIconId.ForkKnife -> PhosphorIcons.Thin.ThinForkKnife
        AppIconId.Tag -> PhosphorIcons.Thin.ThinTag
    }
}
