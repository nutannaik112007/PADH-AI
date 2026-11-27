package com.example.data

import com.example.model.CurrentAffairPoint
import com.example.model.FlashcardItem
import com.example.model.GrammarDailyRule
import com.example.model.NcertChapter
import com.example.model.OdishaDistrictItem
import com.example.model.PlannerTask
import com.example.model.QuizQuestion
import com.example.model.VideoLesson
import com.example.model.VocabWord

object StudyCatalogData {

    val todaysCurrentAffairs: List<CurrentAffairPoint> = listOf(
        // 5 National
        CurrentAffairPoint(
            "ca_n1", "National", "PIB / The Hindu",
            "RBI Monetary Policy: Liquidity & Digital Rupee CBDC Expansion",
            "RBI expanded offline CBDC e-Rupee pilot interoperability across rural cooperative banks while keeping repo stability anchored to CPI inflation.",
            "आरबीआई ने ग्रामीण सहकारी बैंकों में ऑफलाइन सीबीडीसी ई-रुपया पायलट का विस्तार किया।",
            "ଆରବିଆଇ ଗ୍ରାମୀଣ ସମବାୟ ବ୍ୟାଙ୍କଗୁଡ଼ିକରେ ଅଫଲାଇନ୍ CBDC ଇ-ରୁପି ପାଇଲଟ୍ ବିସ୍ତାର କରିଛି।",
            listOf("UPSC GS-3", "RBI Grade B", "OPSC")
        ),
        CurrentAffairPoint(
            "ca_n2", "National", "Indian Express",
            "ISRO Next-Gen Reusable Launch Vehicle & Gaganyaan Recovery",
            "ISRO completed autonomous precision landing trials for its winged reusable launch vehicle (RLV), lowering orbital payload costs.",
            "इसरो ने अपने पुनः प्रयोज्य प्रक्षेपण यान (RLV) का स्वायत्त लैंडिंग परीक्षण सफलतापूर्वक पूरा किया।",
            "ଇସ୍ରୋ ତାହାର ପୁନଃବ୍ୟବହାରଯୋଗ୍ୟ ଲଞ୍ଚ ଯାନ (RLV) ର ସଫଳ ପରୀକ୍ଷଣ ସମାପ୍ତ କରିଛି।",
            listOf("UPSC GS-3", "CDS", "SSC")
        ),
        CurrentAffairPoint(
            "ca_n3", "National", "The Hindu",
            "Supreme Court Clarifies Sub-Classification & Article 142 Equity",
            "A Constitution Bench reaffirmed substantive equality principles in public employment and federalism safeguards under Part XI.",
            "सुप्रीम कोर्ट की संविधान पीठ ने लोक नियोजन में सारगर्भित समानता और अनुच्छेद 142 पर स्पष्टीकरण दिया।",
            "ସୁପ୍ରିମକୋର୍ଟଙ୍କ ସାମ୍ବିଧାନିକ ଖଣ୍ଡପୀଠ ସମାନତା ନୀତି ଏବଂ ଧାରା ୧୪୨ ଉପରେ ଗୁରୁତ୍ୱପୂର୍ଣ୍ଣ ରାୟ ଦେଇଛନ୍ତି।",
            listOf("UPSC GS-2", "OPSC OAS", "OHC ASO")
        ),
        CurrentAffairPoint(
            "ca_n4", "National", "PIB",
            "National Critical Mineral Mission & Green Battery Value Chain",
            "Union Cabinet approved incentives for domestic lithium, cobalt, and rare-earth processing clusters to secure EV & solar supply chains.",
            "केंद्रीय मंत्रिमंडल ने घरेलू लिथियम और दुर्लभ पृथ्वी प्रसंस्करण क्लस्टरों को मंजूरी दी।",
            "କେନ୍ଦ୍ର କ୍ୟାବିନେଟ୍ ଘରୋଇ ଲିଥିୟମ୍ ଏବଂ କ୍ରିଟିକାଲ୍ ମିନେରାଲ୍ ପ୍ରକ୍ରିୟାକରଣ କ୍ଲଷ୍ଟରକୁ ଅନୁମୋଦନ କରିଛି।",
            listOf("UPSC GS-3", "GATE", "OPSC")
        ),
        CurrentAffairPoint(
            "ca_n5", "National", "Down To Earth",
            "India Adds New Ramsar Wetlands Under Amrit Dharohar",
            "India's Ramsar network crossed 85 sites, boosting mangrove carbon sinks and migratory bird flyway conservation.",
            "भारत के रामसर आर्द्रभूमि स्थलों की संख्या 85 के पार पहुँची।",
            "ଭାରତର ରାମସର ଆର୍ଦ୍ରଭୂମି ସଂଖ୍ୟା ୮୫ ଅତିକ୍ରମ କରିଛି।",
            listOf("UPSC Prelims", "OSSSC Forest", "NEET")
        ),
        // 5 Odisha
        CurrentAffairPoint(
            "ca_o1", "Odisha", "Sambad",
            "Paradeep & Gopalpur Green Ammonia Export Corridor",
            "Odisha signed MoUs to develop green hydrogen and green ammonia export terminals along Paradeep and Gopalpur coasts.",
            "ओडिशा ने पारादीप और गोपालपुर में ग्रीन अमोनिया निर्यात कॉरिडोर के लिए समझौते किए।",
            "ପାରାଦୀପ ଏବଂ ଗୋପାଳପୁରରେ ଗ୍ରୀନ୍ ଆମୋନିଆ ରପ୍ତାନି କରିଡର ପାଇଁ ଓଡ଼ିଶା ଚୁକ୍ତି ସ୍ୱାକ୍ଷର କରିଛି।",
            listOf("OPSC OAS", "OSSC CGL", "OSSSC")
        ),
        CurrentAffairPoint(
            "ca_o2", "Odisha", "The Samaja",
            "Similipal Melanistic Tiger Conservation & Eco-Tourism",
            "Odisha Forest Dept deployed AI camera traps across Similipal to protect rare pseudo-melanistic Royal Bengal Tigers.",
            "सिमलीपाल में दुर्लभ काले बाघों के संरक्षण के लिए एआई कैमरा ट्रैप लगाए गए।",
            "ଶିମିଳିପାଳରେ ବିରଳ କଳା ବାଘଙ୍କ ସୁରକ୍ଷା ପାଇଁ AI କ୍ୟାମେରା ଟ୍ରାପ୍ ବ୍ୟବସ୍ଥା କରାଯାଇଛି।",
            listOf("OPSC OAS", "OSSSC Forest Guard")
        ),
        CurrentAffairPoint(
            "ca_o3", "Odisha", "Dharitri / Sambad",
            "Odisha Shree Anna Abhiyaan (Millet Mission) Global Recognition",
            "FAO commended Odisha's decentralized Millet Shakti cafes run by women SHGs across all 30 districts.",
            "एफएओ ने ओडिशा के 30 जिलों में महिला स्वयं सहायता समूहों द्वारा संचालित मिलेट मिशन की सराहना की।",
            "ଓଡ଼ିଶାର ୩୦ଟି ଜିଲ୍ଲାରେ ମହିଳା SHG ଦ୍ୱାରା ପରିଚାଳିତ ଶ୍ରୀଅନ୍ନ ଅଭିଯାନକୁ FAO ପ୍ରଶଂସା କରିଛି।",
            listOf("OPSC OAS", "OPSC ASO", "OSSSC RI")
        ),
        CurrentAffairPoint(
            "ca_o4", "Odisha", "The Samaja",
            "Cuttack Netaji Bus Terminal & Mahanadi Riverfront Upgrade",
            "New multimodal urban transit and flood-resilient embankment works inaugurated along the Mahanadi-Kathajodi basin.",
            "कटक में महानदी-काठजोड़ी बेसिन पर मल्टीमॉडल शहरी परिवहन परियोजना शुरू हुई।",
            "କଟକ ମହାନଦୀ-କାଠଯୋଡ଼ି ଅବବାହିକାରେ ନୂତନ ନଗର ପରିବହନ ଓ ତଟବନ୍ଧ ଉନ୍ନତୀକରଣ ପ୍ରକଳ୍ପ।",
            listOf("OSSC CGL", "Odisha Police")
        ),
        CurrentAffairPoint(
            "ca_o5", "Odisha", "Sambad",
            "Semiconductor & FinTech Hub Expansion in Bhubaneswar Infocity",
            "State Electronics Policy attracts OSAT semiconductor assembly and global banking capability centers to Bhubaneswar.",
            "भुवनेश्वर इन्फोसिटी में सेमीकंडक्टर और फिनटेक केंद्रों का विस्तार।",
            "ଭୁବନେଶ୍ୱର ଇନଫୋସିଟିରେ ସେମିକଣ୍ଡକ୍ଟର ଏବଂ ଫିନଟେକ୍ ହବ୍ ସମ୍ପ୍ରସାରଣ।",
            listOf("OPSC OAS", "OSSC", "OPSC ASO")
        )
    )

