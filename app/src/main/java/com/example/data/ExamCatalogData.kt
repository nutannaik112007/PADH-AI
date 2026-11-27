package com.example.data

import com.example.model.ExamCategory
import com.example.model.ExamDefinition
import com.example.model.ExamNotePack
import com.example.model.ExamTopic
import com.example.model.OdishaSpecialTopic

object ExamCatalogData {

    private val sharedUpscOpscTopics = listOf(
        ExamTopic("shared_polity_const", "Prelims & Mains", "GS-2 Polity", "Indian Constitution: Historical Underpinnings, Preamble & Fundamental Rights", true),
        ExamTopic("shared_polity_parl", "Prelims & Mains", "GS-2 Polity", "Parliament, State Legislatures, Federalism & Panchayati Raj (73rd/74th)", true),
        ExamTopic("shared_hist_modern", "Prelims & Mains", "GS-1 History", "Modern Indian History: 1857 Revolt, Freedom Struggle & Gandhian Era", true),
        ExamTopic("shared_hist_culture", "Prelims & Mains", "GS-1 Art & Culture", "Indian Heritage, Temple Architecture (Nagara, Vesara, Kalinga)", true),
        ExamTopic("shared_geo_indian", "Prelims & Mains", "GS-1 Geography", "Indian Physical Geography, Monsoon, Drainage Systems & Mineral Belts", true),
        ExamTopic("shared_econ_growth", "Prelims & Mains", "GS-3 Economy", "Inclusive Growth, Union Budget, RBI Monetary Policy & Fiscal Deficit", true),
        ExamTopic("shared_env_bio", "Prelims & Mains", "GS-3 Environment", "Biodiversity Conservation, Climate Change, EIA & Ramsar Wetlands", true),
        ExamTopic("shared_sci_tech", "Prelims & Mains", "GS-3 Sci & Tech", "ISRO Space Missions, Biotechnology, AI & Defence Indigenization", true)
    )

    private fun buildDefaultTopics(examId: String, extraTopics: List<ExamTopic>): List<ExamTopic> {
        val shared = sharedUpscOpscTopics.map { it.copy(id = "${examId}_${it.id}") }
        return shared + extraTopics
    }

    private fun defaultNotePack(title: String, en: String, hi: String, or: String, tip: String): ExamNotePack =
        ExamNotePack(
            title = title,
            shortNoteFlowchart = listOf(
                "1. Core Concept & Constitutional/Statutory Basis",
                "2. Historical Evolution & Key Committees",
                "3. Current Affairs Linkage (PIB + The Hindu + Sambad)",
                "4. Mains Answer Matrix: Intro -> Body (3D) -> Way Forward"
            ),
            keyTableRows = listOf(
                "Focus Area" to "High-Yield Prelims + Mains Overlap",
                "PYQ Weightage" to "14–18% Direct & Applied Questions",
                "Revision Cycle" to "Day 1 -> Day 3 -> Day 7 -> Day 21 (SM-2)",
                "Topper Source" to "NCERT + Standard Ref + Daily Newspaper"
            ),
            detailedEnglish = en,
            detailedHindi = hi,
            detailedOdia = or,
            topperTip = tip
        )

