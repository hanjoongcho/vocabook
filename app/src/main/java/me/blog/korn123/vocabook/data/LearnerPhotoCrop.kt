package me.blog.korn123.vocabook.data

import android.graphics.Bitmap
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * 원형 아바타에 넣을 사진을 화면에서 옮기고 확대해 고른 위치입니다.
 *
 * 화면 크기·사진 해상도와 무관하게 같은 부분이 잘리도록 값을 **상대값**으로 둡니다.
 * - [zoom]: 사진이 뷰포트를 꽉 채우는 기본 배율에 대한 확대 배율입니다(1 = 꽉 채움, 4 = 네 배).
 * - [offsetX]·[offsetY]: 사진을 밀 수 있는 최대 거리에 대한 비율입니다(-1 = 왼쪽·위 끝, 0 = 가운데, 1 = 오른쪽·아래 끝).
 *
 * 그래서 자르기 다이얼로그의 미리보기(작은 사진)에서 맞춘 값을 저장할 때 읽는 큰 사진에 그대로 적용해도 같은
 * 부분이 잘립니다.
 */
data class PhotoCropTransform(
    /** 확대 배율입니다. [LearnerPhotoCrop.MIN_ZOOM]~[LearnerPhotoCrop.MAX_ZOOM] 밖의 값은 [LearnerPhotoCrop]이 맞춰 줍니다. */
    val zoom: Float = LearnerPhotoCrop.MIN_ZOOM,
    /** 가로 위치 비율입니다. 1이면 사진을 오른쪽 끝까지 밀어 왼쪽 부분이 보입니다. */
    val offsetX: Float = 0f,
    /** 세로 위치 비율입니다. 1이면 사진을 아래 끝까지 밀어 위쪽 부분이 보입니다. */
    val offsetY: Float = 0f,
) {
    companion object {
        /** 아무것도 옮기지 않은 기본값입니다. 사진 가운데를 정사각형으로 자릅니다. */
        val Default: PhotoCropTransform = PhotoCropTransform()
    }
}

/** 원본 사진에서 잘라 낼 정사각형입니다. [size]는 한 변 길이(px)입니다. */
data class LearnerPhotoCropRect(
    val left: Int,
    val top: Int,
    val size: Int,
)

/**
 * 프로필 사진의 옮기기·확대·자르기 계산을 모아 둔 곳입니다. Android 뷰 없이 값만 다루므로 단위 테스트로 확인합니다.
 *
 * 자르는 모양은 **정사각형**입니다. 아바타가 원으로 보이는 것은 정사각형 사진을 원에 맞춰 그리기 때문이라,
 * 자르기 화면에서도 같은 정사각형 안에 원을 그려 어디가 잘릴지 보여 줍니다.
 */
object LearnerPhotoCrop {
    /** 사진이 뷰포트를 꽉 채우는 배율입니다. 이보다 작으면 빈 곳이 생기므로 허용하지 않습니다. */
    const val MIN_ZOOM: Float = 1f

    /** 확대 상한입니다. 이보다 크게 키우면 화질이 눈에 띄게 무너집니다. */
    const val MAX_ZOOM: Float = 4f

    /** 저장하는 아바타 한 변 길이(px)입니다. */
    const val OUTPUT_SIZE: Int = 512

    /**
     * 자르기 전에 읽는 사진의 긴 변 상한(px)입니다.
     *
     * 최대로 확대(4배)해도 잘라 낼 512px가 원본 픽셀에 가깝게 나오도록 [OUTPUT_SIZE]보다 넉넉하게 두었습니다.
     * 12MP 사진(4032×3024)도 여기서는 약 2000×1500(±12MB)로 읽어, 옮기고 자르는 동안 메모리를 적게 씁니다.
     */
    const val SOURCE_MAX_SIZE: Int = 1536

    /** 사진이 밀릴 여지가 없다고 볼 여유값(px)입니다. 1px 미만이면 손가락 이동을 무시합니다. */
    private const val NO_ROOM_EPSILON: Float = 0.5f

    /** [zoom]을 [MIN_ZOOM]~[MAX_ZOOM]으로 맞춥니다. 숫자가 아니면 기본 배율입니다. */
    fun clampZoom(zoom: Float): Float = if (zoom.isFinite()) zoom.coerceIn(MIN_ZOOM, MAX_ZOOM) else MIN_ZOOM

    /** [offset]을 -1f~1f로 맞춥니다. 숫자가 아니면 0(가운데)입니다. */
    fun clampOffset(offset: Float): Float = if (offset.isFinite()) offset.coerceIn(-1f, 1f) else 0f

    /** [transform]의 배율·위치를 허용 범위로 맞춘 값을 돌려줍니다. */
    fun normalize(transform: PhotoCropTransform): PhotoCropTransform =
        PhotoCropTransform(
            zoom = clampZoom(transform.zoom),
            offsetX = clampOffset(transform.offsetX),
            offsetY = clampOffset(transform.offsetY),
        )

