package com.example.data

enum class MainTab(val label: String) {
    HOME("الرئيسية"),
    EXAMS("الاختبارات"),
    LAB("المختبر العملي"),
    PROFILE("حسابي")
}

enum class AppScreen {
    ONBOARDING,
    MAIN_TABS,
    GRADE_UNITS,
    LESSONS,
    QUIZ,
    TASKS,
    ASSISTANT
}

enum class GradeLevel(
    val id: String,
    val title: String,
    val subtitle: String,
    val lessonsCount: Int
) {
    GRADE_1(
        id = "grade_1",
        title = "الصف الأول الثانوي",
        subtitle = "أساسيات الشبكات والبروتوكولات",
        lessonsCount = 18
    ),
    GRADE_2(
        id = "grade_2",
        title = "الصف الثاني الثانوي",
        subtitle = "شبكات وأمن المعلومات (Unit 9)",
        lessonsCount = 24
    )
}

enum class TaskFilter(val label: String) {
    ALL("الكل"),
    ACTIVE("قيد الإنجاز"),
    COMPLETED("المكتملة")
}

data class StudyTask(
    val id: String,
    val title: String,
    val category: String,
    val dayTag: String,
    val isCompleted: Boolean = false,
    val isCustom: Boolean = false
)

data class CurriculumUnit(
    val id: String,
    val gradeLevel: GradeLevel,
    val title: String,
    val durationLabel: String,
    val lessonsCount: Int,
    val topics: List<String>,
    val linkedLessonId: String? = null
)

data class VirtualLabExperiment(
    val id: String,
    val title: String,
    val subtitle: String,
    val difficulty: String,
    val duration: String,
    val stepsCount: Int,
    val commandSample: String,
    val simulatedOutput: String,
    val steps: List<String>
)

data class NetworkToolItem(
    val name: String,
    val role: String
)

data class UserProgress(
    val studentName: String = "",
    val dailyHours: Int = 2,
    val selectedGrade: GradeLevel = GradeLevel.GRADE_2,
    val personalizedPlan: PersonalizedStudyPlan? = null,
    val xpPoints: Int = 0,
    val completedLessonIds: Set<String> = emptySet(),
    val lessonRatings: Map<String, Int> = emptyMap(),
    val studyTasks: List<StudyTask> = emptyList(),
    val completedLabIds: Set<String> = emptySet(),
    val capturedFlags: Set<String> = emptySet(),
    val solvedSimulationIds: Set<String> = emptySet(),
    val bestQuizScore: Int? = null,
    val examsCompletedCount: Int = 0,
    val totalCorrectAnswers: Int = 0,
    val scenarioCompleted: Boolean = false,
    val isLoaded: Boolean = false
) {
    val isOnboarded: Boolean get() = studentName.isNotBlank()

    val effectivePlan: PersonalizedStudyPlan
        get() = personalizedPlan ?: Unit9Curriculum.generatePersonalizedPlan(studentName, dailyHours)

    val averageScorePercent: Int
        get() = when {
            bestQuizScore != null -> ((bestQuizScore.toFloat() / Unit9Curriculum.quizQuestions.size) * 100).toInt()
            scenarioCompleted -> 92
            else -> 0
        }

    val focusLevelLabel: String
        get() = when {
            xpPoints >= 80 || (completedLessonIds.size == 3 && scenarioCompleted) -> "ممتاز"
            xpPoints >= 40 || completedLessonIds.size >= 2 -> "جيد جداً"
            xpPoints >= 15 || completedLessonIds.isNotEmpty() -> "جيد"
            else -> "بداية قوية"
        }

    val focusEncouragement: String
        get() = when (focusLevelLabel) {
            "ممتاز" -> "أداؤك أسطوري يا بطل! مستواك في الشبكات جاهز للامتحان وللشغل العملي 🏆"
            "جيد جداً" -> "مجهود رائع! خطوة بسيطة وتوصل لقمة التميز في الوحدة التاسعة 🌟"
            "جيد" -> "ماشي على الطريق الصح! كمّل باقي الدروس وجرّب اختبار السيناريو العملي 💪"
            else -> "بداية موفقة! ابدأ بأول بطاقة درس وخد أول 10 XP دلوقتي 🚀"
        }
}

data class PersonalizedStudyPlan(
    val studentName: String = "",
    val dailyHours: Int = 2,
    val planTitle: String = "",
    val paceSummary: String = "",
    val estimatedDays: Int = 4,
    val steps: List<SmartPlanStep> = emptyList()
)

data class CtfChallenge(
    val id: String,
    val ticketCode: String,
    val companyName: String,
    val roleTitle: String,
    val title: String,
    val urgentBrief: String,
    val difficulty: String,
    val xpReward: Int,
    val suggestedCommands: List<String>,
    val hints: List<String>,
    val expectedFlag: String
)

data class CtfCommandResult(
    val output: String,
    val discoveredFlag: String? = null,
    val isError: Boolean = false
)

data class VirtualNetworkConfig(
    val ipAddress: String = "",
    val subnetMask: String = "",
    val defaultGateway: String = "",
    val dnsServer: String = "",
    val staticRouteNextHop: String = ""
)

data class LabSimulationScenario(
    val id: String,
    val ticketCode: String,
    val companyName: String,
    val title: String,
    val description: String,
    val targetServerLabel: String,
    val bonusXp: Int,
    val brokenConfig: VirtualNetworkConfig,
    val recommendedConfig: VirtualNetworkConfig,
    val expectedIpPrefix: String,
    val expectedSubnetMask: String,
    val expectedGateway: String,
    val expectedDns: String,
    val expectedRouteNextHop: String,
    val hints: List<String>,
    val expectedFlag: String
)

data class LabSimulationCheckResult(
    val isResolved: Boolean,
    val lanConnected: Boolean,
    val gatewayConnected: Boolean,
    val serverReachable: Boolean,
    val diagnostics: List<String>,
    val unlockedFlag: String? = null
)

data class FlashcardItem(
    val id: String,
    val term: String,
    val shortBadge: String,
    val frontPrompt: String,
    val backExplanation: String,
    val realWorldExample: String
)

data class ScenarioOption(
    val text: String,
    val isCorrect: Boolean,
    val feedback: String
)

data class ScenarioStep(
    val stepNumber: Int,
    val situation: String,
    val clue: String,
    val options: List<ScenarioOption>
)

data class ChatMessage(
    val id: String,
    val text: String,
    val isFromUser: Boolean,
    val matchedTopic: String? = null
)

data class LessonPoint(
    val title: String,
    val description: String,
    val highlightTag: String
)

