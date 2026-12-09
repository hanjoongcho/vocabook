package me.blog.korn123.vocabook.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import kotlin.math.max
import kotlin.math.roundToInt

/** 학습자 프로필 사진의 고르기·미리보기·저장·읽기 단계를 Logcat에서 한 태그로 모아 보기 위한 태그입니다. */
private const val TAG = "VocabookProfile"

/**
 * 학습자 프로필(이름·사진)입니다. 혼자 쓰는 단어장이라 프로필은 하나만 둡니다.
 *
 * 둘 다 비어 있을 수 있고, 그때 화면은 기본 아바타와 "프로필 설정" 안내를 보여 줍니다.
 */
data class LearnerProfile(
    /** 앞뒤 공백을 지운 이름입니다. 등록하지 않았으면 빈 문자열입니다. */
    val name: String = "",
    /** 앱 내부 저장소(`filesDir/vocabook_profile/`)에 복사해 둔 사진 파일의 절대 경로입니다. 없으면 `null`. */
    val photoPath: String? = null,
) {
    val hasName: Boolean
        get() = name.isNotBlank()

    val hasPhoto: Boolean
        get() = photoPath != null
}

/**
 * 학습자 프로필을 기기에 기억해 두는 저장소입니다.
 *
 * 이름과 사진 경로는 `SharedPreferences`에, 사진 파일은 앱 내부 저장소에 둡니다.
 * 갤러리에서 고른 사진을 앱 안으로 복사해 두므로 원본 사진을 지워도 프로필 사진은 그대로 보입니다.
 */
interface LearnerProfileStore {
    /** 저장된 프로필을 읽습니다. 저장한 적이 없으면 이름은 빈 문자열, 사진은 `null`입니다. */
    fun load(): LearnerProfile

    /** 이름을 앞뒤 공백을 지워 저장하고 바뀐 프로필을 돌려줍니다. 빈 이름이면 "등록 안 함"으로 돌아갑니다. */
    fun saveName(name: String): LearnerProfile

    /**
     * [uri]의 사진을 앱 내부 저장소에 저장하고 바뀐 프로필을 돌려줍니다.
     * 사진을 읽지 못하면 `null`이고 기존 사진·이름은 그대로 둡니다.
     * 사진을 바꾸면 이전 사진 파일은 지워 찌꺼기가 쌓이지 않게 합니다.
     */
    fun savePhoto(uri: Uri): LearnerProfile?

    /** 저장된 사진을 지우고 바뀐 프로필을 돌려줍니다. 사진 파일도 함께 지웁니다. */
    fun clearPhoto(): LearnerProfile

    /** [path]의 사진을 화면에 그릴 크기로 디코드합니다. 없거나 읽지 못하면 `null`입니다. */
    fun loadPhotoBitmap(
        path: String?,
        maxSize: Int = LearnerPhotoFiles.MAX_SIZE,
    ): Bitmap?
}

/** 프로필 사진 파일을 저장·삭제·디코드하는 좁은 인터페이스입니다. 테스트에서 가짜 구현으로 바꿔 끼웁니다. */
interface LearnerPhotoFiles {
    /** [uri]의 사진을 [maxSize]px 이하 JPEG로 저장하고 경로를 돌려줍니다. 읽지 못하면 `null`입니다. */
    fun import(
        uri: Uri,
        maxSize: Int = MAX_SIZE,
    ): String?

    /** [path] 파일을 지웁니다. `null`이거나 이미 없는 파일이면 아무 일도 하지 않습니다. */
    fun delete(path: String?)

    /** [path] 파일을 [maxSize]px 이하로 디코드합니다. 없거나 읽지 못하면 `null`입니다. */
    fun decode(
        path: String,
        maxSize: Int = MAX_SIZE,
    ): Bitmap?

    companion object {
        /** 아바타·미리보기에 충분하면서 메모리를 적게 쓰는 긴 변 길이(px)입니다. */
        const val MAX_SIZE: Int = 512
    }
}

