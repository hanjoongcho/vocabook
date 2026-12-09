package me.blog.korn123.vocabook

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import me.blog.korn123.vocabook.data.LearnerPhotoFiles
import me.blog.korn123.vocabook.data.PhotoCropTransform
import me.blog.korn123.vocabook.data.SharedPreferencesLearnerProfileStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 학습자 프로필(이름·사진 경로)이 `SharedPreferences`에 저장되고, 사진을 바꾸거나 지울 때
 * 이전 사진 파일이 남지 않는지 확인합니다. (JVM에서 Robolectric으로 실행)
 *
 * 사진 파일 입출력은 [FakeLearnerPhotoFiles]로 바꿔 끼워, 저장소가 파일을 다루는 순서만 봅니다.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LearnerProfileStoreTest {
    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    private val photoFiles = FakeLearnerPhotoFiles()

    private fun store(fileName: String): SharedPreferencesLearnerProfileStore =
        SharedPreferencesLearnerProfileStore(context, fileName = fileName, photoFiles = photoFiles)

    private fun photoUri(): Uri = Uri.parse("content://media/picker/1/learner.jpg")

    @Test
    fun load_withNothingSaved_isAnEmptyProfile() {
        val profile = store("profile-empty").load()

        assertEquals("", profile.name)
        assertNull(profile.photoPath)
        assertFalse(profile.hasName)
        assertFalse(profile.hasPhoto)
    }

    @Test
    fun saveName_trimsAndIsKeptForTheNextLaunch() {
        val fileName = "profile-name"

        val saved = store(fileName).saveName("  지우  ")

        assertEquals("지우", saved.name)
        assertTrue(saved.hasName)
        // 앱을 다시 열어도 남도록 새 인스턴스로 읽습니다.
        assertEquals("지우", store(fileName).load().name)
    }

    @Test
    fun saveName_withBlankName_returnsToTheSetUpState() {
        val fileName = "profile-name-blank"
        store(fileName).saveName("지우")

        val cleared = store(fileName).saveName("   ")

        assertEquals("", cleared.name)
        assertFalse(cleared.hasName)
    }

    @Test
    fun savePhoto_keepsThePathAndDeletesThePreviousPhoto() {
        val fileName = "profile-photo"
        photoFiles.nextPath = "/files/learner_a.jpg"
        val first = store(fileName).savePhoto(photoUri())

        assertNotNull(first)
        assertEquals("/files/learner_a.jpg", first!!.photoPath)
        // 첫 저장에서는 지울 이전 파일이 없습니다.
        assertTrue(photoFiles.deletedPaths.isEmpty())

        photoFiles.nextPath = "/files/learner_b.jpg"
        val replaced = store(fileName).savePhoto(photoUri())

        assertNotNull(replaced)
        assertEquals("/files/learner_b.jpg", replaced!!.photoPath)
        assertEquals(listOf("/files/learner_a.jpg"), photoFiles.deletedPaths)
        assertEquals("/files/learner_b.jpg", store(fileName).load().photoPath)
    }

    @Test
    fun savePhoto_whenThePhotoCannotBeRead_keepsThePreviousPhoto() {
        val fileName = "profile-photo-failure"
        photoFiles.nextPath = "/files/learner_a.jpg"
        store(fileName).savePhoto(photoUri())

        photoFiles.nextPath = null
        val failed = store(fileName).savePhoto(photoUri())

        assertNull(failed)
        assertEquals("/files/learner_a.jpg", store(fileName).load().photoPath)
        assertTrue(photoFiles.deletedPaths.isEmpty())
    }

    @Test
    fun savePhoto_passesTheCropToThePhotoFiles() {
        val fileName = "profile-photo-crop"
        photoFiles.nextPath = "/files/learner_crop.jpg"
        val crop = PhotoCropTransform(zoom = 2f, offsetX = -1f, offsetY = 0.5f)

        val saved = store(fileName).savePhoto(photoUri(), crop)

        assertNotNull(saved)
        assertEquals(crop, photoFiles.importedCrops.single())
    }

    @Test
    fun clearPhoto_removesThePathAndTheFile() {
        val fileName = "profile-photo-clear"
        photoFiles.nextPath = "/files/learner_a.jpg"
        store(fileName).savePhoto(photoUri())

        val cleared = store(fileName).clearPhoto()

        assertNull(cleared.photoPath)
        assertFalse(cleared.hasPhoto)
        assertEquals(listOf("/files/learner_a.jpg"), photoFiles.deletedPaths)
        assertNull(store(fileName).load().photoPath)
    }

    @Test
    fun clearPhoto_withoutAPhoto_doesNothing() {
        val cleared = store("profile-photo-none").clearPhoto()

        assertNull(cleared.photoPath)
        assertTrue(photoFiles.deletedPaths.isEmpty())
    }

    @Test
    fun loadPhotoBitmap_delegatesToThePhotoFiles() {
        val store = store("profile-bitmap")

        assertNull(store.loadPhotoBitmap(null))
        assertNotNull(store.loadPhotoBitmap("/files/learner_a.jpg"))
    }

    /** 실제 파일 대신 경로만 돌려주는 가짜 구현입니다. */
    private class FakeLearnerPhotoFiles : LearnerPhotoFiles {
        /** 다음 [import]가 돌려줄 경로입니다. `null`이면 사진을 읽지 못한 것으로 봅니다. */
        var nextPath: String? = null
        val deletedPaths = mutableListOf<String>()
        val importedCrops = mutableListOf<PhotoCropTransform>()

        override fun import(
            uri: Uri,
            crop: PhotoCropTransform,
            outputSize: Int,
        ): String? {
            importedCrops += crop
            val path = nextPath ?: return null
            nextPath = null
            return path
        }

        override fun delete(path: String?) {
            if (path != null) deletedPaths += path
        }

        override fun decode(
            path: String,
            maxSize: Int,
        ): Bitmap? = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888)
    }
}
