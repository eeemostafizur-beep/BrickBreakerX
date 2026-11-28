package com.mostafiz.brickbreakerx.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.mostafiz.brickbreakerx.model.Difficulty
import com.mostafiz.brickbreakerx.model.GameMode

data class AppStrings(
    val appTitle: String,
    val appTagline: String,
    val play: String,
    val newGame: String,
    val continueLevel: (Int) -> String,
    val levels: String,
    val modes: String,
    val scores: String,
    val settings: String,
    val about: String,
    val bestScore: (Int) -> String,
    val back: String,
    val timeLabel: (Int) -> String,
    val levelHud: (Int, String) -> String,
    val scoreHud: (Int) -> String,
    val tapToLaunch: String,
    val shield: String,
    val paused: String,
    val resume: String,
    val restartLevel: String,
    val mainMenu: String,
    val levelComplete: String,
    val nextLevel: (Int) -> String,
    val replay: String,
    val gameOver: String,
    val finalScore: (Int) -> String,
    val highestScore: (Int) -> String,
    val retry: String,
    val selectLevelTitle: String,
    val worldHeader: (Int, String) -> String,
    val locked: String,
    val gameModesTitle: String,
    val modeTitle: (GameMode) -> String,
    val modeSubtitle: (GameMode) -> String,
    val settingsTitle: String,
    val musicVolume: (Int) -> String,
    val sfxVolume: (Int) -> String,
    val vibrationFeedback: String,
    val tiltControl: String,
    val paddleSensitivity: (String) -> String,
    val difficultyLabel: String,
    val difficultyName: (Difficulty) -> String,
    val languageLabel: String,
    val highScoresTitle: String,
    val modeRecords: String,
    val careerStats: String,
    val levelsUnlocked: String,
    val totalGamesPlayed: String,
    val bricksDestroyed: String,
    val powerUpsCollected: String,
    val achievementsTitle: String,
    val unlockedTag: String,
    val lockedTag: String,
    val achievementDesc: (String) -> String,
    val aboutTitle: String,
    val aboutVersion: String,
    val aboutBody1: String,
    val aboutBody2: String
)

val EnglishStrings = AppStrings(
    appTitle = "BRICK BREAKER X",
    appTagline = "100 Levels • 4 Arcade Modes • Offline",
    play = "PLAY",
    newGame = "NEW GAME",
    continueLevel = { "CONTINUE (LEVEL $it)" },
    levels = "LEVELS",
    modes = "MODES",
    scores = "SCORES",
    settings = "SETTINGS",
    about = "About",
    bestScore = { "Best Score: $it" },
    back = "Back",
    timeLabel = { "TIME: ${it}s" },
    levelHud = { lvl, world -> "LVL $lvl • $world" },
    scoreHud = { "SCORE $it" },
    tapToLaunch = "TAP TO LAUNCH • DRAG TO MOVE",
    shield = "SHIELD",
    paused = "PAUSED",
    resume = "RESUME",
    restartLevel = "RESTART LEVEL",
    mainMenu = "MAIN MENU",
    levelComplete = "LEVEL COMPLETE!",
    nextLevel = { "NEXT LEVEL ($it)" },
    replay = "REPLAY",
    gameOver = "GAME OVER",
    finalScore = { "Final Score: $it" },
    highestScore = { "Best Score: $it" },
    retry = "RETRY",
    selectLevelTitle = "Select Level (1–100)",
    worldHeader = { num, name -> "World $num: $name" },
    locked = "Locked",
    gameModesTitle = "Game Modes",
    modeTitle = { it.title },
    modeSubtitle = { it.subtitle },
    settingsTitle = "Settings",
    musicVolume = { "Music Volume: $it%" },
    sfxVolume = { "Sound Effects: $it%" },
    vibrationFeedback = "Vibration Feedback",
    tiltControl = "Tilt Control (Accelerometer)",
    paddleSensitivity = { "Paddle Sensitivity: ${it}x" },
    difficultyLabel = "Difficulty",
    difficultyName = { it.label },
    languageLabel = "Language",
    highScoresTitle = "High Scores & Stats",
    modeRecords = "Mode Records",
    careerStats = "Career Statistics",
    levelsUnlocked = "Levels Unlocked",
    totalGamesPlayed = "Total Games Played",
    bricksDestroyed = "Bricks Destroyed",
    powerUpsCollected = "Power-Ups Collected",
    achievementsTitle = "Achievements",
    unlockedTag = "[UNLOCKED] ",
    lockedTag = "[LOCKED] ",
    achievementDesc = { id ->
        when (id) {
            "FIRST_CLEAR" -> "First Victory — Complete Level 1"
            "BRICK_SMASHER_500" -> "Brick Smasher — Destroy 500 bricks"
            "BRICK_MASTER_2500" -> "Brick Master — Destroy 2,500 bricks"
            "POWER_COLLECTOR" -> "Power Collector — Collect 25 power-ups"
            "WORLD_CONQUEROR" -> "World Conqueror — Unlock World 2 (Level 11)"
            "HIGH_ROLLER" -> "High Roller — Score 10,000+ in one game"
            "PERFECTIONIST" -> "Perfectionist — Earn 3 stars on any level"
            else -> id
        }
    },
    aboutTitle = "About",
    aboutVersion = "Version 1.0.0 • Package: com.mostafiz.brickbreakerx",
    aboutBody1 = "An original, offline-first arcade brick breaker built with Kotlin, Jetpack Compose, and a custom 60 FPS Android Canvas physics engine.",
    aboutBody2 = "Features 100 unique levels across 10 worlds, 8 brick types, 9 power-ups, 4 game modes, and synthesized procedural audio."
)

