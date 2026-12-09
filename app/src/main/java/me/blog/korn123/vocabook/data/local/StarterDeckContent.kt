package me.blog.korn123.vocabook.data.local

import me.blog.korn123.vocabook.R

/**
 * 기기에 처음 넣어 두는 초등 저학년 기초 단어장 한 권입니다.
 *
 * 이름은 [nameRes] 문자열 리소스로 두어 기기 언어(한국어·영어)에 맞춰 씁니다.
 * 뜻·예문·메모는 학습 콘텐츠라 두 언어 모두 같은 내용을 씁니다(뜻은 한국어, 예문은 영어).
 */
internal data class StarterDeck(
    /** 코드에서 쓰는 고정 식별자입니다(로그·테스트에서 어느 권인지 알아보는 용도). */
    val id: String,
    /** 단어장 이름 문자열 리소스 — `values/strings.xml`(한국어)와 `values-en/strings.xml`(영어). */
    val nameRes: Int,
    /** 이 단어장에 넣는 단어 25개입니다. */
    val words: List<SampleWord>,
)

/** 단어장에 넣는 단어 한 개입니다. */
internal data class SampleWord(
    val term: String,
    val meaning: String,
    val example: String,
    val memo: String,
)

/**
 * 초등 저학년(1~3학년)이 꼭 익히는 기초 영단어 100개를 주제 4권으로 나눈 목록입니다.
 *
 * - 4권 × 25단어 = 100단어
 * - 철자는 100개 모두 다릅니다(단어장이 달라도 같은 단어를 다시 넣지 않습니다).
 * - 예문은 초등 저학년이 읽을 수 있는 짧은 문장으로, [term]이 문장 안에 그대로 들어갑니다.
 * - 메모는 복수형·과거형·관사·불가산명사처럼 아이가 헷갈리기 쉬운 점을 한 줄로 적었습니다.
 */
