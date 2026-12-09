package me.blog.korn123.vocabook

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import me.blog.korn123.vocabook.data.FileLearnerPhotoFiles
import me.blog.korn123.vocabook.data.LearnerPhotoFiles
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
import java.io.File
import java.io.FileOutputStream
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

    @Test
    fun sampleSizeFor_scalesLargePhotosInPowersOfTwo() {
        assertEquals(1, sampleSizeFor(400, 300, 512))
        assertEquals(2, sampleSizeFor(1200, 900, 512))
        assertEquals(4, sampleSizeFor(2400, 1800, 512))
        assertEquals(1, sampleSizeFor(0, 0, 512))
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