data class Lesson(
    val id: String,
    val numberLabel: String,
    val title: String,
    val subtitle: String,
    val analogyBadge: String,
    val points: List<LessonPoint>,
    val summaryTip: String
)

data class SmartPlanStep(
    val dayLabel: String,
    val topic: String,
    val durationHint: String
)

data class QuizQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val wrongFeedback: String
)

object Unit9Curriculum {

    val lessons: List<Lesson> = listOf(
        Lesson(
            id = "lesson_1",
            numberLabel = "الدرس الأول",
            title = "IPv4 vs IPv6",
            subtitle = "الفرق بين عناوين الإنترنت القديمة والحديثة",
            analogyBadge = "32-bit مقابل 128-bit",
            points = listOf(
                LessonPoint(
                    title = "IPv4 (الإصدار الرابع)",
                    description = "عنوان 32-bit (مثل 192.168.1.1). اخترعوه زمان ومكانش بيكفي أجهزة العالم الكتيرة.",
                    highlightTag = "32-bit • 192.168.1.1"
                ),
                LessonPoint(
                    title = "IPv6 (الإصدار السادس)",
                    description = "عنوان 128-bit (طويل جداً). عملوه عشان كل جهاز في العالم يكون له عنوان خاص بيه وميخلصش أبداً.",
                    highlightTag = "128-bit • عدد ضخم جداً"
                )
            ),
            summaryTip = "الخلاصة: IPv4 عنوان قصير وخلصت أرقامه، فجاء IPv6 بمساحة 128-bit تكفي كل أجهزة الكوكب."
        ),
        Lesson(
            id = "lesson_2",
            numberLabel = "الدرس الثاني",
            title = "رحلة البيانات ARP & DNS",
            subtitle = "إزاي جهازك بيدوّر على المواقع ويوصل للجهاز الصح",
            analogyBadge = "دفتر التليفونات + العنوان الفيزيائي",
            points = listOf(
                LessonPoint(
                    title = "DNS (نظام أسماء النطاقات)",
                    description = "هو \"دفتر تليفونات الإنترنت\". بيحول اسم الموقع (مثل google.com) إلى عنوان IP تفهمه الأجهزة.",
                    highlightTag = "google.com ➔ IP Address"
                ),
                LessonPoint(
                    title = "ARP (بروتوكول تحليل العنوان)",
                    description = "الكمبيوتر بيسأل الشبكة \"مين صاحب الـ IP ده؟\" عشان يعرف الـ MAC Address (العنوان الفيزيائي) ويبعت البيانات صح.",
                    highlightTag = "IP Address ➔ MAC Address"
                )
            ),
            summaryTip = "الخلاصة: الـ DNS يترجم الاسم لـ IP، والـ ARP يجيب الـ MAC Address عشان البيانات توصل للمكان المضبوط."
        ),
        Lesson(
            id = "lesson_3",
            numberLabel = "الدرس الثالث",
            title = "Default Gateway",
            subtitle = "البوابة الرئيسية للخروج من شبكتك للإنترنت",
            analogyBadge = "الشبكة أوضة والراوتر هو الباب",
            points = listOf(
                LessonPoint(
                    title = "فكرة الأوضة والباب",
                    description = "تخيل الشبكة \"أوضة\"، والـ Default Gateway هو \"الباب\". لو عايز تخرج للإنترنت (بره الأوضة)، لازم تعدي من الباب ده.",
                    highlightTag = "بوابة الخروج = الراوتر"
                ),
                LessonPoint(
                    title = "دور الراوتر في التوجيه",
                    description = "أي رسالة رايحة لجهاز بره شبكتك المحلية بتروح تلقائياً لعنوان الـ Default Gateway عشان الراوتر يوجّهها للإنترنت.",
                    highlightTag = "Routing خارج الشبكة المحلية"
                )
            ),
            summaryTip = "الخلاصة: من غير Default Gateway (الراوتر)، جهازك يتكلم مع اللي في الأوضة بس وميقدرش يخرج للإنترنت."
        )
    )

    fun unitsForGrade(grade: GradeLevel): List<CurriculumUnit> = when (grade) {
        GradeLevel.GRADE_1 -> listOf(
            CurriculumUnit(
                id = "g1_u1",
                gradeLevel = GradeLevel.GRADE_1,
                title = "مقدمة في شبكات الحاسب",
                durationLabel = "40 دقيقة",
                lessonsCount = 5,
                topics = listOf("LAN & WAN", "الطوبولوجيا", "كابلات الشبكة"),
                linkedLessonId = "lesson_1"
            ),
            CurriculumUnit(
                id = "g1_u2",
                gradeLevel = GradeLevel.GRADE_1,
                title = "نموذج الطبقات OSI Model",
                durationLabel = "55 دقيقة",
                lessonsCount = 7,
                topics = listOf("Physical", "Data Link", "Network Layer"),
                linkedLessonId = "lesson_2"
            ),
            CurriculumUnit(
                id = "g1_u3",
                gradeLevel = GradeLevel.GRADE_1,
                title = "أجهزة الشبكة الأساسية",
                durationLabel = "45 دقيقة",
                lessonsCount = 6,
                topics = listOf("Switch", "Router", "Access Point"),
                linkedLessonId = "lesson_3"
            )
        )
        GradeLevel.GRADE_2 -> listOf(
            CurriculumUnit(
                id = "g2_u1",
                gradeLevel = GradeLevel.GRADE_2,
                title = "عناوين IPv4 و IPv6",
                durationLabel = "45 دقيقة",
                lessonsCount = 5,
                topics = listOf("32-bit", "128-bit", "Subnetting"),
                linkedLessonId = "lesson_1"
            ),
            CurriculumUnit(
                id = "g2_u2",
                gradeLevel = GradeLevel.GRADE_2,
                title = "بروتوكولات ARP و DNS",
                durationLabel = "50 دقيقة",
                lessonsCount = 6,
                topics = listOf("دفتر التليفونات", "MAC Address", "الترجمة"),
                linkedLessonId = "lesson_2"
            ),
            CurriculumUnit(
                id = "g2_u3",
                gradeLevel = GradeLevel.GRADE_2,
                title = "مفاهيم التوجيه Default Gateway",
                durationLabel = "40 دقيقة",
                lessonsCount = 5,
                topics = listOf("الراوتر", "بوابة الخروج", "Routing"),
                linkedLessonId = "lesson_3"
            ),
            CurriculumUnit(
                id = "g2_u4",
                gradeLevel = GradeLevel.GRADE_2,
                title = "تطبيقات أمن الشبكات واستكشاف الأعطال",
                durationLabel = "60 دقيقة",
                lessonsCount = 8,
                topics = listOf("Ping", "Firewall", "Troubleshooting"),
                linkedLessonId = "lesson_3"
            )
        )
    }

