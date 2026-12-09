package me.blog.korn123.vocabook.data.local

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import java.util.Locale

/**
 * 초등 저학년 기초 단어장 4권(권당 25단어, 모두 100단어)을 기기에 채웁니다.
 *
 * - **새 설치**: DB를 만드는 `SeedCallback.onCreate`가 4권 100단어를 넣고 [KEY_SEEDED]를 켭니다.
 * - **업데이트 설치**: DB가 이미 있어 `onCreate`가 불리지 않으므로 앱을 처음 열 때 이 클래스가
 *   단어장 이름으로 이미 있는지 확인해 빠진 권만 넣습니다.
 * - 확인은 [KEY_SEEDED] 깃발로 **한 번만** 합니다. 그래서 사용자가 나중에 기초 단어장을 지우거나
 *   이름을 바꿔도 앱을 열 때마다 다시 생기지 않습니다.
 *
 * DB 스키마는 그대로(버전 4)이고, 모든 DB 작업은 코루틴(호출하는 쪽에서 `Dispatchers.IO`)에서 합니다.
 */
internal class StarterDeckSeeder(
    private val deckDao: DeckDao,
    private val wordDao: WordDao,
    private val preferences: SharedPreferences,
    private val nameProvider: StarterDeckNameProvider,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    /**
     * 아직 확인한 적이 없으면 빠진 기초 단어장을 넣고 깃발을 켭니다.
     * 이미 확인했으면 아무것도 하지 않습니다. 실제로 확인했는지 여부를 돌려줍니다.
     */
    suspend fun seedIfNeeded(): Boolean {
        if (preferences.getBoolean(KEY_SEEDED, false)) return false
        insertMissingDecks()
        // 넣기까지 끝난 뒤에 깃발을 켭니다. 도중에 실패하면 다음 실행에서 다시 시도합니다.
        preferences.edit().putBoolean(KEY_SEEDED, true).commit()
        return true
    }

    /**
     * 기초 단어장 이름을 보고 없는 권만 넣습니다. 넣은 권 수를 돌려줍니다.
     * 이름이 있으면 그 권은 건너뛰므로 여러 번 불러도 단어가 겹치지 않습니다.
     */
    suspend fun insertMissingDecks(): Int {
        val existingNames = deckDao.getDecks().mapTo(mutableSetOf()) { it.name.trim() }
        val base = clock()
        var order = 0L
        var inserted = 0

        STARTER_DECKS.forEach { deck ->
            val names = nameProvider.namesOf(deck)
            if (names.any { it in existingNames }) return@forEach

            val deckId =
                deckDao.insert(
                    DeckEntity(
                        name = names.first(),
                        createdAt = base + order++,
                    ),
                )
            val now = base + order
            wordDao.insertAll(
                deck.words.mapIndexed { index, word ->
                    WordEntity(
                        deckId = deckId,
                        term = word.term,
                        meaning = word.meaning,
                        example = word.example,
                        memo = word.memo,
                        createdAt = now + index,
                        updatedAt = now + index,
                    )
                },
            )
            order += deck.words.size
            inserted += 1
        }
        return inserted
    }

    companion object {
        /** 기초 단어장 확인 상태를 남기는 SharedPreferences 파일 이름입니다. */
        const val PREFERENCES_NAME: String = "vocabook_prefs"

        /** 기초 단어장 4권을 한 번 넣었는지 기억하는 키입니다. */
        const val KEY_SEEDED: String = "starter_decks_100_seeded"

        fun preferences(context: Context): SharedPreferences =
            context.applicationContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

        /** 앱이 시작할 때 쓰는 기본 구성입니다. 호출하는 쪽이 `Dispatchers.IO`에서 실행합니다. */
        fun create(
            context: Context,
            database: VocabookDatabase,
        ): StarterDeckSeeder =
            StarterDeckSeeder(
                deckDao = database.deckDao(),
                wordDao = database.wordDao(),
                preferences = preferences(context),
                nameProvider = ResourceStarterDeckNameProvider(context),
            )
    }
}

/**
 * 기초 단어장 이름을 현재 기기 언어와 지원 언어(한국어·영어)로 알려 줍니다.
 *
 * 업데이트 설치에서 이미 있는 단어장을 이름으로 찾을 때, 사용자가 앱 언어를 바꿔 두었어도
 * 기기에 들어 있는 권을 놓치지 않도록 세 언어 이름을 모두 봅니다.
 */
internal fun interface StarterDeckNameProvider {
    /** 첫 값이 새로 만들 단어장에 쓸 이름이고, 나머지는 같은 단어장의 다른 언어 이름입니다. */
    fun namesOf(deck: StarterDeck): List<String>
}

/** 문자열 리소스에서 단어장 이름을 읽습니다. */
internal class ResourceStarterDeckNameProvider(
    private val context: Context,
) : StarterDeckNameProvider {
    private val korean: Context = context.withLocale(Locale.KOREAN)
    private val english: Context = context.withLocale(Locale.ENGLISH)

    override fun namesOf(deck: StarterDeck): List<String> =
        listOf(
            context.getString(deck.nameRes),
            korean.getString(deck.nameRes),
            english.getString(deck.nameRes),
        ).map { it.trim() }.filter { it.isNotEmpty() }.distinct()
}

private fun Context.withLocale(locale: Locale): Context {
    val configuration = Configuration(resources.configuration)
    configuration.setLocale(locale)
    return createConfigurationContext(configuration)
}
