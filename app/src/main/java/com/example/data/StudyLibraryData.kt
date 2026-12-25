package com.example.data

val STARTER_FLASHCARDS: List<SeedFlashcard> = listOf(
    SeedFlashcard("Mathematics", "(a + b)²", "a² + 2ab + b²", "Binomial square identity"),
    SeedFlashcard("Mathematics", "Baudhayana-Pythagoras Theorem", "a² + b² = c² (right triangle)", "c is the hypotenuse"),
    SeedFlashcard("Mathematics", "Area of a Trapezium", "½ × (a + b) × h", "a, b parallel sides; h height"),
    SeedFlashcard("Mathematics", "Simple Interest Formula", "SI = (P × R × T) / 100", "Principal, Rate, Time"),
    SeedFlashcard("Science", "Pressure Formula", "Pressure = Force / Area (Pa)", "Measured in Pascals"),
    SeedFlashcard("Science", "Electromagnet Core", "Soft iron core inside a current-carrying coil", "Temporary yet strong"),
    SeedFlashcard("Science", "Saturated Solution", "Cannot dissolve more solute at that temperature", "Heating often increases solubility"),
    SeedFlashcard("Science", "Decomposers", "Fungi & bacteria that recycle dead organic matter", "Keep ecosystems clean"),
    SeedFlashcard("English", "Resilience", "Ability to recover quickly after hardship", "Noun • Poorvi Unit 4"),
    SeedFlashcard("English", "Empathy", "Understanding and sharing another's feelings", "Noun • Somebody's Mother"),
    SeedFlashcard("Social Science", "Universal Adult Franchise", "Every citizen aged 18+ has one equal vote", "Democratic cornerstone"),
    SeedFlashcard("Social Science", "4 Factors of Production", "Land, Labour, Capital, Entrepreneurship", "Economics basics"),
    SeedFlashcard("Hindi", "स्वाभिमान", "आत्मसम्मान (Self-respect)", "एक टोकरी भर मिट्टी"),
    SeedFlashcard("Hindi", "सत्संगति", "अच्छे लोगों की संगति (Good company)", "कबीर के दोहे"),
    SeedFlashcard("Sanskrit", "संहतिः", "एकता / संगठन (Unity)", "अध्यायः २ • दीपकम्"),
    SeedFlashcard("Sanskrit", "सुभाषितम्", "सुंदर व ज्ञानवर्धक वचन (Wise saying)", "अध्यायः ३ • दीपकम्")
)