    val virtualLabs: List<VirtualLabExperiment> = listOf(
        VirtualLabExperiment(
            id = "lab_ping",
            title = "فحص الاتصال و الـ Gateway",
            subtitle = "اختبار وصول البيانات من جهازك إلى الراوتر والإنترنت",
            difficulty = "سهل",
            duration = "5 دقائق",
            stepsCount = 3,
            commandSample = "ping 192.168.1.1",
            simulatedOutput = "Reply from 192.168.1.1: bytes=32 time=2ms TTL=64\nPackets: Sent = 4, Received = 4 (0% loss)",
            steps = listOf(
                "افتح موجه الأوامر (CMD) وتأكد من كابل الشبكة",
                "اكتب أمر ping 192.168.1.1 لفحص بوابة الخروج (Default Gateway)",
                "تحقق من استلام 4 حزم بنجاح (0% فقد)"
            )
        ),
        VirtualLabExperiment(
            id = "lab_dns",
            title = "اختبار مترجم الأسماء (DNS)",
            subtitle = "تتبع تحويل اسم الموقع إلى عنوان IP رقمي",
            difficulty = "متوسط",
            duration = "6 دقائق",
            stepsCount = 3,
            commandSample = "nslookup google.com",
            simulatedOutput = "Server:  dns.google\nAddress:  8.8.8.8\nName:    google.com\nAddress:  142.250.185.46",
            steps = listOf(
                "اكتب أمر nslookup google.com لمعرفة رقم الـ IP",
                "لاحظ رد خادم الـ DNS بعنوان الموقع الرقمي",
                "جرّب فتح الموقع بعد التأكد من سلامة الـ DNS"
            )
        ),
        VirtualLabExperiment(
            id = "lab_arp",
            title = "كشف العناوين الفيزيائية (ARP)",
            subtitle = "عرض جدول ربط عناوين الـ IP بعناوين الـ MAC",
            difficulty = "سهل",
            duration = "5 دقائق",
            stepsCount = 3,
            commandSample = "arp -a",
            simulatedOutput = "Internet Address      Physical Address      Type\n192.168.1.1           a4-2b-b0-9c-11-02     dynamic\n192.168.1.15          00-1a-2b-3c-4d-5e     dynamic",
            steps = listOf(
                "نفّذ أمر arp -a لعرض الأجهزة المسجلة في الشبكة المحلية",
                "طابق عنوان الراوتر 192.168.1.1 مع الـ MAC Address الخاص به",
                "تأكد من عدم وجود تعارض في العناوين"
            )
        ),
        VirtualLabExperiment(
            id = "lab_ipconfig",
            title = "فحص إعدادات الشبكة (IPv4 & IPv6)",
            subtitle = "قراءة عنوان الجهاز وقناع الشبكة وبوابة الخروج",
            difficulty = "متوسط",
            duration = "7 دقائق",
            stepsCount = 3,
            commandSample = "ipconfig /all",
            simulatedOutput = "IPv4 Address. . . : 192.168.1.10\nSubnet Mask . . . : 255.255.255.0\nDefault Gateway . : 192.168.1.1\nDNS Servers . . . : 8.8.8.8",
            steps = listOf(
                "نفّذ أمر ipconfig /all لقراءة بيانات كارت الشبكة",
                "تأكد أن عنوان IPv4 ليس 169.254.x.x (عنوان خطأ)",
                "تحقق من وجود Default Gateway و DNS Server صحيحين"
            )
        )
    )

    val networkTools: List<NetworkToolItem> = listOf(
        NetworkToolItem("الراوتر (Router)", "بوابة الخروج للإنترنت"),
        NetworkToolItem("السويتش (Switch)", "ربط الأجهزة محلياً"),
        NetworkToolItem("أمر Ping", "فحص جودة الاتصال"),
        NetworkToolItem("خادم DNS", "دفتر تليفونات الإنترنت"),
        NetworkToolItem("جدول ARP", "ربط IP بالـ MAC"),
        NetworkToolItem("جدار الحماية", "حماية منافذ الشبكة")
    )

    val ctfChallenges: List<CtfChallenge> = listOf(
        CtfChallenge(
            id = "ctf_niletech_payroll",
            ticketCode = "INC-402",
            companyName = "شركة النيل للتكنولوجيا (NileTech)",
            roleTitle = "مهندس شبكات مناوب (SOC & Network Ops)",
            title = "بلاغ عاجل: لغز سيرفر الرواتب المختفي",
            urgentBrief = "اتصال عاجل من مدير الـ IT: سيرفر الرواتب (payroll.niletech.local) مش بيفتح عند الموظفين بعد تحديث الشبكة! ادخل التيرمينال الحقيقي، اكتشف الـ IP والـ Gateway، واستخرج العلم السري لإغلاق التذكرة.",
            difficulty = "ميداني • عملي",
            xpReward = 25,
            suggestedCommands = listOf(
                "ipconfig",
                "nslookup payroll.niletech.local",
                "arp -a",
                "ping 10.20.30.50",
                "curl 10.20.30.50/flag"
            ),
            hints = listOf(
                "تلميح 1: ابدأ بـ ipconfig عشان تعرف عنوان شبكتك والـ Default Gateway، وبعدين اسأل الـ DNS بـ nslookup payroll.niletech.local.",
                "تلميح 2: بعد ما تعرف الـ IP (10.20.30.50)، افحص جدول الـ ARP بالأمر arp -a أو جرّب ping 10.20.30.50.",
                "تلميح 3: عشان تقرأ العلم السري من السيرفر نفّذ: curl 10.20.30.50/flag"
            ),
            expectedFlag = "ZAKKERHA{N1L3_T3CH_G4T3W4Y_M4ST3R}"
        ),
        CtfChallenge(
            id = "ctf_delta_dns",
            ticketCode = "SEC-901",
            companyName = "شركة الدلتا للاتصالات (DeltaNet)",
            roleTitle = "أخصائي أمن معلومات",
            title = "تحدي الشركة: اختراق دفتر التليفونات (DNS)",
            urgentBrief = "بلاغ أمني: موقع الشركة portal.deltanet.local بيحوّل الموظفين لصفحة غريبة! افحص إعدادات الـ DNS وجدول المسارات، واكشف السيرفر الأصلي لاستخراج العلم.",
            difficulty = "متقدم • أمن شبكات",
            xpReward = 25,
            suggestedCommands = listOf(
                "ipconfig /all",
                "nslookup portal.deltanet.local",
                "tracert 172.16.88.10",
                "curl 172.16.88.10/sec-flag"
            ),
            hints = listOf(
                "تلميح 1: استخدم ipconfig /all لمعرفة خادم الـ DNS، ثم nslookup portal.deltanet.local.",
                "تلميح 2: تتبع المسار إلى 172.16.88.10 باستخدام tracert 172.16.88.10.",
                "تلميح 3: اسحب ملف التذكرة السري بالأمر: curl 172.16.88.10/sec-flag"
            ),
            expectedFlag = "ZAKKERHA{DNS_PH0N3B00K_H3R0}"
        )
    )

