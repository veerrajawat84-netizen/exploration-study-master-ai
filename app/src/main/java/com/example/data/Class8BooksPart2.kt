package com.example.data

private fun ch(
    bookId: String,
    subject: String,
    number: Int,
    unit: String,
    title: String,
    focus: String,
    term1: String,
    def1: String,
    term2: String,
    def2: String,
    mcqQ: String,
    mcqOpts: List<String>,
    mcqAns: Int,
    mcqExp: String
) = TextbookChapter(
    bookId = bookId,
    subject = subject,
    number = number,
    unitLabel = unit,
    title = title,
    introduction = "Chapter $number of NCERT Class 8 $subject explores \"$title\" covering $focus.",
    explanation = "In \"$title\", focus on understanding $focus clearly. Remember key definitions ($term1 and $term2), timelines or literary devices, and exam-ready structured answers (1, 2, 3, and 5 marks). Tap 'Explain with AI' for Hindi, English, or Hinglish explanations anytime.",
    keyTopics = listOf("Theme: $focus", term1, term2, "Exam-ready revision"),
    definitions = listOf(term1 to def1, term2 to def2),
    shortNotes = listOf(
        "Key concept: $focus.",
        "$term1 — $def1",
        "$term2 — $def2"
    ),
    importantQuestions = listOf(
        StudyQA("Define $term1.", def1, 1, "Important"),
        StudyQA("Write a brief note on $title.", "It examines $focus with emphasis on $term1 and $term2.", 2, "Short"),
        StudyQA("How do $term1 and $term2 relate to each other?", "Both clarify $focus: $term1 explains $def1 While $term2 explains $def2", 3, "Short"),
        StudyQA("Explain the key takeaways from \"$title\" suitable for a 5-mark answer.", "1. Introduction: $title highlights $focus.\n2. Core Term ($term1): $def1\n3. Supporting Term ($term2): $def2\n4. Application: Helps Class 8 learners think critically about society, language, and heritage.", 5, "Long")
    ),
    fillInBlanks = listOf(
        "Chapter $number deals with _______." to focus,
        "$term1 means _______." to def1
    ),
    trueFalse = listOf(
        "\"$title\" belongs to Class 8 $subject." to true,
        "$term2 is unrelated to this lesson." to false
    ),
    matchPairs = listOf(
        term1 to def1.take(40),
        term2 to def2.take(40),
        "Unit" to unit
    ),
    revisionNotes = listOf(
        "Recall $term1 & $term2 accurately.",
        "Summarize the chapter in 3 bullet points.",
        "Attempt the MCQs below to track mastery."
    ),
    mcqs = listOf(
        QuizQuestion("${bookId}_c${number}_q1", subject, title, mcqQ, mcqOpts, mcqAns, mcqExp),
        QuizQuestion(
            "${bookId}_c${number}_q2",
            subject,
            title,
            "Which description defines $term2?",
            listOf(def1, def2, "An unrelated formula", "None of the above"),
            1,
            "$term2 means: $def2"
        )
    )
)