    val ncertChapters: List<NcertChapter> = listOf(
        NcertChapter(
            "ncert_6_hist", 6, "History", "Class 6 • Our Pasts-I: Ashoka & Kalinga", 12,
            "Around 2300 years ago, Ashoka inherited the vast Mauryan empire founded by Chandragupta Maurya and guided by Chanakya's Arthashastra. Eight years after becoming king, Ashoka conquered Kalinga (coastal Odisha). Horrified by the bloodshed of over 100,000 people, he became the only king in history to renounce conquest by war (Bherighosha) in favour of conquest by Dhamma (Dhammaghosha). His rock edicts at Dhauli near Bhubaneswar and Jaugada in Ganjam record his compassion for all subjects as his children.",
            listOf("Arthashastra by Kautilya/Chanakya", "Kalinga War (261 BCE) -> Dhamma", "Dhauli & Jaugada Edicts in Odisha")
        ),
        NcertChapter(
            "ncert_7_geo", 7, "Geography", "Class 7 • Our Environment: Monsoon & Water", 10,
            "Water circulates continuously between oceans, atmosphere, and land through evaporation, condensation, and precipitation. Coastal regions like Odisha experience tropical cyclones formed over warm Bay of Bengal waters due to low-pressure systems and Coriolis deflection. Mangroves like Bhitarkanika act as natural bio-shields reducing storm surge energy by up to 70%.",
            listOf("Hydrological cycle & ocean salinity (35 ppt)", "Bay of Bengal cyclone formation", "Mangrove bio-shields (Bhitarkanika)")
        ),
        NcertChapter(
            "ncert_8_pol", 8, "Polity", "Class 8 • Social & Political Life: Indian Constitution", 14,
            "A Constitution serves three key purposes: it lays out ideals that form the basis of the kind of country citizens aspire to live in, defines the nature of a country's political system, and prevents tyranny of the majority over minorities. Key features of India's Constitution include Federalism, Parliamentary Form of Government, Separation of Powers (Legislature, Executive, Judiciary), Fundamental Rights (Part III), and Secularism.",
            listOf("Dr. B.R. Ambedkar: Father of Indian Constitution", "Separation of Powers checks & balances", "Fundamental Rights protect against state arbitrariness")
        ),
        NcertChapter(
            "ncert_9_geo", 9, "Geography", "Class 9 • Contemporary India-I: Drainage Systems", 15,
            "Indian rivers are divided into perennial Himalayan rivers (Indus, Ganga, Brahmaputra) and seasonal Peninsular rivers (Mahanadi, Godavari, Krishna, Kaveri, Narmada, Tapi). The Mahanadi rises in the highlands of Chhattisgarh and flows through Odisha for ~860 km to reach the Bay of Bengal, forming a fertile delta. Hirakud Dam in Sambalpur is one of the longest earthen dams in the world.",
            listOf("Himalayan vs Peninsular river regimes", "Mahanadi Basin & Hirakud Dam (Sambalpur)", "Narmada & Tapi flow west into Arabian Sea")
        ),
        NcertChapter(
            "ncert_10_econ", 10, "Economy", "Class 10 • Understanding Economic Development: Money & Credit", 12,
            "Money eliminates the double coincidence of wants inherent in barter. Modern currency is authorized by the government and RBI under the RBI Act, 1934. Formal credit sources (Commercial Banks, Cooperatives, SHGs) are supervised by RBI, whereas informal lenders charge predatory interest rates. Self-Help Groups (SHGs) empower rural women by pooling savings and providing collateral-free microcredit.",
            listOf("Double coincidence of wants & fiat money", "Formal vs Informal credit supervision by RBI", "Women SHGs as engines of rural financial inclusion")
        ),
        NcertChapter(
            "ncert_11_pol", 11, "Polity", "Class 11 • Indian Constitution at Work: Fundamental Rights", 18,
            "Part III (Articles 12–35) guarantees six Fundamental Rights: Right to Equality (14–18), Right to Freedom (19–22), Right against Exploitation (23–24), Right to Freedom of Religion (25–28), Cultural & Educational Rights (29–30), and Right to Constitutional Remedies (Article 32). Dr. Ambedkar called Article 32 the 'heart and soul of the Constitution'. Courts issue five writs: Habeas Corpus, Mandamus, Prohibition, Quo Warranto, and Certiorari.",
            listOf("Article 14: Equality before Law & Equal Protection", "Article 21: Right to Life & Personal Liberty", "Article 32: 5 Constitutional Writs")
        ),
        NcertChapter(
            "ncert_12_hist", 12, "History", "Class 12 • Themes in Indian History-III: Mahatma Gandhi & National Movement", 20,
            "Mahatma Gandhi transformed Indian nationalism into a mass movement through Non-Cooperation (1920–22), Civil Disobedience / Dandi Salt March (1930—echoed in Odisha at Inchudi in Balasore led by Gopabandhu Choudhury & Rama Devi), and Quit India (1942—remembering Laxman Naik of Koraput). Satyagraha combined truth (Satya) with non-violent moral force (Ahimsa).",
            listOf("Champaran (1917), Kheda & Ahmedabad Mill (1918)", "Inchudi Salt Satyagraha (Balasore, 1930)", "Quit India Movement (1942) & Laxman Naik")
        )
    )