    fun executeCtfCommand(challengeId: String, rawCommand: String): CtfCommandResult {
        val cmd = rawCommand.trim().lowercase().replace(Regex("\\s+"), " ")
        if (cmd.isEmpty()) {
            return CtfCommandResult(output = "اكتب أمراً مثل help لعرض الأوامر المتاحة.", isError = true)
        }
        if (cmd == "help" || cmd == "?") {
            return CtfCommandResult(
                output = """
                    الأوامر المتاحة في محطة عمل الشركة:
                    • ipconfig / ipconfig /all   عرض عنوان IP و الـ Default Gateway
                    • nslookup <domain>          الاستعلام عن IP السيرفر من الـ DNS
                    • arp -a                     عرض جدول ربط الـ IP بالـ MAC Address
                    • ping <ip>                  فحص الوصول للسيرفر عبر الشبكة
                    • tracert <ip>               تتبع مسار الحزم عبر الراوترات
                    • curl <url> / cat flag.txt  جلب ملف العلم من السيرفر
                """.trimIndent()
            )
        }

        return when (challengeId) {
            "ctf_niletech_payroll" -> when {
                cmd.startsWith("ipconfig") -> CtfCommandResult(
                    output = """
                        Ethernet adapter NileTech-LAN:
                           IPv4 Address. . . . : 10.20.30.14
                           Subnet Mask . . . . : 255.255.255.0
                           Default Gateway . . : 10.20.30.1
                           DNS Servers . . . . : 10.20.30.2
                        [ملاحظة]: الجهاز متصل بنفس شبكة الشركة 10.20.30.0/24.
                    """.trimIndent()
                )
                cmd == "nslookup payroll.niletech.local" || cmd.startsWith("nslookup payroll") -> CtfCommandResult(
                    output = """
                        Server:  dns.niletech.local
                        Address:  10.20.30.2

                        Name:    payroll.niletech.local
                        Address:  10.20.30.50
                        [اكتشاف]: الـ DNS ترجم الاسم إلى 10.20.30.50 بنجاح!
                    """.trimIndent()
                )
                cmd.startsWith("nslookup") -> CtfCommandResult(
                    output = "DNS request timed out. جرّب: nslookup payroll.niletech.local",
                    isError = true
                )
                cmd == "arp -a" || cmd.startsWith("arp") -> CtfCommandResult(
                    output = """
                        Interface: 10.20.30.14 --- 0x4
                          Internet Address      Physical Address      Type
                          10.20.30.1            00-50-56-c0-00-01     dynamic (Gateway)
                          10.20.30.2            00-50-56-c0-00-02     dynamic (DNS)
                          10.20.30.50           00-1b-44-11-3a-b7     dynamic (Payroll-SRV)
                        [ملاحظة]: سيرفر الرواتب موجود فعلاً على الشبكة! افحصه بـ ping 10.20.30.50.
                    """.trimIndent()
                )
                cmd == "ping 10.20.30.50" || cmd == "ping payroll.niletech.local" -> CtfCommandResult(
                    output = """
                        Pinging 10.20.30.50 with 32 bytes of data:
                        Reply from 10.20.30.50: bytes=32 time=1ms TTL=64
                        Reply from 10.20.30.50: bytes=32 time=1ms TTL=64
                        Packets: Sent = 2, Received = 2 (0% loss)
                        [سجل الخدمة]: خادم الويب الداخلي يستجيب على المسار 10.20.30.50/flag
                    """.trimIndent()
                )
                cmd == "tracert 10.20.30.50" || cmd == "route print" -> CtfCommandResult(
                    output = """
                        Tracing route to payroll.niletech.local [10.20.30.50]:
                          1    <1 ms    <1 ms    <1 ms  10.20.30.1 (NileTech-Core-Gateway)
                          2     1 ms     1 ms     1 ms  10.20.30.50
                        Trace complete. يمكنك سحب التقرير عبر curl 10.20.30.50/flag
                    """.trimIndent()
                )
                cmd.contains("10.20.30.50/flag") || cmd == "cat flag.txt" || cmd == "get-flag" -> CtfCommandResult(
                    output = """
                        HTTP/1.1 200 OK
                        Server: NileTech-Internal-Auth
                        X-Incident-Ticket: INC-402

                        🎉 تم استخراج العلم السري للشركة بنجاح:
                        FLAG: ZAKKERHA{N1L3_T3CH_G4T3W4Y_M4ST3R}
                    """.trimIndent(),
                    discoveredFlag = "ZAKKERHA{N1L3_T3CH_G4T3W4Y_M4ST3R}"
                )
                else -> CtfCommandResult(
                    output = "أمر غير معروف أو مسار غير صحيح: '$rawCommand'. اكتب help أو جرّب الأوامر المقترحة.",
                    isError = true
                )
            }

            "ctf_delta_dns" -> when {
                cmd.startsWith("ipconfig") -> CtfCommandResult(
                    output = """
                        Ethernet adapter DeltaNet-Corp:
                           IPv4 Address. . . . : 172.16.10.22
                           Default Gateway . . : 172.16.10.1
                           DNS Servers . . . . : 172.16.10.5 (Internal DNS)
                    """.trimIndent()
                )
                cmd.startsWith("nslookup") -> CtfCommandResult(
                    output = """
                        Server:  dns.deltanet.local (172.16.10.5)
                        Name:    portal.deltanet.local
                        Address:  172.16.88.10 (Verified Master Server)
                    """.trimIndent()
                )
                cmd == "arp -a" || cmd.startsWith("arp") -> CtfCommandResult(
                    output = """
                        172.16.10.1     a0-b1-c2-10-00-01   dynamic (Gateway)
                        172.16.10.5     a0-b1-c2-10-00-05   dynamic (DNS)
                    """.trimIndent()
                )
                cmd.startsWith("tracert") || cmd.startsWith("ping 172.16.88.10") -> CtfCommandResult(
                    output = """
                        1   <1 ms   172.16.10.1 (Gateway)
                        2    2 ms   172.16.88.10 (DeltaNet-Portal-Origin)
                        [تنبيه SOC]: السيرفر الأصلي يستجيب على المسار 172.16.88.10/sec-flag
                    """.trimIndent()
                )
                cmd.contains("172.16.88.10/sec-flag") || cmd == "cat flag.txt" || cmd == "get-flag" -> CtfCommandResult(
                    output = """
                        HTTP/1.1 200 OK
                        X-SOC-Ticket: SEC-901

                        🎉 تم استخراج العلم الأمني للشركة:
                        FLAG: ZAKKERHA{DNS_PH0N3B00K_H3R0}
                    """.trimIndent(),
                    discoveredFlag = "ZAKKERHA{DNS_PH0N3B00K_H3R0}"
                )
                else -> CtfCommandResult(
                    output = "أمر غير معروف: '$rawCommand'. اكتب help أو اختر أمراً من الشريط السريع.",
                    isError = true
                )
            }

            else -> CtfCommandResult(output = "لا يوجد تحدي نشط.", isError = true)
        }
    }