internal val STARTER_DECKS: List<StarterDeck> =
    listOf(
        StarterDeck(
            id = "animals-nature",
            nameRes = R.string.starter_deck_animals_nature,
            words =
                listOf(
                    SampleWord("cat", "고양이", "My cat likes to sleep all day.", "복수형은 cats"),
                    SampleWord("dog", "강아지, 개", "My dog likes to run in the park.", "복수형은 dogs"),
                    SampleWord("bird", "새", "Look at that pretty bird!", "복수형은 birds"),
                    SampleWord("fish", "물고기", "A fish can swim very well.", "복수형도 fish(그대로)"),
                    SampleWord("rabbit", "토끼", "The rabbit has long ears.", "복수형은 rabbits"),
                    SampleWord("bear", "곰", "We saw a big bear at the zoo.", "at the zoo(동물원에서)"),
                    SampleWord("tiger", "호랑이", "The tiger has orange fur.", "복수형은 tigers"),
                    SampleWord("elephant", "코끼리", "An elephant has a long nose.", "모음 소리라 관사는 an"),
                    SampleWord("monkey", "원숭이", "The monkey has a long tail.", "복수형은 monkeys(y → s)"),
                    SampleWord("horse", "말", "She rides a horse every Sunday.", "ride a horse(말을 타다)"),
                    SampleWord("cow", "소", "The cow is eating grass.", "복수형은 cows"),
                    SampleWord("flower", "꽃", "This flower smells sweet.", "pick a flower(꽃을 꺾다)"),
                    SampleWord("tree", "나무", "There is a big tree in my garden.", "복수형은 trees"),
                    SampleWord("grass", "풀, 잔디", "The grass is green in spring.", "셀 수 없는 명사(불가산)"),
                    SampleWord("leaf", "나뭇잎", "A yellow leaf fell on the ground.", "복수형은 leaves(f → ves)"),
                    SampleWord("sky", "하늘", "The sky is blue today.", "in the sky(하늘에)"),
                    SampleWord("sun", "해, 태양", "The sun is very bright.", "the sun처럼 the를 붙여요"),
                    SampleWord("moon", "달", "I can see the moon at night.", "at night(밤에)"),
                    SampleWord("star", "별", "I saw a star in the sky.", "복수형은 stars"),
                    SampleWord("rain", "비, 비가 오다", "The rain stopped in the afternoon.", "명사·동사 둘 다 써요"),
                    SampleWord("snow", "눈, 눈이 오다", "The snow is white and cold.", "snowman(눈사람)"),
                    SampleWord("wind", "바람", "The wind is blowing hard.", "the wind blows(바람이 불다)"),
                    SampleWord("river", "강", "We walked along the river.", "along the river(강을 따라)"),
                    SampleWord("sea", "바다", "The sea looks calm today.", "by the sea(바닷가에서)"),
                    SampleWord("mountain", "산", "We climbed the mountain together.", "climb a mountain(산에 오르다)"),
                ),
        ),
        StarterDeck(
            id = "school-family",
            nameRes = R.string.starter_deck_school_family,
            words =
                listOf(
                    SampleWord("school", "학교", "I go to school by bus.", "go to school(관사 없이)"),
                    SampleWord("teacher", "선생님", "My teacher is very kind.", "복수형은 teachers"),
                    SampleWord("student", "학생", "He is a new student in our class.", "a student(학생 한 명)"),
                    SampleWord("friend", "친구", "My best friend lives next door.", "make friends(친구를 사귀다)"),
                    SampleWord("family", "가족", "My family has dinner together.", "my family(우리 가족)"),
                    SampleWord("mother", "어머니", "My mother cooks very well.", "mom이라고도 해요"),
                    SampleWord("father", "아버지", "My father drives me to school.", "dad이라고도 해요"),
                    SampleWord("sister", "자매, 언니·누나·여동생", "My sister is two years older than me.", "나이와 상관없이 sister"),
                    SampleWord("brother", "형제, 형·오빠·남동생", "My brother plays soccer with me.", "형·오빠·남동생 모두 brother"),
                    SampleWord("baby", "아기", "The baby is sleeping now.", "복수형은 babies(y → ies)"),
                    SampleWord("grandmother", "할머니", "My grandmother tells me fun stories.", "grandma라고도 해요"),
                    SampleWord("name", "이름", "My name is Minji.", "What's your name?(이름이 뭐예요?)"),
                    SampleWord("boy", "남자아이", "That boy is my classmate.", "복수형은 boys"),
                    SampleWord("girl", "여자아이", "The girl has a red bag.", "복수형은 girls"),
                    SampleWord("people", "사람들", "Many people are in the park.", "person의 복수형"),
                    SampleWord("pencil", "연필", "Can I borrow your pencil?", "a pencil(연필 한 자루)"),
                    SampleWord("eraser", "지우개", "I need an eraser.", "모음 소리라 관사는 an"),
                    SampleWord("book", "책", "I read a book before bed.", "read a book(책을 읽다)"),
                    SampleWord("bag", "가방", "My bag is too heavy.", "school bag(책가방)"),
                    SampleWord("desk", "책상", "My desk is next to the window.", "at my desk(책상에 앉아)"),
                    SampleWord("chair", "의자", "Please sit on the chair.", "sit on a chair(의자에 앉다)"),
                    SampleWord("board", "칠판", "The teacher writes on the board.", "blackboard라고도 해요"),
                    SampleWord("notebook", "공책", "I draw a picture in my notebook.", "note + book이에요"),
                    SampleWord("homework", "숙제", "I do my homework after school.", "셀 수 없는 명사(불가산)"),
                    SampleWord("classroom", "교실", "Our classroom is on the second floor.", "class + room이에요"),
                ),
        ),
        StarterDeck(
            id = "food-home",
            nameRes = R.string.starter_deck_food_home,
            words =
                listOf(
                    SampleWord("apple", "사과", "I eat an apple every morning.", "복수형은 apples"),
                    SampleWord("banana", "바나나", "A banana is yellow and sweet.", "복수형은 bananas"),
                    SampleWord("milk", "우유", "I drink milk every day.", "셀 수 없는 명사(불가산)"),
                    SampleWord("bread", "빵", "We had bread and eggs for breakfast.", "a loaf of bread(빵 한 덩이)"),
                    SampleWord("rice", "밥, 쌀", "We eat rice for dinner.", "셀 수 없는 명사(불가산)"),
                    SampleWord("egg", "달걀", "The egg is in the fridge.", "복수형은 eggs"),
                    SampleWord("water", "물", "Please drink more water.", "셀 수 없는 명사(불가산)"),
                    SampleWord("juice", "주스", "Can I have some apple juice?", "a glass of juice(주스 한 잔)"),
                    SampleWord("cake", "케이크", "We ate cake at the party.", "a piece of cake(케이크 한 조각)"),
                    SampleWord("candy", "사탕", "This candy is too sweet.", "복수형은 candies(y → ies)"),
                    SampleWord("pizza", "피자", "Let's order a pizza tonight.", "a slice of pizza(피자 한 조각)"),
                    SampleWord("soup", "수프, 국", "The soup is very hot.", "셀 수 없는 명사(불가산)"),
                    SampleWord("lunch", "점심", "I have lunch at twelve.", "have lunch(관사 없이)"),
                    SampleWord("dinner", "저녁 식사", "We have dinner at seven.", "have dinner(관사 없이)"),
                    SampleWord("house", "집", "My house is near the school.", "at home(집에서)"),
                    SampleWord("room", "방", "My room is small but clean.", "living room(거실)"),
                    SampleWord("door", "문", "Please close the door.", "open the door(문을 열다)"),
                    SampleWord("window", "창문", "Open the window, please.", "복수형은 windows"),
                    SampleWord("bed", "침대", "I go to bed at nine.", "go to bed(잠자리에 들다)"),
                    SampleWord("table", "탁자, 식탁", "The book is on the table.", "on the table(탁자 위에)"),
                    SampleWord("sofa", "소파", "The cat is sleeping on the sofa.", "복수형은 sofas"),
                    SampleWord("spoon", "숟가락", "I eat soup with a spoon.", "with a spoon(숟가락으로)"),
                    SampleWord("fork", "포크", "Use a fork and knife.", "fork and knife(포크와 나이프)"),
                    SampleWord("cup", "컵", "This cup is full of water.", "a cup of tea(차 한 잔)"),
                    SampleWord("toy", "장난감", "My little brother has many toys.", "복수형은 toys"),
                ),
        ),
        StarterDeck(
            id = "actions-colors-feelings",
            nameRes = R.string.starter_deck_actions_colors_feelings,
            words =
                listOf(
                    SampleWord("run", "달리다", "I run in the park every morning.", "running(run + n)"),
                    SampleWord("walk", "걷다", "We walk to school together.", "walk to + 장소"),
                    SampleWord("jump", "뛰다, 점프하다", "The rabbit can jump very high.", "jump over(넘어 뛰다)"),
                    SampleWord("swim", "수영하다", "I can swim in the river.", "swimming(swim + m + ing)"),
                    SampleWord("eat", "먹다", "Let's eat lunch together.", "과거형은 ate"),
                    SampleWord("drink", "마시다", "I drink water after running.", "과거형은 drank"),
                    SampleWord("sleep", "자다", "I sleep at nine every night.", "과거형은 slept"),
                    SampleWord("sing", "노래하다", "She likes to sing songs.", "과거형은 sang"),
                    SampleWord("dance", "춤추다", "We dance together at the party.", "dancer(춤추는 사람)"),
                    SampleWord("play", "놀다", "Let's play outside after lunch.", "play with ~(~와 놀다)"),
                    SampleWord("read", "읽다", "I read a book every night.", "과거형도 read(발음만 달라요)"),
                    SampleWord("write", "쓰다", "Please write your name here.", "과거형은 wrote"),
                    SampleWord("draw", "그리다", "I like to draw animals.", "과거형은 drew"),
                    SampleWord("smile", "미소 짓다", "She has a pretty smile.", "명사로도 써요"),
                    SampleWord("cry", "울다", "The baby started to cry.", "과거형은 cried"),
                    SampleWord("red", "빨간", "I have a red cap.", "a red apple(빨간 사과)"),
                    SampleWord("blue", "파란", "He is wearing blue jeans.", "blue jeans(청바지)"),
                    SampleWord("yellow", "노란", "The sun is yellow in my drawing.", "a yellow banana(노란 바나나)"),
                    SampleWord("green", "초록", "The leaves turn green in spring.", "green light(초록불)"),
                    SampleWord("black", "검은", "My cat is black and white.", "black + white(검정과 흰색)"),
                    SampleWord("white", "흰", "She is wearing a white shirt.", "white snow(흰 눈)"),
                    SampleWord("happy", "행복한, 기쁜", "I am happy to see you.", "happy to + 동사"),
                    SampleWord("sad", "슬픈", "The story made me sad.", "sadly(슬프게)"),
                    SampleWord("angry", "화난", "My mom was angry with me.", "angry with + 사람"),
                    SampleWord("tired", "피곤한", "I am tired after school.", "tired of ~(~에 지겨운)"),
                ),
        ),
    )