val STUDY_LIBRARY_RESOURCES: List<LibraryResource> = listOf(
    LibraryResource(
        id = "lib_math_formulas",
        subject = "Mathematics",
        title = "Ganita Prakash Complete Formula Sheet",
        category = "Formula Sheet",
        content = """
            • Algebraic Identities:
              (a + b)² = a² + 2ab + b²
              (a − b)² = a² − 2ab + b²
              (a + b)(a − b) = a² − b²

            • Exponents (Power Play):
              aᵐ × aⁿ = aᵐ⁺ⁿ
              aᵐ ÷ aⁿ = aᵐ⁻ⁿ
              (aᵐ)ⁿ = aᵐⁿ
              a⁰ = 1 (a ≠ 0)
              a⁻ⁿ = 1 / aⁿ

            • Geometry & Area:
              Sum of quadrilateral angles = 360°
              Baudhayana-Pythagoras: a² + b² = c²
              Area of Trapezium = ½ × (a + b) × h
              Area of Rhombus = ½ × d₁ × d₂

            • Commercial Maths:
              Simple Interest = (P × R × T) / 100
              Discount = Marked Price − Selling Price
              Direct Proportion: x / y = k
              Inverse Proportion: x × y = k
        """.trimIndent()
    ),
    LibraryResource(
        id = "lib_science_defs",
        subject = "Science",
        title = "Curiosity Quick Revision & Definitions",
        category = "Revision Sheet",
        content = """
            • Cell: Basic structural & functional unit of life.
            • Immunity: Body's defense against infections; strengthened by vaccines.
            • Heating Effect: Current through Nichrome wire converts electricity to heat.
            • Electromagnet: Coil + soft iron core + electric current.
            • Pressure: Force / Area (SI unit: Pascal, Pa).
            • Wind Direction: High pressure → Low pressure.
            • Element vs Compound: Pure single atom type vs chemically bonded fixed ratio.
            • Convex Mirror: Wide field of view, erect & diminished (rear-view mirror).
            • Rotation vs Revolution: Day & night (24h) vs Seasons (365.25 days).
        """.trimIndent()
    ),
    LibraryResource(
        id = "lib_eng_grammar",
        subject = "English",
        title = "Class 8 English Grammar & Writing Toolkit",
        category = "Grammar Guide",
        content = """
            • Active vs Passive Voice:
              Active: Aarav wrote the notes.
              Passive: The notes were written by Aarav.

            • Tenses Snapshot:
              Simple Present: She reads daily.
              Present Continuous: She is reading now.
              Present Perfect: She has read the chapter.

            • Writing Formats:
              Formal Letter: Sender Address → Date → Receiver → Subject → Salutation → Body → Sign-off.
              Diary Entry: Date, Day, Time → Dear Diary → Feelings & Reflection → Name.
              Notice: Box → School Name → NOTICE → Date → Catchy Heading → Who/What/When/Where.
        """.trimIndent()
    ),
    LibraryResource(
        id = "lib_sst_civics",
        subject = "Social Science",
        title = "Civics, History & Geography Key Dates",
        category = "Revision Sheet",
        content = """
            • 1757: Battle of Plassey (British East India Company expansion).
            • 1857: Major Indian Uprising against Company rule.
            • 1947 (15 Aug): India's Independence.
            • 1950 (26 Jan): Constitution of India came into effect.
            • 18 Years: Voting age under Universal Adult Franchise.
            • 3 Organs of Government: Legislature (makes laws), Executive (implements laws), Judiciary (interprets laws & protects rights).
            • 4 Factors of Production: Land, Labour, Capital, Entrepreneurship.
        """.trimIndent()
    ),
    LibraryResource(
        id = "lib_hindi_vyakaran",
        subject = "Hindi",
        title = "मल्हार व्याकरण एवं लेखन सारांश",
        category = "Grammar Guide",
        content = """
            • संज्ञा के भेद: व्यक्तिवाचक, जातिवाचक, भाववाचक।
            • सर्वनाम: संज्ञा के स्थान पर प्रयुक्त होने वाले शब्द (मैं, वह, आप, कौन)।
            • विशेषण: संज्ञा या सर्वनाम की विशेषता बताने वाले शब्द।
            • विलोम उदाहरण: स्वदेश × विदेश, सत्य × असत्य, शांति × अशांति, आशा × निराशा।
            • अनुच्छेद लेखन सूत्र: विषय-परिचय → मुख्य विचार/लाभ → उदाहरण → निष्कर्ष।
        """.trimIndent()
    ),
    LibraryResource(
        id = "lib_sanskrit_grammar",
        subject = "Sanskrit",
        title = "दीपकम् परिशिष्टम् — शब्दरूप व धातुरूप",
        category = "Grammar Guide",
        content = """
            • उच्चारण स्थानानि:
              कण्ठ्य (अ, क वर्ग, ह) | तालव्य (इ, च वर्ग, य, श)
              मूर्धन्य (ऋ, ट वर्ग, र, ष) | दन्त्य (ऌ, त वर्ग, ल, स)
              ओष्ठ्य (उ, प वर्ग)

            • लट् लकार (वर्तमान काल) — पठ् धातु:
              प्रथम पुरुष: पठति | पठतः | पठन्ति
              मध्यम पुरुष: पठसि | पठथः | पठथ
              उत्तम पुरुष: पठामि | पठावः | पठामः

            • सुभाषित सूत्र:
              हितभुक् • मितभुक् • ऋतभुक् = निरोग जीवनम्।
        """.trimIndent()
    ),
    LibraryResource(
        id = "lib_sample_paper",
        subject = "Mathematics",
        title = "Class 8 Half-Yearly Practice Worksheet",
        category = "Sample Paper",
        content = """
            Section A (1 Mark each):
            1. Find √225.   2. Simplify 5⁰ + 3⁰.   3. Sum of angles in a quadrilateral?

            Section B (2 Marks each):
            4. Check if 567 is divisible by 9 with reason.
            5. Expand (x + 4)(x − 4).

            Section C (3 Marks each):
            6. If 6 notebooks cost ₹150, find the cost of 11 notebooks.
            7. Find the hypotenuse of a right triangle with legs 9 cm and 12 cm.

            Section D (5 Marks):
            8. Explain how prime factorization finds ∛1728. Verify your answer by multiplication.
        """.trimIndent()
    )
)