    val labSimulationScenarios: List<LabSimulationScenario> = listOf(
        LabSimulationScenario(
            id = "sim_gateway_routing",
            ticketCode = "SIM-101",
            companyName = "شركة النيل للتكنولوجيا (NileTech)",
            title = "إصلاح بوابة الخروج والتوجيه (Default Gateway & Route)",
            description = "جهاز الموظف واخد IP صحيح في شبكة 192.168.10.0/24، لكن الـ Default Gateway فاضي ومسار التوجيه الثابت غلط، فمش عارف يخرج للراوتر أو سيرفر الشركة (10.50.0.100). اضبط إعدادات التوجيه عشان تفتح السيرفر وتاخد العلم!",
            targetServerLabel = "10.50.0.100 (Core App Server)",
            bonusXp = 30,
            brokenConfig = VirtualNetworkConfig(
                ipAddress = "192.168.10.25",
                subnetMask = "255.255.255.0",
                defaultGateway = "0.0.0.0",
                dnsServer = "192.168.10.2",
                staticRouteNextHop = "192.168.99.1"
            ),
            recommendedConfig = VirtualNetworkConfig(
                ipAddress = "192.168.10.25",
                subnetMask = "255.255.255.0",
                defaultGateway = "192.168.10.1",
                dnsServer = "192.168.10.2",
                staticRouteNextHop = "192.168.10.1"
            ),
            expectedIpPrefix = "192.168.10.",
            expectedSubnetMask = "255.255.255.0",
            expectedGateway = "192.168.10.1",
            expectedDns = "192.168.10.2",
            expectedRouteNextHop = "192.168.10.1",
            hints = listOf(
                "عنوان راوتر الشبكة (Default Gateway) لشبكة 192.168.10.x هو 192.168.10.1.",
                "لازم الـ Static Route Next-Hop يشاور على نفس بوابة الخروج 192.168.10.1 عشان يوصل لشبكة السيرفر 10.50.0.100."
            ),
            expectedFlag = "ZAKKERHA{R0UT1NG_G4T3W4Y_F1X3D}"
        ),
        LabSimulationScenario(
            id = "sim_apipa_ip_dns",
            ticketCode = "SIM-204",
            companyName = "شركة الدلتا للاتصالات (DeltaNet)",
            title = "تصحيح عنوان APIPA وضبط الـ IP و الـ DNS",
            description = "جهاز المحاسب وقع على عنوان طوارئ فاشل (169.254.12.40) مع قناع شبكة غير مناسب وDNS معطل! خصّص له عنوان IPv4 سليم في نطاق 10.20.30.x (ماعدا .1 و .2) واضبط الـ Subnet Mask و الـ DNS لاستخراج العلم.",
            targetServerLabel = "portal.deltanet.local (10.20.30.50)",
            bonusXp = 30,
            brokenConfig = VirtualNetworkConfig(
                ipAddress = "169.254.12.40",
                subnetMask = "255.255.0.0",
                defaultGateway = "10.20.30.1",
                dnsServer = "0.0.0.0",
                staticRouteNextHop = "10.20.30.1"
            ),
            recommendedConfig = VirtualNetworkConfig(
                ipAddress = "10.20.30.40",
                subnetMask = "255.255.255.0",
                defaultGateway = "10.20.30.1",
                dnsServer = "10.20.30.2",
                staticRouteNextHop = "10.20.30.1"
            ),
            expectedIpPrefix = "10.20.30.",
            expectedSubnetMask = "255.255.255.0",
            expectedGateway = "10.20.30.1",
            expectedDns = "10.20.30.2",
            expectedRouteNextHop = "10.20.30.1",
            hints = listOf(
                "تخلص من عنوان الخطأ 169.254.x.x واكتب IP سليم مثل 10.20.30.40 مع Subnet Mask 255.255.255.0.",
                "اضبط خادم الـ DNS الداخلي للشركة على 10.20.30.2 عشان يترجم portal.deltanet.local."
            ),
            expectedFlag = "ZAKKERHA{1P_SUBN3T_DNS_PR0}"
        )
    )

