package com.metrolist.music.clip.render

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import com.metrolist.music.clip.model.ClipRenderInput
import kotlin.math.min

/**
 * Diverse structural layout builders so themes break away from a single shared template:
 * - Bottom docked player bar + tall upper lyric canvas
 * - Corner floating 3D cover + asymmetric open lyric stage
 * - Vertical spine / split-column layout across all aspect ratios
 * - Upper hero scenery + lower cinema/editorial stanza
 */
internal object ClipLayoutTemplates {

    fun bottomBarPlayerLayout(
        inner: RectF,
        scale: Float,
        input: ClipRenderInput,
        headerColor: Int,
        lyricPresentation: ClipLyricPresentation,
        lyricSurfaceStyle: ClipLyricSurfaceStyle = ClipLyricSurfaceStyle.STANDARD,
        coverShape: ClipCoverShape = ClipCoverShape.ROUNDED_RECT,
        coverFilter: ClipCoverFilter = ClipCoverFilter.NONE,
        coverBorderColor: Int? = null,
        trackInfoStyle: ClipTrackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
        lyricRotationDeg: Float = 0f,
        lyricTiltXDeg: Float = 0f,
        lyricFontScale: Float = 1f,
        lyricTextShadowColor: Int? = null,
        coverRotationDeg: Float = 0f,
        coverTiltYDeg: Float = 0f,
        foregroundOverlay: ((Canvas) -> Unit)? = null,
    ): ClipContentRegion {
        val isNoLyrics = input.lyrics.isEmpty()
        val isLand = inner.width() > inner.height() * 1.18f
        if (isNoLyrics || isLand) {
            return ClipRenderPrimitives.computeAdaptiveLayout(
                inner = inner,
                scale = scale,
                input = input,
                headerColor = headerColor,
                lyricSurfaceStyle = lyricSurfaceStyle,
                coverFilter = coverFilter,
                coverShape = coverShape,
                coverBorderColor = coverBorderColor,
                lyricTextShadowColor = lyricTextShadowColor,
                lyricPresentation = lyricPresentation,
                lyricRotationDeg = lyricRotationDeg,
                lyricTiltXDeg = lyricTiltXDeg,
                lyricFontScale = lyricFontScale,
                coverRotationDeg = coverRotationDeg,
                coverTiltYDeg = coverTiltYDeg,
                trackInfoStyle = trackInfoStyle,
                forceLandscapeSideBySide = isLand,
                foregroundOverlay = foregroundOverlay,
            )
        }

        val dockH = min(inner.height() * 0.22f, 128f * scale).coerceAtLeast(82f * scale)
        val dockTop = inner.bottom - dockH
        val coverSize = dockH - 12f * scale
        val coverRect = RectF(inner.left + 8f * scale, dockTop + 6f * scale, inner.left + 8f * scale + coverSize, dockTop + 6f * scale + coverSize)
        val infoRect = RectF(coverRect.right + 14f * scale, coverRect.top, inner.right - 8f * scale, coverRect.bottom)
        val lyricRect = RectF(inner.left + 6f * scale, inner.top + 8f * scale, inner.right - 6f * scale, dockTop - 16f * scale)

        return ClipContentRegion(
            contentBounds = inner,
            coverRect = coverRect,
            lyricBounds = lyricRect,
            titleY = infoRect.top + infoRect.height() * 0.44f,
            artistY = infoRect.top + infoRect.height() * 0.80f,
            headerTextColor = headerColor,
            lyricSurfaceStyle = lyricSurfaceStyle,
            coverFilter = coverFilter,
            coverShape = coverShape,
            coverBorderColor = coverBorderColor,
            lyricTextShadowColor = lyricTextShadowColor,
            lyricPresentation = lyricPresentation,
            lyricRotationDeg = lyricRotationDeg,
            lyricTiltXDeg = lyricTiltXDeg,
            lyricFontScale = lyricFontScale,
            coverRotationDeg = coverRotationDeg,
            coverTiltYDeg = coverTiltYDeg,
            trackInfoRect = infoRect,
            trackInfoAlign = Paint.Align.LEFT,
            trackInfoStyle = trackInfoStyle,
            foregroundOverlay = foregroundOverlay,
        )
    }

