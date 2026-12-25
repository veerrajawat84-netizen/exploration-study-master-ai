package com.example.data

private fun buildChapter(
    bookId: String,
    subject: String,
    number: Int,
    unitLabel: String,
    title: String,
    intro: String,
    explanation: String,
    topics: List<String>,
    defs: List<Pair<String, String>>,
    notes: List<String>,
    qas: List<StudyQA>,
    fibs: List<Pair<String, String>>,
    tfs: List<Pair<String, Boolean>>,
    matches: List<Pair<String, String>>,
    revisions: List<String>,
    mcqs: List<QuizQuestion>
) = TextbookChapter(
    bookId = bookId,
    subject = subject,
    number = number,
    unitLabel = unitLabel,
    title = title,
    introduction = intro,
    explanation = explanation,
    keyTopics = topics,
    definitions = defs,
    shortNotes = notes,
    importantQuestions = qas,
    fillInBlanks = fibs,
    trueFalse = tfs,
    matchPairs = matches,
    revisionNotes = revisions,
    mcqs = mcqs
)

private fun genericCh(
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
) = buildChapter(
    bookId = bookId,
    subject = subject,
    number = number,
    unitLabel = unit,
    title = title,
    intro = "This chapter in NCERT Class 8 $subject introduces \"$title\" with a focus on $focus.",
    explanation = "$title helps Class 8 learners understand $focus through observation, examples, and structured reasoning. Focus on understanding the core terms ($term1 and $term2), connecting ideas with real-world Indian contexts, and practicing exam-ready answers of 1, 2, 3, and 5 marks. Use the AI Explain button below whenever you want a simpler breakdown in Hindi, English, or Hinglish.",
    topics = listOf("Core idea of $title", term1, term2, "Real-life applications"),
    defs = listOf(term1 to def1, term2 to def2),
    notes = listOf(
        "Core theme: $focus.",
        "$term1 — $def1",
        "$term2 — $def2",
        "Always write answers with clear headings, neat examples, and key terms underlined for exams."
    ),
    qas = listOf(
        StudyQA("Define $term1.", def1, 1, "Important"),
        StudyQA("What is the main focus of \"$title\"?", "It focuses on $focus, highlighting $term1 and $term2 with relatable examples.", 2, "Short"),
        StudyQA("Distinguish briefly between $term1 and $term2.", "$term1 means $def1 In contrast, $term2 refers to $def2", 3, "Short"),
        StudyQA("Explain the importance of studying \"$title\" in Class 8 $subject.", "Studying \"$title\" builds foundational thinking about $focus. It develops observation, analytical writing, and exam readiness by linking $term1 with $term2 through structured reasoning and practical examples.", 5, "Long")
    ),
    fibs = listOf(
        "The central theme of Chapter $number is _______." to focus,
        "_______ refers to ${def1.lowercase()}" to term1
    ),
    tfs = listOf(
        "\"$title\" is Chapter $number of Class 8 $subject." to true,
        "$term1 and $term2 are unrelated to this chapter." to false
    ),
    matches = listOf(
        term1 to def1.take(45),
        term2 to def2.take(45),
        "Chapter $number" to title
    ),
    revisions = listOf(
        "Revise the definition of $term1 and $term2.",
        "Recall the key theme: $focus.",
        "Attempt the chapter MCQ test and bookmark tough questions."
    ),
    mcqs = listOf(
        QuizQuestion("${bookId}_c${number}_q1", subject, title, mcqQ, mcqOpts, mcqAns, mcqExp),
        QuizQuestion(
            "${bookId}_c${number}_q2",
            subject,
            title,
            "Which term best matches: $def1",
            listOf(term1, term2, "None of these", "Unrelated concept"),
            0,
            "$term1 is defined as: $def1"
        )
    )
)