    fun evaluateLabNetworkConfig(
        scenarioId: String,
        config: VirtualNetworkConfig
    ): LabSimulationCheckResult {
        val scenario = labSimulationScenarios.firstOrNull { it.id == scenarioId }
            ?: return LabSimulationCheckResult(
                isResolved = false,
                lanConnected = false,
                gatewayConnected = false,
                serverReachable = false,
                diagnostics = listOf("❌ السيناريو غير موجود.")
            )

        val ip = config.ipAddress.trim()
        val mask = config.subnetMask.trim()
        val gw = config.defaultGateway.trim()
        val dns = config.dnsServer.trim()
        val route = config.staticRouteNextHop.trim()

        val lastOctet = ip.removePrefix(scenario.expectedIpPrefix).toIntOrNull()
        val isIpValid = ip.startsWith(scenario.expectedIpPrefix) &&
            lastOctet != null &&
            lastOctet in 3..254 &&
            ip != gw &&
            ip != dns

        val isMaskValid = mask == scenario.expectedSubnetMask
        val isLanOk = isIpValid && isMaskValid
        val isGatewayOk = isLanOk && gw == scenario.expectedGateway
        val isDnsOk = dns == scenario.expectedDns
        val isRouteOk = route == scenario.expectedRouteNextHop
        val allGood = isLanOk && isGatewayOk && isDnsOk && isRouteOk

        val diagnostics = buildList {
            if (ip.startsWith("169.254.")) {
                add("❌ IPv4 ($ip): عنوان APIPA عشوائي — الجهاز معزول عن الشبكة!")
            } else if (!isIpValid) {
                add("❌ IPv4 ($ip): يجب أن يكون في نطاق ${scenario.expectedIpPrefix}x (بين 3 و 254).")
            } else {
                add("✅ IPv4 Adapter: $ip متصل بنجاح.")
            }

            if (isMaskValid) {
                add("✅ Subnet Mask: $mask مطابق لقناع الشبكة.")
            } else {
                add("❌ Subnet Mask ($mask): القناع المطلوب هو ${scenario.expectedSubnetMask}.")
            }

            if (isGatewayOk) {
                add("✅ Default Gateway: $gw يرد عبر Ping (1ms TTL=64).")
            } else {
                add("❌ Default Gateway ($gw): تعذر الوصول لبوابة الخروج — المطلوب ${scenario.expectedGateway}.")
            }

            if (isDnsOk) {
                add("✅ DNS Server: $dns يترجم أسماء السيرفرات بنجاح.")
            } else {
                add("❌ DNS Server ($dns): فشل ترجمة الاسم — خادم الـ DNS الصحيح هو ${scenario.expectedDns}.")
            }

            if (isRouteOk) {
                add("✅ Routing Table: Next-Hop ($route) يوجّه الحزم للسيرفر بنجاح.")
            } else {
                add("❌ Routing Table ($route): مسار التوجيه خاطئ — وجّه Next-Hop إلى ${scenario.expectedRouteNextHop}.")
            }

            if (allGood) {
                add("🚀 Reply from ${scenario.targetServerLabel}: 200 OK")
                add("🚩 FLAG: ${scenario.expectedFlag}")
            }
        }

        return LabSimulationCheckResult(
            isResolved = allGood,
            lanConnected = isLanOk,
            gatewayConnected = isGatewayOk,
            serverReachable = allGood,
            diagnostics = diagnostics,
            unlockedFlag = if (allGood) scenario.expectedFlag else null
        )
    }

    fun getSmartPlanTitle(hours: Int): String = when (hours) {
        1 -> "خطة الساعة الواحدة (هادئة ومستمرة)"
        3 -> "خطة الـ 3 ساعات (تحدي الإنجاز السريع)"
        4 -> "خطة الـ 4 ساعات (المعسكر المكثف)"
        else -> "خطة الساعتين (المتوازنة الذهبية)"
    }

    fun getSmartPlanSteps(hours: Int): List<SmartPlanStep> = when (hours) {
        1 -> listOf(
            SmartPlanStep("اليوم الأول", "مذاكرة الجزء الأول من درس IPv4 وسبب ظهوره", "ساعة واحدة"),
            SmartPlanStep("اليوم الثاني", "مذاكرة IPv6 والمقارنة مع IPv4 + +10 XP", "ساعة واحدة"),
            SmartPlanStep("اليوم الثالث", "فهم DNS (دفتر تليفونات الإنترنت) و ARP", "ساعة واحدة"),
            SmartPlanStep("اليوم الرابع", "درس Default Gateway ومراجعة شاملة + الاختبار", "ساعة واحدة")
        )
        3 -> listOf(
            SmartPlanStep("اليوم الأول", "إنهاء الدرس 1 (IPv4 vs IPv6) + الدرس 2 (ARP & DNS)", "3 ساعات"),
            SmartPlanStep("اليوم الثاني", "إنهاء الدرس 3 (Default Gateway) + مراجعة وحل الاختبار", "3 ساعات")
        )
        4 -> listOf(
            SmartPlanStep("اليوم الأول", "إتقان الوحدة كاملة: IPv4/IPv6 + ARP & DNS + Default Gateway", "4 ساعات"),
            SmartPlanStep("اليوم الثاني", "تجارب المختبر العملي + اختبار السيناريو والاختبار النهائي", "4 ساعات")
        )
        else -> listOf(
            SmartPlanStep("اليوم الأول", "IPv4 vs IPv6 (فهم العناوين 32-bit و 128-bit)", "ساعتان"),
            SmartPlanStep("اليوم الثاني", "رحلة البيانات ARP & DNS (من الاسم للـ MAC)", "ساعتان"),
            SmartPlanStep("اليوم الثالث", "Default Gateway (بوابة الخروج والراوتر)", "ساعتان"),
            SmartPlanStep("اليوم الرابع", "مراجعة سريعة وحل الاختبار التفاعلي (+50 XP)", "ساعتان")
        )
    }

    fun generatePersonalizedPlan(studentName: String, dailyHours: Int): PersonalizedStudyPlan {
        val normalizedHours = dailyHours.coerceIn(1, 4)
        val cleanName = studentName.trim()
        val displayName = if (cleanName.isNotEmpty()) cleanName else "البطل"
        val steps = getSmartPlanSteps(normalizedHours)
        val paceSummary = when (normalizedHours) {
            1 -> "ساعة يومياً • إتمام المنهج في ${steps.size} أيام بخطوات هادئة"
            3 -> "3 ساعات يومياً • إتمام المنهج في يومين بتحدي سريع"
            4 -> "4 ساعات يومياً • معسكر مكثف + مختبر عملي في يومين"
            else -> "ساعتان يومياً • إتمام المنهج في ${steps.size} أيام بتوازن مثالي"
        }
        return PersonalizedStudyPlan(
            studentName = displayName,
            dailyHours = normalizedHours,
            planTitle = "خطة $displayName: ${getSmartPlanTitle(normalizedHours)}",
            paceSummary = paceSummary,
            estimatedDays = steps.size,
            steps = steps
        )
    }