    fun topRightFloatingCoverLayout(
        inner: RectF,
        scale: Float,
        input: ClipRenderInput,
        headerColor: Int,
        lyricPresentation: ClipLyricPresentation,
        lyricSurfaceStyle: ClipLyricSurfaceStyle = ClipLyricSurfaceStyle.STANDARD,
        coverShape: ClipCoverShape = ClipCoverShape.ROUNDED_RECT,
        coverFilter: ClipCoverFilter = ClipCoverFilter.NONE,
        coverBorderColor: Int? = null,
        trackInfoStyle: ClipTrackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
        coverRotationDeg: Float = 3f,
        coverTiltYDeg: Float = -5f,
        lyricAlign: Paint.Align = Paint.Align.LEFT,
        lyricRotationDeg: Float = 0f,
        lyricFontScale: Float = 1f,
        lyricTextShadowColor: Int? = null,
        foregroundOverlay: ((Canvas) -> Unit)? = null,
    ): ClipContentRegion {
        val isNoLyrics = input.lyrics.isEmpty()
        val isLand = inner.width() > inner.height() * 1.18f
        if (isNoLyrics || isLand) {
            return ClipRenderPrimitives.computeAdaptiveLayout(
                inner = inner,
                scale = scale,
                input = input,
                headerColor = headerColor,
                lyricSurfaceStyle = lyricSurfaceStyle,
                coverFilter = coverFilter,
                coverShape = coverShape,
                coverBorderColor = coverBorderColor,
                lyricTextShadowColor = lyricTextShadowColor,
                lyricPresentation = lyricPresentation,
                lyricAlignOverride = lyricAlign,
                lyricRotationDeg = lyricRotationDeg,
                lyricFontScale = lyricFontScale,
                coverRotationDeg = coverRotationDeg,
                coverTiltYDeg = coverTiltYDeg,
                trackInfoStyle = trackInfoStyle,
                forceLandscapeSideBySide = isLand,
                foregroundOverlay = foregroundOverlay,
            )
        }

        val coverSize = min(inner.width() * 0.28f, inner.height() * 0.24f).coerceIn(82f * scale, 168f * scale)
        val coverRect = RectF(inner.right - coverSize - 10f * scale, inner.top + 8f * scale, inner.right - 10f * scale, inner.top + 8f * scale + coverSize)
        val infoRect = RectF(inner.left + 8f * scale, coverRect.top + 10f * scale, coverRect.left - 14f * scale, coverRect.bottom - 6f * scale)
        val lyricRect = RectF(inner.left + 10f * scale, coverRect.bottom + 20f * scale, inner.right - 10f * scale, inner.bottom - 10f * scale)

        return ClipContentRegion(
            contentBounds = inner,
            coverRect = coverRect,
            lyricBounds = lyricRect,
            titleY = infoRect.top + infoRect.height() * 0.42f,
            artistY = infoRect.top + infoRect.height() * 0.78f,
            headerTextColor = headerColor,
            lyricSurfaceStyle = lyricSurfaceStyle,
            coverFilter = coverFilter,
            coverShape = coverShape,
            coverBorderColor = coverBorderColor,
            lyricTextShadowColor = lyricTextShadowColor,
            lyricPresentation = lyricPresentation,
            lyricAlignOverride = lyricAlign,
            lyricRotationDeg = lyricRotationDeg,
            lyricFontScale = lyricFontScale,
            coverRotationDeg = coverRotationDeg,
            coverTiltYDeg = coverTiltYDeg,
            trackInfoRect = infoRect,
            trackInfoAlign = Paint.Align.LEFT,
            trackInfoStyle = trackInfoStyle,
            foregroundOverlay = foregroundOverlay,
        )
    }