val BengaliStrings = AppStrings(
    appTitle = "ব্রিক ব্রেকার এক্স",
    appTagline = "১০০ লেভেল • ৪ আর্কেড মোড • অফলাইন",
    play = "খেলুন",
    newGame = "নতুন গেম",
    continueLevel = { "চালিয়ে যান (লেভেল $it)" },
    levels = "লেভেলসমূহ",
    modes = "গেম মোড",
    scores = "স্কোর",
    settings = "সেটিংস",
    about = "গেম সম্পর্কে",
    bestScore = { "সর্বোচ্চ স্কোর: $it" },
    back = "ফিরে যান",
    timeLabel = { "সময়: $it সে." },
    levelHud = { lvl, world -> "লেভেল $lvl • $world" },
    scoreHud = { "স্কোর $it" },
    tapToLaunch = "ট্যাপ করে বল ছাড়ুন • টেনে প্যাডেল সরান",
    shield = "শিল্ড",
    paused = "বিরতি",
    resume = "পুনরায় শুরু",
    restartLevel = "লেভেল রিস্টার্ট",
    mainMenu = "মেইন মেনু",
    levelComplete = "লেভেল সম্পন্ন!",
    nextLevel = { "পরবর্তী লেভেল ($it)" },
    replay = "আবার খেলুন",
    gameOver = "গেম ওভার",
    finalScore = { "চূড়ান্ত স্কোর: $it" },
    highestScore = { "সর্বোচ্চ স্কোর: $it" },
    retry = "আবার চেষ্টা করুন",
    selectLevelTitle = "লেভেল নির্বাচন (১–১০০)",
    worldHeader = { num, name -> "ওয়ার্ল্ড $num: $name" },
    locked = "লক করা",
    gameModesTitle = "গেম মোডসমূহ",
    modeTitle = { mode ->
        when (mode) {
            GameMode.CLASSIC -> "ক্লাসিক মোড"
            GameMode.TIME_ATTACK -> "টাইম অ্যাটাক"
            GameMode.ENDLESS -> "এন্ডলেস মোড"
            GameMode.CHALLENGE -> "চ্যালেঞ্জ মোড"
        }
    },
    modeSubtitle = { mode ->
        when (mode) {
            GameMode.CLASSIC -> "১০টি ওয়ার্ল্ড জুড়ে ১০০টি লেভেল সম্পন্ন করুন"
            GameMode.TIME_ATTACK -> "২ মিনিটে যত বেশি সম্ভব ইট ভাঙুন"
            GameMode.ENDLESS -> "ক্রমবর্ধমান গতির সাথে অসীম ওয়েভ মোকাবিলা করুন"
            GameMode.CHALLENGE -> "লেজার, মেটাল ও বিশেষ বাধাসহ কঠিন পর্যায়"
        }
    },
    settingsTitle = "সেটিংস",
    musicVolume = { "মিউজিক ভলিউম: $it%" },
    sfxVolume = { "সাউন্ড এফেক্ট: $it%" },
    vibrationFeedback = "ভাইব্রেশন",
    tiltControl = "টিল্ট কন্ট্রোল (ফোন কাত করে খেলা)",
    paddleSensitivity = { "প্যাডেল সেন্সিটিভিটি: ${it}x" },
    difficultyLabel = "কঠিনতা",
    difficultyName = { diff ->
        when (diff) {
            Difficulty.EASY -> "সহজ"
            Difficulty.NORMAL -> "সাধারণ"
            Difficulty.HARD -> "কঠিন"
        }
    },
    languageLabel = "ভাষা (Language)",
    highScoresTitle = "সর্বোচ্চ স্কোর ও পরিসংখ্যান",
    modeRecords = "মোড অনুযায়ী রেকর্ড",
    careerStats = "মোট পরিসংখ্যান",
    levelsUnlocked = "আনলক করা লেভেল",
    totalGamesPlayed = "মোট খেলা হয়েছে",
    bricksDestroyed = "ভাঙা ইটের সংখ্যা",
    powerUpsCollected = "সংগৃহীত পাওয়ার-আপ",
    achievementsTitle = "অর্জনসমূহ",
    unlockedTag = "[অর্জিত] ",
    lockedTag = "[বাকি] ",
    achievementDesc = { id ->
        when (id) {
            "FIRST_CLEAR" -> "প্রথম জয় — লেভেল ১ সম্পন্ন করুন"
            "BRICK_SMASHER_500" -> "ব্রিক স্ম্যাশার — ৫০০টি ইট ভাঙুন"
            "BRICK_MASTER_2500" -> "ব্রিক মাস্টার — ২,৫০০টি ইট ভাঙুন"
            "POWER_COLLECTOR" -> "পাওয়ার কালেক্টর — ২৫টি পাওয়ার-আপ সংগ্রহ করুন"
            "WORLD_CONQUEROR" -> "ওয়ার্ল্ড বিজয়ী — ওয়ার্ল্ড ২ (লেভেল ১১) আনলক করুন"
            "HIGH_ROLLER" -> "হাই রোলার — এক গেমে ১০,০০০+ স্কোর করুন"
            "PERFECTIONIST" -> "পারফেকশনিস্ট — যেকোনো লেভেলে ৩ স্টার অর্জন করুন"
            else -> id
        }
    },
    aboutTitle = "গেম সম্পর্কে",
    aboutVersion = "ভার্সন 1.0.0 • প্যাকেজ: com.mostafiz.brickbreakerx",
    aboutBody1 = "Kotlin, Jetpack Compose এবং কাস্টম 60 FPS Android Canvas ফিজিক্স ইঞ্জিন দিয়ে তৈরি একটি সম্পূর্ণ অফলাইন আর্কেড ব্রিক ব্রেকার গেম।",
    aboutBody2 = "এতে রয়েছে ১০টি ওয়ার্ল্ডে ১০০টি ভিন্ন লেভেল, ৮ ধরনের ইট, ৯টি পাওয়ার-আপ, ৪টি গেম মোড এবং অরিজিনাল সিন্থেসাইজড সাউন্ড।"
)

val LocalStrings = staticCompositionLocalOf { EnglishStrings }

fun stringsFor(languageCode: String): AppStrings =
    if (languageCode == "BN") BengaliStrings else EnglishStrings
