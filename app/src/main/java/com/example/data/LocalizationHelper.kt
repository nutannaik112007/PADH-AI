package com.example.data

import com.example.model.AppLanguage

data class LocalizedStrings(
    val greetingMorning: String,
    val navHome: String,
    val navExams: String,
    val navBooks: String,
    val navTests: String,
    val navAiTutor: String,
    val todaysSmartPlan: String,
    val continueLearning: String,
    val dailyTarget: String,
    val currentAffairsTitle: String,
    val nationalLabel: String,
    val odishaLabel: String,
    val askPadhAi: String,
    val smartOverlapTitle: String,
    val startTimer: String,
    val pauseTimer: String
)

object LocalizationHelper {
    fun get(lang: AppLanguage): LocalizedStrings = when (lang) {
        AppLanguage.EN -> LocalizedStrings(
            greetingMorning = "Good Morning",
            navHome = "Home",
            navExams = "Exams",
            navBooks = "Books",
            navTests = "Tests",
            navAiTutor = "AI Tutor",
            todaysSmartPlan = "Today's Smart Plan",
            continueLearning = "Continue Learning",
            dailyTarget = "Daily Target Progress",
            currentAffairsTitle = "Today's Current Affairs (5 National + 5 Odisha)",
            nationalLabel = "National",
            odishaLabel = "Odisha Special",
            askPadhAi = "Ask PadhAI",
            smartOverlapTitle = "Smart Mode: 80% Syllabus Common (UPSC + OPSC)",
            startTimer = "Start Timer",
            pauseTimer = "Pause"
        )
        AppLanguage.HI -> LocalizedStrings(
            greetingMorning = "सुप्रभात",
            navHome = "होम",
            navExams = "परीक्षाएँ",
            navBooks = "एनसीईआरटी",
            navTests = "टेस्ट",
            navAiTutor = "एआई गुरु",
            todaysSmartPlan = "आज की स्मार्ट योजना",
            continueLearning = "पढ़ाई जारी रखें",
            dailyTarget = "दैनिक लक्ष्य प्रगति",
            currentAffairsTitle = "आज का करंट अफेयर्स (5 राष्ट्रीय + 5 ओडिशा)",
            nationalLabel = "राष्ट्रीय",
            odishaLabel = "ओडिशा विशेष",
            askPadhAi = "PadhAI से पूछें",
            smartOverlapTitle = "स्मार्ट मोड: 80% सिलेबस कॉमन (UPSC + OPSC)",
            startTimer = "टाइमर शुरू",
            pauseTimer = "रोकें"
        )
        AppLanguage.OR -> LocalizedStrings(
            greetingMorning = "ସୁପ୍ରଭାତ",
            navHome = "ହୋମ୍",
            navExams = "ପରୀକ୍ଷା",
            navBooks = "ବହି",
            navTests = "ଟେଷ୍ଟ",
            navAiTutor = "AI ଗୁରୁ",
            todaysSmartPlan = "ଆଜିର ସ୍ମାର୍ଟ ପ୍ଲାନ୍",
            continueLearning = "ପଢ଼ା ଜାରି ରଖନ୍ତୁ",
            dailyTarget = "ଦୈନିକ ଲକ୍ଷ୍ୟ ପ୍ରଗତି",
            currentAffairsTitle = "ଆଜିର କରେଣ୍ଟ ଆଫେୟାର୍ସ (5 ଜାତୀୟ + 5 ଓଡ଼ିଶା)",
            nationalLabel = "ଜାତୀୟ",
            odishaLabel = "ଓଡ଼ିଶା ସ୍ପେଶାଲ୍",
            askPadhAi = "PadhAI କୁ ପଚାରନ୍ତୁ",
            smartOverlapTitle = "ସ୍ମାର୍ଟ ମୋଡ୍: 80% ସିଲାବସ୍ ସମାନ (UPSC + OPSC)",
            startTimer = "ଟାଇମର୍ ଆରମ୍ଭ",
            pauseTimer = "ବିରତି"
        )
        AppLanguage.HINGLISH -> LocalizedStrings(
            greetingMorning = "Good Morning Boss",
            navHome = "Home",
            navExams = "Exams",
            navBooks = "Books",
            navTests = "Tests",
            navAiTutor = "AI Tutor",
            todaysSmartPlan = "Aaj Ka Smart Plan",
            continueLearning = "Padhai Continue Karein",
            dailyTarget = "Daily Target Progress",
            currentAffairsTitle = "Aaj Ki Current Affairs (5 National + 5 Odisha)",
            nationalLabel = "National",
            odishaLabel = "Odisha Special",
            askPadhAi = "PadhAI Se Poochein",
            smartOverlapTitle = "Smart Mode: 80% Syllabus Common (UPSC + OPSC)",
            startTimer = "Timer Start",
            pauseTimer = "Pause"
        )
    }
}