val englishPoorviBook = TextbookBook(
    id = "english_poorvi",
    subject = "English",
    title = "Poorvi",
    subtitle = "Class 8 English • 5 Units • 15 Chapters",
    intro = "NCERT Class 8 English textbook 'Poorvi' (NCF-SE 2023) builds reading comprehension, vocabulary, literary appreciation, empathy, scientific curiosity, and grammar across five rich thematic units.",
    languageTag = "English",
    chapters = listOf(
        buildChapter(
            bookId = "english_poorvi",
            subject = "English",
            number = 1,
            unitLabel = "Unit 1: Wit and Wisdom",
            title = "The Wit that Won Hearts",
            intro = "A witty story celebrating intelligence, quick thinking, and graceful problem-solving over brute force.",
            explanation = "In 'The Wit that Won Hearts', learners explore how cleverness combined with kindness wins respect and solves conflicts peacefully. Pay close attention to dialogue, character traits, idioms, and how humour defuses tense situations. For exams, describe events in sequence and quote key character qualities.",
            topics = listOf("Character analysis", "Wit vs strength", "Context-based vocabulary", "Dialogue comprehension"),
            defs = listOf(
                "Wit" to "The ability to use clever, quick thinking and humour effectively.",
                "Wisdom" to "Good judgement gained through experience, reflection, and empathy."
            ),
            notes = listOf(
                "Theme: Intelligence and tact triumph over arrogance.",
                "Notice how concise speech makes arguments persuasive.",
                "Vocabulary practice: identify synonyms, antonyms, and phrasal verbs from context."
            ),
            qas = listOf(
                StudyQA("What is meant by 'wit'?", "Wit is the quick, clever use of intelligence and humour to solve situations gracefully.", 1, "Important"),
                StudyQA("Why is wit often stronger than physical force?", "Wit resolves problems peacefully, wins trust, and prevents unnecessary conflict.", 2, "Short"),
                StudyQA("Write a short character sketch highlighting the importance of tact.", "A tactful person listens carefully, speaks respectfully, observes details, and chooses words that calm anger while achieving a fair solution.", 3, "Short"),
                StudyQA("How does 'The Wit that Won Hearts' connect intelligence with kindness?", "True wit is never cruel. In the chapter, clever thinking is paired with empathy and respect, showing that wisdom guides intelligence toward solutions that benefit everyone and earn lasting respect.", 5, "Long")
            ),
            fibs = listOf(
                "Quick, clever thinking combined with humour is called _______." to "wit",
                "Unit 1 of Poorvi focuses on Wit and _______." to "Wisdom"
            ),
            tfs = listOf(
                "Wit is only about making fun of others." to false,
                "Empathy strengthens clever problem-solving." to true
            ),
            matches = listOf("Wit" to "Clever quick thinking", "Tact" to "Sensitivity in dealing with others", "Wisdom" to "Sound judgement"),
            revisions = listOf("Highlight key character traits.", "Review idioms & past-tense verbs.", "Practice 3-mark character sketch answers."),
            mcqs = listOf(
                QuizQuestion("ep1_q1", "English", "The Wit that Won Hearts", "Which quality helps win hearts alongside cleverness?", listOf("Arrogance", "Kindness and tact", "Loud anger", "Silence always"), 1, "Wit combined with kindness and tact earns genuine respect."),
                QuizQuestion("ep1_q2", "English", "The Wit that Won Hearts", "Unit 1 of Class 8 Poorvi is titled:", listOf("Environment", "Mystery and Magic", "Wit and Wisdom", "Values and Dispositions"), 2, "Unit 1 covers Wit and Wisdom.")
            )
        ),
        genericCh("english_poorvi", "English", 2, "Unit 1: Wit and Wisdom", "A Concrete Example", "careful observation, practical thinking, and clarity in communication", "Anecdote", "A short, amusing or interesting story about a real incident or person.", "Moral", "The lesson or principle taught by a story or experience.", "What makes an example 'concrete'?", listOf("Vague and imaginary", "Clear, real, and specific", "Very long", "Unrelated"), 1, "A concrete example is grounded in specific, observable details."),
        genericCh("english_poorvi", "English", 3, "Unit 1: Wit and Wisdom", "Wisdom Paves the Way", "how thoughtful choices and fairness guide difficult journeys", "Judgement", "The ability to make considered decisions carefully.", "Foresight", "Thinking ahead about future outcomes before acting.", "What is the closest meaning of 'foresight'?", listOf("Forgetting", "Planning ahead wisely", "Moving slowly", "Arguing"), 1, "Foresight means anticipating future consequences."),
        genericCh("english_poorvi", "English", 4, "Unit 2: Values and Dispositions", "A Tale of Valour: Major Somnath Sharma and the Battle of Badgam", "courage, duty, sacrifice, and India's first Param Vir Chakra recipient", "Valour", "Great courage in the face of extreme danger.", "Param Vir Chakra", "India's highest military decoration awarded for exceptional bravery.", "Major Somnath Sharma was awarded which highest gallantry honour?", listOf("Padma Shri", "Param Vir Chakra", "Bharat Ratna", "Dronacharya Award"), 1, "Major Somnath Sharma was the first recipient of the Param Vir Chakra."),
        genericCh("english_poorvi", "English", 5, "Unit 2: Values and Dispositions", "Somebody's Mother", "compassion, kindness toward the elderly, and everyday empathy in poetry", "Empathy", "Understanding and sharing the feelings of another person.", "Rhyme Scheme", "The ordered pattern of rhymes at the end of poem lines.", "Which value is celebrated in the poem 'Somebody's Mother'?", listOf("Greed", "Compassion for elders", "Rivalry", "Indifference"), 1, "The poem celebrates helping an elderly woman with genuine compassion."),
        genericCh("english_poorvi", "English", 6, "Unit 2: Values and Dispositions", "Verghese Kurien — I Too Had A Dream", "the White Revolution, cooperative farming, and visionary leadership", "White Revolution", "Operation Flood, which made India a leading producer of milk.", "Cooperative", "An organization owned and run jointly by members who share benefits.", "Dr. Verghese Kurien is famously known as the father of which movement?", listOf("Green Revolution", "White Revolution", "Blue Revolution", "Digital Mission"), 1, "Dr. Kurien led Operation Flood (White Revolution) and Amul."),
        genericCh("english_poorvi", "English", 7, "Unit 3: Mystery and Magic", "The Case of the Fifth Word", "detective reasoning, clues, and logical deduction", "Deduction", "Reaching a conclusion by reasoning from known evidence.", "Clue", "A piece of evidence that helps solve a mystery.", "What helps a detective solve a mystery reliably?", listOf("Guessing blindly", "Logical deduction from clues", "Ignoring facts", "Rushing"), 1, "Careful observation and logical deduction lead to accurate answers."),
        genericCh("english_poorvi", "English", 8, "Unit 3: Mystery and Magic", "The Magic Brush of Dreams", "imagination, generosity, and using talent for social good", "Imagination", "The creative power to form new ideas and images in the mind.", "Generosity", "Willingness to give and share freely without selfishness.", "In 'The Magic Brush of Dreams', how should special talent be used?", listOf("Selfishly", "To help people in need", "Hidden away", "For boasting"), 1, "The story emphasises generosity and helping others."),
        genericCh("english_poorvi", "English", 9, "Unit 3: Mystery and Magic", "Spectacular Wonders", "natural marvels, curiosity, and vivid descriptive writing", "Imagery", "Descriptive language appealing to sight, sound, touch, smell, or taste.", "Wonder", "A feeling of amazement caused by something extraordinary.", "Which literary device paints vivid pictures for the reader?", listOf("Imagery", "Typo", "Index", "Footnote"), 0, "Imagery appeals directly to the senses."),
        genericCh("english_poorvi", "English", 10, "Unit 4: Environment", "The Cherry Tree", "patience, nurturing nature, and resilience of a small sapling", "Resilience", "The ability to recover and keep growing after setbacks.", "Sapling", "A young tree starting to grow from a seed.", "What quality allows a tiny sapling to survive harsh weather?", listOf("Carelessness", "Resilience and care", "Anger", "Darkness"), 1, "Patience, care, and resilience help living things thrive."),
        genericCh("english_poorvi", "English", 11, "Unit 4: Environment", "Harvest Hymn", "gratitude toward nature, sunlight, rain, and farmers", "Hymn", "A song or poem of praise and gratitude.", "Harvest", "The season and process of gathering ripe crops.", "What central emotion is expressed in 'Harvest Hymn'?", listOf("Fear", "Gratitude for nature's bounty", "Jealousy", "Boredom"), 1, "Harvest Hymn expresses deep thankfulness for rain, sun, and crops."),
        genericCh("english_poorvi", "English", 12, "Unit 4: Environment", "Waiting for the Rain", "monsoon anticipation, rural life, and environmental balance", "Monsoon", "The seasonal wind system bringing crucial rainfall to India.", "Drought", "A prolonged period of abnormally low rainfall causing water shortage.", "Why is timely rain crucial for farming communities?", listOf("It stops growth", "It replenishes soil moisture and crops", "It dries rivers", "It causes winter"), 1, "Balanced rainfall sustains soil, groundwater, and harvests."),
        genericCh("english_poorvi", "English", 13, "Unit 5: Science and Curiosity", "Feathered Friend", "science fiction, space habitats, and how small clues save lives", "Science Fiction", "Imaginative storytelling based on scientific concepts and future technology.", "Alert", "A warning signal indicating potential danger.", "What genre does 'Feathered Friend' belong to?", listOf("Folktale", "Science Fiction", "Biography", "Essay"), 1, "It is set in a space station and uses scientific observation."),
        genericCh("english_poorvi", "English", 14, "Unit 5: Science and Curiosity", "Magnifying Glass", "seeing hidden wonder in tiny everyday objects through curiosity", "Observation", "Carefully watching and noticing details to learn more.", "Lens", "A curved transparent piece of glass that bends light to magnify images.", "What does a magnifying glass symbolize in this chapter?", listOf("Boredom", "Curiosity that reveals hidden beauty", "Confusion", "Noise"), 1, "Looking closer transforms ordinary things into wonders."),
        genericCh("english_poorvi", "English", 15, "Unit 5: Science and Curiosity", "Bibha Chowdhuri: The Beam of Light that Lit the Path for Women in Indian Science", "pioneering Indian physicist Bibha Chowdhuri and cosmic ray research", "Cosmic Rays", "High-energy radiation particles arriving from outer space.", "Trailblazer", "A pioneer who opens a new path for others to follow.", "Bibha Chowdhuri made pioneering contributions in which field?", listOf("Botany", "Cosmic ray physics", "Economics", "Archaeology"), 1, "She was a trailblazing Indian physicist known for cosmic ray studies.")
    )
)