    val quizQuestions: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = 1,
            question = "ما هو الطول الصحيح لعنوان IPv4؟",
            options = listOf("32-bit", "128-bit", "64-bit", "16-bit"),
            correctIndex = 0,
            wrongFeedback = "للأسف، IPv4 طوله 32-bit (مثل 192.168.1.1)، أما الـ 128-bit فهو IPv6."
        ),
        QuizQuestion(
            id = 2,
            question = "لماذا تم ابتكار عناوين IPv6 بطول 128-bit؟",
            options = listOf(
                "لتسريع تحميل الصور فقط",
                "لأن IPv4 لم يعد يكفي أجهزة العالم كلها",
                "لإلغاء استخدام الراوتر في الشبكة",
                "لتغيير اسم الموقع إلى نص"
            ),
            correctIndex = 1,
            wrongFeedback = "للأسف، اتعمل IPv6 عشان عناوين IPv4 مكنتش بتكفي أجهزة العالم، فاحتجنا مساحة ضخمة لكل جهاز."
        ),
        QuizQuestion(
            id = 3,
            question = "ما هي وظيفة الـ DNS الذي يُسمى \"دفتر تليفونات الإنترنت\"؟",
            options = listOf(
                "تحديد العنوان الفيزيائي MAC Address",
                "توصيل الجهاز بالكهرباء",
                "تحويل اسم الموقع مثل google.com إلى عنوان IP",
                "تشفير كلمات المرور فقط"
            ),
            correctIndex = 2,
            wrongFeedback = "للأسف، DNS هو اللي بيحول أسماء المواقع لـ IP تفهمه الأجهزة، مش الراوتر ولا الـ MAC."
        ),
        QuizQuestion(
            id = 4,
            question = "أي بروتوكول يسأل الشبكة: \"مين صاحب الـ IP ده؟\" لمعرفة الـ MAC Address؟",
            options = listOf("DNS", "IPv4", "Default Gateway", "ARP"),
            correctIndex = 3,
            wrongFeedback = "للأسف، بروتوكول ARP هو اللي بيجيب الـ MAC Address (العنوان الفيزيائي) من خلال الـ IP."
        ),
        QuizQuestion(
            id = 5,
            question = "لو الشبكة عبارة عن \"أوضة\"، إيه هو \"الباب\" اللي بتعدي منه عشان تخرج للإنترنت؟",
            options = listOf(
                "Default Gateway (الراوتر)",
                "IPv6",
                "MAC Address",
                "DNS"
            ),
            correctIndex = 0,
            wrongFeedback = "للأسف، الـ Default Gateway هو الباب (الراوتر) اللي لازم تعدي منه للخروج للإنترنت."
        )
    )

    val defaultStudyTasks: List<StudyTask> = listOf(
        StudyTask(
            id = "task_1",
            title = "مقارنة بنية IPv4 (32-bit) و IPv6 (128-bit) وفهم سبب الانتقال",
            category = "IPv4 / IPv6",
            dayTag = "اليوم 1"
        ),
        StudyTask(
            id = "task_2",
            title = "كتابة وتحديد أمثلة لعناوين IP المحلية مثل 192.168.1.1",
            category = "IP Addressing",
            dayTag = "اليوم 1"
        ),
        StudyTask(
            id = "task_3",
            title = "تتبع عمل DNS كدفتر تليفونات لتحويل اسم الموقع إلى عنوان IP",
            category = "DNS",
            dayTag = "اليوم 2"
        ),
        StudyTask(
            id = "task_4",
            title = "فهم رحلة ARP للحصول على الـ MAC Address من عنوان الـ IP",
            category = "ARP",
            dayTag = "اليوم 2"
        ),
        StudyTask(
            id = "task_5",
            title = "تطبيق مفهوم Default Gateway (الراوتر) كـ بوابة الخروج للإنترنت",
            category = "Routing",
            dayTag = "اليوم 3"
        ),
        StudyTask(
            id = "task_6",
            title = "مراجعة شاملة للوحدة التاسعة وحل اختبار Unit 9 التفاعلي",
            category = "مراجعة شاملة",
            dayTag = "اليوم 4"
        )
    )

    val flashcards: List<FlashcardItem> = listOf(
        FlashcardItem(
            id = "fc_ipv4",
            term = "IPv4",
            shortBadge = "32-bit",
            frontPrompt = "يعني إيه عنوان IPv4 وليه مبقاش يكفي؟",
            backExplanation = "عنوان مكون من 32-bit زي 192.168.1.1، اتعمل زمان بس مع زيادة الموبايلات والأجهزة خلصت عناوينه.",
            realWorldExample = "مثال: 192.168.1.10"
        ),
        FlashcardItem(
            id = "fc_ipv6",
            term = "IPv6",
            shortBadge = "128-bit",
            frontPrompt = "إيه الحل اللي قدّمه IPv6 لمشكلة الأرقام؟",
            backExplanation = "عنوان ضخم طوله 128-bit، اتصمم عشان يدي كل جهاز في العالم عنوان خاص بيه وميخلصش أبداً.",
            realWorldExample = "مثال: 2001:0db8:85a3::8a2e:0370:7334"
        ),
        FlashcardItem(
            id = "fc_dns",
            term = "DNS",
            shortBadge = "دفتر التليفونات",
            frontPrompt = "إزاي المتصفح بيعرف رقم IP موقع google.com؟",
            backExplanation = "الـ DNS هو دفتر تليفونات الإنترنت! بياخد اسم الموقع السهل (google.com) ويحوله لرقم IP تفهمه الأجهزة.",
            realWorldExample = "google.com ➔ 142.250.185.46"
        ),
        FlashcardItem(
            id = "fc_arp",
            term = "ARP",
            shortBadge = "IP ➔ MAC",
            frontPrompt = "لما الكمبيوتر يعرف الـ IP، بيجيب الـ MAC إزاي؟",
            backExplanation = "بروتوكول ARP بينادي على الشبكة المحلية: \"مين صاحب الـ IP ده؟\" عشان يرد عليه الجهاز بالـ MAC Address بتاعه.",
            realWorldExample = "192.168.1.5 ➔ AA:BB:CC:11:22:33"
        ),
        FlashcardItem(
            id = "fc_gateway",
            term = "Default Gateway",
            shortBadge = "باب الخروج",
            frontPrompt = "تخيل الشبكة أوضة.. إيه هو الـ Default Gateway؟",
            backExplanation = "تخيل الشبكة أوضة، والـ Default Gateway هو الباب (الراوتر)! أي بيانات خارجة للإنترنت لازم تعدي من الباب ده.",
            realWorldExample = "عنوان الراوتر غالباً: 192.168.1.1"
        )
    )

    val workplaceScenario: List<ScenarioStep> = listOf(
        ScenarioStep(
            stepNumber = 1,
            situation = "أنت فني شبكات في شركة، الموظف بيقولك: \"الإنترنت واقف عندي، بس شغال في الأوضة التانية!\"",
            clue = "إيه أول حاجة تعملها بعقلية فني الشبكات المحترف؟",
            options = listOf(
                ScenarioOption(
                    text = "تغيير الراوتر الرئيسي للشركة فوراً",
                    isCorrect = false,
                    feedback = "غلط، التسرع بيبوظ الشغل! الإنترنت شغال في الأوضة التانية، يعني الراوتر الرئيسي سليم."
                ),
                ScenarioOption(
                    text = "التحقق من الـ Default Gateway وإعدادات الشبكة على جهاز الموظف",
                    isCorrect = true,
                    feedback = "عاش! صح، كمل للخطوة اللي بعدها 🎉"
                ),
                ScenarioOption(
                    text = "عمل فورمات لجهاز الموظف",
                    isCorrect = false,
                    feedback = "غلط، المشكلة في اتصال الشبكة مش في نظام التشغيل!"
                )
            )
        ),
        ScenarioStep(
            stepNumber = 2,
            situation = "فعلاً فحصت إعدادات الجهاز لقيت الـ Default Gateway فاضي، والجهاز واخد عنوان عشوائي (169.254.x.x).",
            clue = "تعمل إيه في الخطوة دي عشان الجهاز يقدر يخرج من \"باب الأوضة\"؟",
            options = listOf(
                ScenarioOption(
                    text = "تغيير كابل الشاشة",
                    isCorrect = false,
                    feedback = "غلط، كابل الشاشة ملوش علاقة بالـ IP أو الـ Default Gateway."
                ),
                ScenarioOption(
                    text = "ضبط عنوان IP صحيح وتحديد الـ Default Gateway (عنوان الراوتر 192.168.1.1)",
                    isCorrect = true,
                    feedback = "عاش! صح، كده الجهاز شاف الباب (الراوتر). كمل للخطوة الأخيرة 🎉"
                ),
                ScenarioOption(
                    text = "إغلاق الراوتر في الأوضة التانية",
                    isCorrect = false,
                    feedback = "غلط، ده هيعطل باقي الشركة ومش هيحل مشكلة جهاز الموظف."
                )
            )
        ),
        ScenarioStep(
            stepNumber = 3,
            situation = "الجهاز أخد IP والـ Default Gateway شغال، وعملت ping على 8.8.8.8 ونجح! بس لما بتكتب google.com في المتصفح مش بيفتح.",
            clue = "إيه الخدمة اللي ناقصة أو فيها مشكلة دلوقتي؟",
            options = listOf(
                ScenarioOption(
                    text = "إعدادات الـ DNS (دفتر تليفونات الإنترنت)",
                    isCorrect = true,
                    feedback = "أسطورة! 👏 صح 100%: الـ DNS هو اللي بيحول google.com لـ IP. تم حل العطل بنجاح! 🎉"
                ),
                ScenarioOption(
                    text = "عنوان IPv6 مش موجود",
                    isCorrect = false,
                    feedback = "غلط، الاتصال بالإنترنت شغال عبر IPv4 (بدليل نجاح 8.8.8.8)، المشكلة في ترجمة الأسماء."
                ),
                ScenarioOption(
                    text = "بروتوكول ARP عطلان على الإنترنت كله",
                    isCorrect = false,
                    feedback = "غلط، الـ ARP بيشتغل جوه الشبكة المحلية بس، إنما ترجمة أسماء المواقع وظيفة الـ DNS."
                )
            )
        )
    )
}