/** `SharedPreferences`(`vocabook_prefs`)와 앱 내부 파일을 쓰는 구현입니다. */
class SharedPreferencesLearnerProfileStore(
    context: Context,
    fileName: String = DEFAULT_FILE_NAME,
    private val photoFiles: LearnerPhotoFiles = FileLearnerPhotoFiles(context),
) : LearnerProfileStore {
    private val preferences = context.applicationContext.getSharedPreferences(fileName, Context.MODE_PRIVATE)

    override fun load(): LearnerProfile =
        LearnerProfile(
            name = preferences.getString(KEY_LEARNER_NAME, null).orEmpty().trim(),
            photoPath = preferences.getString(KEY_LEARNER_PHOTO_PATH, null)?.takeIf { it.isNotBlank() },
        )

    override fun saveName(name: String): LearnerProfile {
        preferences.edit().putString(KEY_LEARNER_NAME, name.trim()).apply()
        return load()
    }

    override fun savePhoto(uri: Uri): LearnerProfile? {
        val newPath = photoFiles.import(uri) ?: return null
        val previousPath = load().photoPath
        preferences.edit().putString(KEY_LEARNER_PHOTO_PATH, newPath).apply()
        // 사진을 바꿨으면 이전 파일을 지워 한 장만 남깁니다.
        if (previousPath != null && previousPath != newPath) {
            photoFiles.delete(previousPath)
        }
        return load()
    }

    override fun clearPhoto(): LearnerProfile {
        val previousPath = load().photoPath
        preferences.edit().remove(KEY_LEARNER_PHOTO_PATH).apply()
        photoFiles.delete(previousPath)
        return load()
    }

    override fun loadPhotoBitmap(
        path: String?,
        maxSize: Int,
    ): Bitmap? = if (path == null) null else photoFiles.decode(path, maxSize)

    companion object {
        /** 프로필을 저장하는 `SharedPreferences` 파일 이름입니다. */
        const val DEFAULT_FILE_NAME: String = "vocabook_prefs"

        const val KEY_LEARNER_NAME: String = "learner_name"
        const val KEY_LEARNER_PHOTO_PATH: String = "learner_photo_path"
    }
}

/**
 * 고른 사진을 앱 내부 저장소(`filesDir/vocabook_profile/`)에 JPEG로 복사하는 구현입니다.
 *
 * 긴 변을 [LearnerPhotoFiles.MAX_SIZE]px 이하로 줄이고 EXIF 회전을 픽셀에 반영해 저장하므로,
 * 화면에서는 다시 회전을 계산하지 않습니다. 저장할 때마다 새 파일 이름을 만들어
 * 같은 경로의 이전 이미지를 다시 읽는 캐시 문제가 생기지 않게 합니다.
 */