val scienceCuriosityBook = TextbookBook(
    id = "science_curiosity",
    subject = "Science",
    title = "Curiosity",
    subtitle = "Class 8 Science • 13 Chapters",
    intro = "NCERT Class 8 Science textbook 'Curiosity' encourages inquiry-based experiments across Biology, Physics, Chemistry, Astronomy, and Ecology.",
    languageTag = "English",
    chapters = listOf(
        genericCh("science_curiosity", "Science", 1, "Inquiry", "Exploring the Investigative World of Science", "scientific method, hypothesis testing, fair experiments, and variables", "Hypothesis", "A testable prediction made before conducting an experiment.", "Variable", "A factor in an experiment that can change or be controlled.", "Which step comes right after forming a testable question in science?", listOf("Ignoring results", "Forming a hypothesis", "Publishing immediately", "Changing all variables"), 1, "A hypothesis gives a testable prediction to investigate."),
        genericCh("science_curiosity", "Science", 2, "Life Science", "The Invisible Living World: Beyond Our Naked Eye", "microorganisms, cells, bacteria, fungi, protozoa, and microscopes", "Cell", "The basic structural and functional unit of all living organisms.", "Microorganism", "A tiny living organism visible only under a microscope.", "Which instrument allows us to observe cells and bacteria?", listOf("Barometer", "Microscope", "Thermometer", "Compass"), 1, "Microscopes magnify microscopic organisms many times."),
        genericCh("science_curiosity", "Science", 3, "Health", "Health: The Ultimate Treasure", "physical, mental & social health, immunity, vaccines, and hygiene", "Immunity", "The body's natural ability to resist infections and diseases.", "Vaccine", "A preparation that trains the immune system to fight specific diseases.", "Health includes which three dimensions?", listOf("Height, weight, age", "Physical, mental, and social well-being", "Food, water, air", "Sleep, play, TV"), 1, "WHO defines health as physical, mental, and social well-being."),
        buildChapter(
            bookId = "science_curiosity",
            subject = "Science",
            number = 4,
            unitLabel = "Physics",
            title = "Electricity: Magnetic and Heating Effects",
            intro = "Explore how electric current produces heat in appliances and magnetism in electromagnets.",
            explanation = "When electric current passes through a conducting wire, it produces two remarkable effects: the heating effect (used in irons, heaters, and safety fuses) and the magnetic effect (used in electromagnets, electric bells, and motors). Stronger electromagnets are created by increasing coil turns or current strength and using a soft iron core.",
            topics = listOf("Heating effect of current", "Electric fuse & MCB", "Oersted's discovery", "Electromagnets"),
            defs = listOf(
                "Electromagnet" to "A temporary magnet created by passing electric current through a coil wound around a soft iron core.",
                "Heating Effect" to "Conversion of electrical energy into heat energy when current flows through resistance wire."
            ),
            notes = listOf(
                "Nichrome wire has high resistance and is used in heating elements.",
                "A fuse wire has a low melting point so it melts safely during overload.",
                "Soft iron core makes an electromagnet strong yet temporary."
            ),
            qas = listOf(
                StudyQA("Why is a soft iron core used in electromagnets?", "Soft iron gains strong magnetism quickly when current flows and loses it immediately when switched off.", 2, "Important"),
                StudyQA("Name two devices using the heating effect of electric current.", "Electric iron and electric room heater (also geyser, toaster).", 1, "Short"),
                StudyQA("How can we increase the strength of an electromagnet?", "By increasing the number of turns in the coil, increasing the electric current, or using a soft iron core.", 3, "Short"),
                StudyQA("Explain the working and importance of an electric fuse.", "An electric fuse is a safety device made of a thin wire with a low melting point connected in series. During short circuits or overloading, excess current heats and melts the fuse wire, breaking the circuit and preventing fires or appliance damage.", 5, "Long")
            ),
            fibs = listOf("A temporary magnet made with electric current is an _______." to "electromagnet", "A fuse wire has a _______ melting point." to "low"),
            tfs = listOf("Increasing turns in a coil strengthens an electromagnet." to true, "Fuse wires should have a very high melting point." to false),
            matches = listOf("Electric Iron" to "Heating effect", "Electric Bell" to "Magnetic effect", "Safety Fuse" to "Low melting point"),
            revisions = listOf("Compare permanent magnets vs electromagnets.", "Remember Nichrome = heater, Soft iron = electromagnet.", "Revise circuit symbols."),
            mcqs = listOf(
                QuizQuestion("sc4_q1", "Science", "Electricity: Magnetic and Heating Effects", "Which core material is preferred for making an electromagnet?", listOf("Plastic", "Soft iron", "Wood", "Glass"), 1, "Soft iron magnetizes and demagnetizes easily."),
                QuizQuestion("sc4_q2", "Science", "Electricity: Magnetic and Heating Effects", "Which property makes a fuse wire effective for safety?", listOf("High melting point", "Low melting point", "Magnetic core", "Plastic coating"), 1, "A low melting point allows it to melt quickly during overload.")
            )
        ),
        genericCh("science_curiosity", "Science", 5, "Physics", "Exploring Forces", "push, pull, contact & non-contact forces, friction, gravity, and magnetism", "Force", "A push or pull that can change an object's motion, speed, direction, or shape.", "Friction", "A contact force that opposes relative motion between two surfaces.", "Which of these is a non-contact force?", listOf("Muscular force", "Friction", "Gravitational force", "Tension"), 2, "Gravity acts at a distance without physical contact."),
        genericCh("science_curiosity", "Science", 6, "Earth & Physics", "Pressure, Winds, Storms, and Cyclones", "pressure = force/area, atmospheric pressure, wind patterns, and cyclone safety", "Pressure", "Force acting per unit area (P = F / A), measured in Pascals (Pa).", "Cyclone", "A violent rotating storm system forming around a low-pressure center over warm oceans.", "Winds always move from regions of:", listOf("Low pressure to high pressure", "High pressure to low pressure", "Cold poles only", "Clouds to ground"), 1, "Air flows from high-pressure zones toward low-pressure zones."),
        genericCh("science_curiosity", "Science", 7, "Chemistry", "Particulate Nature of Matter", "tiny moving particles in solids, liquids, and gases; diffusion & spacing", "Diffusion", "Intermixing of particles of two substances on their own.", "Interparticle Space", "Empty space present between constituent particles of matter.", "In which state of matter are particles packed most tightly?", listOf("Gas", "Liquid", "Solid", "Plasma"), 2, "Solids have strong attraction and minimal interparticle space."),
        genericCh("science_curiosity", "Science", 8, "Chemistry", "Nature of Matter: Elements, Compounds, and Mixtures", "pure substances vs mixtures, chemical symbols, compounds vs physical mixes", "Element", "A pure substance made of only one type of atom.", "Compound", "A pure substance formed when two or more elements combine chemically in a fixed ratio.", "Water (H2O) is an example of a:", listOf("Mixture", "Element", "Compound", "Metal"), 2, "Hydrogen and oxygen combine chemically in a fixed ratio."),
        genericCh("science_curiosity", "Science", 9, "Chemistry", "The Amazing World of Solutes, Solvents, and Solutions", "dissolving, saturation, solubility, concentration, and temperature effects", "Solute", "The substance that gets dissolved in a liquid (e.g., salt or sugar).", "Saturated Solution", "A solution that cannot dissolve any more solute at a given temperature.", "In salt water, water acts as the:", listOf("Solute", "Solvent", "Residue", "Catalyst"), 1, "The medium that dissolves the solute is called the solvent."),
        genericCh("science_curiosity", "Science", 10, "Optics", "Light: Mirrors and Lenses", "reflection, concave/convex mirrors, refraction, and converging/diverging lenses", "Reflection", "Bouncing back of light when it strikes a smooth polished surface.", "Refraction", "Bending of light when passing obliquely from one transparent medium to another.", "Which mirror is commonly used as a rear-view mirror in vehicles?", listOf("Plane mirror", "Concave mirror", "Convex mirror", "Black sheet"), 2, "Convex mirrors give an erect, diminished image with a wider field of view."),
        genericCh("science_curiosity", "Science", 11, "Astronomy", "Keeping Time with the Skies", "rotation, revolution, lunar phases, calendars, and sundials", "Rotation", "Spinning of Earth on its axis causing day and night (24 hours).", "Revolution", "Earth's orbital motion around the Sun causing seasons (~365.25 days).", "What causes the cycle of day and night on Earth?", listOf("Earth's revolution", "Earth's rotation on its axis", "Moon's orbit", "Wind speed"), 1, "One full rotation takes roughly 24 hours."),
        genericCh("science_curiosity", "Science", 12, "Ecology", "How Nature Works in Harmony", "ecosystems, food chains, decomposers, biodiversity, and conservation", "Ecosystem", "A community of living organisms interacting with their non-living environment.", "Decomposer", "Organisms like fungi and bacteria that break down dead matter into nutrients.", "What is the primary source of energy in most ecosystems?", listOf("Soil", "Sunlight", "Rocks", "Plastic"), 1, "Producers capture solar energy through photosynthesis."),
        genericCh("science_curiosity", "Science", 13, "Earth Science", "Our Home: Earth, a Unique Life Sustaining Planet", "atmosphere, water, magnetic field, greenhouse balance, and protecting Earth", "Atmosphere", "The protective blanket of gases surrounding Earth.", "Ozone Layer", "A region in the stratosphere that absorbs harmful UV radiation.", "Which layer protects Earth from harmful ultraviolet rays?", listOf("Troposphere", "Ozone layer", "Crust", "Core"), 1, "Stratospheric ozone blocks most harmful UV rays.")
    )
)

