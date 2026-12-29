package com.example.data

import com.example.localization.AppLanguage

data class VocabItem(
    val key: String,
    val category: String,
    val words: Map<AppLanguage, String>,
    val phonetics: Map<AppLanguage, String>,
    val examples: Map<AppLanguage, String>,
) {
    fun word(lang: AppLanguage): String = words[lang] ?: words[AppLanguage.ENGLISH].orEmpty()
    fun phonetic(lang: AppLanguage): String = phonetics[lang].orEmpty()
    fun example(lang: AppLanguage): String = examples[lang] ?: examples[AppLanguage.ENGLISH].orEmpty()
}

data class GrammarLessonContent(
    val ruleTitle: String,
    val formula: String,
    val explanation: String,
    val examples: List<Pair<AppLanguage, String>>,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
)

data class LessonUnit(
    val id: String,
    val title: String,
    val subtitle: String,
    val cefrLevel: CefrLevel,
    val skill: SkillType,
    val xpReward: Int,
    val wordKeys: List<String>,
)

data class ReadingStory(
    val id: String,
    val cefrLevel: CefrLevel,
    val title: Map<AppLanguage, String>,
    val sentences: Map<AppLanguage, List<String>>,
    val question: Map<AppLanguage, String>,
    val options: Map<AppLanguage, List<String>>,
    val correctIndex: Int,
)

data class SentencePuzzle(
    val id: String,
    val cefrLevel: CefrLevel,
    val words: Map<AppLanguage, List<String>>,
    val meaning: Map<AppLanguage, String>,
)

data class BadgeDef(
    val id: String,
    val title: String,
    val subtitle: String,
    val xpBonus: Int,
    val isUnlocked: (UserProfile) -> Boolean,
)

data class DailyChallengeDef(
    val id: String,
    val title: String,
    val subtitle: String,
    val xpReward: Int,
    val progress: (UserProfile) -> Int,
    val target: Int,
)