val socialScienceBook = TextbookBook(
    id = "sst_exploring",
    subject = "Social Science",
    title = "Exploring Society: India and Beyond",
    subtitle = "Class 8 SST • Part 1 & 2 • 15 Chapters",
    intro = "NCERT Class 8 Social Science integrates History, Geography, Political Science, and Economics across India and the wider world.",
    languageTag = "English",
    chapters = listOf(
        ch("sst_exploring", "Social Science", 1, "Part 1 • Geography", "Natural Resources and Their Use", "renewable vs non-renewable resources and sustainable stewardship", "Renewable Resource", "A resource that replenishes naturally within a short time (solar, wind).", "Sustainability", "Using resources wisely today without harming future generations' needs.", "Which of these is a renewable energy source?", listOf("Coal", "Petroleum", "Solar energy", "Natural gas"), 2, "Solar energy is naturally replenished continuously."),
        ch("sst_exploring", "Social Science", 2, "Part 1 • History", "Reshaping India's Political Map", "medieval political transitions, regional powers, and cultural shifts", "Dynasty", "A line of hereditary rulers from the same family.", "Trade Route", "Network of roads and sea paths connecting regions commercially.", "What reshapes political maps across centuries?", listOf("Only weather", "Alliances, wars, trade, and governance", "Static borders", "Only festivals"), 1, "Historical shifts combine politics, economics, and diplomacy."),
        ch("sst_exploring", "Social Science", 3, "Part 1 • History", "The Rise of the Marathas", "Chhatrapati Shivaji Maharaj, Swarajya, forts, navy, and Maratha confederacy", "Swarajya", "Self-rule built on justice, welfare, and local empowerment.", "Ashtapradhan", "Council of eight ministers assisting Chhatrapati Shivaji Maharaj.", "Who founded the Maratha Empire and championed Swarajya?", listOf("Akbar", "Chhatrapati Shivaji Maharaj", "Ashoka", "Chandragupta"), 1, "Shivaji Maharaj established Swarajya and the Ashtapradhan council."),
        ch("sst_exploring", "Social Science", 4, "Part 1 • History", "The Colonial Era in India", "European trading companies, British expansion, economic drain, and early resistance", "Colonialism", "Control of one country over another's politics and economy.", "Revolt of 1857", "First major nationwide uprising against British East India Company rule.", "Which battle in 1757 laid the foundation for British political control in Bengal?", listOf("Panipat", "Plassey", "Talikota", "Kalinga"), 1, "Battle of Plassey (1757) gave the Company decisive power in Bengal."),
        ch("sst_exploring", "Social Science", 5, "Part 1 • Political Science", "Universal Franchise and India's Electoral System", "one person one vote, Election Commission, and democratic participation", "Universal Adult Franchise", "Every adult citizen (18+) has the right to vote without discrimination.", "EVM", "Electronic Voting Machine used for secret, transparent polling.", "At what minimum age can an Indian citizen vote?", listOf("16 years", "18 years", "21 years", "25 years"), 1, "India grants universal adult franchise at age 18."),
        ch("sst_exploring", "Social Science", 6, "Part 1 • Political Science", "The Parliamentary System: Legislature and Executive", "Lok Sabha, Rajya Sabha, President, Prime Minister, and law-making", "Legislature", "Parliament — makes laws, debates budgets, and represents citizens.", "Executive", "Prime Minister and Council of Ministers who implement laws.", "Which house of the Indian Parliament is directly elected by the people?", listOf("Rajya Sabha", "Lok Sabha", "Supreme Court", "Election Commission"), 1, "Lok Sabha is the House of the People."),
        ch("sst_exploring", "Social Science", 7, "Part 1 • Economics", "Factors of Production", "land, labour, capital, entrepreneurship, and creating goods/services", "Capital", "Tools, machines, buildings, and funds used to produce goods.", "Entrepreneurship", "Organizing land, labour, and capital to innovate and create value.", "Which are the four classical factors of production?", listOf("Rain, sun, wind, cloud", "Land, labour, capital, entrepreneurship", "Paper, pen, ink, glue", "Tax, bank, card, cash"), 1, "All four collaborate to produce goods and services."),
        ch("sst_exploring", "Social Science", 8, "Part 2 • Geography", "World Geography: Some Glimpses", "continents, major landforms, climate zones, and global interconnections", "Latitude", "Imaginary horizontal lines measuring distance north or south of the Equator.", "Climate", "Long-term average weather pattern of a region.", "Which imaginary line divides Earth into Northern and Southern Hemispheres?", listOf("Prime Meridian", "Equator", "Tropic of Cancer", "Arctic Circle"), 1, "The Equator lies at 0° latitude."),
        ch("sst_exploring", "Social Science", 9, "Part 2 • History", "India's Long Road to Independence", "social reforms, national movement, Satyagraha, and independence in 1947", "Satyagraha", "Non-violent resistance anchored in truth.", "Swadeshi", "Encouraging indigenous goods and self-reliance.", "In which year did India attain independence?", listOf("1942", "1945", "1947", "1950"), 2, "India became independent on 15 August 1947."),
        ch("sst_exploring", "Social Science", 10, "Part 2 • Culture", "A Journey Through Indian Architecture", "temple styles, stupas, forts, stepwells, and heritage conservation", "Stepwell (Baoli)", "Traditional tiered water-harvesting well combining utility and art.", "Heritage", "Cultural monuments, crafts, and traditions inherited from the past.", "Stepwells in India were primarily built for:", listOf("Space launches", "Water conservation and community shade", "Car parking", "Mining"), 1, "Baolis preserved groundwater across dry seasons."),
        ch("sst_exploring", "Social Science", 11, "Part 2 • Political Science", "The Role of the Judiciary in Our Society", "independent courts, rule of law, Fundamental Rights, and justice", "Rule of Law", "Everyone is equal before the law regardless of status or power.", "Judicial Review", "Power of courts to strike down laws violating the Constitution.", "Which is the highest court of appeal in India?", listOf("District Court", "High Court", "Supreme Court", "Lok Adalat"), 2, "The Supreme Court of India is the apex judicial body."),
        ch("sst_exploring", "Social Science", 12, "Part 2 • Political Science", "Citizenship: Rights and Duties", "Fundamental Rights, Fundamental Duties, and responsible civic action", "Fundamental Rights", "Essential freedoms guaranteed by the Constitution to every citizen.", "Fundamental Duties", "Moral and civic responsibilities citizens owe to the nation.", "Rights in a democracy are balanced with:", listOf("Silence", "Fundamental Duties", "Wealth", "Privileges"), 1, "Responsible citizenship unites rights with duties."),
        ch("sst_exploring", "Social Science", 13, "Part 2 • Economics", "Dynamics of Population", "population distribution, age pyramids, literacy, and demographic dividend", "Literacy Rate", "Percentage of people aged 7+ who can read and write with understanding.", "Population Density", "Number of people living per square kilometre.", "What is a 'demographic dividend'?", listOf("Rising pollution", "Economic boost from a healthy, skilled young workforce", "Declining schools", "Higher taxes"), 1, "Educated, healthy youth drive innovation and growth."),
        ch("sst_exploring", "Social Science", 14, "Part 2 • Geography", "India's Urban Landscape", "towns, smart cities, migration, public transport, and urban sustainability", "Urbanization", "Growth in the proportion of people living in cities and towns.", "Migration", "Movement of people from one place to another for work or education.", "Sustainable cities prioritize:", listOf("Only traffic jams", "Public transport, green spaces, and waste recycling", "Unplanned sprawl", "Water wastage"), 1, "Green mobility and sanitation improve urban quality of life."),
        ch("sst_exploring", "Social Science", 15, "Part 2 • History", "Cultural Currents: 13th to 17th Centuries", "Bhakti and Sufi traditions, regional literature, music, and art", "Bhakti Movement", "Devotional movement emphasizing love, equality, and direct connection with the divine.", "Sufi Tradition", "Mystical Islamic tradition promoting universal love and humility.", "Both Bhakti and Sufi saints promoted:", listOf("Social division", "Devotion, humility, and human equality", "Wealth hoarding", "Isolation"), 1, "They taught compassion and equality in local languages.")
    )
)

