package me.blog.korn123.vocabook

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import me.blog.korn123.vocabook.data.FileLearnerPhotoFiles
import me.blog.korn123.vocabook.data.LearnerPhotoCrop
import me.blog.korn123.vocabook.data.LearnerPhotoFiles
import me.blog.korn123.vocabook.data.PhotoCropTransform
import me.blog.korn123.vocabook.data.decodeBounded
import me.blog.korn123.vocabook.data.sampleSizeFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import kotlin.math.max

/**
 * 갤러리에서 고른 사진을 앱 내부 저장소로 복사하는 [FileLearnerPhotoFiles]를 확인합니다.
 * 큰 사진은 512px 이하로 줄여 저장하고, 저장할 때마다 새 파일 이름을 써 이전 이미지 캐시를 다시 쓰지 않습니다.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LearnerPhotoFilesTest {
    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    private val photoFiles = FileLearnerPhotoFiles(context)

    @Test
    fun import_savesThePhotoInsideTheAppAndKeepsItSmall() {
        val source = writePhoto(width = 1200, height = 900)

        val path = photoFiles.import(Uri.fromFile(source))

        assertNotNull(path)
        val file = File(path!!)
        assertTrue("사진은 앱 내부 저장소에 저장되어야 합니다.", file.isFile)
        assertEquals(context.filesDir.path, File(path).parentFile?.parentFile?.path)
        val decoded = photoFiles.decode(path)
        assertNotNull(decoded)
        assertTrue(
            "긴 변이 ${LearnerPhotoFiles.MAX_SIZE}px 이하여야 합니다: ${decoded!!.width}x${decoded.height}",
            max(decoded.width, decoded.height) <= LearnerPhotoFiles.MAX_SIZE,
        )
    }

    @Test
    fun import_twice_usesDifferentFileNamesSoTheNewPhotoIsRead() {
        val source = writePhoto(width = 600, height = 600)

        val first = photoFiles.import(Uri.fromFile(source))
        val second = photoFiles.import(Uri.fromFile(source))

        assertNotNull(first)
        assertNotNull(second)
        assertNotEquals(first, second)
    }

    @Test
    fun import_withACrop_savesTheChosenSquareAtTheAvatarSize() {
        val source = writeBandedPhoto()

        val path = photoFiles.import(Uri.fromFile(source), PhotoCropTransform(zoom = 3f, offsetX = 1f))

        assertNotNull(path)
        val decoded = photoFiles.decode(path!!)
        assertNotNull(decoded)
        assertEquals(LearnerPhotoCrop.OUTPUT_SIZE, decoded!!.width)
        assertEquals(LearnerPhotoCrop.OUTPUT_SIZE, decoded.height)
        // 사진을 오른쪽 끝까지 밀고 세 배 키웠으니 사진 왼쪽 띠(빨강)만 남습니다.
        val center = decoded.getPixel(decoded.width / 2, decoded.height / 2)
        assertTrue(
            "사진 왼쪽 띠가 남아야 합니다: ${Integer.toHexString(center)}",
            Color.red(center) > 160 && Color.green(center) < 100 && Color.blue(center) < 100,
        )
    }

    @Test
    fun import_atDefaultCrop_keepsTheCenterOfThePhoto() {
        val source = writeBandedPhoto()

        val path = photoFiles.import(Uri.fromFile(source))

        assertNotNull(path)
        val decoded = photoFiles.decode(path!!)
        assertNotNull(decoded)
        val center = decoded!!.getPixel(decoded.width / 2, decoded.height / 2)
        assertTrue(
            "가운데 띠가 남아야 합니다: ${Integer.toHexString(center)}",
            Color.green(center) > 160 && Color.red(center) < 100 && Color.blue(center) < 100,
        )
    }

    @Test
    fun import_ofAMissingFile_returnsNull() {
        assertNull(photoFiles.import(Uri.fromFile(File(context.cacheDir, "missing.png"))))
    }

    @Test
    fun delete_removesTheSavedPhotoAndIgnoresMissingFiles() {
        val source = writePhoto(width = 400, height = 400)
        val path = photoFiles.import(Uri.fromFile(source))!!
        assertTrue(File(path).isFile)

        photoFiles.delete(path)

        assertTrue(!File(path).exists())
        // 이미 없는 파일이나 `null`을 지워도 예외가 나지 않습니다.
        photoFiles.delete(path)
        photoFiles.delete(null)
        assertNull(photoFiles.decode(path))
    }

    @Test
    fun decode_returnsNullWhenTheFileIsGone() {
        assertNull(photoFiles.decode(File(context.cacheDir, "gone.jpg").absolutePath))
    }

    /**
     * 실기기의 `BitmapFactory.decodeStream()`은 `inJustDecodeBounds = true`일 때 Bitmap 대신 `null`을 돌려주고
     * 크기만 채웁니다. 예전 코드는 그 `null`을 "사진을 못 읽었다"로 받아서 사진을 **늘** 읽지 못했습니다.
     * (Robolectric의 shadow는 여기서 더미 Bitmap을 돌려줘 그 버그를 가렸습니다.)
     */
    @Test
    fun decodeBounded_decodesThePhotoEvenWhenTheBoundsPassReturnsNull() {
        var boundsPasses = 0
        var decodePasses = 0
        val realDeviceLikeDecode: (InputStream, BitmapFactory.Options) -> Bitmap? = { _, options ->
            if (options.inJustDecodeBounds) {
                boundsPasses++
                options.outWidth = 1200
                options.outHeight = 900
                null
            } else {
                decodePasses++
                Bitmap.createBitmap(
                    1200 / options.inSampleSize,
                    900 / options.inSampleSize,
                    Bitmap.Config.ARGB_8888,
                )
            }
        }

        val bitmap = decodeBounded({ ByteArrayInputStream(byteArrayOf(1, 2, 3)) }, 512, realDeviceLikeDecode)

        assertNotNull(bitmap)
        assertEquals(1, boundsPasses)
        assertEquals(1, decodePasses)
        assertTrue(
            "긴 변이 ${LearnerPhotoFiles.MAX_SIZE}px 이하여야 합니다: ${bitmap!!.width}x${bitmap.height}",
            max(bitmap.width, bitmap.height) <= LearnerPhotoFiles.MAX_SIZE,
        )
        // 1200×900은 512px 이하로 줄일 때 sampleSize 2를 먼저 쓰고, 남은 차이만 정확히 줄입니다.
        assertEquals(512, bitmap.width)
        assertEquals(384, bitmap.height)
    }

    @Test
    fun decodeBounded_returnsNullWhenTheStreamCannotBeOpenedOrHasNoSize() {
        assertNull(decodeBounded({ null }, 512))

        val noSizeDecode: (InputStream, BitmapFactory.Options) -> Bitmap? = { _, _ -> null }
        assertNull(decodeBounded({ ByteArrayInputStream(byteArrayOf(9)) }, 512, noSizeDecode))
    }

    @Test
    fun sampleSizeFor_scalesLargePhotosInPowersOfTwo() {
        assertEquals(1, sampleSizeFor(400, 300, 512))
        assertEquals(2, sampleSizeFor(1200, 900, 512))
        assertEquals(4, sampleSizeFor(2400, 1800, 512))
        assertEquals(1, sampleSizeFor(0, 0, 512))
    }

    /** 빨강·초록·파랑 띠가 가로로 놓인 1200×900 PNG 사진을 만들어 `file://` Uri를 돌려줍니다. */
    private fun writeBandedPhoto(): File {
        val width = 1200
        val height = 900
        val pixels = IntArray(width * height)
        for (x in 0 until width) {
            val color =
                when {
                    x < 400 -> Color.RED
                    x < 800 -> Color.GREEN
                    else -> Color.BLUE
                }
            for (y in 0 until height) {
                pixels[y * width + x] = color
            }
        }
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
        val file = File(context.cacheDir, "banded_${width}x$height.png")
        FileOutputStream(file).use { output -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, output) }
        return file
    }

    /** 사진 파일을 하나 만들어 그 `file://` Uri를 돌려줍니다. */
    private fun writePhoto(
        width: Int,
        height: Int,
    ): File {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.RED) }
        val file = File(context.cacheDir, "source_${width}x$height.png")
        FileOutputStream(file).use { output -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, output) }
        return file
    }
}