class FileLearnerPhotoFiles(
    context: Context,
    directory: File = File(context.applicationContext.filesDir, DIRECTORY_NAME),
    private val jpegQuality: Int = JPEG_QUALITY,
) : LearnerPhotoFiles {
    private val context = context.applicationContext
    private val directory = directory

    override fun import(
        uri: Uri,
        maxSize: Int,
    ): String? {
        Log.d(TAG, "import: 사진 저장 시작 uri=$uri, maxSize=$maxSize")
        val saved =
            runCatching {
                val bitmap = decodeBounded({ context.contentResolver.openInputStream(uri) }, maxSize)
                if (bitmap == null) {
                    Log.w(TAG, "import: 사진을 디코드하지 못했습니다 uri=$uri")
                    null
                } else {
                    val rotated = rotateBitmap(bitmap, readRotationDegrees(uri))
                    directory.mkdirs()
                    val file = File.createTempFile(FILE_PREFIX, FILE_SUFFIX, directory)
                    FileOutputStream(file).use { output ->
                        rotated.compress(Bitmap.CompressFormat.JPEG, jpegQuality, output)
                    }
                    file
                }
            }.onFailure { error ->
                Log.e(TAG, "import: 사진 저장 실패 uri=$uri", error)
            }.getOrNull()
        if (saved == null) {
            Log.w(TAG, "import: 저장된 파일이 없습니다 uri=$uri")
            return null
        }
        Log.d(TAG, "import: 저장 완료 path=${saved.absolutePath}, size=${saved.length()}")
        return saved.absolutePath
    }

    override fun delete(path: String?) {
        if (path == null) return
        runCatching { File(path).delete() }
    }

    override fun decode(
        path: String,
        maxSize: Int,
    ): Bitmap? {
        Log.d(TAG, "decode: 파일 읽기 시작 path=$path, maxSize=$maxSize")
        val bitmap =
            runCatching { decodeBounded({ File(path).inputStream() }, maxSize) }
                .onFailure { error ->
                    Log.e(TAG, "decode: 파일 디코드 실패 path=$path", error)
                }.getOrNull()
        if (bitmap == null) {
            Log.w(TAG, "decode: 비트맵 없음 path=$path, 파일 있음=${File(path).exists()}")
        } else {
            Log.d(TAG, "decode: 완료 bitmap=${bitmap.width}x${bitmap.height}, path=$path")
        }
        return bitmap
    }

    /** 고른 사진의 EXIF 회전 값을 읽습니다. 읽지 못하면 0도입니다. */
    private fun readRotationDegrees(uri: Uri): Int =
        runCatching {
            val input = context.contentResolver.openInputStream(uri) ?: return 0
            input.use { readRotationDegrees(it) }
        }.getOrDefault(0)

    companion object {
        /** 사진을 두는 앱 내부 저장소 폴더 이름입니다. */
        const val DIRECTORY_NAME: String = "vocabook_profile"

        private const val FILE_PREFIX = "learner_"
        private const val FILE_SUFFIX = ".jpg"
        private const val JPEG_QUALITY = 88
    }
}

/** [uri]의 사진을 [maxSize]px 이하로 디코드합니다. 다이얼로그 미리보기도 같은 규칙을 씁니다. */
fun decodeLearnerPhotoPreview(
    context: Context,
    uri: Uri,
    maxSize: Int = LearnerPhotoFiles.MAX_SIZE,
): Bitmap? {
    Log.d(TAG, "preview: 미리보기 디코드 시작 uri=$uri, maxSize=$maxSize")
    val result =
        runCatching {
            val resolver = context.applicationContext.contentResolver
            val bitmap = decodeBounded({ resolver.openInputStream(uri) }, maxSize)
            if (bitmap == null) {
                Log.w(TAG, "preview: 디코드된 비트맵이 없습니다 uri=$uri")
                return@runCatching null
            }
            val degrees = resolver.openInputStream(uri)?.use { readRotationDegrees(it) } ?: 0
            Log.d(TAG, "preview: EXIF 회전=${degrees}도, 디코드 크기=${bitmap.width}x${bitmap.height}, uri=$uri")
            rotateBitmap(bitmap, degrees)
        }.onFailure { error ->
            Log.e(TAG, "preview: 미리보기 디코드 실패 uri=$uri", error)
        }.getOrNull()
    Log.d(TAG, "preview: 결과 bitmap=${result?.width}x${result?.height}, uri=$uri")
    return result
}

/**
 * 스트림을 [maxSize]px 이하로 디코드합니다. 먼저 크기만 읽어 `inSampleSize`로 줄인 뒤
 * 남은 차이만 정확히 다시 줄여, 큰 사진도 메모리를 적게 씁니다.
 */
internal fun decodeBounded(
    open: () -> InputStream?,
    maxSize: Int,
): Bitmap? =
    decodeBounded(open, maxSize) { stream, options ->
        BitmapFactory.decodeStream(stream, null, options)
    }

/**
 * 디코드 함수를 바꿔 끼울 수 있는 형태입니다.
 *
 * 크기만 재는 첫 디코드(`inJustDecodeBounds = true`)에서는 `BitmapFactory`가 **실기기에서 늘 `null`을 돌려주고**
 * [BitmapFactory.Options]의 `outWidth`·`outHeight`만 채우므로, 그 반환값을 성공·실패로 보면 안 됩니다.
 * 실기기의 그 동작을 흉내 내는 테스트가 이 형태를 씁니다.
 */