object CurriculumData {
    val vocabList: List<VocabItem> = listOf(
        VocabItem(
            key = "apple",
            category = "Food",
            words = mapOf(
                AppLanguage.ENGLISH to "Apple",
                AppLanguage.ARABIC to "تفاحة",
                AppLanguage.FRENCH to "Pomme",
                AppLanguage.GERMAN to "Apfel",
                AppLanguage.ITALIAN to "Mela",
            ),
            phonetics = mapOf(
                AppLanguage.ENGLISH to "AP-ul",
                AppLanguage.ARABIC to "tuf-FAA-ha",
                AppLanguage.FRENCH to "pom",
                AppLanguage.GERMAN to "AP-fel",
                AppLanguage.ITALIAN to "MEH-la",
            ),
            examples = mapOf(
                AppLanguage.ENGLISH to "I eat a red apple.",
                AppLanguage.ARABIC to "آكل تفاحة حمراء.",
                AppLanguage.FRENCH to "Je mange une pomme rouge.",
                AppLanguage.GERMAN to "Ich esse einen roten Apfel.",
                AppLanguage.ITALIAN to "Mangio una mela rossa.",
            ),
        ),
        VocabItem(
            key = "water",
            category = "Food",
            words = mapOf(
                AppLanguage.ENGLISH to "Water",
                AppLanguage.ARABIC to "ماء",
                AppLanguage.FRENCH to "Eau",
                AppLanguage.GERMAN to "Wasser",
                AppLanguage.ITALIAN to "Acqua",
            ),
            phonetics = mapOf(
                AppLanguage.ENGLISH to "WAH-ter",
                AppLanguage.ARABIC to "maa'",
                AppLanguage.FRENCH to "oh",
                AppLanguage.GERMAN to "VAH-ser",
                AppLanguage.ITALIAN to "AHK-wah",
            ),
            examples = mapOf(
                AppLanguage.ENGLISH to "Cold water is refreshing.",
                AppLanguage.ARABIC to "الماء البارد منعش.",
                AppLanguage.FRENCH to "L'eau froide est fraîche.",
                AppLanguage.GERMAN to "Kaltes Wasser ist erfrischend.",
                AppLanguage.ITALIAN to "L'acqua fredda è fresca.",
            ),
        ),
        VocabItem(
            key = "bread",
            category = "Food",
            words = mapOf(
                AppLanguage.ENGLISH to "Bread",
                AppLanguage.ARABIC to "خبز",
                AppLanguage.FRENCH to "Pain",
                AppLanguage.GERMAN to "Brot",
                AppLanguage.ITALIAN to "Pane",
            ),
            phonetics = mapOf(
                AppLanguage.ENGLISH to "bred",
                AppLanguage.ARABIC to "khubz",
                AppLanguage.FRENCH to "pan",
                AppLanguage.GERMAN to "broht",
                AppLanguage.ITALIAN to "PAH-neh",
            ),
            examples = mapOf(
                AppLanguage.ENGLISH to "Fresh bread smells great.",
                AppLanguage.ARABIC to "الخبز الطازج رائحته رائعة.",
                AppLanguage.FRENCH to "Le pain frais sent bon.",
                AppLanguage.GERMAN to "Frisches Brot riecht gut.",
                AppLanguage.ITALIAN to "Il pane fresco ha un buon profumo.",
            ),
        ),
        VocabItem(
            key = "milk",
            category = "Food",
            words = mapOf(
                AppLanguage.ENGLISH to "Milk",
                AppLanguage.ARABIC to "حليب",
                AppLanguage.FRENCH to "Lait",
                AppLanguage.GERMAN to "Milch",
                AppLanguage.ITALIAN to "Latte",
            ),
            phonetics = mapOf(
                AppLanguage.ENGLISH to "milk",
                AppLanguage.ARABIC to "ha-LEEB",
                AppLanguage.FRENCH to "leh",
                AppLanguage.GERMAN to "milkh",
                AppLanguage.ITALIAN to "LAHT-teh",
            ),
            examples = mapOf(
                AppLanguage.ENGLISH to "I drink warm milk.",
                AppLanguage.ARABIC to "أشرب الحليب الدافئ.",
                AppLanguage.FRENCH to "Je bois du lait chaud.",
                AppLanguage.GERMAN to "Ich trinke warme Milch.",
                AppLanguage.ITALIAN to "Bevo latte caldo.",
            ),
        ),
        VocabItem(
            key = "cat",
            category = "Animals",
            words = mapOf(
                AppLanguage.ENGLISH to "Cat",
                AppLanguage.ARABIC to "قطة",
                AppLanguage.FRENCH to "Chat",
                AppLanguage.GERMAN to "Katze",
                AppLanguage.ITALIAN to "Gatto",
            ),
            phonetics = mapOf(
                AppLanguage.ENGLISH to "kat",
                AppLanguage.ARABIC to "QIT-ta",
                AppLanguage.FRENCH to "shah",
                AppLanguage.GERMAN to "KAHT-seh",
                AppLanguage.ITALIAN to "GAHT-toh",
            ),
            examples = mapOf(
                AppLanguage.ENGLISH to "The cat sleeps on the sofa.",
                AppLanguage.ARABIC to "القطة تنام على الأريكة.",
                AppLanguage.FRENCH to "Le chat dort sur le canapé.",
                AppLanguage.GERMAN to "Die Katze schläft auf dem Sofa.",
                AppLanguage.ITALIAN to "Il gatto dorme sul divano.",
            ),
        ),
        VocabItem(
            key = "dog",
            category = "Animals",
            words = mapOf(
                AppLanguage.ENGLISH to "Dog",
                AppLanguage.ARABIC to "كلب",
                AppLanguage.FRENCH to "Chien",
                AppLanguage.GERMAN to "Hund",
                AppLanguage.ITALIAN to "Cane",
            ),
            phonetics = mapOf(
                AppLanguage.ENGLISH to "dog",
                AppLanguage.ARABIC to "kalb",
                AppLanguage.FRENCH to "shyan",
                AppLanguage.GERMAN to "hunt",
                AppLanguage.ITALIAN to "KAH-neh",
            ),
            examples = mapOf(
                AppLanguage.ENGLISH to "My dog loves to play.",
                AppLanguage.ARABIC to "كلبي يحب اللعب.",
                AppLanguage.FRENCH to "Mon chien aime jouer.",
                AppLanguage.GERMAN to "Mein Hund spielt gern.",
                AppLanguage.ITALIAN to "Il mio cane ama giocare.",
            ),
        ),
        VocabItem(
            key = "bird",
            category = "Animals",
            words = mapOf(
                AppLanguage.ENGLISH to "Bird",
                AppLanguage.ARABIC to "طائر",
                AppLanguage.FRENCH to "Oiseau",
                AppLanguage.GERMAN to "Vogel",
                AppLanguage.ITALIAN to "Uccello",
            ),
            phonetics = mapOf(
                AppLanguage.ENGLISH to "berd",
                AppLanguage.ARABIC to "TAA-ir",
                AppLanguage.FRENCH to "wah-ZOH",
                AppLanguage.GERMAN to "FOH-gel",
                AppLanguage.ITALIAN to "oo-CHEL-loh",
            ),
            examples = mapOf(
                AppLanguage.ENGLISH to "The little bird sings sweetly.",
                AppLanguage.ARABIC to "الطائر الصغير يغني بصوت جميل.",
                AppLanguage.FRENCH to "Le petit oiseau chante bien.",
                AppLanguage.GERMAN to "Der kleine Vogel singt schön.",
                AppLanguage.ITALIAN to "Il piccolo uccello canta bene.",
            ),
        ),
        VocabItem(
            key = "fish",
            category = "Animals",
            words = mapOf(
                AppLanguage.ENGLISH to "Fish",
                AppLanguage.ARABIC to "سمكة",
                AppLanguage.FRENCH to "Poisson",
                AppLanguage.GERMAN to "Fisch",
                AppLanguage.ITALIAN to "Pesce",
            ),
            phonetics = mapOf(
                AppLanguage.ENGLISH to "fish",
                AppLanguage.ARABIC to "SA-ma-ka",
                AppLanguage.FRENCH to "pwah-SOHN",
                AppLanguage.GERMAN to "fish",
                AppLanguage.ITALIAN to "PEH-sheh",
            ),
            examples = mapOf(
                AppLanguage.ENGLISH to "The blue fish swims fast.",
                AppLanguage.ARABIC to "السمكة الزرقاء تسبح بسرعة.",
                AppLanguage.FRENCH to "Le poisson bleu nage vite.",
                AppLanguage.GERMAN to "Der blaue Fisch schwimmt schnell.",
                AppLanguage.ITALIAN to "Il pesce blu nuota veloce.",
            ),
        ),
        VocabItem(
            key = "sun",
            category = "Nature",
            words = mapOf(
                AppLanguage.ENGLISH to "Sun",
                AppLanguage.ARABIC to "شمس",
                AppLanguage.FRENCH to "Soleil",
                AppLanguage.GERMAN to "Sonne",
                AppLanguage.ITALIAN to "Sole",
            ),
            phonetics = mapOf(
                AppLanguage.ENGLISH to "sun",
                AppLanguage.ARABIC to "shams",
                AppLanguage.FRENCH to "so-LAY",
                AppLanguage.GERMAN to "ZOH-neh",
                AppLanguage.ITALIAN to "SOH-leh",
            ),
            examples = mapOf(
                AppLanguage.ENGLISH to "The sun shines brightly today.",
                AppLanguage.ARABIC to "الشمس تشرق بسطوع اليوم.",
                AppLanguage.FRENCH to "Le soleil brille aujourd'hui.",
                AppLanguage.GERMAN to "Die Sonne scheint heute hell.",
                AppLanguage.ITALIAN to "Oggi il sole splende forte.",
            ),
        ),
        VocabItem(
            key = "moon",
            category = "Nature",
            words = mapOf(
                AppLanguage.ENGLISH to "Moon",
                AppLanguage.ARABIC to "قمر",
                AppLanguage.FRENCH to "Lune",
                AppLanguage.GERMAN to "Mond",
                AppLanguage.ITALIAN to "Luna",
            ),
            phonetics = mapOf(
                AppLanguage.ENGLISH to "moon",
                AppLanguage.ARABIC to "QA-mar",
                AppLanguage.FRENCH to "loon",
                AppLanguage.GERMAN to "mohnt",
                AppLanguage.ITALIAN to "LOO-nah",
            ),
            examples = mapOf(
                AppLanguage.ENGLISH to "Look at the bright moon.",
                AppLanguage.ARABIC to "انظر إلى القمر المضيء.",
                AppLanguage.FRENCH to "Regarde la lune brillante.",
                AppLanguage.GERMAN to "Schau den hellen Mond an.",
                AppLanguage.ITALIAN to "Guarda la luna luminosa.",
            ),
        ),
        VocabItem(
            key = "star",
            category = "Nature",
            words = mapOf(
                AppLanguage.ENGLISH to "Star",
                AppLanguage.ARABIC to "نجمة",
                AppLanguage.FRENCH to "Étoile",
                AppLanguage.GERMAN to "Stern",
                AppLanguage.ITALIAN to "Stella",
            ),
            phonetics = mapOf(
                AppLanguage.ENGLISH to "star",
                AppLanguage.ARABIC to "NAJ-ma",
                AppLanguage.FRENCH to "ay-TWAHL",
                AppLanguage.GERMAN to "shtern",
                AppLanguage.ITALIAN to "STEL-lah",
            ),
            examples = mapOf(
                AppLanguage.ENGLISH to "Every star sparkles at night.",
                AppLanguage.ARABIC to "كل نجمة تلمع في الليل.",
                AppLanguage.FRENCH to "Chaque étoile brille la nuit.",
                AppLanguage.GERMAN to "Jeder Stern funkelt in der Nacht.",
                AppLanguage.ITALIAN to "Ogni stella brilla di notte.",
            ),
        ),
        VocabItem(
            key = "flower",
            category = "Nature",
            words = mapOf(
                AppLanguage.ENGLISH to "Flower",
                AppLanguage.ARABIC to "زهرة",
                AppLanguage.FRENCH to "Fleur",
                AppLanguage.GERMAN to "Blume",
                AppLanguage.ITALIAN to "Fiore",
            ),
            phonetics = mapOf(
                AppLanguage.ENGLISH to "FLOW-er",
                AppLanguage.ARABIC to "ZAH-ra",
                AppLanguage.FRENCH to "fler",
                AppLanguage.GERMAN to "BLOO-meh",
                AppLanguage.ITALIAN to "FYOH-reh",
            ),
            examples = mapOf(
                AppLanguage.ENGLISH to "This yellow flower is pretty.",
                AppLanguage.ARABIC to "هذه الزهرة الصفراء جميلة.",
                AppLanguage.FRENCH to "Cette fleur jaune est jolie.",
                AppLanguage.GERMAN to "Diese gelbe Blume ist hübsch.",
                AppLanguage.ITALIAN to "Questo fiore giallo è bello.",
            ),
        ),
        VocabItem(
            key = "tree",
            category = "Nature",
            words = mapOf(
                AppLanguage.ENGLISH to "Tree",
                AppLanguage.ARABIC to "شجرة",
                AppLanguage.FRENCH to "Arbre",
                AppLanguage.GERMAN to "Baum",
                AppLanguage.ITALIAN to "Albero",
            ),
            phonetics = mapOf(
                AppLanguage.ENGLISH to "tree",
                AppLanguage.ARABIC to "SHA-ja-ra",
                AppLanguage.FRENCH to "ar-bruh",
                AppLanguage.GERMAN to "bowm",
                AppLanguage.ITALIAN to "AHL-beh-roh",
            ),
            examples = mapOf(
                AppLanguage.ENGLISH to "A tall tree grows in the park.",
                AppLanguage.ARABIC to "شجرة طويلة تنمو في الحديقة.",
                AppLanguage.FRENCH to "Un grand arbre pousse au parc.",
                AppLanguage.GERMAN to "Ein hoher Baum wächst im Park.",
                AppLanguage.ITALIAN to "Un alto albero cresce nel parco.",
            ),
        ),
        VocabItem(
            key = "book",
            category = "School",
            words = mapOf(
                AppLanguage.ENGLISH to "Book",
                AppLanguage.ARABIC to "كتاب",
                AppLanguage.FRENCH to "Livre",
                AppLanguage.GERMAN to "Buch",
                AppLanguage.ITALIAN to "Libro",
            ),
            phonetics = mapOf(
                AppLanguage.ENGLISH to "buk",
                AppLanguage.ARABIC to "ki-TAAB",
                AppLanguage.FRENCH to "lee-vruh",
                AppLanguage.GERMAN to "bookh",
                AppLanguage.ITALIAN to "LEE-broh",
            ),
            examples = mapOf(
                AppLanguage.ENGLISH to "I read a fun book every day.",
                AppLanguage.ARABIC to "أقرأ كتاباً ممتعاً كل يوم.",
                AppLanguage.FRENCH to "Je lis un livre amusant.",
                AppLanguage.GERMAN to "Ich lese ein lustiges Buch.",
                AppLanguage.ITALIAN to "Leggo un libro divertente.",
            ),
        ),
        VocabItem(
            key = "school",
            category = "School",
            words = mapOf(
                AppLanguage.ENGLISH to "School",
                AppLanguage.ARABIC to "مدرسة",
                AppLanguage.FRENCH to "École",
                AppLanguage.GERMAN to "Schule",
                AppLanguage.ITALIAN to "Scuola",
            ),
            phonetics = mapOf(
                AppLanguage.ENGLISH to "skool",
                AppLanguage.ARABIC to "MAD-ra-sa",
                AppLanguage.FRENCH to "ay-KOHL",
                AppLanguage.GERMAN to "SHOO-leh",
                AppLanguage.ITALIAN to "SKWOH-lah",
            ),
            examples = mapOf(
                AppLanguage.ENGLISH to "We learn together at school.",
                AppLanguage.ARABIC to "نتعلم معاً في المدرسة.",
                AppLanguage.FRENCH to "Nous apprenons à l'école.",
                AppLanguage.GERMAN to "Wir lernen in der Schule.",
                AppLanguage.ITALIAN to "Impariamo insieme a scuola.",
            ),
        ),
        VocabItem(
            key = "house",
            category = "Places",
            words = mapOf(
                AppLanguage.ENGLISH to "House",
                AppLanguage.ARABIC to "منزل",
                AppLanguage.FRENCH to "Maison",
                AppLanguage.GERMAN to "Haus",
                AppLanguage.ITALIAN to "Casa",
            ),
            phonetics = mapOf(
                AppLanguage.ENGLISH to "hows",
                AppLanguage.ARABIC to "MAN-zil",
                AppLanguage.FRENCH to "meh-ZOHN",
                AppLanguage.GERMAN to "hows",
                AppLanguage.ITALIAN to "KAH-zah",
            ),
            examples = mapOf(
                AppLanguage.ENGLISH to "Our house has a blue door.",
                AppLanguage.ARABIC to "منزلنا له باب أزرق.",
                AppLanguage.FRENCH to "Notre maison a une porte bleue.",
                AppLanguage.GERMAN to "Unser Haus hat eine blaue Tür.",
                AppLanguage.ITALIAN to "La nostra casa ha una porta blu.",
            ),
        ),
        VocabItem(
            key = "friend",
            category = "People",
            words = mapOf(
                AppLanguage.ENGLISH to "Friend",
                AppLanguage.ARABIC to "صديق",
                AppLanguage.FRENCH to "Ami",
                AppLanguage.GERMAN to "Freund",
                AppLanguage.ITALIAN to "Amico",
            ),
            phonetics = mapOf(
                AppLanguage.ENGLISH to "frend",
                AppLanguage.ARABIC to "sa-DEEQ",
                AppLanguage.FRENCH to "ah-MEE",
                AppLanguage.GERMAN to "froynt",
                AppLanguage.ITALIAN to "ah-MEE-koh",
            ),
            examples = mapOf(
                AppLanguage.ENGLISH to "You are my best friend!",
                AppLanguage.ARABIC to "أنت أفضل صديق لي!",
                AppLanguage.FRENCH to "Tu es mon meilleur ami !",
                AppLanguage.GERMAN to "Du bist mein bester Freund!",
                AppLanguage.ITALIAN to "Sei il mio migliore amico!",
            ),
        ),
        VocabItem(
            key = "music",
            category = "Fun",
            words = mapOf(
                AppLanguage.ENGLISH to "Music",
                AppLanguage.ARABIC to "موسيقى",
                AppLanguage.FRENCH to "Musique",
                AppLanguage.GERMAN to "Musik",
                AppLanguage.ITALIAN to "Musica",
            ),
            phonetics = mapOf(
                AppLanguage.ENGLISH to "MYOO-zik",
                AppLanguage.ARABIC to "moo-SEE-qa",
                AppLanguage.FRENCH to "moo-ZEEK",
                AppLanguage.GERMAN to "moo-ZEEK",
                AppLanguage.ITALIAN to "MOO-zee-kah",
            ),
            examples = mapOf(
                AppLanguage.ENGLISH to "Happy music makes me smile.",
                AppLanguage.ARABIC to "الموسيقى السعيدة تجعلني أبتسم.",
                AppLanguage.FRENCH to "La musique joyeuse me fait sourire.",
                AppLanguage.GERMAN to "Fröhliche Musik macht mich froh.",
                AppLanguage.ITALIAN to "La musica allegra mi fa sorridere.",
            ),
        ),
        VocabItem(
            key = "heart",
            category = "Feelings",
            words = mapOf(
                AppLanguage.ENGLISH to "Heart",
                AppLanguage.ARABIC to "قلب",
                AppLanguage.FRENCH to "Cœur",
                AppLanguage.GERMAN to "Herz",
                AppLanguage.ITALIAN to "Cuore",
            ),
            phonetics = mapOf(
                AppLanguage.ENGLISH to "hart",
                AppLanguage.ARABIC to "qalb",
                AppLanguage.FRENCH to "kur",
                AppLanguage.GERMAN to "herts",
                AppLanguage.ITALIAN to "KWOH-reh",
            ),
            examples = mapOf(
                AppLanguage.ENGLISH to "Learn with all your heart.",
                AppLanguage.ARABIC to "تعلّم من كل قلبك.",
                AppLanguage.FRENCH to "Apprends avec tout ton cœur.",
                AppLanguage.GERMAN to "Lerne mit ganzem Herzen.",
                AppLanguage.ITALIAN to "Impara con tutto il cuore.",
            ),
        ),
        VocabItem(
            key = "rainbow",
            category = "Nature",
            words = mapOf(
                AppLanguage.ENGLISH to "Rainbow",
                AppLanguage.ARABIC to "قوس قزح",
                AppLanguage.FRENCH to "Arc-en-ciel",
                AppLanguage.GERMAN to "Regenbogen",
                AppLanguage.ITALIAN to "Arcobaleno",
            ),
            phonetics = mapOf(
                AppLanguage.ENGLISH to "RAYN-boh",
                AppLanguage.ARABIC to "qaws QO-zah",
                AppLanguage.FRENCH to "ark-ahn-SYEL",
                AppLanguage.GERMAN to "RAY-gen-boh-gen",
                AppLanguage.ITALIAN to "ahr-koh-bah-LEH-noh",
            ),
            examples = mapOf(
                AppLanguage.ENGLISH to "A rainbow has seven colors.",
                AppLanguage.ARABIC to "قوس قزح له سبعة ألوان.",
                AppLanguage.FRENCH to "L'arc-en-ciel a sept couleurs.",
                AppLanguage.GERMAN to "Ein Regenbogen hat sieben Farben.",
                AppLanguage.ITALIAN to "L'arcobaleno ha sette colori.",
            ),
        ),
        VocabItem(
            key = "plane",
            category = "Travel",
            words = mapOf(
                AppLanguage.ENGLISH to "Airplane",
                AppLanguage.ARABIC to "طائرة",
                AppLanguage.FRENCH to "Avion",
                AppLanguage.GERMAN to "Flugzeug",
                AppLanguage.ITALIAN to "Aereo",
            ),
            phonetics = mapOf(
                AppLanguage.ENGLISH to "AIR-playn",
                AppLanguage.ARABIC to "TAA-i-ra",
                AppLanguage.FRENCH to "ah-VYOHN",
                AppLanguage.GERMAN to "FLOOG-tsoyg",
                AppLanguage.ITALIAN to "ah-EH-reh-oh",
            ),
            examples = mapOf(
                AppLanguage.ENGLISH to "The airplane flies above clouds.",
                AppLanguage.ARABIC to "الطائرة تطير فوق السحاب.",
                AppLanguage.FRENCH to "L'avion vole au-dessus des nuages.",
                AppLanguage.GERMAN to "Das Flugzeug fliegt über den Wolken.",
                AppLanguage.ITALIAN to "L'aereo vola sopra le nuvole.",
            ),
        ),
        VocabItem(
            key = "clock",
            category = "Daily",
            words = mapOf(
                AppLanguage.ENGLISH to "Clock",
                AppLanguage.ARABIC to "ساعة",
                AppLanguage.FRENCH to "Horloge",
                AppLanguage.GERMAN to "Uhr",
                AppLanguage.ITALIAN to "Orologio",
            ),
            phonetics = mapOf(
                AppLanguage.ENGLISH to "klok",
                AppLanguage.ARABIC to "SAA-ah",
                AppLanguage.FRENCH to "or-LOHZH",
                AppLanguage.GERMAN to "oor",
                AppLanguage.ITALIAN to "oh-roh-LOH-joh",
            ),
            examples = mapOf(
                AppLanguage.ENGLISH to "The clock shows eight o'clock.",
                AppLanguage.ARABIC to "الساعة تشير إلى الثامنة.",
                AppLanguage.FRENCH to "L'horloge indique huit heures.",
                AppLanguage.GERMAN to "Die Uhr zeigt acht Uhr.",
                AppLanguage.ITALIAN to "L'orologio segna le otto.",
            ),
        ),
        VocabItem(
            key = "car",
            category = "Travel",
            words = mapOf(
                AppLanguage.ENGLISH to "Car",
                AppLanguage.ARABIC to "سيارة",
                AppLanguage.FRENCH to "Voiture",
                AppLanguage.GERMAN to "Auto",
                AppLanguage.ITALIAN to "Macchina",
            ),
            phonetics = mapOf(
                AppLanguage.ENGLISH to "kar",
                AppLanguage.ARABIC to "say-YAA-ra",
                AppLanguage.FRENCH to "vwah-TYOOR",
                AppLanguage.GERMAN to "OW-toh",
                AppLanguage.ITALIAN to "MAHK-kee-nah",
            ),
            examples = mapOf(
                AppLanguage.ENGLISH to "The yellow car stops here.",
                AppLanguage.ARABIC to "السيارة الصفراء تتوقف هنا.",
                AppLanguage.FRENCH to "La voiture jaune s'arrête ici.",
                AppLanguage.GERMAN to "Das gelbe Auto hält hier.",
                AppLanguage.ITALIAN to "La macchina gialla si ferma qui.",
            ),
        ),
        VocabItem(
            key = "happy",
            category = "Feelings",
            words = mapOf(
                AppLanguage.ENGLISH to "Happy",
                AppLanguage.ARABIC to "سعيد",
                AppLanguage.FRENCH to "Heureux",
                AppLanguage.GERMAN to "Glücklich",
                AppLanguage.ITALIAN to "Felice",
            ),
            phonetics = mapOf(
                AppLanguage.ENGLISH to "HAP-ee",
                AppLanguage.ARABIC to "sa-EED",
                AppLanguage.FRENCH to "uh-RUH",
                AppLanguage.GERMAN to "GLUEK-likh",
                AppLanguage.ITALIAN to "feh-LEE-cheh",
            ),
            examples = mapOf(
                AppLanguage.ENGLISH to "I feel very happy today!",
                AppLanguage.ARABIC to "أشعر بسعادة كبيرة اليوم!",
                AppLanguage.FRENCH to "Je suis très heureux aujourd'hui !",
                AppLanguage.GERMAN to "Ich bin heute sehr glücklich!",
                AppLanguage.ITALIAN to "Oggi sono molto felice!",
            ),
        ),
    )