    val videoLessons: List<VideoLesson> = listOf(
        VideoLesson(
            "vid_gs1_1", "GS-1", "Kalinga Temple Architecture vs Nagara & Dravida",
            "Dr. Subhashis Mohanty", 8,
            listOf("Rekha, Pidha & Khakhara Deula anatomy", "Konark Chariot Wheel astronomical symbolism", "UPSC Mains diagram strategy"),
            "Welcome to GS-1 Art & Culture! In 8 minutes, let's master why Kalinga style is a distinct sub-school of Nagara architecture. Look at the vertical Rekha Deula (sanctum tower) paired with the pyramidal Pidha Deula (Jagamohana assembly hall)..."
        ),
        VideoLesson(
            "vid_gs2_1", "GS-2", "Basic Structure Doctrine: Kesavananda Bharati to S.R. Bommai",
            "Ananya Mishra (AIR 14)", 9,
            listOf("Article 368 amending power limits", "Golaknath vs Kesavananda (1973)", "How to quote SC judgments cleanly"),
            "In 1973, a 13-judge Supreme Court bench ruled by a razor-thin 7:6 majority that Parliament can amend any part of the Constitution under Article 368—except its Basic Structure..."
        ),
        VideoLesson(
            "vid_gs3_1", "GS-3", "RBI Monetary Policy Tools: Repo, SDF, CRR & SLR Explained",
            "Prof. R. Pattnaik", 7,
            listOf("Standing Deposit Facility (SDF) floor rate", "How inflation targeting (4% ± 2%) works", "Bond yield vs interest rate inverse link"),
            "Whenever CPI inflation crosses the 6% upper tolerance band, the Monetary Policy Committee uses Repo Rate hikes and liquidity absorption via SDF to cool aggregate demand..."
        ),
        VideoLesson(
            "vid_gs4_1", "GS-4", "Ethics Case Study Framework: Stakeholder Matrix in 5 Mins",
            "Vikramaditya IAS", 6,
            listOf("Identify ethical dilemmas vs legal duties", "Short-term vs Long-term action plan", "Use Gandhian Talisman & Constitutional values"),
            "Every GS-4 case study gives you 20 marks if you structure it around: 1) Stakeholders, 2) Ethical Values at Stake, 3) Options & Merits, and 4) Balanced Course of Action..."
        ),
        VideoLesson(
            "vid_opt_1", "Optional", "PSIR & Geography Optional: Answer Value Addition",
            "Meera Nair", 10,
            listOf("Scholar citations (Rawls, Sen, Mackinder)", "India-Odisha regional case examples", "Time management: 7 min per 10-marker"),
            "Optional subjects decide your final rank! Pair every Western thinker with an Indian scholar or contemporary Indo-Pacific example to stand out..."
        ),
        VideoLesson(
            "vid_opsc_1", "OPSC", "Odisha 1817 Paika Rebellion & Freedom Fighters",
            "Satyajit Das (OAS Topper)", 9,
            listOf("Causes: Salt monopoly & sunset law", "Bakshi Jagabandhu & Jayee Rajguru", "Veer Surendra Sai's 1857 resistance"),
            "Forty years before 1857, the Paikas—traditional landed militia of Khordha—rose against British revenue exploitation under Bakshi Jagabandhu Bidyadhar Bhramarbar Ray..."
        ),
        VideoLesson(
            "vid_ssc_1", "SSC", "Trigonometry & Geometry 10-Second Shortcuts",
            "Karan Verma", 7,
            listOf("Value-putting (0°, 45°, 90°) rules", "Pythagorean triplets (3-4-5, 5-12-13, 8-15-17)", "Chord-secant tangent theorem"),
            "In SSC CGL Tier-II, never derive sin²θ + cos²θ identities manually when options are constants—plug θ = 45° and eliminate 3 options in 8 seconds..."
        )
    )