    /**
     * 화면 제스처 한 번을 [current]에 적용한 새 값을 돌려줍니다.
     *
     * - [viewportPx]: 자르기 뷰포트(정사각형) 한 변 길이(px)
     * - [focusX]·[focusY]: 두 손가락 중심 또는 드래그 지점. 뷰포트 중심을 0으로 한 px 좌표입니다.
     *
     * 확대·축소할 때 [focusX]·[focusY] 아래에 있던 사진 부분이 제자리에 남도록 위치를 함께 옮기고,
     * 사진이 뷰포트 밖으로 벗어나 빈 곳이 생기지 않도록 배율과 위치를 맞춥니다.
     */
    fun applyGesture(
        current: PhotoCropTransform,
        sourceWidth: Int,
        sourceHeight: Int,
        viewportPx: Float,
        zoomChange: Float = 1f,
        panX: Float = 0f,
        panY: Float = 0f,
        focusX: Float = 0f,
        focusY: Float = 0f,
    ): PhotoCropTransform {
        if (sourceWidth <= 0 || sourceHeight <= 0 || viewportPx <= 0f) return normalize(current)
        val previous = normalize(current)
        val zoomFactor = if (zoomChange.isFinite() && zoomChange > 0f) zoomChange else 1f
        val zoom = clampZoom(previous.zoom * zoomFactor)
        val shortest = min(sourceWidth, sourceHeight)
        val previousScale = viewportPx / shortest * previous.zoom
        val scale = viewportPx / shortest * zoom
        // 지금 화면에서 사진 중심이 뷰포트 중심에서 떨어진 거리(px)입니다.
        val previousCenterX = previous.offsetX * (sourceWidth * previousScale - viewportPx) / 2f
        val previousCenterY = previous.offsetY * (sourceHeight * previousScale - viewportPx) / 2f
        val ratio = zoom / previous.zoom
        // 손가락 아래에 있던 사진이 확대·축소 뒤에도 같은 자리에 오도록 중심을 옮긴 뒤 손가락 이동을 더합니다.
        val centerX = focusX - (focusX - previousCenterX) * ratio + safe(panX)
        val centerY = focusY - (focusY - previousCenterY) * ratio + safe(panY)
        val roomX = (sourceWidth * scale - viewportPx) / 2f
        val roomY = (sourceHeight * scale - viewportPx) / 2f
        return PhotoCropTransform(
            zoom = zoom,
            offsetX = if (roomX <= NO_ROOM_EPSILON) 0f else clampOffset(centerX / roomX),
            offsetY = if (roomY <= NO_ROOM_EPSILON) 0f else clampOffset(centerY / roomY),
        )
    }

    /**
     * [transform]으로 뷰포트에 보이는 부분이 원본 사진의 어디인지 정사각형으로 돌려줍니다.
     *
     * 사진 한 변이 잘라 낼 크기보다 작아도 되고, 위치가 범위를 벗어나도 [sourceWidth]·[sourceHeight] 안으로
     * 맞춰 돌려주므로 `Bitmap.createBitmap()`이 예외를 던지지 않습니다.
     */
    fun cropRect(
        sourceWidth: Int,
        sourceHeight: Int,
        transform: PhotoCropTransform,
    ): LearnerPhotoCropRect {
        val width = sourceWidth.coerceAtLeast(1)
        val height = sourceHeight.coerceAtLeast(1)
        val shortest = min(width, height)
        val zoom = clampZoom(transform.zoom)
        // 확대할수록 보이는 정사각형은 작아집니다. 1배에서는 짧은 변 전체입니다.
        val visible = shortest / zoom
        val size = visible.roundToInt().coerceIn(1, shortest)
        val left = (width - visible) / 2f * (1f - clampOffset(transform.offsetX))
        val top = (height - visible) / 2f * (1f - clampOffset(transform.offsetY))
        return LearnerPhotoCropRect(
            // offsetX = 1이면 left = 0(왼쪽 끝), -1이면 left = width - visible(오른쪽 끝)입니다.
            left = left.roundToInt().coerceIn(0, width - size),
            top = top.roundToInt().coerceIn(0, height - size),
            size = size,
        )
    }

    /**
     * [source]에서 [transform]이 가리키는 정사각형을 잘라 [outputSize]×[outputSize]로 줄인 사진을 돌려줍니다.
     *
     * 이미 같은 크기면 복사하지 않고 원본을 그대로 돌려줍니다.
     */
    fun cropSquareBitmap(
        source: Bitmap,
        transform: PhotoCropTransform,
        outputSize: Int = OUTPUT_SIZE,
    ): Bitmap {
        val rect = cropRect(source.width, source.height, transform)
        val square =
            if (rect.size == source.width && rect.size == source.height) {
                source
            } else {
                Bitmap.createBitmap(source, rect.left, rect.top, rect.size, rect.size)
            }
        if (outputSize <= 0 || rect.size == outputSize) return square
        return Bitmap.createScaledBitmap(square, outputSize, outputSize, true)
    }

    private fun safe(value: Float): Float = if (value.isFinite()) value else 0f
}