val hindiMalharBook = TextbookBook(
    id = "hindi_malhar",
    subject = "Hindi",
    title = "मल्हार (Malhar)",
    subtitle = "Class 8 Hindi • 10 Chapters",
    intro = "NCERT Class 8 Hindi textbook 'मल्हार' brings together inspiring poems, stories, letters, dohas, plays, and speeches to enrich Hindi expression, values, and grammar.",
    languageTag = "Hindi",
    chapters = listOf(
        ch("hindi_malhar", "Hindi", 1, "कविता", "स्वदेश", "देशप्रेम, कर्तव्यबोध और मातृभूमि के प्रति सम्मान", "स्वदेश", "अपना देश या मातृभूमि जिससे हमारा भावनात्मक जुड़ाव होता है।", "देशप्रेम", "देश की संस्कृति, लोगों और प्रकृति के प्रति निस्वार्थ समर्पण।", "'स्वदेश' पाठ की विधा क्या है?", listOf("कहानी", "कविता", "पत्र", "एकांकी"), 1, "स्वदेश एक देशभक्तिपूर्ण कविता है।"),
        ch("hindi_malhar", "Hindi", 2, "कहानी", "दो गौरैया", "संवेदनशीलता, सह-अस्तित्व और पक्षियों के प्रति करुणा", "संवेदनशीलता", "दूसरों के सुख-दुःख को महसूस करने की कोमल भावना।", "सह-अस्तित्व", "सभी प्राणियों के साथ मिलजुलकर शांति से रहना।", "'दो गौरैया' पाठ किस विधा में लिखा गया है?", listOf("कहानी", "दोहे", "निबंध", "भाषण"), 0, "यह करुणा और सह-अस्तित्व पर आधारित कहानी है।"),
        ch("hindi_malhar", "Hindi", 3, "कविता", "एक आशीर्वाद", "सकारात्मक सोच, आशा और कल्याणकारी भावनाएँ", "आशीर्वाद", "किसी के कल्याण, सफलता और सुख के लिए सच्ची शुभकामना।", "आशावाद", "कठिन समय में भी उज्ज्वल भविष्य पर विश्वास रखना।", "कविता 'एक आशीर्वाद' हमें क्या सिखाती है?", listOf("निराशा", "सकारात्मकता और शुभकामनाएँ देना", "आलस्य", "क्रोध"), 1, "सच्चा आशीर्वाद मन को साहस और आशा देता है।"),
        ch("hindi_malhar", "Hindi", 4, "पत्र", "हरिद्वार", "यात्रा-वर्णन, पत्र-लेखन शैली और सांस्कृतिक महत्व", "पत्र-लेखन", "अपने विचार और अनुभव किसी प्रियजन को लिखकर पहुँचाने की कला।", "यात्रा-वृत्तांत", "किसी स्थान की यात्रा के अनुभवों का रोचक वर्णन।", "'हरिद्वार' पाठ किस विधा में है?", listOf("नाटक", "पत्र", "दोहे", "कविता"), 1, "यह एक पत्र शैली का पाठ है।"),
        ch("hindi_malhar", "Hindi", 5, "दोहे", "कबीर के दोहे", "नैतिक मूल्य, मधुर वाणी, अहंकार त्याग और सत्संगति", "दोहा", "दो पंक्तियों का छंद जिसमें गहरा जीवन-संदेश छिपा हो।", "सत्संगति", "अच्छे और समझदार लोगों की संगति।", "कबीरदास जी के अनुसार हमारी वाणी कैसी होनी चाहिए?", listOf("कठोर", "मीठी और विनम्र", "अहंकारी", "धीमी"), 1, "मीठी वाणी दूसरों को और स्वयं को शीतलता देती है।"),
        ch("hindi_malhar", "Hindi", 6, "कहानी", "एक टोकरी भर मिट्टी", "न्याय, संवेदना, स्वाभिमान और सामाजिक चेतना", "स्वाभिमान", "अपने आत्मसम्मान और सच्चाई पर अडिग रहना।", "सहानुभूति", "किसी की पीड़ा को समझकर सहायता का भाव रखना।", "'एक टोकरी भर मिट्टी' कहानी किस मुख्य मूल्य को दर्शाती है?", listOf("लालच", "न्याय और मानवीय संवेदना", "ईर्ष्या", "क्रोध"), 1, "यह कहानी संवेदना और न्याय की भावना जगाती है।"),
        ch("hindi_malhar", "Hindi", 7, "कविता", "मत बाँधो", "स्वतंत्रता, रचनात्मक उड़ान और बंधनों से मुक्ति", "स्वतंत्रता", "अपने विचारों और कर्तव्यों के अनुसार आगे बढ़ने की आज़ादी।", "सृजन", "नए विचारों और कला का निर्माण करना।", "'मत बाँधो' पाठ की विधा क्या है?", listOf("कविता", "पत्र", "जीवनी", "एकांकी"), 0, "यह स्वतंत्र चिंतन को प्रेरित करने वाली कविता है।"),
        ch("hindi_malhar", "Hindi", 8, "एकांकी", "नए मेहमान", "हास्य-व्यंग्य, संवाद शैली और सामाजिक परिदृश्य", "एकांकी", "एक ही अंक (दृश्य-समूह) में प्रस्तुत होने वाला छोटा नाटक।", "हास्य-व्यंग्य", "हँसी के माध्यम से सामाजिक बातों पर मीठी टिप्पणी।", "'नए मेहमान' किस विधा का पाठ है?", listOf("एकांकी / नाटक", "दोहा", "कविता", "पत्र"), 0, "यह संवादप्रधान एकांकी है।"),
        ch("hindi_malhar", "Hindi", 9, "कहानी / लेख", "आदमी का अनुपात", "मानवता, संतुलन और सच्चे मानवीय गुणों का मूल्यांकन", "मानवता", "दया, न्याय, प्रेम और सहयोग पर आधारित उच्च गुण।", "अनुपात", "दो मात्राओं या मूल्यों की संतुलित तुलना।", "सच्ची महानता किससे मापी जाती है?", listOf("केवल धन से", "विचारों, कर्मों और मानवता से", "अहंकार से", "दिखावे से"), 1, "चरित्र और करुणा ही असली पहचान है।"),
        ch("hindi_malhar", "Hindi", 10, "भाषण-अंश", "तरुण के स्वप्न", "युवा शक्ति, लक्ष्य निर्धारण, साहस और राष्ट्र निर्माण", "तरुण", "ऊर्जावान और उत्साही युवा।", "उद्बोधन", "किसी को महान लक्ष्य के लिए प्रेरित करने वाला भाषण।", "'तरुण के स्वप्न' किस विधा में है?", listOf("भाषण-अंश / उद्बोधन", "कविता", "पत्र", "दोहे"), 0, "यह युवाओं को प्रेरित करने वाला उद्बोधन है।")
    )
)