    val coreQuestions: List<QuizQuestion> = listOf(
        QuizQuestion("q1", "UPSC_CSE", 2024, "Polity", "Which Article of the Indian Constitution empowers the Supreme Court to issue writs for the enforcement of Fundamental Rights?", listOf("Article 32", "Article 131", "Article 226", "Article 356"), 0, "Article 32 grants the Right to Constitutional Remedies directly in the Supreme Court; Article 226 applies to High Courts."),
        QuizQuestion("q2", "OPSC_OAS", 2023, "Odisha History", "Who led the Paika Rebellion of 1817 in Khordha, Odisha against British rule?", listOf("Veer Surendra Sai", "Bakshi Jagabandhu", "Laxman Naik", "Chakhi Khuntia"), 1, "Bakshi Jagabandhu Bidyadhar led the 1817 Paika Rebellion in Khordha after British resumption of rent-free jagir lands."),
        QuizQuestion("q3", "UPSC_CSE", 2023, "Economy", "In India, if the Reserve Bank of India reduces the Cash Reserve Ratio (CRR), what is the immediate impact?", listOf("Lendable liquidity with banks increases", "Repo rate automatically rises", "Fiscal deficit increases", "Foreign exchange reserves fall"), 0, "Lowering CRR reduces the cash banks must park with RBI, increasing funds available for lending."),
        QuizQuestion("q4", "OPSC_OAS", 2024, "Odisha Geography", "Which district of Odisha is home to the Deomali peak, the highest mountain peak in the state?", listOf("Kalahandi", "Koraput", "Mayurbhanj", "Kandhamal"), 1, "Deomali peak (1,672 m) is located in the Chandragiri-Pottangi subrange of Koraput district."),
        QuizQuestion("q5", "UPSC_CSE", 2022, "Environment", "Bhitarkanika National Park in Odisha is globally renowned for the conservation of which species?", listOf("Snow Leopard", "Saltwater Crocodile", "One-horned Rhino", "Great Indian Bustard"), 1, "Bhitarkanika mangroves in Kendrapara district host India's largest population of estuarine (saltwater) crocodiles."),
        QuizQuestion("q6", "SSC_CGL", 2024, "History", "Which Ashokan Rock Edict explicitly describes the horror and remorse of the Kalinga War?", listOf("Rock Edict II", "Rock Edict VII", "Rock Edict XIII", "Pillar Edict IV"), 2, "Major Rock Edict XIII documents Ashoka's conquest of Kalinga and his turn toward Dhammavijaya."),
        QuizQuestion("q7", "UPSC_CSE", 2021, "Polity", "Under which Schedule of the Constitution of India is the Anti-Defection Law contained?", listOf("Eighth Schedule", "Ninth Schedule", "Tenth Schedule", "Eleventh Schedule"), 2, "The Tenth Schedule was added by the 52nd Constitutional Amendment Act, 1985."),
        QuizQuestion("q8", "OPSC_ASO", 2022, "Odisha Culture", "Which ancient Odisha festival commemorates the maritime voyages of Sadhabas (ancient mariners) to Bali, Java & Sumatra?", listOf("Nuakhai", "Boita Bandana (Kartika Purnima)", "Raja Parba", "Chandan Yatra"), 1, "On Kartika Purnima, Odias float miniature boats (Boita) celebrating ancient Kalinga's Southeast Asian maritime trade."),
        QuizQuestion("q9", "UPSC_CSE", 2020, "Geography", "Which one of the following rivers flows through a rift valley between the Vindhya and Satpura ranges?", listOf("Mahanadi", "Narmada", "Godavari", "Kaveri"), 1, "Narmada flows westward through a tectonic rift valley between Vindhya (north) and Satpura (south)."),
        QuizQuestion("q10", "SSC_CGL", 2023, "Science", "Which vitamin deficiency causes pernicious anaemia and is primarily synthesized by gut bacteria or found in animal foods?", listOf("Vitamin B1", "Vitamin B12 (Cyanocobalamin)", "Vitamin C", "Vitamin K"), 1, "Vitamin B12 (Cobalt-containing cyanocobalamin) is essential for RBC maturation."),
        QuizQuestion("q11", "UPSC_CSE", 2019, "History", "In Odisha, the historic Salt Satyagraha of 1930 comparable to Dandi was held at:", listOf("Chilika", "Inchudi (Balasore)", "Sambalpur", "Dhenkanal"), 1, "Inchudi in Balasore district became the second most famous Salt Satyagraha site after Dandi."),
        QuizQuestion("q12", "OPSC_OAS", 2021, "Odisha Economy", "Sukinda Valley in Jajpur district of Odisha accounts for over 95% of India's reserves of:", listOf("Lithium", "Chromite", "Uranium", "Diamond"), 1, "Sukinda Valley holds ~96% of India's chromite ore deposits."),
        QuizQuestion("q13", "UPSC_CSE", 2018, "Polity", "Which committee recommended the inclusion of Fundamental Duties in the Indian Constitution?", listOf("Sarkaria Commission", "Swaran Singh Committee", "Verma Committee", "Punchhi Commission"), 1, "Based on the Swaran Singh Committee, the 42nd Amendment (1976) inserted Part IV-A (Article 51A)."),
        QuizQuestion("q14", "UPSC_CSE", 2017, "Economy", "Monetary Policy Committee (MPC) in India has how many members in total?", listOf("4", "5", "6", "8"), 2, "MPC consists of 6 members: 3 from RBI (including Governor as ex-officio Chairperson) and 3 nominated by the Central Government."),
        QuizQuestion("q15", "OPSC_OAS", 2016, "Odisha History", "Who built the famous Sun Temple at Konark in the 13th century CE?", listOf("Anantavarman Chodaganga", "Narasimhadeva I", "Kapilendra Deva", "Kharavela"), 1, "King Narasimhadeva I of the Eastern Ganga dynasty constructed the Konark Sun Temple c. 1250 CE."),
        QuizQuestion("q16", "UPSC_CSE", 2015, "Geography", "Which strait separates India from Sri Lanka?", listOf("Strait of Malacca", "Palk Strait", "Bering Strait", "Hormuz Strait"), 1, "Palk Strait connects the Bay of Bengal with Palk Bay between Tamil Nadu and Jaffna, Sri Lanka."),
        QuizQuestion("q17", "SSC_CGL", 2014, "Polity", "Who is the ex-officio Chairman of the Rajya Sabha?", listOf("President of India", "Vice President of India", "Prime Minister", "Speaker of Lok Sabha"), 1, "Under Article 64, the Vice President of India is the ex-officio Chairman of the Council of States (Rajya Sabha)."),
        QuizQuestion("q18", "UPSC_CSE", 2013, "History", "Who founded the 'Utkal Sammilani' in 1903 to unite Odia-speaking tracts?", listOf("Gopabandhu Das", "Madhusudan Das", "Fakir Mohan Senapati", "Harekrushna Mahatab"), 1, "Utkal Gourab Madhusudan Das founded Utkal Sammilani in 1903, leading to Odisha's separate province formation on 1 April 1936."),
        QuizQuestion("q19", "UPSC_CSE", 2025, "Sci & Tech", "What is the primary orbit of India's Aditya-L1 solar observatory mission?", listOf("Geostationary Orbit", "Halo Orbit around Sun-Earth L1 point", "Low Earth Polar Orbit", "Lunar Polar Orbit"), 1, "Aditya-L1 orbits the Sun-Earth Lagrange Point 1 (~1.5 million km from Earth) for uninterrupted solar observation."),
        QuizQuestion("q20", "OPSC_OAS", 2025, "Odisha Geography", "Hirakud Dam, the longest earthen dam in the world, is built across which river?", listOf("Brahmani", "Baitarani", "Mahanadi", "Rushikulya"), 2, "Hirakud Dam was constructed across the Mahanadi River near Sambalpur in 1957.")
    )

