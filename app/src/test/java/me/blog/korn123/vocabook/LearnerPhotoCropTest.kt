package me.blog.korn123.vocabook

import android.graphics.Bitmap
import android.graphics.Color
import me.blog.korn123.vocabook.data.LearnerPhotoCrop
import me.blog.korn123.vocabook.data.PhotoCropTransform
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.min

/**
 * 원형 아바타에 넣을 사진의 옮기기·확대·자르기 계산을 확인합니다.
 *
 * 화면 없이 값만 계산하는 `cropRect`·`applyGesture`와, 실제 픽셀을 잘라 내는 `cropSquareBitmap`을 함께 봅니다.
 * 값은 모두 화면 크기와 무관한 상대값이라 1200×900 사진 하나로 위치 규칙을 고정합니다.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LearnerPhotoCropTest {
    @Test
    fun cropRect_atDefaultZoom_takesTheCenteredSquare() {
        val rect = LearnerPhotoCrop.cropRect(1200, 900, PhotoCropTransform())

        // 짧은 변(900)이 한 변이고, 남는 가로 300을 반씩 나눠 가운데를 자릅니다.
        assertEquals(900, rect.size)
        assertEquals(150, rect.left)
        assertEquals(0, rect.top)
    }

    @Test
    fun cropRect_atDefaultZoom_takesTheWholeSquarePhoto() {
        val rect = LearnerPhotoCrop.cropRect(800, 800, PhotoCropTransform())

        assertEquals(800, rect.size)
        assertEquals(0, rect.left)
        assertEquals(0, rect.top)
    }

    @Test
    fun cropRect_zoomingIn_shrinksTheSquareAroundTheCenter() {
        val rect = LearnerPhotoCrop.cropRect(1200, 900, PhotoCropTransform(zoom = 2f))

        assertEquals(450, rect.size)
        assertEquals(375, rect.left)
        assertEquals(225, rect.top)
    }

    @Test
    fun cropRect_pushingThePhotoToItsEdges_movesTheSquareToBothEnds() {
        val left = LearnerPhotoCrop.cropRect(1200, 900, PhotoCropTransform(offsetX = 1f))
        val right = LearnerPhotoCrop.cropRect(1200, 900, PhotoCropTransform(offsetX = -1f))

        // offsetX = 1은 사진을 오른쪽 끝까지 민 상태라 사진 왼쪽 부분이 보입니다.
        assertEquals(0, left.left)
        // offsetX < 0이면 반대로 사진 오른쪽 끝까지 봅니다.
        assertEquals(300, right.left)
        // 1배에서는 세로로 밀 여지가 없습니다.
        assertEquals(0, left.top)
        assertTrue(
            "세로 위치는 사진 밖으로 나가면 안 됩니다: top=${LearnerPhotoCrop.cropRect(1200, 900, PhotoCropTransform(offsetY = -1f)).top}",
            LearnerPhotoCrop.cropRect(1200, 900, PhotoCropTransform(offsetY = -1f)).top == 0,
        )
    }

    @Test
    fun cropRect_zoomedAndPushed_staysInsideThePhoto() {
        val right = LearnerPhotoCrop.cropRect(1200, 900, PhotoCropTransform(zoom = 2f, offsetX = -1f))
        val top = LearnerPhotoCrop.cropRect(1200, 900, PhotoCropTransform(zoom = 2f, offsetY = -1f))

        assertEquals(450, right.size)
        assertEquals(750, right.left)
        assertEquals(450, top.size)
        assertEquals(450, top.top)
    }

    @Test
    fun cropRect_clampsZoomAndOffsetsOutOfRange() {
        // 너무 작은 배율은 "빈 곳 없이 채우는" 1배로, 너무 큰 배율은 4배로 맞춥니다.
        assertEquals(900, LearnerPhotoCrop.cropRect(1200, 900, PhotoCropTransform(zoom = 0.25f)).size)
        assertEquals(225, LearnerPhotoCrop.cropRect(1200, 900, PhotoCropTransform(zoom = 12f)).size)
        // 범위를 벗어난 위치는 끝으로 맞춥니다.
        assertEquals(0, LearnerPhotoCrop.cropRect(1200, 900, PhotoCropTransform(offsetX = 3f)).left)
        // 숫자가 아닌 값은 기본값으로 돌아갑니다.
        assertEquals(900, LearnerPhotoCrop.cropRect(1200, 900, PhotoCropTransform(zoom = Float.NaN)).size)
        assertEquals(0f, LearnerPhotoCrop.clampOffset(Float.NaN), 0f)
    }

    @Test
    fun applyGesture_pannedFarToTheRight_stopsAtThePhotoEdge() {
        val panned =
            LearnerPhotoCrop.applyGesture(
                current = PhotoCropTransform(),
                sourceWidth = 1200,
                sourceHeight = 900,
                viewportPx = 900f,
                panX = 450f,
            )

        // 1배에서 가로로 밀 수 있는 거리는 (1200 - 900) / 2 = 150px뿐입니다.
        assertEquals(1f, panned.offsetX, 0.001f)
        assertEquals(0f, panned.offsetY, 0f)
        assertEquals(0, LearnerPhotoCrop.cropRect(1200, 900, panned).left)
    }

    @Test
    fun applyGesture_onASquarePhotoAtDefaultZoom_ignoresPanning() {
        // 정사각형 사진은 1배에서 밀 여지가 없어 아무리 끌어도 가운데입니다.
        val panned =
            LearnerPhotoCrop.applyGesture(
                current = PhotoCropTransform(),
                sourceWidth = 800,
                sourceHeight = 800,
                viewportPx = 900f,
                panX = 300f,
                panY = -300f,
            )

        assertEquals(PhotoCropTransform(), panned)
    }

    @Test
    fun applyGesture_zoomKeepsThePointUnderTheFingers() {
        // 오른쪽 끝(뷰포트 중심에서 +450px)을 기준으로 두 배 확대하면 그 지점이 제자리에 남아야 합니다.
        val zoomed =
            LearnerPhotoCrop.applyGesture(
                current = PhotoCropTransform(),
                sourceWidth = 1200,
                sourceHeight = 900,
                viewportPx = 900f,
                zoomChange = 2f,
                focusX = 450f,
            )

        assertEquals(2f, zoomed.zoom, 0.001f)
        // 확대 뒤 밀 수 있는 거리는 (1200 * 2 - 900) / 2 = 750px이고, 사진을 왼쪽으로 450px 밀어 둡니다.
        assertEquals(-0.6f, zoomed.offsetX, 0.001f)
    }

    @Test
    fun applyGesture_clampsTheZoomToTheAllowedRange() {
        val tooFar =
            LearnerPhotoCrop.applyGesture(
                current = PhotoCropTransform(),
                sourceWidth = 1200,
                sourceHeight = 900,
                viewportPx = 900f,
                zoomChange = 10f,
            )
        val tooSmall =
            LearnerPhotoCrop.applyGesture(
                current = PhotoCropTransform(zoom = 2f),
                sourceWidth = 1200,
                sourceHeight = 900,
                viewportPx = 900f,
                zoomChange = 0.1f,
            )

        assertEquals(LearnerPhotoCrop.MAX_ZOOM, tooFar.zoom, 0f)
        assertEquals(LearnerPhotoCrop.MIN_ZOOM, tooSmall.zoom, 0f)
        // 1배로 돌아오면 밀어 둔 위치도 가운데로 돌아옵니다.
        assertEquals(0f, tooSmall.offsetX, 0f)
        assertEquals(0f, tooSmall.offsetY, 0f)
    }

    @Test
    fun theDrawnViewportAndTheCropRect_showTheSamePartOfThePhoto() {
        // 자르기 화면은 사진을 그리는 위치를 [applyGesture]와 같은 식으로 계산하고, 저장은 [cropRect]로 합니다.
        // 두 식이 서로 다른 부분을 보여 주면 원 안의 모습과 저장 결과가 어긋나므로 여기서 함께 확인합니다.
        val sourceWidth = 1200
        val sourceHeight = 900
        val viewport = 900f
        val transforms =
            listOf(
                PhotoCropTransform(),
                PhotoCropTransform(zoom = 2f),
                PhotoCropTransform(zoom = 2f, offsetX = -1f),
                PhotoCropTransform(zoom = 3.5f, offsetX = 0.4f, offsetY = -0.7f),
                PhotoCropTransform(zoom = 4f, offsetX = 1f, offsetY = 1f),
            )

        transforms.forEach { crop ->
            val baseScale = viewport / min(sourceWidth, sourceHeight)
            val displayScale = baseScale * crop.zoom
            val displayWidth = sourceWidth * displayScale
            val displayHeight = sourceHeight * displayScale
            // 화면에 그린 사진의 중심은 뷰포트 중심에서 offset 만큼 떨어져 있습니다.
            val centerX = viewport / 2f + crop.offsetX * (displayWidth - viewport) / 2f
            val centerY = viewport / 2f + crop.offsetY * (displayHeight - viewport) / 2f
            // 뷰포트 왼쪽 위 모서리에 보이는 원본 좌표와 보이는 크기(px)입니다.
            val drawnLeft = (displayWidth / 2f - centerX) / displayScale
            val drawnTop = (displayHeight / 2f - centerY) / displayScale
            val drawnSize = viewport / displayScale

            val rect = LearnerPhotoCrop.cropRect(sourceWidth, sourceHeight, crop)
            assertEquals("$crop 의 left", drawnLeft, rect.left.toFloat(), 1f)
            assertEquals("$crop 의 top", drawnTop, rect.top.toFloat(), 1f)
            assertEquals("$crop 의 size", drawnSize, rect.size.toFloat(), 1f)
        }
    }

    @Test
    fun cropSquareBitmap_atDefaultCrop_takesTheMiddleOfThePhoto() {
        val source = bandedPhoto()

        val cropped = LearnerPhotoCrop.cropSquareBitmap(source, PhotoCropTransform(), outputSize = 900)

        assertEquals(900, cropped.width)
        assertEquals(900, cropped.height)
        assertColor("가운데 띠", Color.GREEN, cropped.getPixel(450, 450))
    }

    @Test
    fun cropSquareBitmap_pushedRight_takesTheLeftPartOfThePhoto() {
        val source = bandedPhoto()

        val cropped = LearnerPhotoCrop.cropSquareBitmap(source, PhotoCropTransform(offsetX = 1f), outputSize = 900)

        // 사진을 오른쪽 끝까지 밀었으므로 사진 왼쪽 부분(빨강 띠부터)이 보입니다.
        assertColor("왼쪽 끝", Color.RED, cropped.getPixel(50, 450))
        assertColor("오른쪽 끝", Color.GREEN, cropped.getPixel(850, 450))
    }

    @Test
    fun cropSquareBitmap_pushedLeft_takesTheRightPartOfThePhoto() {
        val source = bandedPhoto()

        val cropped = LearnerPhotoCrop.cropSquareBitmap(source, PhotoCropTransform(offsetX = -1f), outputSize = 900)

        // 사진을 왼쪽 끝까지 밀었으므로 사진 오른쪽 부분(파랑 띠까지)이 보입니다.
        assertColor("왼쪽 끝", Color.GREEN, cropped.getPixel(50, 450))
        assertColor("오른쪽 끝", Color.BLUE, cropped.getPixel(850, 450))
    }

    @Test
    fun cropSquareBitmap_savesTheAvatarAtTheRequestedSize() {
        val source = bandedPhoto()

        val cropped =
            LearnerPhotoCrop.cropSquareBitmap(source, PhotoCropTransform(zoom = 3f, offsetX = 1f), outputSize = 512)

        assertEquals(512, cropped.width)
        assertEquals(512, cropped.height)
        assertColor("확대한 왼쪽 띠", Color.RED, cropped.getPixel(10, 10))
        assertColor("확대한 왼쪽 띠", Color.RED, cropped.getPixel(500, 500))
    }

    @Test
    fun cropSquareBitmap_ofASquarePhoto_returnsTheSameBitmap() {
        val source = Bitmap.createBitmap(600, 600, Bitmap.Config.ARGB_8888)

        val cropped = LearnerPhotoCrop.cropSquareBitmap(source, PhotoCropTransform(), outputSize = 600)

        assertSame(source, cropped)
    }

    /** 색 띠 세 개(빨강 300px·초록 600px·파랑 300px)가 가로로 놓인 1200×900 사진입니다. */
    private fun bandedPhoto(): Bitmap {
        val width = 1200
        val height = 900
        val pixels = IntArray(width * height)
        for (x in 0 until width) {
            val color =
                when {
                    x < 300 -> Color.RED
                    x < 900 -> Color.GREEN
                    else -> Color.BLUE
                }
            for (y in 0 until height) {
                pixels[y * width + x] = color
            }
        }
        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, width, 0, 0, width, height)
        }
    }

    private fun assertColor(
        where: String,
        expected: Int,
        actual: Int,
    ) {
        assertEquals(
            "$where 색이 달라요: 기대=${Integer.toHexString(expected)}, 실제=${Integer.toHexString(actual)}",
            expected,
            actual,
        )
    }
}