val sanskritDeepakamBook = TextbookBook(
    id = "sanskrit_deepakam",
    subject = "Sanskrit",
    title = "दीपकम् (Deepakam)",
    subtitle = "Class 8 Sanskrit • 13 Chapters + Grammar",
    intro = "NCERT Class 8 Sanskrit 'दीपकम्' fosters joyful Sanskrit reading, shlokas, moral fables, Indian heritage, and structured grammar (व्याकरणम्, शब्दरूपाणि, धातुरूपाणि).",
    languageTag = "Sanskrit",
    chapters = listOf(
        ch("sanskrit_deepakam", "Sanskrit", 1, "अध्यायः १", "संगच्छध्वं संवदध्वम्", "unity, harmonious dialogue, and Vedic teamwork message", "संगच्छध्वम्", "आओ हम सब साथ मिलकर चलें (Let us move together).", "संवदध्वम्", "आओ हम सब मधुर संवाद करें (Let us speak in harmony).", "'संगच्छध्वम्' शब्द का क्या अर्थ है?", listOf("साथ बैठो", "साथ चलो", "दूर जाओ", "चुप रहो"), 1, "यह ऋग्वेद के संगठन सूक्त से प्रेरित है।"),
        ch("sanskrit_deepakam", "Sanskrit", 2, "अध्यायः २", "अल्पानामपि वस्तूनां संहतिः कार्यसाधिका", "strength in unity even among small beings", "संहतिः", "एकता या संगठन (Unity).", "कार्यसाधिका", "कार्य को सिद्ध करने वाली (Accomplishes tasks).", "छोटी वस्तुओं की भी क्या कार्य सिद्ध करती है?", listOf("अकेलापन", "संहतिः (एकता)", "आलस्य", "क्रोध"), 1, "एकता में बड़ी से बड़ी शक्ति होती है।"),
        ch("sanskrit_deepakam", "Sanskrit", 3, "अध्यायः ३", "सुभाषितरसं पीत्वा जीवनं सफलं कुरु", "wisdom verses (subhashitas) for ethical living", "सुभाषितम्", "सुंदर और ज्ञानवर्धक वचन (Well-spoken wisdom).", "जीवनम्", "सार्थक और सदाचारी जीवन।", "'सुभाषितम्' का अर्थ क्या होता है?", listOf("कठोर वचन", "सुंदर व ज्ञानवर्धक वचन", "मौन", "गीत"), 1, "सु (सुंदर) + भाषितम् (कहा गया)।"),
        ch("sanskrit_deepakam", "Sanskrit", 4, "अध्यायः ४", "प्रणम्य देशभक्तोऽयं गोपबन्धुर्महामनाः", "selfless service and patriotism of Gopabandhu Das", "महामनाः", "उदार और महान हृदय वाला।", "देशभक्तः", "देश से प्रेम और सेवा करने वाला।", "गोपबन्धुः किस गुण के लिए प्रसिद्ध हैं?", listOf("स्वार्थ", "देशभक्ति और लोकसेवा", "आलस्य", "क्रोध"), 1, "उत्कलमणि गोपबन्धु दास महान समाजसेवी थे।"),
        ch("sanskrit_deepakam", "Sanskrit", 5, "अध्यायः ५", "गीता सुगीता कर्तव्या", "duty, calmness, and timeless wisdom from the Bhagavad Gita", "कर्तव्यम्", "निष्काम भाव से किया जाने वाला उचित कार्य।", "सुगीता", "भली-भाँति पढ़ने व मनन करने योग्य।", "इस अध्याय का केंद्रीय ग्रंथ कौन सा है?", listOf("श्रीमद्भगवद्गीता", "शब्दकोश", "भूगोल", "अर्थशास्त्र"), 0, "गीता कर्तव्य और समत्व का मार्ग सिखाती है।"),
        ch("sanskrit_deepakam", "Sanskrit", 6, "अध्यायः ६", "डिजिभारतम् – युगपरिवर्तनम्", "digital India, paperless learning, and responsible technology", "डिजिभारतम्", "डिजिटल तकनीक से सशक्त आधुनिक भारत।", "युगपरिवर्तनम्", "समय और कार्यप्रणाली में सकारात्मक बदलाव।", "'डिजिभारतम्' किस विषय से जुड़ा है?", listOf("प्राचीन युद्ध", "डिजिटल तकनीक और आधुनिक भारत", "केवल खेल", "नृत्य"), 1, "यह ऑनलाइन शिक्षा, कैशलेस भुगतान और ई-गवर्नेंस को दर्शाता है।"),
        ch("sanskrit_deepakam", "Sanskrit", 7, "अध्यायः ७", "मञ्जुलमञ्जूषा सुन्दरसुरभाषा", "beauty, precision, and heritage of the Sanskrit language", "सुरभाषा", "संस्कृत भाषा का सम्मानजनक नाम।", "मञ्जुलम्", "मनोरम, मधुर और सुंदर।", "'सुरभाषा' किसे कहा जाता है?", listOf("अंग्रेजी", "संस्कृत भाषा", "फ्रेंच", "लैटिन"), 1, "संस्कृत को देववाणी या सुरभाषा कहा जाता है।"),
        ch("sanskrit_deepakam", "Sanskrit", 8, "अध्यायः ८", "पश्यत कोणमैशान्यं भारतस्य मनोहरम्", "natural beauty and culture of Northeast India", "ऐशान्यम्", "उत्तर-पूर्व दिशा (Northeast).", "मनोहरम्", "मन को हरने वाला सुंदर दृश्य।", "'ऐशान्य कोण' भारत के किस क्षेत्र को दर्शाता है?", listOf("पश्चिम", "उत्तर-पूर्व (Northeast)", "दक्षिण", "मध्य"), 1, "ईशान कोण उत्तर-पूर्व दिशा होती है।"),
        ch("sanskrit_deepakam", "Sanskrit", 9, "अध्यायः ९", "कोऽरुक् ? कोऽरुक् ? कोऽरुक् ?", "three golden rules of health: balanced diet, exercise, right conduct", "हितभुक्", "स्वास्थ्य के लिए हितकारी भोजन करने वाला।", "मितभुक्", "आवश्यकतानुसार संतुलित भोजन करने वाला।", "निरोग (अरुक्) रहने के लिए कौन सा सूत्र आवश्यक है?", listOf("अधिक खाना", "हितभुक्, मितभुक्, ऋतभुक्", "देर से सोना", "आलस्य"), 1, "आयुर्वेद का यह सूत्र संतुलित जीवन सिखाता है।"),
        ch("sanskrit_deepakam", "Sanskrit", 10, "अध्यायः १०", "सन्निमित्ते वरं त्यागः (कः-भागः)", "noble sacrifice for a righteous cause (Part 1)", "सन्निमित्तम्", "श्रेष्ठ और धर्मपूर्ण उद्देश्य।", "त्यागः", "बड़े हित के लिए अपना लाभ छोड़ना।", "'वरं त्यागः' किसके लिए श्रेष्ठ माना गया है?", listOf("स्वार्थ", "सन्निमित्त (शुभ उद्देश्य)", "क्रोध", "ईर्ष्या"), 1, "अच्छे उद्देश्य के लिए त्याग महान होता है।"),
        ch("sanskrit_deepakam", "Sanskrit", 11, "अध्यायः ११", "सन्निमित्ते वरं त्यागः (खः-भागः)", "continuation of noble sacrifice story (Part 2) and moral lesson", "धैर्यम्", "कठिन परिस्थिति में शांत व स्थिर रहना।", "परोपकारः", "दूसरों की भलाई के लिए किया गया कार्य।", "परोपकार का अर्थ क्या है?", listOf("केवल अपना लाभ", "दूसरों की भलाई करना", "झगड़ा करना", "भूल जाना"), 1, "पर (दूसरों) + उपकार (भलाई)।"),
        ch("sanskrit_deepakam", "Sanskrit", 12, "अध्यायः १२", "सम्यग्वर्णप्रयोगेण ब्रह्मलोके महीयते", "correct pronunciation and disciplined use of language", "सम्यक्", "सही, शुद्ध और उचित।", "वर्णप्रयोगः", "अक्षरों और शब्दों का शुद्ध उच्चारण।", "शुद्ध उच्चारण से भाषा कैसी बनती है?", listOf("कठिन", "प्रभावशाली और स्पष्ट", "अस्पष्ट", "नीरस"), 1, "सही उच्चारण अर्थ को स्पष्ट और सुंदर बनाता है।"),
        ch("sanskrit_deepakam", "Sanskrit", 13, "अध्यायः १३", "वर्णोच्चारण-शिक्षा १", "places of articulation (कण्ठ्य, तालव्य, मूर्धन्य, दन्त्य, ओष्ठ्य)", "कण्ठ्यः", "वे वर्ण जिनका उच्चारण गले (कण्ठ) से होता है (अ, क वर्ग, ह)।", "ओष्ठ्यः", "वे वर्ण जिनका उच्चारण होंठों से होता है (उ, प वर्ग)।", "'प, फ, ब, भ, म' का उच्चारण स्थान कौन सा है?", listOf("कण्ठ्य", "ओष्ठ्य (होंठ)", "दन्त्य", "तालव्य"), 1, "प-वर्ग का उच्चारण दोनों होंठों के मेल से होता है।")
    )
)

val ALL_CLASS_8_BOOKS: List<TextbookBook> = listOf(
    englishPoorviBook,
    scienceCuriosityBook,
    mathsGanitaBook,
    socialScienceBook,
    hindiMalharBook,
    sanskritDeepakamBook
)

val ALL_CLASS_8_SUBJECTS = listOf("English", "Science", "Mathematics", "Social Science", "Hindi", "Sanskrit")

fun allQuizQuestions(): List<QuizQuestion> =
    ALL_CLASS_8_BOOKS.flatMap { book -> book.chapters.flatMap { it.mcqs } }

fun dailyQuestionOfTheDay(daySeed: Int): QuizQuestion {
    val all = allQuizQuestions()
    return all[kotlin.math.abs(daySeed) % all.size]
}