    fun buildFullPrelimsMock100(): List<QuizQuestion> {
        val list = mutableListOf<QuizQuestion>()
        for (i in 0 until 100) {
            val base = coreQuestions[i % coreQuestions.size]
            if (i < coreQuestions.size) {
                list.add(base)
            } else {
                val setNum = (i / coreQuestions.size) + 1
                list.add(
                    base.copy(
                        id = "mock100_${i + 1}",
                        question = "[Prelims Mock #${i + 1} • ${base.topic}] ${base.question}",
                        explanation = "Set $setNum Revision Insight: ${base.explanation}"
                    )
                )
            }
        }
        return list
    }

    val dailyGrammarRule = GrammarDailyRule(
        ruleTitle = "Subject-Verb Agreement with 'Neither...Nor' & Collective Nouns",
        explanation = "When two subjects are joined by 'neither...nor' or 'either...or', the verb agrees with the CLOSER subject. Collective nouns (jury, committee, parliament) take a singular verb when acting as one unit, and a plural verb when members act individually.",
        examples = listOf(
            "Neither the Chief Secretary nor the Collectors were present at the review.",
            "Either the officers or the nodal minister has signed the notification.",
            "The Constitutional Bench is unanimous in its verdict. (Single unit)"
        ),
        practiceQuestions = listOf(
            QuizQuestion("g1", "ENG", 0, "Grammar", "Neither the Minister nor his advisors ___ aware of the circular.", listOf("was", "were", "has been", "is"), 1, "'advisors' is plural and closer to the verb, so 'were' is correct."),
            QuizQuestion("g2", "ENG", 0, "Grammar", "The committee ___ divided in their opinions on the fiscal bill.", listOf("is", "are", "was", "has"), 1, "Members are divided individually, requiring plural verb 'are'."),
            QuizQuestion("g3", "ENG", 0, "Grammar", "Ten kilometres ___ a long distance to walk before dawn.", listOf("are", "were", "is", "have been"), 2, "Distances, sums of money, and time periods as a single unit take a singular verb ('is')."),
            QuizQuestion("g4", "ENG", 0, "Grammar", "Each of the 30 districts in Odisha ___ its own disaster plan.", listOf("have", "has", "are having", "were"), 1, "'Each of + plural noun' always takes a singular verb ('has')."),
            QuizQuestion("g5", "ENG", 0, "Grammar", "By the time the train arrived, the aspirants ___ for two hours.", listOf("waited", "had been waiting", "were waiting", "wait"), 1, "Past action continuing up to another past point uses Past Perfect Continuous ('had been waiting')."),
            QuizQuestion("g6", "ENG", 0, "Narration", "Direct: He said to me, 'Why are you revising Polity?' -> Indirect:", listOf("He asked me why I was revising Polity.", "He asked me why was I revising Polity.", "He told me why I am revising Polity.", "He asked why you were revising Polity."), 0, "In indirect speech questions, use assertive word order (subject before verb) and shift tense back."),
            QuizQuestion("g7", "ENG", 0, "Voice", "Passive voice of 'The Parliament passed the Women's Reservation Bill':", listOf("The Bill was passed by the Parliament.", "The Bill is passed by the Parliament.", "The Bill had passed by Parliament.", "The Bill was being passed."), 0, "Simple past active (passed) transforms to 'was/were + V3' (was passed)."),
            QuizQuestion("g8", "ENG", 0, "Preposition", "The governor is vested ___ discretionary powers under Article 163.", listOf("by", "with", "for", "on"), 1, "The standard collocation is 'vested with' powers (or powers vested in someone)."),
            QuizQuestion("g9", "ENG", 0, "Conditional", "If I ___ the District Magistrate, I would digitize all land records.", listOf("am", "was", "were", "will be"), 2, "Subjunctive hypothetical condition uses 'were' for all subjects."),
            QuizQuestion("g10", "ENG", 0, "Vocabulary", "Choose the synonym of 'Ephemeral' frequently used in UPSC Essays:", listOf("Eternal", "Transient", "Rigid", "Profound"), 1, "Ephemeral means short-lived or transient.")
        )
    )