    val vocabByKey: Map<String, VocabItem> = vocabList.associateBy { it.key }

    val lessons: List<LessonUnit> = listOf(
        // A1 Beginner
        LessonUnit("a1_food_vocab", "Fruits & Drinks", "Everyday kitchen words", CefrLevel.A1, SkillType.VOCAB, 50, listOf("apple", "water", "bread", "milk")),
        LessonUnit("a1_animals_vocab", "Friendly Animals", "Pets and creatures", CefrLevel.A1, SkillType.VOCAB, 50, listOf("cat", "dog", "bird", "fish")),
        LessonUnit("a1_to_be_grammar", "Verb \"To Be\"", "Say who you are", CefrLevel.A1, SkillType.GRAMMAR, 60, listOf("friend", "happy", "school")),
        LessonUnit("a1_listen_nature", "Nature Sounds", "Listen & pick the word", CefrLevel.A1, SkillType.LISTENING, 55, listOf("sun", "moon", "star", "flower")),
        LessonUnit("a1_speak_greetings", "Speak Brightly", "Pronounce core words", CefrLevel.A1, SkillType.SPEAKING, 65, listOf("friend", "happy", "apple", "music")),
        // A2 Elementary
        LessonUnit("a2_home_vocab", "Around the House", "Home & school words", CefrLevel.A2, SkillType.VOCAB, 60, listOf("house", "book", "school", "clock")),
        LessonUnit("a2_read_park", "A Sunny Park", "Short reading story", CefrLevel.A2, SkillType.READING, 70, listOf("tree", "bird", "flower", "sun")),
        LessonUnit("a2_write_daily", "Spelling Builder", "Type what you hear", CefrLevel.A2, SkillType.WRITING, 70, listOf("book", "water", "bread", "clock")),
        // B1 Intermediate
        LessonUnit("b1_travel_vocab", "Travel Adventures", "Getting around town", CefrLevel.B1, SkillType.VOCAB, 75, listOf("plane", "car", "house", "clock")),
        LessonUnit("b1_grammar_present", "Present Actions", "Build full sentences", CefrLevel.B1, SkillType.GRAMMAR, 80, listOf("book", "music", "apple")),
        LessonUnit("b1_listen_travel", "Airport Listening", "Quick ear challenge", CefrLevel.B1, SkillType.LISTENING, 80, listOf("plane", "car", "rainbow", "clock")),
        // B2 Upper Intermediate
        LessonUnit("b2_read_stars", "Night Sky Tale", "Comprehension story", CefrLevel.B2, SkillType.READING, 90, listOf("moon", "star", "rainbow", "heart")),
        LessonUnit("b2_speak_feelings", "Express Feelings", "Clear intonation practice", CefrLevel.B2, SkillType.SPEAKING, 90, listOf("happy", "heart", "friend", "music")),
        // C1 Advanced
        LessonUnit("c1_write_fluency", "Precision Writing", "Write target phrases", CefrLevel.C1, SkillType.WRITING, 110, listOf("rainbow", "plane", "school", "flower")),
        LessonUnit("c1_grammar_complex", "Connectors & Flow", "Fluent sentence crafting", CefrLevel.C1, SkillType.GRAMMAR, 110, listOf("friend", "music", "heart")),
        // C2 Mastery
        LessonUnit("c2_master_challenge", "Mastery Showcase", "Complete polyglot review", CefrLevel.C2, SkillType.VOCAB, 150, listOf("rainbow", "music", "heart", "plane", "friend")),
    )