    fun splitSideColumnLayout(
        inner: RectF,
        scale: Float,
        input: ClipRenderInput,
        headerColor: Int,
        lyricPresentation: ClipLyricPresentation,
        coverOnRight: Boolean = false,
        lyricSurfaceStyle: ClipLyricSurfaceStyle = ClipLyricSurfaceStyle.STANDARD,
        coverShape: ClipCoverShape = ClipCoverShape.ROUNDED_RECT,
        coverFilter: ClipCoverFilter = ClipCoverFilter.NONE,
        coverBorderColor: Int? = null,
        trackInfoStyle: ClipTrackInfoStyle = ClipTrackInfoStyle.VINYL_SPINE_STRIP,
        coverTiltYDeg: Float = 5f,
        coverRotationDeg: Float = 0f,
        lyricTextShadowColor: Int? = null,
        foregroundOverlay: ((Canvas) -> Unit)? = null,
    ): ClipContentRegion {
        if (input.lyrics.isEmpty()) {
            return ClipRenderPrimitives.computeAdaptiveLayout(
                inner = inner, scale = scale, input = input, headerColor = headerColor,
                lyricSurfaceStyle = lyricSurfaceStyle, coverFilter = coverFilter,
                coverShape = coverShape, coverBorderColor = coverBorderColor,
                lyricTextShadowColor = lyricTextShadowColor, coverTiltYDeg = coverTiltYDeg,
                foregroundOverlay = foregroundOverlay,
            )
        }

        val isYouTube = input.aspectRatio.isYouTubeFormat
        val sideW = min(inner.width() * (if (isYouTube) 0.36f else 0.34f), inner.height() * (if (isYouTube) 0.48f else 0.42f)).coerceAtLeast(106f * scale)
        val sideLeft = if (coverOnRight) inner.right - sideW else inner.left
        val sideRight = sideLeft + sideW
        val coverSize = (sideW - 14f * scale).coerceAtMost(inner.height() * (if (isYouTube) 0.62f else 0.56f))
        val coverX = sideLeft + (sideW - coverSize) / 2f
        val coverY = inner.top + (inner.height() - coverSize - 92f * scale).coerceAtLeast(12f * scale) * 0.35f
        val coverRect = RectF(coverX, coverY, coverX + coverSize, coverY + coverSize)
        val infoRect = RectF(sideLeft + 4f * scale, coverRect.bottom + 12f * scale, sideRight - 4f * scale, (coverRect.bottom + 98f * scale).coerceAtMost(inner.bottom - 8f * scale))
        val lyricRect = if (coverOnRight) {
            RectF(inner.left + 8f * scale, inner.top + 10f * scale, sideLeft - 12f * scale, inner.bottom - 10f * scale)
        } else {
            RectF(sideRight + 12f * scale, inner.top + 10f * scale, inner.right - 8f * scale, inner.bottom - 10f * scale)
        }

        return ClipContentRegion(
            contentBounds = inner,
            coverRect = coverRect,
            lyricBounds = lyricRect,
            titleY = infoRect.top + 28f * scale,
            artistY = infoRect.top + 58f * scale,
            headerTextColor = headerColor,
            lyricSurfaceStyle = lyricSurfaceStyle,
            coverFilter = coverFilter,
            coverShape = coverShape,
            coverBorderColor = coverBorderColor,
            lyricTextShadowColor = lyricTextShadowColor,
            lyricPresentation = lyricPresentation,
            lyricFontScale = if (isYouTube) 1.12f else 1f,
            lyricAlignOverride = Paint.Align.LEFT,
            coverRotationDeg = coverRotationDeg,
            coverTiltYDeg = if (coverOnRight) -coverTiltYDeg else coverTiltYDeg,
            trackInfoRect = infoRect,
            trackInfoAlign = Paint.Align.CENTER,
            trackInfoStyle = trackInfoStyle,
            foregroundOverlay = foregroundOverlay,
        )
    }