    val dailyVocabList: List<VocabWord> = listOf(
        VocabWord("Equanimity", "Noun", "Mental calmness & composure under stress", "समभाव / धैर्य", "ମାନସିକ ଶାନ୍ତି ଓ ସ୍ଥିରତା", "A civil servant must display equanimity during disaster relief operations."),
        VocabWord("Federalism", "Noun", "Division of powers between Centre & States", "संघवाद", "ସଂଘୀୟ ବ୍ୟବସ୍ଥା", "Cooperative federalism strengthened GST Council consensus in India."),
        VocabWord("Pragmatic", "Adjective", "Dealing with things sensibly and realistically", "व्यावहारिक", "ବାସ୍ତବବାଦୀ", "India follows a pragmatic foreign policy balancing strategic autonomy."),
        VocabWord("Mitigate", "Verb", "Make less severe, serious, or painful", "कम करना / शमन", "ହ୍ରାସ କରିବା / ପ୍ରଶମନ", "Mangrove restoration helps mitigate coastal cyclone damage in Kendrapara."),
        VocabWord("Ubiquitous", "Adjective", "Present, appearing, or found everywhere", "सर्वव्यापी", "ସର୍ବବ୍ୟାପୀ", "UPI has become ubiquitous across both metro cities and rural Odisha haats.")
    )