    fun grammarFor(level: CefrLevel, targetLang: AppLanguage): GrammarLessonContent {
        val sampleWord = vocabList.first { it.key == "happy" }.word(targetLang)
        val friendWord = vocabList.first { it.key == "friend" }.word(targetLang)
        return when (level) {
            CefrLevel.A1 -> GrammarLessonContent(
                ruleTitle = "Using \"To Be\" (Identity & Feelings)",
                formula = "Subject + Be + Adjective / Noun",
                explanation = "Every language connects who you are with how you feel. Practice linking pronouns with \"$sampleWord\" and \"$friendWord\"!",
                examples = listOf(
                    AppLanguage.ENGLISH to "I am happy. You are my friend.",
                    AppLanguage.FRENCH to "Je suis heureux. Tu es mon ami.",
                    AppLanguage.GERMAN to "Ich bin glücklich. Du bist mein Freund.",
                    AppLanguage.ITALIAN to "Sono felice. Sei il mio amico.",
                    AppLanguage.ARABIC to "أنا سعيد. أنت صديقي.",
                ),
                question = when (targetLang) {
                    AppLanguage.ENGLISH -> "Choose the right form: She ___ happy."
                    AppLanguage.FRENCH -> "Choisis: Je ___ heureux."
                    AppLanguage.GERMAN -> "Wähle richtig: Ich ___ glücklich."
                    AppLanguage.ITALIAN -> "Scegli: Io ___ felice."
                    AppLanguage.ARABIC -> "اختر الجملة الصحيحة:"
                },
                options = when (targetLang) {
                    AppLanguage.ENGLISH -> listOf("is", "are", "am", "be")
                    AppLanguage.FRENCH -> listOf("suis", "es", "est", "sont")
                    AppLanguage.GERMAN -> listOf("bin", "bist", "ist", "sind")
                    AppLanguage.ITALIAN -> listOf("sono", "sei", "è", "siamo")
                    AppLanguage.ARABIC -> listOf("أنا سعيد", "هم سعيد", "نحن سعيدة", "هو سعداء")
                },
                correctIndex = 0,
            )
            CefrLevel.B1 -> GrammarLessonContent(
                ruleTitle = "Present Action Sentences",
                formula = "Subject + Action Verb + Object",
                explanation = "Combine a person with an everyday action verb to describe habits and fun activities.",
                examples = listOf(
                    AppLanguage.ENGLISH to "We read books and listen to music.",
                    AppLanguage.FRENCH to "Nous lisons des livres et écoutons de la musique.",
                    AppLanguage.GERMAN to "Wir lesen Bücher und hören Musik.",
                    AppLanguage.ITALIAN to "Leggiamo libri e ascoltiamo musica.",
                    AppLanguage.ARABIC to "نحن نقرأ الكتب ونستمع إلى الموسيقى.",
                ),
                question = "Complete: They ___ a red apple every day.",
                options = listOf("eat", "eats", "eating", "ate"),
                correctIndex = 0,
            )
            else -> GrammarLessonContent(
                ruleTitle = "Joining Ideas Smoothly",
                formula = "Idea 1 + Connector (because / and / while) + Idea 2",
                explanation = "Advanced speakers connect short thoughts with linking words to sound natural and confident.",
                examples = listOf(
                    AppLanguage.ENGLISH to "I smile because I love learning languages.",
                    AppLanguage.FRENCH to "Je souris parce que j'aime apprendre.",
                    AppLanguage.GERMAN to "Ich lächle, weil ich gern lerne.",
                    AppLanguage.ITALIAN to "Sorrido perché amo imparare.",
                    AppLanguage.ARABIC to "أبتسم لأنني أحب تعلّم اللغات.",
                ),
                question = "Pick the connector showing a reason:",
                options = listOf("because", "blue", "under", "apple"),
                correctIndex = 0,
            )
        }
    }