internal fun decodeBounded(
    open: () -> InputStream?,
    maxSize: Int,
    decode: (InputStream, BitmapFactory.Options) -> Bitmap?,
): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    val boundsStream = open()
    if (boundsStream == null) {
        Log.w(TAG, "decodeBounded: 크기를 읽을 스트림을 열지 못했습니다 maxSize=$maxSize")
        return null
    }
    // 크기만 재는 디코드는 Bitmap 대신 [bounds]를 채웁니다. 반환값 대신 채워진 크기를 봅니다.
    boundsStream.use { decode(it, bounds) }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
        Log.w(TAG, "decodeBounded: 사진 크기가 없습니다 bounds=${bounds.outWidth}x${bounds.outHeight}")
        return null
    }
    val options =
        BitmapFactory.Options().apply {
            inSampleSize = sampleSizeFor(bounds.outWidth, bounds.outHeight, maxSize)
        }
    Log.d(
        TAG,
        "decodeBounded: bounds=${bounds.outWidth}x${bounds.outHeight}, " +
            "inSampleSize=${options.inSampleSize}, maxSize=$maxSize",
    )
    val decodeStream = open()
    if (decodeStream == null) {
        Log.w(TAG, "decodeBounded: 디코드용 스트림을 다시 열지 못했습니다 bounds=${bounds.outWidth}x${bounds.outHeight}")
        return null
    }
    val decoded = decodeStream.use { decode(it, options) }
    if (decoded == null) {
        Log.w(
            TAG,
            "decodeBounded: 디코드 결과가 null입니다 bounds=${bounds.outWidth}x${bounds.outHeight}, " +
                "inSampleSize=${options.inSampleSize}",
        )
        return null
    }
    val scaled = scaleToFit(decoded, maxSize)
    Log.d(TAG, "decodeBounded: 완료 디코드=${decoded.width}x${decoded.height}, 반환=${scaled.width}x${scaled.height}")
    return scaled
}

/** 긴 변이 [maxSize]의 두 배보다 크지 않을 때까지 2의 거듭제곱으로 줄입니다. */
internal fun sampleSizeFor(
    width: Int,
    height: Int,
    maxSize: Int,
): Int {
    if (maxSize <= 0) return 1
    var sample = 1
    while (max(width, height) / (sample * 2) >= maxSize) {
        sample *= 2
    }
    return sample
}

/** 긴 변이 [maxSize]보다 크면 비율을 지켜 줄입니다. */
internal fun scaleToFit(
    bitmap: Bitmap,
    maxSize: Int,
): Bitmap {
    val longest = max(bitmap.width, bitmap.height)
    if (maxSize <= 0 || longest <= maxSize) return bitmap
    val scale = maxSize.toFloat() / longest
    val width = (bitmap.width * scale).roundToInt().coerceAtLeast(1)
    val height = (bitmap.height * scale).roundToInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(bitmap, width, height, true)
}

/** EXIF 회전 값을 도로 읽습니다. 알 수 없는 값이면 0도입니다. */
internal fun readRotationDegrees(input: InputStream): Int =
    runCatching {
        @Suppress("DEPRECATION")
        val exif = ExifInterface(input)
        when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90
            ExifInterface.ORIENTATION_ROTATE_180 -> 180
            ExifInterface.ORIENTATION_ROTATE_270 -> 270
            else -> 0
        }
    }.getOrDefault(0)

/** 비트맵을 [degrees]만큼 돌립니다. 0도이면 그대로 돌려줍니다. */
internal fun rotateBitmap(
    bitmap: Bitmap,
    degrees: Int,
): Bitmap {
    if (degrees == 0) return bitmap
    val matrix = Matrix().apply { postRotate(degrees.toFloat()) }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
}