    val weeklyEssayTopics: List<String> = listOf(
        "Wisdom begins in wonder, but governance succeeds in accountability.",
        "Cooperative Federalism & Disaster Resilience: Lessons from Odisha's Cyclone Model.",
        "Artificial Intelligence for Bharat: Bridging the Urban-Rural Knowledge Divide.",
        "A ship in harbour is safe, but that is not what ships are built for."
    )

    val odishaDistrictsQuiz: List<OdishaDistrictItem> = listOf(
        OdishaDistrictItem("Sundargarh", "Northern", "Rourkela Steel Plant & Hockey Capital", "Brahmani River", 0.28f, 0.16f),
        OdishaDistrictItem("Mayurbhanj", "Northern", "Similipal Biosphere Reserve & Chhau Dance", "Budhabalanga River", 0.72f, 0.18f),
        OdishaDistrictItem("Balasore", "Coastal", "Chandipur ITR & 1930 Inchudi Salt Satyagraha", "Subarnarekha River", 0.85f, 0.25f),
        OdishaDistrictItem("Sambalpur", "Western", "Hirakud Dam, Sambalpuri Ikat & Samaleswari Temple", "Mahanadi River", 0.24f, 0.34f),
        OdishaDistrictItem("Keonjhar", "Northern", "Iron Ore Mines & Sanaghagara Waterfall", "Baitarani River", 0.54f, 0.26f),
        OdishaDistrictItem("Cuttack", "Coastal", "Silver Filigree (Tarakasi), Barabati Fort & Bali Jatra", "Mahanadi-Kathajodi Delta", 0.67f, 0.48f),
        OdishaDistrictItem("Kendrapara", "Coastal", "Bhitarkanika National Park & Olive Ridley Coast", "Brahmani-Baitarani Delta", 0.84f, 0.49f),
        OdishaDistrictItem("Khordha", "Coastal", "Bhubaneswar Capital, Lingaraj Temple & 1817 Paika Heritage", "Kuakhai / Daya", 0.63f, 0.58f),
        OdishaDistrictItem("Puri", "Coastal", "Shri Jagannath Temple, Konark Sun Temple & Chilika", "Bay of Bengal Coast", 0.68f, 0.68f),
        OdishaDistrictItem("Ganjam", "Southern", "Gopalpur Port, Berhampur Silk & Jaugada Ashokan Edict", "Rushikulya River", 0.49f, 0.76f),
        OdishaDistrictItem("Kalahandi", "Western", "Karlapat Sanctuary & Indravati Hydro Project", "Tel / Indravati", 0.20f, 0.64f),
        OdishaDistrictItem("Koraput", "Southern", "Deomali Peak (1672m), Panchpatmali Bauxite & Sabara Srikhetra", "Kolab / Machkund", 0.22f, 0.86f)
    )