    val stories: List<ReadingStory> = listOf(
        ReadingStory(
            id = "story_park",
            cefrLevel = CefrLevel.A2,
            title = mapOf(
                AppLanguage.ENGLISH to "The Sunny Park",
                AppLanguage.ARABIC to "الحديقة المشمسة",
                AppLanguage.FRENCH to "Le parc ensoleillé",
                AppLanguage.GERMAN to "Der sonnige Park",
                AppLanguage.ITALIAN to "Il parco soleggiato",
            ),
            sentences = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Today the sun is bright in the blue sky.",
                    "A little bird sings in the tall green tree.",
                    "Maya brings a red apple and cold water.",
                ),
                AppLanguage.ARABIC to listOf(
                    "اليوم الشمس ساطعة في السماء الزرقاء.",
                    "طائر صغير يغني فوق الشجرة الخضراء الطويلة.",
                    "تحضر مايا تفاحة حمراء وماءً بارداً.",
                ),
                AppLanguage.FRENCH to listOf(
                    "Aujourd'hui le soleil brille dans le ciel bleu.",
                    "Un petit oiseau chante dans le grand arbre vert.",
                    "Maya apporte une pomme rouge et de l'eau fraîche.",
                ),
                AppLanguage.GERMAN to listOf(
                    "Heute scheint die Sonne hell am blauen Himmel.",
                    "Ein kleiner Vogel singt im hohen grünen Baum.",
                    "Maya bringt einen roten Apfel und kaltes Wasser mit.",
                ),
                AppLanguage.ITALIAN to listOf(
                    "Oggi il sole splende nel cielo blu.",
                    "Un piccolo uccello canta sul grande albero verde.",
                    "Maya porta una mela rossa e acqua fresca.",
                ),
            ),
            question = mapOf(
                AppLanguage.ENGLISH to "What sings in the tall tree?",
                AppLanguage.ARABIC to "ما الذي يغني فوق الشجرة؟",
                AppLanguage.FRENCH to "Qui chante dans le grand arbre ?",
                AppLanguage.GERMAN to "Was singt im hohen Baum?",
                AppLanguage.ITALIAN to "Cosa canta sul grande albero?",
            ),
            options = mapOf(
                AppLanguage.ENGLISH to listOf("A little bird", "A yellow car", "A fish", "A clock"),
                AppLanguage.ARABIC to listOf("طائر صغير", "سيارة صفراء", "سمكة", "ساعة"),
                AppLanguage.FRENCH to listOf("Un petit oiseau", "Une voiture jaune", "Un poisson", "Une horloge"),
                AppLanguage.GERMAN to listOf("Ein kleiner Vogel", "Ein gelbes Auto", "Ein Fisch", "Eine Uhr"),
                AppLanguage.ITALIAN to listOf("Un piccolo uccello", "Una macchina gialla", "Un pesce", "Un orologio"),
            ),
            correctIndex = 0,
        ),
    )

    val sentencePuzzles: List<SentencePuzzle> = listOf(
        SentencePuzzle(
            id = "sent_1",
            cefrLevel = CefrLevel.A1,
            words = mapOf(
                AppLanguage.ENGLISH to listOf("I", "eat", "a", "red", "apple"),
                AppLanguage.ARABIC to listOf("أنا", "آكل", "تفاحة", "حمراء"),
                AppLanguage.FRENCH to listOf("Je", "mange", "une", "pomme", "rouge"),
                AppLanguage.GERMAN to listOf("Ich", "esse", "einen", "roten", "Apfel"),
                AppLanguage.ITALIAN to listOf("Io", "mangio", "una", "mela", "rossa"),
            ),
            meaning = mapOf(
                AppLanguage.ENGLISH to "I eat a red apple",
                AppLanguage.ARABIC to "أنا آكل تفاحة حمراء",
                AppLanguage.FRENCH to "Je mange une pomme rouge",
                AppLanguage.GERMAN to "Ich esse einen roten Apfel",
                AppLanguage.ITALIAN to "Io mangio una mela rossa",
            ),
        ),
        SentencePuzzle(
            id = "sent_2",
            cefrLevel = CefrLevel.A1,
            words = mapOf(
                AppLanguage.ENGLISH to listOf("The", "sun", "is", "very", "bright"),
                AppLanguage.ARABIC to listOf("الشمس", "ساطعة", "جداً", "اليوم"),
                AppLanguage.FRENCH to listOf("Le", "soleil", "brille", "très", "fort"),
                AppLanguage.GERMAN to listOf("Die", "Sonne", "scheint", "sehr", "hell"),
                AppLanguage.ITALIAN to listOf("Il", "sole", "splende", "molto", "forte"),
            ),
            meaning = mapOf(
                AppLanguage.ENGLISH to "The sun shines very brightly",
                AppLanguage.ARABIC to "الشمس ساطعة جداً اليوم",
                AppLanguage.FRENCH to "Le soleil brille très fort",
                AppLanguage.GERMAN to "Die Sonne scheint sehr hell",
                AppLanguage.ITALIAN to "Il sole splende molto forte",
            ),
        ),
        SentencePuzzle(
            id = "sent_3",
            cefrLevel = CefrLevel.A2,
            words = mapOf(
                AppLanguage.ENGLISH to listOf("You", "are", "my", "best", "friend"),
                AppLanguage.ARABIC to listOf("أنت", "أفضل", "صديق", "لي"),
                AppLanguage.FRENCH to listOf("Tu", "es", "mon", "meilleur", "ami"),
                AppLanguage.GERMAN to listOf("Du", "bist", "mein", "bester", "Freund"),
                AppLanguage.ITALIAN to listOf("Sei", "il", "mio", "migliore", "amico"),
            ),
            meaning = mapOf(
                AppLanguage.ENGLISH to "You are my best friend",
                AppLanguage.ARABIC to "أنت أفضل صديق لي",
                AppLanguage.FRENCH to "Tu es mon meilleur ami",
                AppLanguage.GERMAN to "Du bist mein bester Freund",
                AppLanguage.ITALIAN to "Sei il mio migliore amico",
            ),
        ),
    )

    val badges: List<BadgeDef> = listOf(
        BadgeDef("first_lesson", "First Lesson", "Complete 1 lesson", 100) { it.lessonsCompletedCount >= 1 },
        BadgeDef("vocab_master", "Vocab Master", "Save 5 words", 150) { it.wordsSavedCount >= 5 },
        BadgeDef("quiz_star", "Quiz Star", "Earn 100+ XP", 120) { it.xp >= 100 },
        BadgeDef("streak_7", "7 Days Streak", "Study 7 days in a row", 250) { it.streakDays >= 7 },
        BadgeDef("explorer", "Language Explorer", "Add 3+ languages", 200) { it.learningLanguages.size >= 3 },
        BadgeDef("perfect_score", "Perfect Score", "Score 100% on a lesson", 200) { it.perfectScoresCount >= 1 },
        BadgeDef("game_champ", "Game Champion", "Play 3 mini-games", 150) { it.gamesPlayedCount >= 3 },
        BadgeDef("ai_friend", "AI Owl Friend", "Send 3 messages to Oli", 120) { it.aiMessagesCount >= 3 },
        BadgeDef("scholar", "Rising Scholar", "Complete 5 lessons", 300) { it.lessonsCompletedCount >= 5 },
        BadgeDef("polyglot_hero", "Polyglot Hero", "Reach 1000+ XP", 500) { it.xp >= 1000 },
    )

    val dailyChallenges: List<DailyChallengeDef> = listOf(
        DailyChallengeDef("ch_lesson", "Complete 1 Lesson", "Earn +40 bonus XP", 40, { it.lessonsCompletedCount.toInt().coerceAtMost(1) }, 1),
        DailyChallengeDef("ch_game", "Play 1 Mini-Game", "Have fun & earn +30 XP", 30, { it.gamesPlayedCount.toInt().coerceAtMost(1) }, 1),
        DailyChallengeDef("ch_words", "Save 2 New Words", "Grow your library (+35 XP)", 35, { it.wordsSavedCount.toInt().coerceAtMost(2) }, 2),
        DailyChallengeDef("ch_ai", "Chat with Oli AI", "Send 1 message (+25 XP)", 25, { it.aiMessagesCount.toInt().coerceAtMost(1) }, 1),
    )

    fun cefrForXp(xp: Long): CefrLevel = when {
        xp >= CefrLevel.C2.xpThreshold -> CefrLevel.C2
        xp >= CefrLevel.C1.xpThreshold -> CefrLevel.C1
        xp >= CefrLevel.B2.xpThreshold -> CefrLevel.B2
        xp >= CefrLevel.B1.xpThreshold -> CefrLevel.B1
        xp >= CefrLevel.A2.xpThreshold -> CefrLevel.A2
        else -> CefrLevel.A1
    }

    fun sanitizeWordId(raw: String): String =
        raw.lowercase().replace(Regex("[^a-z0-9_\\-]"), "_").take(64).ifBlank { "word_${System.currentTimeMillis()}" }
}