    val allExams: List<ExamDefinition> = listOf(
        ExamDefinition(
            id = "UPSC_CSE",
            name = "UPSC Civil Services (IAS/IPS/IFS)",
            shortName = "UPSC CSE",
            category = ExamCategory.NATIONAL,
            tagline = "Prelims + Mains (9 Papers) + Personality Test",
            cutOffHistory = listOf("2025 (Est)" to "88.5", "2024" to "87.98", "2023" to "75.41", "2022" to "88.22", "2021" to "87.54"),
            examDate = "24 May 2026 (Prelims)",
            admitCardDate = "02 May 2026",
            resultDate = "18 Jun 2026 (Prelims)",
            topics = buildDefaultTopics(
                "UPSC_CSE",
                listOf(
                    ExamTopic("UPSC_CSE_csat", "Prelims", "CSAT Paper-II", "Comprehension, Logical Reasoning & Quantitative Aptitude (33% Qualifying)", false),
                    ExamTopic("UPSC_CSE_ethics", "Mains", "GS-4 Ethics", "Ethics, Integrity, Aptitude, Emotional Intelligence & Case Studies", false),
                    ExamTopic("UPSC_CSE_essay", "Mains", "Essay Paper", "Philosophical & Socio-Economic Essay Frameworks (250 Marks)", false),
                    ExamTopic("UPSC_CSE_daf", "Interview", "Personality Test", "DAF-II Analysis, Current Issues & Administrative Situational Ethics", false)
                )
            ),
            notePack = defaultNotePack(
                "Constitutional Morality & Federalism",
                "Constitutional morality means adherence to the core principles of constitutional democracy—rule of law, liberty, equality, and judicial review—over majoritarian impulses. In S.R. Bommai (1994), the Supreme Court held federalism is part of the Basic Structure.",
                "संवैधानिक नैतिकता का अर्थ बहुमत की भावनाओं से ऊपर उठकर संविधान के मूल सिद्धांतों—विधि का शासन, स्वतंत्रता, समानता और न्यायिक समीक्षा—का पालन करना है। एस.आर. बोम्मई (1994) मामले में सुप्रीम कोर्ट ने संघवाद को मूल ढांचे का हिस्सा माना।",
                "ସାମ୍ବିଧାନିକ ନୈତିକତାର ଅର୍ଥ ହେଉଛି ସମ୍ବିଧାନର ମୂଳ ନୀତି—ଆଇନର ଶାସନ, ସ୍ୱାଧୀନତା, ସମାନତା ଏବଂ ନ୍ୟାୟିକ ସମୀକ୍ଷା—କୁ ସର୍ବୋଚ୍ଚ ପ୍ରାଧାନ୍ୟ ଦେବା। ଏସ୍.ଆର୍. ବୋମ୍ମାଇ (୧୯୯୪) ମାମଲାରେ ସୁପ୍ରିମକୋର୍ଟ ସଂଘୀୟ ବ୍ୟବସ୍ଥାକୁ ମୂଳ ଢାଞ୍ଚାର ଅଂଶ ଭାବେ ଘୋଷଣା କରିଥିଲେ।",
                "Always cite 1 Supreme Court judgment + 1 Constitutional Article in GS-2 answers for +1.5 extra marks."
            )
        ),
        ExamDefinition(
            id = "OPSC_OAS",
            name = "OPSC Civil Services (OAS/OFS/OPS)",
            shortName = "OPSC OAS",
            category = ExamCategory.ODISHA,
            tagline = "Odisha Administrative Service • 80% Common with UPSC",
            cutOffHistory = listOf("2024" to "96.5", "2023" to "92.0", "2022" to "89.75", "2021" to "84.2", "2020" to "87.5"),
            examDate = "12 Jul 2026 (Prelims)",
            admitCardDate = "28 Jun 2026",
            resultDate = "20 Aug 2026",
            topics = buildDefaultTopics(
                "OPSC_OAS",
                listOf(
                    ExamTopic("OPSC_OAS_hist", "Prelims & Mains", "Odisha Special", "Kalinga War, Kharavela, Ganga & Gajapati Dynasties, Paika Rebellion (1817)", false),
                    ExamTopic("OPSC_OAS_geo", "Prelims & Mains", "Odisha Special", "30 Districts of Odisha, Mahanadi-Brahmani-Baitarani Basins, Chilika & Minerals", false),
                    ExamTopic("OPSC_OAS_odia", "Mains", "Odia Compulsory", "Odia Grammar (Sandhi, Samasa, Karaka), Pratisabda & Essay Writing", false),
                    ExamTopic("OPSC_OAS_interview", "Interview", "OPSC Board", "Odisha State Schemes, Tribal Welfare & District Administration Scenarios", false)
                )
            ),
            notePack = defaultNotePack(
                "Kalinga Architecture & Ganga Dynasty",
                "Odisha temple architecture (Kalinga style) comprises Rekha Deula (sanctum), Pidha Deula (Jagamohana), and Khakhara Deula. Major Ganga monuments include Jagannath Temple Puri (Anantavarman Chodaganga) and Konark Sun Temple (Narasimhadeva I).",
                "ओडिशा की कलिंग मंदिर स्थापत्य शैली में रेखा देउल, पिढा देउल और खाखरा देउल शामिल हैं। गंग वंश के प्रमुख स्मारकों में पुरी का जगन्नाथ मंदिर और कोणार्क का सूर्य मंदिर शामिल हैं।",
                "ଓଡ଼ିଶାର କଳିଙ୍ଗ ମନ୍ଦିର ସ୍ଥାପତ୍ୟ ଶୈଳୀରେ ରେଖ ଦେଉଳ, ପିଢ଼ ଦେଉଳ ଏବଂ ଖାଖରା ଦେଉଳ ଅନ୍ତର୍ଭୁକ୍ତ। ଗଙ୍ଗ ବଂଶର ପ୍ରମୁଖ କୀର୍ତ୍ତି ମଧ୍ୟରେ ପୁରୀ ଜଗନ୍ନାଥ ମନ୍ଦିର (ଅନନ୍ତବର୍ମନ ଚୋଡ଼ଗଙ୍ଗ ଦେବ) ଏବଂ କୋଣାର୍କ ସୂର୍ଯ୍ୟ ମନ୍ଦିର (ନରସିଂହ ଦେବ ପ୍ରଥମ) ଅନ୍ୟତମ।",
                "In OPSC Mains, draw a quick labelled sketch of Rekha & Pidha Deula—examiners reward visual clarity!"
            )
        ),
        ExamDefinition(
            id = "OPSC_ASO",
            name = "OPSC Assistant Section Officer (ASO)",
            shortName = "OPSC ASO",
            category = ExamCategory.ODISHA,
            tagline = "Odisha Secretariat Service • GS + Reasoning + Math + English/Odia",
            cutOffHistory = listOf("2024" to "268/400", "2022" to "254/400", "2019" to "241/400", "2018" to "232/400", "2015" to "218/400"),
            examDate = "09 Aug 2026",
            admitCardDate = "25 Jul 2026",
            resultDate = "15 Sep 2026",
            topics = listOf(
                ExamTopic("OPSC_ASO_gs", "Written", "Paper-I GS", "Current National & Odisha Events, History, Geography & Indian Polity", false),
                ExamTopic("OPSC_ASO_math", "Written", "Paper-II Math", "Arithmetic, Algebra, Mensuration, DI & Logical Reasoning", false),
                ExamTopic("OPSC_ASO_eng_odia", "Written", "Paper-III Lang", "English & Odia Grammar, Precis, Comprehension & Translation", false),
                ExamTopic("OPSC_ASO_skill", "Skill Test", "Computer", "MS Windows, Word, Excel, PowerPoint Practical Verification", false)
            ),
            notePack = defaultNotePack(
                "Odisha Secretariat Administrative Structure",
                "The Odisha Secretariat at Lok Seva Bhawan, Bhubaneswar functions under the Rules of Business framed under Article 166 of the Constitution. ASOs assist Section Officers in noting, drafting, and policy execution.",
                "भुवनेश्वर स्थित लोक सेवा भवन में ओडिशा सचिवालय संविधान के अनुच्छेद 166 के तहत कार्य करता है।",
                "ଭୁବନେଶ୍ୱରସ୍ଥିତ ଲୋକସେବା ଭବନରେ ଓଡ଼ିଶା ସଚିବାଳୟ ସମ୍ବିଧାନର ଧାରା ୧୬୬ ଅନୁଯାୟୀ କାର୍ଯ୍ୟ କରେ।",
                "High scoring differentiator in OPSC ASO is Paper-III Odia + English precision."
            )
        ),
        ExamDefinition("OSSC_CGL", "OSSC Combined Graduate Level (CGL/CHSL)", "OSSC CGL", ExamCategory.ODISHA, "Prelims + Mains + Computer Skill", listOf("2024" to "112.5", "2023" to "108.0", "2022" to "104.25"), "18 Oct 2026", "04 Oct 2026", "25 Nov 2026",
            listOf(
                ExamTopic("OSSC_CGL_arith", "Prelims", "Arithmetic", "Percentage, Ratio, Profit-Loss, SI/CI & Time-Work", false),
                ExamTopic("OSSC_CGL_di", "Prelims", "Data Interp.", "Charts, Graphs, Tables & Quantitative Reasoning", false),
                ExamTopic("OSSC_CGL_odisha", "Mains", "Odisha GK", "Odisha Districts, Economy, Schemes & Computer Awareness", false)
            ),
            defaultNotePack("OSSC Arithmetic & DI Mastery", "Focus on fraction-to-percentage tables (1/2 to 1/20) and approximation to solve 30 DI questions under 22 minutes.", "प्रतिशत से भिन्न तालिका याद रखें।", "ଶତକଡ଼ା ଓ ଭଗ୍ନାଂଶ ସାରଣୀ ମନେରଖିଲେ DI ଶୀଘ୍ର ସମାଧାନ ହେବ।", "Never use long division in DI—use 10% and 1% base splitting.")
        ),
        ExamDefinition("OSSSC_RI", "OSSSC RI / ARI / Amin / Forest Guard", "OSSSC RI/Amin", ExamCategory.ODISHA, "District Cadre Revenue & Forest Services", listOf("2024" to "138/180", "2023" to "131/180", "2021" to "124/180"), "06 Sep 2026", "22 Aug 2026", "14 Oct 2026",
            listOf(
                ExamTopic("OSSSC_RI_rev", "Written", "Odisha Revenue", "Land Measurement, Odisha Tenancy Terminology & Panchayat Governance", false),
                ExamTopic("OSSSC_RI_odia", "Written", "Odia Lang", "Banaana Suddhi, Rudhi Prayoga, Samasa & Sandhi", false),
                ExamTopic("OSSSC_RI_gk", "Written", "General Studies", "Odisha Forests, Similipal, Bhitarkanika, Rivers & National Parks", false)
            ),
            defaultNotePack("Odisha Forest & Wildlife Reserves", "Odisha hosts Similipal Biosphere Reserve (Mayurbhanj), Bhitarkanika Mangrove National Park (Kendrapara), Satkosia Tiger Reserve, and Chilika Bird Sanctuary (Nalabana).", "ओडिशा में सिमलीपाल, भितरकनिका और चिलिका प्रमुख संरक्षित क्षेत्र हैं।", "ଓଡ଼ିଶାରେ ଶିମିଳିପାଳ ଜୈବମଣ୍ଡଳ (ମୟୂରଭଞ୍ଜ), ଭିତରକନିକା ଜାତୀୟ ଉଦ୍ୟାନ (କେନ୍ଦ୍ରାପଡ଼ା) ଏବଂ ଚିଲିକା ପ୍ରମୁଖ।", "Memorize all 30 district headquarters and major river tributaries for OSSSC GK.")
        ),
        ExamDefinition("ODISHA_POLICE_SI", "Odisha Police SI / Constable", "Odisha Police", ExamCategory.ODISHA, "OPRB Written + PET/PST", listOf("2024" to "196/300", "2023" to "188/300", "2021" to "179/300"), "20 Sep 2026", "05 Sep 2026", "30 Oct 2026",
            listOf(
                ExamTopic("OPOL_eng_odia", "Paper-I", "Language", "General English & Odia Language Comprehension & Grammar", false),
                ExamTopic("OPOL_gs", "Paper-II", "GS & Aptitude", "Indian Polity, BNS/BNSS Basics, Odisha GK & Reasoning", false)
            ),
            defaultNotePack("Bharatiya Nyaya Sanhita & Polity Basics", "Focus on Fundamental Rights (Articles 12–35), Writs under Article 32 & 226, and Police Accountability.", "मौलिक अधिकार और अनुच्छेद 32 महत्वपूर्ण हैं।", "ମୌଳିକ ଅଧିକାର (ଧାରା ୧୨-୩୫) ଏବଂ ଧାରା ୩୨ ଅତ୍ୟନ୍ତ ଗୁରୁତ୍ୱପୂର୍ଣ୍ଣ।", "Practice 50 reasoning puzzles weekly to guarantee Paper-II accuracy.")
        ),
        ExamDefinition("OPSSB", "OPSSB Odisha Police Staff Selection", "OPSSB", ExamCategory.ODISHA, "Ministerial & Specialized Police Cadres", listOf("2024" to "142/200"), "15 Nov 2026", "01 Nov 2026", "20 Dec 2026",
            listOf(ExamTopic("OPSSB_gs", "Written", "GS & Computer", "Odisha GK, Polity, English Grammar & Computer Fundamentals", false)),
            defaultNotePack("OPSSB Ministerial Prep", "Combine OSSC Computer Skill concepts with Odia-English translation.", "कंप्यूटर और ओडिया व्याकरण पर ध्यान दें।", "କମ୍ପ୍ୟୁଟର ଜ୍ଞାନ ଏବଂ ଓଡ଼ିଆ-ଇଂରାଜୀ ଅନୁବାଦ ଉପରେ ଧ୍ୟାନ ଦିଅନ୍ତୁ।", "Revise shortcut keys & MS Excel formulas.")
        ),
        ExamDefinition("OTET", "OTET (Odisha Teacher Eligibility Test)", "OTET", ExamCategory.ODISHA, "BSE Odisha Paper-I & Paper-II", listOf("2024" to "90/150 (UR)", "2023" to "90/150"), "28 Aug 2026", "14 Aug 2026", "30 Sep 2026",
            listOf(ExamTopic("OTET_cdp", "Written", "Child Dev & Pedagogy", "Piaget, Vygotsky, NCF 2005, NEP 2020 & Inclusive Education", false)),
            defaultNotePack("Child Development & Pedagogy", "Piaget's 4 Cognitive Stages, Vygotsky's ZPD, and NEP 2020 5+3+3+4 curricular framework.", "पियाजे, वाइगोत्सकी और NEP 2020।", "ପିଆଜେଟ, ଭାଇଗୋଟସ୍କି ଏବଂ ଜାତୀୟ ଶିକ୍ଷା ନୀତି ୨୦୨୦।", "Pedagogy accounts for 50%+ across sections—master concept application.")
        ),
        ExamDefinition("OSSTET", "OSSTET (Secondary Teacher Eligibility)", "OSSTET", ExamCategory.ODISHA, "BSE Odisha Secondary School Teacher", listOf("2024" to "90/150"), "25 Oct 2026", "10 Oct 2026", "28 Nov 2026",
            listOf(ExamTopic("OSSTET_ped", "Written", "Pedagogy & Subject", "Adolescent Psychology, Evaluation Methods & Core Subject", false)),
            defaultNotePack("OSSTET Evaluation & Curriculum", "Formative vs Summative assessment, Bloom's Taxonomy revised levels.", "ब्लूम का वर्गीकरण।", "ବ୍ଲୁମ୍ ଟ୍ୟାକ୍ସୋନୋମି ଏବଂ ମୂଲ୍ୟାଙ୍କନ ପଦ୍ଧତି।", "Solve 2018–2024 OSSTET papers twice.")
        ),
        ExamDefinition("OAVS", "OAVS TGT / PGT (Odisha Adarsha Vidyalaya)", "OAVS TGT/PGT", ExamCategory.ODISHA, "CBT + Interview for Odisha Model Schools", listOf("2024" to "118/180"), "05 Dec 2026", "20 Nov 2026", "10 Jan 2027",
            listOf(ExamTopic("OAVS_sub", "CBT", "Subject & NCERT", "NCERT Class 6-12 Mastery, Reasoning, English & Odia", false)),
            defaultNotePack("NCERT Mastery for OAVS", "80% of OAVS subject questions map directly to NCERT Class 9–12 back-exercise concepts.", "NCERT कक्षा 9-12।", "NCERT ଷଷ୍ଠରୁ ଦ୍ୱାଦଶ ଶ୍ରେଣୀ ପାଠ୍ୟପୁସ୍ତକ ଅଭ୍ୟାସ।", "Read NCERT summary boxes carefully.")
        ),
        ExamDefinition("OHC_ASO", "Odisha High Court ASO", "OHC ASO", ExamCategory.ODISHA, "Prelims + Written Mains + Computer + Viva", listOf("2024" to "108/150"), "13 Sep 2026", "30 Aug 2026", "22 Oct 2026",
            listOf(
                ExamTopic("OHC_ASO_const", "Mains", "Constitutional Law", "High Courts (Articles 214–231), Writs, Judicial Review & Legal Maxims", false),
                ExamTopic("OHC_ASO_eng", "Mains", "Descriptive English", "Essay, Precis, Legal Drafting & Grammar", false)
            ),
            defaultNotePack("High Courts & Judicial Writs", "Article 226 empowers High Courts with broader writ jurisdiction than Article 32 (covering both Fundamental and legal rights).", "अनुच्छेद 226 का दायरा अनुच्छेद 32 से व्यापक है।", "ଧାରା ୨୨୬ ଅଧୀନରେ ଉଚ୍ଚ ନ୍ୟାୟାଳୟର ରିଟ୍ କ୍ଷମତା ଧାରା ୩୨ ଠାରୁ ଅଧିକ ବ୍ୟାପକ।", "Practice descriptive English precis writing weekly.")
        ),
        ExamDefinition("CDS", "UPSC CDS (Combined Defence Services)", "UPSC CDS", ExamCategory.NATIONAL, "IMA, INA, AFA, OTA • English + GK + Math", listOf("2024-II" to "138 (IMA)", "2024-I" to "132"), "13 Sep 2026", "28 Aug 2026", "15 Oct 2026",
            listOf(ExamTopic("CDS_gk", "Written", "GS & Defence", "NCERT Science, Polity, Geography & Defence Exercises", false)),
            defaultNotePack("CDS Science & Polity Edge", "Class 9–10 NCERT Science yields 25+ direct questions in CDS GK.", "कक्षा 9-10 विज्ञान NCERT।", "ନବମ-ଦଶମ NCERT ବିଜ୍ଞାନ।", "Aim for 75+ in English to lock safe selection.")
        ),
        ExamDefinition("NDA", "UPSC NDA & NA", "UPSC NDA", ExamCategory.NATIONAL, "Mathematics + GAT + SSB Interview", listOf("2024-II" to "342/900", "2024-I" to "336/900"), "13 Sep 2026", "28 Aug 2026", "18 Oct 2026",
            listOf(ExamTopic("NDA_math", "Paper-I", "Mathematics", "Calculus, Matrices, Trigonometry, Probability & Vectors", false)),
            defaultNotePack("NDA Math + GAT Strategy", "Clear the 25% sectional cutoff in both Math and GAT; focus on Calculus & Vectors.", "कलन और सदिश।", "କ୍ୟାଲକୁଲସ୍ ଏବଂ ଭେକ୍ଟର ଗଣିତ।", "Never guess randomly—negative marking is 1/3rd.")
        ),
        ExamDefinition("CAPF", "UPSC CAPF (Assistant Commandant)", "UPSC CAPF", ExamCategory.NATIONAL, "Paper-I MCQ + Paper-II Essay/Precis + PET", listOf("2024" to "128/250"), "02 Aug 2026", "18 Jul 2026", "20 Sep 2026",
            listOf(ExamTopic("CAPF_sec", "Paper-II", "Internal Security", "Border Management, LWE, Cyber Security & Counter-Arguments", false)),
            defaultNotePack("CAPF Paper-II Reports & Arguments", "Structure For/Against Arguments cleanly with 3 data-backed points each.", "आंतरिक सुरक्षा और प्रति-तर्क।", "ଆଭ୍ୟନ୍ତରୀଣ ସୁରକ୍ଷା ଏବଂ ରିପୋର୍ଟ ଲେଖନ।", "NCERT Class 6–12 Science + Polity covers 60% of Paper-I.")
        ),
        ExamDefinition("SSC_CGL", "SSC CGL / CHSL / MTS / GD", "SSC CGL+", ExamCategory.NATIONAL, "Tier-I + Tier-II • Quant, Reasoning, English, GA", listOf("2024" to "153.2 (UR)", "2023" to "150.0", "2022" to "114.2"), "14 Jul 2026", "02 Jul 2026", "10 Sep 2026",
            listOf(
                ExamTopic("SSC_CGL_quant", "Tier-I & II", "Quant", "Geometry, Trigonometry, Algebra, Percentage & Mensuration", false),
                ExamTopic("SSC_CGL_eng", "Tier-I & II", "English", "Idioms, One-Word Substitutions, Active/Passive & Cloze Test", false)
            ),
            defaultNotePack("SSC Blackbook Vocab + Quant Theorems", "Master Cyclic Quadrilaterals, Stewart's Theorem, and 2018–2025 TCS PYQ idioms.", "ज्यामिति के प्रमेय और मुहावरे।", "ଜ୍ୟାମିତି ଉପପାଦ୍ୟ ଏବଂ ଇଂରାଜୀ ପ୍ରବଚନ।", "Speed + 95% accuracy in Tier-I Reasoning wins SSC.")
        ),
        ExamDefinition("IBPS_PO", "IBPS PO / Clerk", "IBPS PO", ExamCategory.NATIONAL, "Prelims + Mains + Interview • Banking & DI", listOf("2024" to "48.5/100 (Pre)"), "17 Oct 2026", "03 Oct 2026", "05 Nov 2026",
            listOf(ExamTopic("IBPS_PO_puzzle", "Prelims & Mains", "Reasoning Puzzles", "Seating Arrangement, Syllogism & Input-Output", false)),
            defaultNotePack("Banking Awareness & Puzzles", "RBI Repo, CRR, SLR, Priority Sector Lending (40% ANBC) & Basel-III Norms.", "बैंकिंग जागरूकता और पहेलियाँ।", "ବ୍ୟାଙ୍କିଂ ସଚେତନତା ଏବଂ ପଜଲ୍।", "Practice 4 high-level Mains puzzles daily.")
        ),
        ExamDefinition("SBI_PO", "SBI PO / Clerk", "SBI PO", ExamCategory.NATIONAL, "Prelims + Mains + Psychometric + GD/PI", listOf("2024" to "59.25/100"), "21 Nov 2026", "07 Nov 2026", "12 Dec 2026",
            listOf(ExamTopic("SBI_PO_di", "Mains", "Data Analysis", "Caselet DI, Probability DI & Financial Current Affairs", false)),
            defaultNotePack("SBI PO Financial & Caselet Strategy", "Focus on RBI Circulars of last 6 months and Variable-based DI.", "RBI परिपत्र और केसलेट DI।", "ଆରବିଆଇ ସର୍କୁଲାର ଏବଂ କେସଲେଟ୍ DI।", "Skip lengthy traps—pick 2 doable DI sets first.")
        ),
        ExamDefinition("RBI_GRADE_B", "RBI Grade B", "RBI Grade B", ExamCategory.NATIONAL, "Phase-I + Phase-II (ESI & FM) + Interview", listOf("2024" to "67.25/200"), "19 Sep 2026", "05 Sep 2026", "15 Oct 2026",
            listOf(ExamTopic("RBI_ESI", "Phase-II", "ESI & Finance", "Monetary Policy, Balance of Payments, Derivatives & Corporate Governance", false)),
            defaultNotePack("RBI ESI & Finance Management", "Master Union Budget, Economic Survey, RBI Annual Report & Bond Valuation.", "आर्थिक सर्वेक्षण और वित्तीय प्रबंधन।", "ଅର୍ଥନୈତିକ ସର୍ଭେ ଏବଂ ଆର୍ଥିକ ପରିଚାଳନା।", "Descriptive Phase-II typing practice with data citations is crucial.")
        ),
        ExamDefinition("RRB_NTPC", "RRB NTPC / Group D", "RRB NTPC", ExamCategory.NATIONAL, "CBT-1 + CBT-2 • Math, Reasoning, Science & GA", listOf("2024" to "78.4/100"), "08 Aug 2026", "25 Jul 2026", "18 Sep 2026",
            listOf(ExamTopic("RRB_sci", "CBT", "General Science", "Physics Laws, Periodic Table, Human Biology & Railway GK", false)),
            defaultNotePack("RRB NCERT Science & Static GK", "Revise Light, Electricity, Acid-Base-Salt, and UNESCO World Heritage Sites.", "भौतिकी, रसायन विज्ञान और जीव विज्ञान।", "ପଦାର୍ଥ, ରସାୟନ ଏବଂ ଜୀବ ବିଜ୍ଞାନ NCERT।", "90 minutes for 100 Qs—use elimination quickly.")
        ),
        ExamDefinition("NEET", "NEET UG", "NEET", ExamCategory.NATIONAL, "Biology (360) + Chemistry (180) + Physics (180)", listOf("2024" to "652/720 (Gen)"), "03 May 2026", "20 Apr 2026", "04 Jun 2026",
            listOf(ExamTopic("NEET_bio", "Exam", "NCERT Biology", "Human Physiology, Genetics, Ecology & Plant Kingdom", false)),
            defaultNotePack("NEET NCERT Line-by-Line Biology", "Every single assertion-reason question comes directly from NCERT Class 11–12 diagrams & summary lines.", "NCERT जीव विज्ञान पंक्ति-दर-पंक्ति।", "NCERT ଜୀବ ବିଜ୍ଞାନ ପ୍ରତ୍ୟେକ ଧାଡ଼ି।", "Target 340+ in Biology first.")
        ),
        ExamDefinition("JEE", "JEE Main & Advanced", "JEE", ExamCategory.NATIONAL, "Physics + Chemistry + Mathematics", listOf("2024" to "93.2 %ile"), "22 Jan 2027", "15 Jan 2027", "12 Feb 2027",
            listOf(ExamTopic("JEE_pcm", "Exam", "PCM Core", "Mechanics, Electrodynamics, Organic Mechanisms & Coordinate Geometry", false)),
            defaultNotePack("JEE High-Weightage Mechanics & Calculus", "Rotational Motion, Electrostatics, GOC, and Definite Integration.", "यांत्रिकी, कार्बनिक रसायन और समाकलन।", "ମେକାନିକ୍ସ, ଅର୍ଗାନିକ୍ ରସାୟନ ଏବଂ ଇଣ୍ଟିଗ୍ରେସନ୍।", "Solve 2019–2025 NTA numericals.")
        ),
        ExamDefinition("CUET", "CUET UG / PG", "CUET", ExamCategory.NATIONAL, "Language + Domain Subjects + General Test", listOf("2024" to "760/800"), "18 May 2026", "10 May 2026", "28 Jun 2026",
            listOf(ExamTopic("CUET_dom", "Exam", "Domain NCERT", "Class 12 NCERT Full Line Coverage & General Aptitude", false)),
            defaultNotePack("CUET Class 12 NCERT Sprint", "Focus strictly on Class 12 NCERT chapters, timelines, and case boxes.", "कक्षा 12 NCERT।", "ଦ୍ୱାଦଶ ଶ୍ରେଣୀ NCERT।", "Accuracy in Domain + English guarantees top central universities.")
        ),
        ExamDefinition("CAT", "CAT (IIM MBA Entrance)", "CAT", ExamCategory.NATIONAL, "VARC + DILR + QA", listOf("2024" to "99 %ile ~ 95/204"), "29 Nov 2026", "05 Nov 2026", "20 Dec 2026",
            listOf(ExamTopic("CAT_dilr", "Exam", "DILR & VARC", "RC Inference, Games/Tournaments Sets & Arithmetic-Algebra", false)),
            defaultNotePack("CAT DILR Set Selection", "Solving 2 full sets out of 4 with 100% accuracy yields 98+ percentile in DILR.", "सेट चयन रणनीति।", "ସଠିକ୍ ସେଟ୍ ଚୟନ।", "Spend first 4 minutes scanning all DILR sets.")
        ),
        ExamDefinition("GATE", "GATE (Engineering & Sciences)", "GATE", ExamCategory.NATIONAL, "General Aptitude + Engineering Math + Core", listOf("2024" to "32.5 (CS)"), "06 Feb 2027", "05 Jan 2027", "16 Mar 2027",
            listOf(ExamTopic("GATE_math", "Exam", "Engg Math & Apt", "Linear Algebra, Probability, Discrete Math & General Aptitude (28 Marks)", false)),
            defaultNotePack("GATE 28-Mark Freebie Strategy", "General Aptitude (15) + Engg Math (13) together form 28 reliable marks.", "सामान्य योग्यता और गणित।", "ସାଧାରଣ ଯୋଗ୍ୟତା ଏବଂ ଇଞ୍ଜିନିୟରିଂ ଗଣିତ।", "Master MSQs and NAT numericals without negative marking.")
        ),
        ExamDefinition("UGC_NET", "UGC NET / JRF", "UGC NET", ExamCategory.NATIONAL, "Paper-I Teaching/Research + Paper-II Subject", listOf("2024" to "186/300 (JRF)"), "22 Jun 2026", "10 Jun 2026", "25 Jul 2026",
            listOf(ExamTopic("NET_p1", "Paper-I", "Research & Higher Ed", "Teaching Aptitude, Research Methodology, ICT & Higher Education", false)),
            defaultNotePack("UGC NET Paper-I Scoring", "Research Ethics, Hypothesis Testing, SWAYAM/MOOCs, and NEP Higher Ed.", "शोध अभिक्षमता और ICT।", "ଗବେଷଣା ପଦ୍ଧତି ଏବଂ ଉଚ୍ଚଶିକ୍ଷା।", "Score 38+/50 in Paper-I to secure JRF.")
        ),
        ExamDefinition("CTET", "CTET (Central Teacher Eligibility)", "CTET", ExamCategory.NATIONAL, "CBSE Paper-I & Paper-II", listOf("2024" to "90/150"), "11 Jul 2026", "28 Jun 2026", "18 Aug 2026",
            listOf(ExamTopic("CTET_cdp", "Exam", "CDP & Pedagogy", "Constructivism, RTE Act 2009, Multilingualism & NCF", false)),
            defaultNotePack("CTET Child-Centric Pedagogy", "Always choose options promoting active discovery, inclusion, and empathy.", "बाल-केंद्रित शिक्षा।", "ଶିଶୁ-କୈନ୍ଦ୍ରିକ ଶିକ୍ଷା।", "Avoid options with rote memorization or punishment.")
        ),
        ExamDefinition("AGNIVEER", "Agniveer (Army / Navy / Airforce)", "Agniveer", ExamCategory.NATIONAL, "CEE Online + Physical Fitness + Medical", listOf("2024" to "145/200"), "15 Jun 2026", "01 Jun 2026", "20 Jul 2026",
            listOf(ExamTopic("AGNI_gs", "CEE", "GK & Science", "Basic Physics, Arithmetic, Defence Ranks & Indian Geography", false)),
            defaultNotePack("Agniveer CEE Quick Prep", "Cover Indian Armed Forces commands, capitals, vitamins, and basic algebra.", "रक्षा सामान्य ज्ञान।", "ପ୍ରତିରକ୍ଷା ସାଧାରଣ ଜ୍ଞାନ।", "Practice 1600m run alongside daily 30-min mock.")
        )
    )