    fun cinemaLowerSubtitlesLayout(
        inner: RectF,
        scale: Float,
        input: ClipRenderInput,
        headerColor: Int,
        coverShape: ClipCoverShape = ClipCoverShape.ROUNDED_RECT,
        coverFilter: ClipCoverFilter = ClipCoverFilter.NONE,
        coverBorderColor: Int? = null,
        suppressCoverCard: Boolean = false,
        trackInfoStyle: ClipTrackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
        lyricPresentation: ClipLyricPresentation = ClipLyricPresentation.SUBTITLE_WIDESCREEN_CINEMA,
        lyricSurfaceStyle: ClipLyricSurfaceStyle = ClipLyricSurfaceStyle.DUAL_STROKE_CINEMA,
        coverRotationDeg: Float = 0f,
        coverTiltXDeg: Float = 0f,
        coverTiltYDeg: Float = 0f,
        foregroundOverlay: ((Canvas) -> Unit)? = null,
    ): ClipContentRegion {
        if (input.lyrics.isEmpty()) {
            return ClipRenderPrimitives.computeAdaptiveLayout(
                inner = inner, scale = scale, input = input, headerColor = headerColor,
                suppressDefaultCoverCard = suppressCoverCard, lyricSurfaceStyle = lyricSurfaceStyle,
                coverFilter = coverFilter, coverShape = coverShape, coverBorderColor = coverBorderColor,
                foregroundOverlay = foregroundOverlay,
            )
        }

        val isLand = inner.width() > inner.height() * 1.18f
        val isYouTube = input.aspectRatio.isYouTubeFormat
        val coverSize = if (isLand) min(inner.height() * 0.48f, inner.width() * 0.26f) else min(inner.width() * 0.36f, inner.height() * 0.28f)
        val coverX = inner.centerX() - coverSize / 2f
        val coverY = inner.top + 14f * scale
        val coverRect = RectF(coverX, coverY, coverX + coverSize, coverY + coverSize)
        val infoTop = if (suppressCoverCard) inner.top + 10f * scale else coverRect.bottom + 10f * scale
        val infoRect = RectF(inner.left + 16f * scale, infoTop, inner.right - 16f * scale, infoTop + 66f * scale)
        val lyricRect = RectF(inner.left + 14f * scale, maxOf(infoRect.bottom + 12f * scale, inner.bottom - inner.height() * 0.50f), inner.right - 14f * scale, inner.bottom - 10f * scale)

        return ClipContentRegion(
            contentBounds = inner,
            coverRect = coverRect,
            lyricBounds = lyricRect,
            titleY = infoRect.top + 28f * scale,
            artistY = infoRect.top + 56f * scale,
            headerTextColor = headerColor,
            suppressDefaultCoverCard = suppressCoverCard,
            lyricSurfaceStyle = lyricSurfaceStyle,
            coverFilter = coverFilter,
            coverShape = coverShape,
            coverBorderColor = coverBorderColor,
            lyricTextShadowColor = 0xDD000000.toInt(),
            lyricPresentation = lyricPresentation,
            lyricFontScale = if (isYouTube) 1.12f else 1f,
            lyricVerticalBias = 0.85f,
            coverRotationDeg = coverRotationDeg,
            coverTiltXDeg = coverTiltXDeg,
            coverTiltYDeg = coverTiltYDeg,
            trackInfoRect = infoRect,
            trackInfoAlign = Paint.Align.CENTER,
            trackInfoStyle = trackInfoStyle,
            foregroundOverlay = foregroundOverlay,
        )
    }