object AssistantKnowledgeBase {

    val suggestedQuestions: List<String> = listOf(
        "إيه هو الـ DNS؟",
        "مش فاهم الـ Gateway",
        "الفرق بين IPv4 و IPv6",
        "يعني إيه ARP و MAC؟",
        "النت واقف في جهاز واحد أعمل إيه؟"
    )

    fun answerQuestion(query: String): Pair<String, String> {
        val q = query.lowercase().trim()
        return when {
            q.contains("dns") || q.contains("دي ان اس") || q.contains("دفتر") || q.contains("موقع") || q.contains("google") ->
                "DNS" to "الـ DNS هو \"دفتر تليفونات الإنترنت\" 📖! وظيفته إنه يحول اسم الموقع السهل اللي بنكتبه (مثل google.com) لرقم IP تفهمه الأجهزة عشان تعرف توصّلك للموقع."

            q.contains("gateway") || q.contains("جيت واي") || q.contains("راوتر") || q.contains("باب") || q.contains("خروج") ->
                "Default Gateway" to "تخيل شبكتك \"أوضة\" فيها أجهزتك 🚪، والـ Default Gateway هو \"الباب\" (الراوتر). أي بيانات عايزة تخرج للإنترنت بره الأوضة لازم تعدي من الباب ده الأول!"

            q.contains("arp") || q.contains("mac") || q.contains("ماك") || q.contains("فيزيائي") || q.contains("اي ار بي") ->
                "ARP & MAC" to "بروتوكول ARP هو اللي بينادي جوه الشبكة ويسأل: \"مين صاحب الـ IP ده؟\" 📢 عشان يعرف الـ MAC Address (العنوان الفيزيائي لكارت الشبكة) ويبعت البيانات للجهاز الصح بالضبط."

            q.contains("ipv4") || q.contains("ipv6") || q.contains("32") || q.contains("128") || q.contains("فرق") ->
                "IPv4 vs IPv6" to "الفرق بسيط جداً 💡:\n• IPv4: عنوان 32-bit (زي 192.168.1.1)، اتعمل زمان وخلصت أرقامه مع كتر الأجهزة.\n• IPv6: عنوان 128-bit طويل جداً، اتعمل عشان كل جهاز في العالم ياخد عنوان خاص بيه وميخلصش أبداً!"

            q.contains("واقف") || q.contains("عطل") || q.contains("مشكلة") || q.contains("ping") || q.contains("فني") ->
                "استكشاف الأعطال" to "لو جهاز واحد فيه نت واقف وباقي الأجهزة شغالة 🛠️:\n1) اتأكد من الكابل وإعدادات الـ IP والـ Default Gateway.\n2) اعمل Ping على الراوتر ثم على 8.8.8.8.\n3) لو الـ Ping شغال والمواقع مش بتفتح، راجع الـ DNS فوراً!"

            q.contains("ip") || q.contains("عنوان") ->
                "عنوان الـ IP" to "عنوان الـ IP هو زي رقم تليفون أو عنوان بيت جهازك على الشبكة 🏠، ومن غيره الأجهزة متعرفش تبعت لبعض بيانات. فيه منه نوعين: IPv4 (32-bit) و IPv6 (128-bit)."

            else ->
                "مساعد ذاكرها صح" to "أهلاً بك يا بطل! 👋 أنا جاهز أشرحلك أي حاجة في Unit 9 بالعامية.\nجرب تسألني عن:\n• DNS (دفتر تليفونات الإنترنت)\n• Default Gateway (باب الشبكة)\n• ARP و الـ MAC Address\n• الفرق بين IPv4 و IPv6\n• خطوات حل مشكلة النت الواقف 🛠️"
        }
    }
}