val mathsGanitaBook = TextbookBook(
    id = "maths_ganita",
    subject = "Mathematics",
    title = "Ganita Prakash",
    subtitle = "Class 8 Maths • Part I & II • 14 Chapters",
    intro = "NCERT Class 8 Mathematics 'Ganita Prakash' develops joyful number sense, algebraic reasoning, geometry, proportional thinking, and problem-solving across 14 chapters (Part I & Part II).",
    languageTag = "English",
    chapters = listOf(
        buildChapter(
            bookId = "maths_ganita",
            subject = "Mathematics",
            number = 1,
            unitLabel = "Part I",
            title = "A Square and a Cube",
            intro = "Discover patterns in square numbers, square roots, cube numbers, and cube roots.",
            explanation = "A square number equals n × n (n²), and a cube number equals n × n × n (n³). Key shortcut: perfect squares never end in 2, 3, 7, or 8, and always end in an even number of zeros. The sum of the first n odd natural numbers is always n²! Prime factorization helps find both square roots (pair identical primes) and cube roots (group primes in triplets).",
            topics = listOf("Perfect squares & properties", "Finding square roots", "Hardy-Ramanujan & cube patterns", "Prime factorization for cube roots"),
            defs = listOf(
                "Square Number" to "An integer obtained by multiplying a number by itself (e.g., 16 = 4²).",
                "Cube Number" to "An integer obtained by multiplying a number by itself three times (e.g., 27 = 3³)."
            ),
            notes = listOf(
                "1 + 3 + 5 + ... (n odd terms) = n².",
                "A perfect square never ends in 2, 3, 7, or 8.",
                "To find cube root by prime factorization, take one prime from each group of three."
            ),
            qas = listOf(
                StudyQA("Find the square root of 144.", "144 = 2×2 × 2×2 × 3×3 ⇒ √144 = 2 × 2 × 3 = 12.", 1, "Important"),
                StudyQA("What is the cube root of 512?", "512 = 2^9 = (2×2×2)^3 ⇒ ∛512 = 8.", 2, "Short"),
                StudyQA("Explain why 2, 3, 7, and 8 cannot be the unit digit of a perfect square.", "Checking digits 0–9 squared gives unit digits 0, 1, 4, 9, 6, 5 only. Hence 2, 3, 7, and 8 never appear.", 3, "Short"),
                StudyQA("Find the smallest number by which 256 must be multiplied to obtain a perfect cube, and verify with prime factorization.", "256 = 2^8. Grouping into triplets gives (2³)(2³)(2²). One more factor of 2 completes the third triplet: 256 × 2 = 512 = 8³. Thus the smallest multiplier is 2.", 5, "Long")
            ),
            fibs = listOf("The sum of the first 6 odd natural numbers is _______." to "36", "The cube of 5 is _______." to "125"),
            tfs = listOf("A perfect square can end in digit 7." to false, "∛64 equals 4." to true),
            matches = listOf("12²" to "144", "5³" to "125", "√81" to "9"),
            revisions = listOf("Memorize squares 1–25 and cubes 1–12.", "Practice odd-sum pattern.", "Check unit digits before factorizing."),
            mcqs = listOf(
                QuizQuestion("mg1_q1", "Mathematics", "A Square and a Cube", "Which number CANNOT be a perfect square?", listOf("196", "225", "343", "400"), 2, "343 ends in 3 (and is actually 7³)."),
                QuizQuestion("mg1_q2", "Mathematics", "A Square and a Cube", "What is the value of ∛343?", listOf("6", "7", "8", "9"), 1, "7 × 7 × 7 = 343.")
            )
        ),
        genericCh("maths_ganita", "Mathematics", 2, "Part I", "Power Play", "exponents, laws of indices, negative powers, and scientific notation", "Exponent", "Indicates how many times the base is multiplied by itself (aⁿ).", "Laws of Exponents", "aᵐ × aⁿ = aᵐ⁺ⁿ, aᵐ ÷ aⁿ = aᵐ⁻ⁿ, (aᵐ)ⁿ = aᵐⁿ, a⁰ = 1 (a ≠ 0).", "What is the value of 7⁰?", listOf("0", "1", "7", "Undefined"), 1, "Any non-zero number raised to the power 0 equals 1."),
        genericCh("maths_ganita", "Mathematics", 3, "Part I", "A Story of Numbers", "evolution of number systems, place value, zero, and ancient Indian numerals", "Place Value", "Value of a digit determined by its position in a numeral.", "Zero (Shunya)", "Placeholder and number enabling positional arithmetic developed in India.", "What makes the Hindu-Arabic numeral system powerful?", listOf("No zero", "Positional place value with zero", "Only Roman letters", "No fractions"), 1, "Place value + zero makes arithmetic scalable and compact."),
        genericCh("maths_ganita", "Mathematics", 4, "Part I", "Quadrilaterals", "angle sum (360°), parallelogram, rhombus, rectangle, square, kite, and trapezium", "Quadrilateral", "A closed polygon with 4 sides, 4 vertices, and angle sum 360°.", "Parallelogram", "A quadrilateral whose both pairs of opposite sides are parallel and equal.", "What is the sum of interior angles of any quadrilateral?", listOf("180°", "270°", "360°", "540°"), 2, "A quadrilateral splits into 2 triangles: 2 × 180° = 360°."),
        genericCh("maths_ganita", "Mathematics", 5, "Part I", "Number Play", "divisibility rules (3, 9, 11), parity, cryptarithms, and number puzzles", "Divisibility by 9", "A number is divisible by 9 if the sum of its digits is divisible by 9.", "Parity", "Whether an integer is even or odd.", "Which number is divisible by 9?", listOf("124", "342", "511", "703"), 1, "3 + 4 + 2 = 9, which is divisible by 9."),
        genericCh("maths_ganita", "Mathematics", 6, "Part I", "We Distribute, Yet Things Multiply", "distributive property, multiplying algebraic expressions, and identities", "Distributive Law", "a(b + c) = ab + ac — multiplies each term inside brackets.", "Identity (a+b)²", "a² + 2ab + b² holds true for all values of a and b.", "Expand (x + 3)²:", listOf("x² + 9", "x² + 3x + 9", "x² + 6x + 9", "2x + 6"), 2, "(a+b)² = a² + 2ab + b² ⇒ x² + 6x + 9."),
        genericCh("maths_ganita", "Mathematics", 7, "Part I", "Proportional Reasoning-1", "ratios, unit rate, scaling, and direct proportion word problems", "Direct Proportion", "When x increases, y increases in the same constant ratio (x/y = k).", "Ratio", "Comparison of two quantities of the same unit by division.", "If 5 pens cost ₹60, how much do 8 pens cost?", listOf("₹84", "₹90", "₹96", "₹108"), 2, "1 pen = ₹12 ⇒ 8 × ₹12 = ₹96."),
        genericCh("maths_ganita", "Mathematics", 8, "Part II", "Fractions in Disguise", "equivalent fractions, decimals, percentages, profit, loss, and discounts", "Percentage", "A fraction out of 100 (e.g., 3/4 = 75%).", "Discount", "Reduction offered on the Marked Price (MP − SP).", "What is 25% of 200?", listOf("25", "40", "50", "75"), 2, "(25/100) × 200 = 50."),
        genericCh("maths_ganita", "Mathematics", 9, "Part II", "The Baudhayana-Pythagoras Theorem", "right triangles, hypotenuse, triples, and Baudhayana's geometric proof", "Hypotenuse", "The longest side of a right triangle, opposite the 90° angle.", "Baudhayana-Pythagoras Relation", "In a right triangle with legs a, b and hypotenuse c: a² + b² = c².", "If the legs of a right triangle are 6 cm and 8 cm, the hypotenuse is:", listOf("9 cm", "10 cm", "12 cm", "14 cm"), 1, "6² + 8² = 36 + 64 = 100 ⇒ √100 = 10 cm."),
        genericCh("maths_ganita", "Mathematics", 10, "Part II", "Proportional Reasoning-2", "inverse proportion, compound interest basics, and rate comparisons", "Inverse Proportion", "When one quantity increases, the other decreases so xy = k.", "Simple Interest", "SI = (P × R × T) / 100.", "If 4 workers finish a task in 6 days, how many days for 8 workers?", listOf("12 days", "3 days", "4 days", "2 days"), 1, "Inverse proportion: 4 × 6 = 8 × d ⇒ d = 3 days."),
        genericCh("maths_ganita", "Mathematics", 11, "Part II", "Exploring Some Geometric Themes", "symmetry, tessellations, polyhedra, and visual reasoning", "Tessellation", "Tiling a plane completely with shapes without gaps or overlaps.", "Regular Polygon", "A polygon with all sides equal and all interior angles equal.", "Which shape tiles a flat floor cleanly without gaps?", listOf("Circle", "Regular hexagon", "Regular pentagon", "Heart"), 1, "Interior angle 120° divides 360° evenly (3 hexagons meet at a vertex)."),
        genericCh("maths_ganita", "Mathematics", 12, "Part II", "Tales by Dots and Lines", "data handling, line graphs, bar charts, pie charts, and reading trends", "Line Graph", "Displays continuous data points connected to show trends over time.", "Mean", "Sum of all observations divided by the total number of observations.", "What is the mean of 4, 6, 8, and 10?", listOf("6", "7", "8", "9"), 1, "(4+6+8+10)/4 = 28/4 = 7."),
        genericCh("maths_ganita", "Mathematics", 13, "Part II", "Algebra Play", "linear equations, framing puzzles, factorization, and balancing steps", "Linear Equation", "An algebraic equation where the highest power of the variable is 1.", "Transpose", "Moving a term across '=' while reversing its sign.", "Solve: 3x − 5 = 10", listOf("x = 3", "x = 5", "x = 15", "x = 2"), 1, "3x = 15 ⇒ x = 5."),
        genericCh("maths_ganita", "Mathematics", 14, "Part II", "Area", "area of trapezium, rhombus, polygons, and surface/composite figures", "Area of Trapezium", "½ × (sum of parallel sides) × height.", "Area of Rhombus", "½ × d₁ × d₂ (half the product of diagonals).", "Find the area of a rhombus with diagonals 10 cm and 8 cm:", listOf("80 cm²", "40 cm²", "18 cm²", "36 cm²"), 1, "½ × 10 × 8 = 40 cm².")
    )
)