    val odishaSpecialTopics: List<OdishaSpecialTopic> = listOf(
        OdishaSpecialTopic(
            id = "od_hist",
            category = "History",
            title = "Odisha History: Kalinga, Ganga, Gajapati & Paika Rebellion",
            subtitle = "From Kharavela's Hathigumpha to Bakshi Jagabandhu (1817)",
            keyFacts = listOf(
                "261 BCE: Kalinga War transformed Ashoka (Rock Edict XIII at Dhauli & Jaugada).",
                "1st Century BCE: Kharavela of Mahameghavahana dynasty (Hathigumpha inscription, Udayagiri).",
                "Eastern Gangas: Anantavarman Chodaganga (Jagannath Temple) & Narasimhadeva I (Konark).",
                "Gajapati Dynasty: Kapilendra Deva expanded empire from Ganga to Kaveri.",
                "1817 Paika Rebellion: Led by Bakshi Jagabandhu in Khordha; 1857 heroes: Veer Surendra Sai & Jayee Rajguru."
            ),
            odiaHighlight = "୧୮୧୭ ପାଇକ ବିଦ୍ରୋହ (ବକ୍ସି ଜଗବନ୍ଧୁ) ଏବଂ ଖାରବେଳଙ୍କ ହାତୀଗୁମ୍ଫା ଶିଳାଲେଖ OPSC ପାଇଁ ଅତ୍ୟନ୍ତ ଗୁରୁତ୍ୱପୂର୍ଣ୍ଣ।"
        ),
        OdishaSpecialTopic(
            id = "od_geo",
            category = "Geography",
            title = "Odisha Geography: 30 Districts, Rivers & Mineral Belts",
            subtitle = "Mahanadi Delta, Eastern Ghats, Chilika & Chromite/Bauxite Reserves",
            keyFacts = listOf(
                "5 Morpho-regions: Coastal Plains (Hexadeltaic), Middle Mountainous (Deomali 1672m in Koraput), Central Plateaus, Rolling Uplands, Flood Plains.",
                "Major Rivers: Mahanadi (Hirakud Dam), Brahmani (Rourkela), Baitarani, Subarnarekha, Rushikulya, Indravati.",
                "Minerals: 95%+ of India's Chromite (Sukinda, Jajpur), ~50% Bauxite (Panchpatmali, Koraput), Iron Ore (Keonjhar-Sundargarh).",
                "Wetlands: Chilika Lake (Asia's largest brackish lagoon), Bhitarkanika (estuarine crocodiles), Ansupa & Tampara."
            ),
            odiaHighlight = "ମହାନଦୀ, ବ୍ରାହ୍ମଣୀ, ବୈତରଣୀ ନଦୀ ଅବବାହିକା ଏବଂ ସୁକିନ୍ଦା କ୍ରୋମାଇଟ୍ ଓ ପଞ୍ଚପଟମାଳୀ ବକ୍ସାଇଟ୍ ଖଣି।"
        ),
        OdishaSpecialTopic(
            id = "od_polity",
            category = "Polity & Economy",
            title = "Odisha Polity, 5th Schedule Tribes & Industrial Economy",
            subtitle = "147 Vidhan Sabha, 21 Lok Sabha, 10 Rajya Sabha & 62 Tribal Communities",
            keyFacts = listOf(
                "Legislature: Unicameral (147 MLAs); 21 Lok Sabha seats; 10 Rajya Sabha seats; 30 Districts & 314 Blocks.",
                "Tribal Welfare: 62 Scheduled Tribes including 13 PVTGs (Bonda, Dongria Kondh, Juang, Mankidia).",
                "Economy: GSDP growth outpacing national average; Paradeep Port, Kalinganagar Steel Hub, IT & Semiconductor push.",
                "Flagship Initiatives: Subhadra Yojana, BSKY/Gopabandhu Jan Arogya, Krushak Assistance, Ama Odisha Nabin Odisha."
            ),
            odiaHighlight = "ଓଡ଼ିଶାରେ ୧୪୭ ବିଧାନସଭା, ୨୧ ଲୋକସଭା ଏବଂ ୧୦ ରାଜ୍ୟସଭା ଆସନ ସହ ୬୨ ଆଦିବାସୀ ସମ୍ପ୍ରଦାୟ ଅଛନ୍ତି।"
        ),
        OdishaSpecialTopic(
            id = "od_art",
            category = "Art & Culture",
            title = "Odissi, Pattachitra, Rath Yatra & Konark Heritage",
            subtitle = "Classical Dance, GI-Tagged Handlooms & Kalinga Temple Style",
            keyFacts = listOf(
                "Odissi Dance: Tribhanga & Chowka postures; pioneers Kelucharan Mohapatra, Sanjukta Panigrahi.",
                "Paintings & Crafts: Raghurajpur Pattachitra, Pipili Applique, Cuttack Silver Filigree (Tarakasi - GI Tag).",
                "Handlooms: Sambalpuri Ikat, Bomkai, Kotpad, Gopalpur Tussar, Berhampuri Patta.",
                "Festivals: Puri Rath Yatra, Nuakhai (Western Odisha), Boita Bandana (Bali Jatra, Cuttack), Raja Parba, Dhanu Jatra."
            ),
            odiaHighlight = "ଓଡ଼ିଶୀ ନୃତ୍ୟର ତ୍ରିଭଙ୍ଗୀ ମୁଦ୍ରା, ରଘୁରାଜପୁର ପଟ୍ଟଚିତ୍ର, କଟକ ତାରକସି ଏବଂ ପୁରୀ ରଥଯାତ୍ରା।"
        ),
        OdishaSpecialTopic(
            id = "od_odia_grammar",
            category = "Odia Grammar & Essay",
            title = "Odia Grammar (ସନ୍ଧି, ସମାସ, କାରକ) & Essay Writing",
            subtitle = "OPSC Mains Compulsory Odia & OSSSC/OSSC Scoring Guide",
            keyFacts = listOf(
                "Sandhi (ସନ୍ଧି): Swara, Byanjana & Bisarga Sandhi (e.g., ବିଦ୍ୟା + ଆଳୟ = ବିଦ୍ୟାଳୟ; ମନଃ + ରଥ = ମନୋରଥ).",
                "Samasa (ସମାସ): Tatpurusha, Karmadharaya, Dwigu, Dwandwa, Bahubrihi & Avyayibhava.",
                "Banaana Suddhi (ବନାନ ଶୁଦ୍ଧି): ଉଜ୍ଜ୍ୱଳ, ସନ୍ନ୍ୟାସୀ, କନିଷ୍ଠ, ପୂଜନୀୟ, ଆଶୀର୍ବାଦ.",
                "Prabandha (ପ୍ରବନ୍ଧ): Use Gopabandhu Das, Fakir Mohan Senapati & Madhusudan Das quotes in Odia Essays."
            ),
            odiaHighlight = "ଶୁଦ୍ଧ ବନାନ, ରୂଢ଼ି ପ୍ରୟୋଗ (ଅନ୍ଧର ଲଉଡ଼ି, କୁମ୍ଭୀର କାନ୍ଦଣା) ଏବଂ ପ୍ରତିଶବ୍ଦ ଅଭ୍ୟାସ କରନ୍ତୁ।"
        ),
        OdishaSpecialTopic(
            id = "od_ca",
            category = "Sambad & Samaja CA",
            title = "Daily Odisha Current Affairs Digest (Sambad / Samaja)",
            subtitle = "State Cabinet Decisions, GI Tags, Ports & Infrastructure",
            keyFacts = listOf(
                "Sambad: Odisha expands green hydrogen & port-led manufacturing corridor around Paradeep & Gopalpur.",
                "Samaja: Similipal Melanistic Tiger Safari & eco-tourism infrastructure gets state wildlife board push.",
                "Dharitri: Millet Mission expansion across 30 districts boosts tribal nutrition and farm incomes.",
                "Sambad: Digital land records (Bhulekh) & Ama Hospital upgrades strengthen rural public delivery."
            ),
            odiaHighlight = "ସମ୍ବାଦ ଓ ସମାଜରୁ ଦୈନିକ ଓଡ଼ିଶା କରେଣ୍ଟ ଆଫେୟାର୍ସ: ମିଲେଟ୍ ମିଶନ୍ ଓ ଶିମିଳିପାଳ ଟାଇଗର ସଫାରି।"
        )
    )
}