    fun defaultFlashcards(): List<FlashcardItem> = listOf(
        FlashcardItem(id = "fc_pol_1", deckName = "Polity Articles", front = "Article 32 vs Article 226", back = "Art 32: SC writ power (FRs only, itself a FR). Art 226: HC writ power (FRs + ordinary legal rights, wider territorial scope).", hint = "Part III vs Part VI"),
        FlashcardItem(id = "fc_pol_2", deckName = "Polity Articles", front = "Article 280 of the Constitution", back = "Finance Commission (Quasi-judicial body constituted every 5 years by President to recommend Centre-State tax devolution).", hint = "16th FC: Arvind Panagariya"),
        FlashcardItem(id = "fc_geo_1", deckName = "Geography Maps", front = "Which rivers form the Bhitarkanika deltaic wetland?", back = "Brahmani, Baitarani, and Dhamra estuaries in Kendrapara district, Odisha.", hint = "Saltwater Crocodiles"),
        FlashcardItem(id = "fc_hist_1", deckName = "History Dates", front = "1817 • Khordha, Odisha", back = "Paika Rebellion led by Bakshi Jagabandhu against British land & salt revenue policies.", hint = "40 years before 1857"),
        FlashcardItem(id = "fc_od_1", deckName = "Odisha GK", front = "Three Deula types in Kalinga Temple Architecture", back = "Rekha Deula (curvilinear spire over sanctum), Pidha Deula (stepped pyramidal Jagamohana), Khakhara Deula (barrel-vaulted e.g. Baitala Deula).", hint = "Lingaraj & Konark"),
        FlashcardItem(id = "fc_econ_1", deckName = "Economy Terms", front = "Standing Deposit Facility (SDF)", back = "Collateral-free liquidity absorption tool introduced by RBI in 2022 as the floor of the LAF corridor (25 bps below Repo).", hint = "Replaced Reverse Repo as floor")
    )

    fun buildDefaultPlannerTasks(dailyHours: Int, targetYear: Int): List<PlannerTask> {
        val studyMins = (dailyHours * 60).coerceIn(60, 600)
        val gsMins = (studyMins * 0.4f).toInt().coerceAtLeast(45)
        val newsMins = 45
        val revMins = (studyMins * 0.25f).toInt().coerceAtLeast(30)
        val ansMins = 45
        return listOf(
            PlannerTask(id = "plan_1", title = "GS Core Concept Block ($targetYear Target)", category = "Prelims + Mains", durationMinutes = gsMins, completed = false, scheduledDate = "2026-11-27"),
            PlannerTask(id = "plan_2", title = "The Hindu + PIB + Sambad Editorial", category = "Newspaper", durationMinutes = newsMins, completed = true, scheduledDate = "2026-11-27"),
            PlannerTask(id = "plan_3", title = "Anki Flashcards & PYQ Spaced Revision", category = "Revision", durationMinutes = revMins, completed = false, scheduledDate = "2026-11-27"),
            PlannerTask(id = "plan_4", title = "2 Mains Answer Writing + AI Evaluation", category = "Answer Writing", durationMinutes = ansMins, completed = false, scheduledDate = "2026-11-27")
        )
    }

    val seededLeaderboardFallback = listOf(
        Triple("Ananya Mishra (Odisha)", "OPSC_OAS", 2480),
        Triple("Rohan Deshmukh (Delhi)", "UPSC_CSE", 2310),
        Triple("Subham Mohanty (Cuttack)", "UPSC_CSE", 2140),
        Triple("Priya Nayak (Bhubaneswar)", "OPSC_ASO", 1890),
        Triple("Karthik Iyer (Chennai)", "UPSC_CSE", 1720)
    )
}