    /**
     * Responsive poster composition: dramatic asymmetric split stage on YouTube 16:9 widescreen,
     * hero top-framed gallery poster with deep spacious lyric stage on Shorts 9:16 & Portrait.
     */
    fun wideSplitPosterLayout(
        inner: RectF,
        scale: Float,
        input: ClipRenderInput,
        headerColor: Int,
        lyricPresentation: ClipLyricPresentation,
        coverOnRight: Boolean = false,
        lyricSurfaceStyle: ClipLyricSurfaceStyle = ClipLyricSurfaceStyle.STANDARD,
        coverShape: ClipCoverShape = ClipCoverShape.ROUNDED_RECT,
        coverFilter: ClipCoverFilter = ClipCoverFilter.NONE,
        coverBorderColor: Int? = null,
        trackInfoStyle: ClipTrackInfoStyle = ClipTrackInfoStyle.BADGE_PILL,
        lyricFontScale: Float = 1.04f,
        coverRotationDeg: Float = 0f,
        coverTiltYDeg: Float = 4f,
        lyricTextShadowColor: Int? = null,
        foregroundOverlay: ((Canvas) -> Unit)? = null,
    ): ClipContentRegion {
        val isLand = inner.width() > inner.height() * 1.18f
        if (input.lyrics.isEmpty() || isLand) {
            return splitSideColumnLayout(
                inner = inner,
                scale = scale,
                input = input,
                headerColor = headerColor,
                lyricPresentation = lyricPresentation,
                coverOnRight = coverOnRight,
                lyricSurfaceStyle = lyricSurfaceStyle,
                coverShape = coverShape,
                coverFilter = coverFilter,
                coverBorderColor = coverBorderColor,
                trackInfoStyle = trackInfoStyle,
                coverTiltYDeg = coverTiltYDeg,
                coverRotationDeg = coverRotationDeg,
                lyricTextShadowColor = lyricTextShadowColor,
                foregroundOverlay = foregroundOverlay,
            )
        }

        // Tall Shorts 9:16 / Portrait 4:5 / Square 1:1 layout with prominent cover & wide open lyric theater
        val coverSize = min(inner.width() * 0.38f, inner.height() * 0.25f).coerceIn(92f * scale, 220f * scale)
        val coverX = inner.centerX() - coverSize / 2f
        val coverY = inner.top + 8f * scale
        val coverRect = RectF(coverX, coverY, coverX + coverSize, coverY + coverSize)
        val infoRect = RectF(inner.left + 12f * scale, coverRect.bottom + 10f * scale, inner.right - 12f * scale, coverRect.bottom + 76f * scale)
        val lyricRect = RectF(inner.left + 10f * scale, infoRect.bottom + 12f * scale, inner.right - 10f * scale, inner.bottom - 10f * scale)
        return ClipContentRegion(
            contentBounds = inner,
            coverRect = coverRect,
            lyricBounds = lyricRect,
            titleY = infoRect.top + 26f * scale,
            artistY = infoRect.top + 56f * scale,
            headerTextColor = headerColor,
            lyricSurfaceStyle = lyricSurfaceStyle,
            coverFilter = coverFilter,
            coverShape = coverShape,
            coverBorderColor = coverBorderColor,
            lyricTextShadowColor = lyricTextShadowColor,
            lyricPresentation = lyricPresentation,
            lyricFontScale = lyricFontScale,
            coverRotationDeg = coverRotationDeg,
            coverTiltYDeg = coverTiltYDeg,
            trackInfoRect = infoRect,
            trackInfoAlign = Paint.Align.CENTER,
            trackInfoStyle = trackInfoStyle,
            foregroundOverlay = foregroundOverlay,
        )
    }

    /**
     * Symmetrical museum / stage arch showcase adapting cleanly between 16:9 side-stage and
     * vertical centered centerpiece + lyrical stage.
     */
    fun archGalleryStageLayout(
        inner: RectF,
        scale: Float,
        input: ClipRenderInput,
        headerColor: Int,
        lyricPresentation: ClipLyricPresentation,
        coverShape: ClipCoverShape = ClipCoverShape.ARCH,
        coverFilter: ClipCoverFilter = ClipCoverFilter.NONE,
        coverBorderColor: Int? = null,
        trackInfoStyle: ClipTrackInfoStyle = ClipTrackInfoStyle.MINIMAL_CREDIT,
        lyricFontScale: Float = 1.05f,
        lyricTextShadowColor: Int? = null,
        foregroundOverlay: ((Canvas) -> Unit)? = null,
    ): ClipContentRegion {
        return wideSplitPosterLayout(
            inner = inner,
            scale = scale,
            input = input,
            headerColor = headerColor,
            lyricPresentation = lyricPresentation,
            coverOnRight = false,
            coverShape = coverShape,
            coverFilter = coverFilter,
            coverBorderColor = coverBorderColor,
            trackInfoStyle = trackInfoStyle,
            lyricFontScale = lyricFontScale,
            coverTiltYDeg = 0f,
            lyricTextShadowColor = lyricTextShadowColor,
            foregroundOverlay = foregroundOverlay,
        )
    }
}
