package com.athir.androidplus

import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * دليل الاستخدام داخل التطبيق (العربية/الإنجليزية حسب لغة التطبيق).
 * 1.0.168: كل موضوع = ماذا يفعل؟ + خطوات مرقّمة بأسماء الأزرار كما تظهر على الشاشة + نصيحة.
 * زر الدليل يوضع بجانب «آخر حفظ محلي» في المخزون وفي كل تبويب صيانة (يفتح دليل التبويب المفتوح)،
 * وبجانب عناوين أقسام الإعدادات (لكل قسم موضوعه)، وفي الشريط العلوي للرئيسية.
 * لا يُذكر في الدليل أي وصف لصلاحيات الإدارة؛ موضوع «الإدارة» يظهر فقط لمن يرى قسم الإدارة.
 */
internal data class HelpGuideTopic(
    val id: String, val arTitle: String, val enTitle: String,
    val arWhat: String, val enWhat: String,
    val steps: List<Pair<String, String>>,
    val arTip: String, val enTip: String,
    val accent: Color, val icon: ImageVector,
    val adminOnly: Boolean = false
)

internal val HelpGuideTopics: List<HelpGuideTopic> = listOf(
    HelpGuideTopic("home", "الشاشة الرئيسية", "Home screen",
        "نقطة البداية: بطاقتا «المخزون» و«الصيانة» مع أعدادهما، وتحتها بطاقات المستجدات التي تتقلب تلقائيًا.",
        "The starting point: the Inventory and Maintenance tiles with their counts, and below them the update cards that rotate automatically.",
        listOf(
            "اضغط بطاقة «المخزون» أو «الصيانة» للدخول إلى القسم." to "Tap the Inventory or Maintenance tile to open that section.",
            "اسحب بطاقات المستجدات يمينًا أو يسارًا، واضغط البطاقة لفتح تفاصيلها أو السجل المرتبط بها." to "Swipe the update cards, and tap a card to open its details or its linked record.",
            "شارة «منخفض المخزون» داخل البطاقة تفتح المخزون على الأصناف الحمراء والصفراء فقط." to "The Low stock badge on a card opens inventory showing only red and yellow items.",
            "في الشريط العلوي: الجرس يظهر عند وجود تنبيهات جديدة، وشارة النهار/الليل تفتح «التقويم»، وزر الصوت يشغّل الأصوات أو يوقفها، والترس للإعدادات." to "Top bar: the bell appears when there are new alerts, the day/night badge opens the Calendar, the speaker turns sounds on or off, and the gear opens Settings.",
            "اضغط اسمك في الأعلى لتسجيل الخروج." to "Tap your name at the top to sign out."
        ),
        "ابدأ يومك من هنا: راجع الجرس والمستجدات ثم ادخل القسم الذي تحتاجه.",
        "Start your day here: check the bell and the updates, then open the section you need.",
        BlueDeep, SvgIcons.Home),
    HelpGuideTopic("inventory", "المخزون", "Inventory",
        "أصناف مضخة الطين وكمياتها، مقسّمة بالألوان: أحمر (0–1) نافد أو شبه نافد، أصفر (2–3) كمية محدودة، أخضر (4 فأكثر) متوفر.",
        "Slurry-pump items and their quantities, grouped by colour: red (0–1) out or nearly out, yellow (2–3) limited, green (4+) available.",
        listOf(
            "اضغط ＋ أو − بجانب الصنف لتغيير كميته، أو اضغط الرقم نفسه لكتابة الكمية من لوحة الأرقام." to "Tap ＋ or − beside an item to change its quantity, or tap the number itself to type it on the keypad.",
            "بعد التغيير يظهر زرّا «حفظ» و«إلغاء» في الأعلى؛ وإن لم تضغط شيئًا يُحفظ التغيير تلقائيًا بعد 20 ثانية." to "After a change, Save and Cancel appear at the top; if you do nothing, the change saves automatically after 20 seconds.",
            "لا يتغير ترتيب القائمة أثناء التعديل؛ يُعاد الترتيب بعد الحفظ." to "The list does not reorder while you edit; it re-sorts after saving.",
            "أيقونة البحث تبحث بالاسم أو الباركود، وأيقونة المسح تقرأ الباركود بالكاميرا، و⊕ تضيف صنفًا جديدًا." to "The search icon searches by name or barcode, the scan icon reads a barcode with the camera, and ⊕ adds a new item.",
            "اضغط صورة الصنف أو اسمه لعرض الصورة كبيرة، و⋮ بجانبه لتعديل الصنف أو أرشفته." to "Tap an item's photo or name to view the photo large, and ⋮ beside it to edit or archive the item.",
            "⋮ في أعلى الشاشة: «تحليل الاستخدام» (القطع المصروفة في الصيانة)، «سجل الحركات» (من غيّر ماذا ومتى)، «خيارات المخزون» (مشاركة واتساب، طباعة PDF، تصدير CSV)." to "⋮ at the top: Usage insights (parts used in maintenance), Movement log (who changed what and when), Inventory options (WhatsApp share, PDF print, CSV export)."
        ),
        "بدون إنترنت تُحفظ التغييرات على الجهاز وتُرفع وحدها عند عودة الاتصال.",
        "Without internet, changes are kept on the device and upload by themselves when the connection returns.",
        BlueDeep, SvgIcons.Inventory),
    HelpGuideTopic("record", "سجل الصيانة", "Maintenance log",
        "كل أعمال الصيانة المسجلة، الأحدث أولًا. كل بطاقة تعرض نوع العمل، المسؤول عن العمل ومساعديه، التاريخ والوقت والشفت، المعدة، وحالة العمل في اللوح الملون.",
        "All recorded maintenance work, newest first. Each card shows the work type, the person in charge and helpers, date, time and shift, the equipment, and the status on the coloured panel.",
        listOf(
            "اضغط «＋ تسجيل صيانة» واملأ: نوع العمل، المعدة، التاريخ والوقت، فريق العمل، أجزاء المضخة التي استُبدلت، التفاصيل، الصور، والقطع المستخدمة من المخزون." to "Tap ＋ New maintenance and fill in: work type, equipment, date and time, work team, pump parts replaced, details, photos and parts used from inventory.",
            "القطع التي تختارها من المخزون تُخصم من كمياتها تلقائيًا عند الحفظ." to "Parts you pick from inventory are deducted from stock automatically when you save.",
            "في شبكة أجزاء المضخة (يمين ووسط ويسار كما ترى المضخة من أمامها) الرقم في كل خانة هو عمر الجزء بالأيام؛ اختر المواضع التي اشتغلت عليها، ثم علّم «استُبدل» تحت القائمة فقط لما ركّبت له قطعة جديدة فعلًا، فيبدأ عمره من جديد." to "In the pump-parts grid (right, centre and left as you face the pump) the number in each box is the part's age in days; pick the positions you worked on, then tick Replaced below only for those where you actually fitted a new part, so its age restarts.",
            "زر «الكل» يصفّي حسب الحالة أو أعمال النهار/الليل، وأيقونة التقويم تعرض يومًا واحدًا، وأيقونة البحث تبحث في السجلات." to "The All button filters by status or day/night work, the calendar icon shows a single day, and the search icon searches the records.",
            "اضغط أي بطاقة لفتح التفاصيل: تفاصيل العمل، ثم المعدة، ثم فريق العمل، ثم أمر العمل والتقييم، ثم الصور والقطع." to "Tap any card to open its details: work details, then equipment, then work team, then work order and rating, then photos and parts.",
            "من نافذة التفاصيل اضغط «تعديل» لتغيير أي حقل بما فيها التاريخ والوقت، أو «حذف»، لسجلاتك." to "From the details window tap Edit to change any field, including date and time, or Delete — for your own records."
        ),
        "سجّل العمل فور انتهائه، فالوقت يُقترح بوقت الآن ويُحدَّد الشفت منه.",
        "Record the job right after finishing it; the time defaults to now and the shift is set from it.",
        SectionRecord, SvgIcons.History),
    HelpGuideTopic("handovers", "التسليمات", "Handovers",
        "تسلّم عملك للشفت التالي: ما أنجزته في شفتك وما بقي مفتوحًا، مع الصور والملاحظات. الرقم بجانب اسم التبويب هو عدد التسليمات النشطة التي تخصك.",
        "Hand your work to the next shift: what you finished and what is still open, with photos and notes. The number beside the tab name is how many active handovers involve you.",
        listOf(
            "اضغط «＋ تسليم عمل للشفت»؛ يقترح التطبيق المستلم حسب جدول الدوام ويمكنك تغييره." to "Tap ＋ Hand over work; the app suggests the receiver from the duty schedule and you can change it.",
            "أعمالك المسجلة في هذا الشفت تُضاف تلقائيًا، ويمكنك إضافة عمل أنجزته بكتابته." to "Work you recorded this shift is added automatically, and you can add a finished job by typing it.",
            "أضف المهام المتبقية للشفت التالي؛ المستلم يعلّم كل مهمة عند إنجازها أو يكتب سبب عدم إغلاقها." to "Add the remaining tasks for the next shift; the receiver ticks each one when done or writes why it stayed open.",
            "أوامر العمل المفتوحة باسمك تبقى في «أوامر العمل» ويراها المستلم هناك." to "Work orders open in your name stay in Work orders, where the receiver sees them.",
            "اضغط أي تسليم لعرض «السجل الزمني»: متى أُرسل ومتى فُتح وما الذي أُنجز." to "Tap a handover to see its timeline: when it was sent, opened and what was completed."
        ),
        "اكتب المتبقي بوضوح: ما المشكلة، وأين، وما الخطوة التالية.",
        "Write what remains clearly: what the problem is, where, and the next step.",
        SectionHandovers, SvgIcons.Handover),
    HelpGuideTopic("checklists", "قائمة الفحص", "Checklists",
        "فحص منظّم بالمجموعات (الماست والكراون، البي أو بي والكومي، مضخات الطين): لكل موقع أجزاؤه، وتحدد لكل جزء «يعمل» أو «معطل».",
        "A structured check by groups (mast & crown, BOP & Koomey, mud pumps): each location has its parts, and you mark each part OK or Faulty.",
        listOf(
            "اضغط «＋ فحص جديد»؛ ثلاثة أسطر: نوع الفحص (لوحة جانبية: دوري، ماست داون، أسبوعي، أصوات… أو «أخرى»)، والمجموعات، والمشاركون." to "Tap ＋ New check and pick the check type (routine, mast down, weekly, noise…) or Other and type it.",
            "اختر مجموعة أو أكثر؛ المجموعات المختارة تندمج في فحص واحد مقسّم بالمواقع." to "Pick one or more groups; they merge into one check split by location.",
            "أضف المشاركين معك باسم كل واحد ومسماه الوظيفي (مساعد حفار، حفار، إلكتريشن، ميكانيك…)." to "Add the crew with you, each with a job title (assistant driller, driller, electrician, mechanic…).",
            "المواقع تظهر بأسمائها فقط؛ المس الموقع لتظهر أجزاؤه، أو ابحث بالاسم." to "Locations show by name only; tap one to open its parts, or search by name.",
            "لكل جزء ثلاثة مربعات: «يعمل» أو «معطل» أو «لا ينطبق» (المعدة غير موجودة حاليًا). مع «معطل» اختر السبب (مطلوب) والخطورة، واكتب التفاصيل وأرفق صورة إن أردت." to "Each part has three boxes: OK, Faulty or N/A (the equipment isn't there now). With Faulty, pick the reason (required) and severity, and add details or a photo if you like.",
            "«الباقي كله يعمل» يحدد بقية أجزاء الموقع دفعة واحدة." to "“Mark the rest OK” sets the remaining parts of a location at once.",
            "بعد الحفظ يُرفع تلقائيًا، ويمكن إرفاقه مع تسليم الشفت، وفتحه PDF." to "After saving it uploads automatically, can be attached to a shift handover, and opens as a PDF."
        ),
        "ما تحدده يُحفظ كمسودة في الهاتف حتى تحفظ الفحص، فلا يضيع لو خرجت.",
        "What you mark is kept as a draft on the phone until you save, so nothing is lost if you leave.",
        SectionChecklist, SvgIcons.Checklist),
    HelpGuideTopic("orders", "أوامر العمل", "Work orders",
        "طلب صيانة لعطل أو مهمة قبل تنفيذها: المشكلة، المعدة، الأولوية، والمسؤول عن تنفيذه. يمر بالمراحل: مفتوح ← قيد التنفيذ ← معلّق ← مكتمل.",
        "A maintenance request for a fault or task before it is done: the problem, the equipment, the priority and who will do it. It moves through Open → In progress → On hold → Completed.",
        listOf(
            "اضغط «＋ أمر عمل جديد» وأجب بالترتيب: ما المشكلة؟ المعدة، الأولوية (منخفضة، متوسطة، عالية، عاجلة)، ثم المسؤول." to "Tap ＋ New work order and answer in order: what is the problem, the equipment, the priority (low, medium, high, urgent), then the assignee.",
            "اضغط أي أمر لفتح تفاصيله، واضغط المرحلة في «الحالة» لتغييرها مباشرة." to "Tap an order to open its details, and tap a stage under Status to change it directly.",
            "من التفاصيل: «صرف قطعة» يصرف قطعة من المخزون على هذا الأمر، و«ملاحظات العمل» لتسجيل ما أُنجز." to "In the details: Issue a part takes a part from inventory for this order, and Work notes records what was done.",
            "عند الإنجاز اكتب «التشخيص والحل» ثم انقل الأمر إلى «مكتمل»." to "When finished, fill in Diagnosis & fix and move the order to Completed."
        ),
        "الأوامر العاجلة تُرسل تنبيهًا لمن هم في الدوام؛ اختر «عاجلة» للأعطال التي توقف العمل فقط.",
        "Urgent orders alert the people on duty; choose Urgent only for faults that stop work.",
        SectionWorkOrders, SvgIcons.Clipboard),
    HelpGuideTopic("assets", "الأصول", "Assets",
        "قائمة المعدات (مثل المضخات) برمزها وموقعها. كل أصل يجمع أوامر العمل الخاصة به وآخر أعمال الصيانة عليه.",
        "The equipment list (such as the pumps) with code and location. Each asset gathers its own work orders and its latest maintenance.",
        listOf(
            "اضغط أي أصل لعرض بياناته وأوامره وآخر أعمال الصيانة عليه." to "Tap an asset to see its details, its orders and its latest maintenance.",
            "اضغط أمر عمل من داخل الأصل لفتح تفاصيل ذلك الأمر." to "Tap a work order inside the asset to open that order's details.",
            "الأصل المؤرشف يبقى بسجلاته القديمة ولا يظهر عند إنشاء عمل جديد." to "An archived asset keeps its old records and no longer appears when creating new work."
        ),
        "اختر الأصل نفسه دائمًا عند تسجيل العمل حتى يكتمل تاريخ المعدة.",
        "Always pick the same asset when recording work so the equipment history stays complete.",
        SectionAssets, SvgIcons.Excavator),
    HelpGuideTopic("reports", "التقارير", "Reports",
        "ملخص الصيانة لفترة تختارها: معاينة منسقة للسجلات، ستة مؤشرات، أفضل الفنيين، القطع المصروفة، والأصول الأكثر أوامر.",
        "A maintenance summary for the period you choose: a formatted preview of the records, six indicators, top technicians, parts issued and the assets with most orders.",
        listOf(
            "اختر الفترة من الشريط: اليوم، الأسبوع، الشهر، الكل." to "Pick the period from the bar: Today, Week, Month, All.",
            "راجع «معاينة التقرير»؛ هي نفس ما سيُرسل عند المشاركة." to "Review the Report preview; it is exactly what will be sent when you share.",
            "من بطاقة التقرير في أعلى التبويب أرسل التقرير عبر واتساب أو احفظه PDF أو CSV." to "From the report card at the top of the tab, send the report on WhatsApp or save it as PDF or CSV."
        ),
        "تقرير «اليوم» في نهاية الشفت يعطي صورة سريعة لما أُنجز.",
        "A Today report at the end of the shift gives a quick picture of what was done.",
        SectionReports, SvgIcons.Chart),
    HelpGuideTopic("insights", "الإنجازات والتحليل", "Insights",
        "لوحة أداء: عدد السجلات والمكتمل منها وأوامر العمل، وأعمال آخر سبعة أيام، وتقويم الصيانة، والشارات مثل «أول خطوة» و«سلسلة مستمرة» و«خبير الصيانة».",
        "A performance board: records, how many are completed, work orders, the last seven days of work, the maintenance calendar, and badges such as First step, Streak and Maintenance expert.",
        listOf(
            "راجع لوحة الأداء، واضغط أي يوم في تقويم الصيانة لعرض سجلات ذلك اليوم في «السجل»." to "Check the performance board, and tap a day in the maintenance calendar to show that day's records in the log.",
            "كل شارة تُكتب تحتها طريقة الحصول عليها، مثل: 10 أعمال مكتملة أو 3 أيام متتالية من العمل." to "Each badge shows how to earn it, for example 10 completed jobs or 3 days in a row."
        ),
        "إكمال حالة العمل إلى «مكتمل» وتسجيل التقييم يرفعان أرقامك.",
        "Setting work to Completed and adding a rating raise your numbers.",
        SectionInsights, SvgIcons.Shield),
    HelpGuideTopic("partlife", "عمر الأجزاء", "Part lifespan",
        "يحسب عمر كل جزء في المضخة من تاريخ آخر تركيب له، ويبيّن المتبقي أو المتجاوز بالأيام أو الساعات.",
        "Works out each pump part's age from its last installation date and shows the time left or overdue, in days or hours.",
        listOf(
            "اختر المضخة لترى أجزاءها في شبكة: يمين ووسط ويسار كما ترى المضخة من أمامها." to "Choose the pump to see its parts in a grid: right, centre and left as you face the pump.",
            "يصلك تنبيه قبل انتهاء عمر الجزء بأسبوع وعند انتهائه." to "You get an alert a week before a part's life ends and when it ends.",
            "يبدأ عمر الجزء من جديد فقط عندما تسجّل عملًا وتعلّم ذلك الموضع «استُبدل»؛ اختيار الجزء في العمل وحده لا يغيّر عمره." to "A part's age restarts only when you record work and tick that position as Replaced; just selecting the part in a job does not change its age."
        ),
        "إن ظهر «لا توجد أجزاء بعمر مضبوط» فلم يُسجَّل تركيب لهذه الأجزاء بعد.",
        "If it says no parts have a set lifespan, no installation has been recorded for them yet.",
        SectionPartAge, SvgIcons.Wrench),
    HelpGuideTopic("agenda", "التقويم", "Calendar",
        "تقويمك الشخصي: أيام النهار والليل والإجازة حسب شفتك، والأيام التي فيها أعمال صيانة، ومواعيدك وملاحظاتك مع تذكير.",
        "Your personal calendar: day, night and off days by your shift, the days that have maintenance work, and your appointments and notes with reminders.",
        listOf(
            "افتحه من شارة النهار/الليل في أعلى الرئيسية ثم «التقويم الكامل». كل صف أسبوع شريط ملوّن لمرحلة واحدة: وصول ونهار، تحويل وليل، ثم الإجازة." to "Open it from the day/night badge at the top of Home, then «Full calendar». Each week row is one coloured ribbon for one phase: arrival and days, switch and nights, then leave.",
            "تنقّل بين الشهور بالسهمين أو بالسحب، وبدّل بين الميلادي والهجري؛ اضغط اسم الشهر للعودة لليوم." to "Move between months with the arrows or by swiping, and switch between Gregorian and Hijri; tap the month name to return to today.",
            "إذا اختلف التاريخ الهجري يومًا عن رؤية الهلال، استخدم «تصحيح التاريخ الهجري» تحت التقويم: − لنقص يوم و＋ لزيادته." to "If the Hijri date is a day off from the moon sighting, use «Hijri date correction» under the calendar: − for one day less, ＋ for one day more.",
            "النقطة الخضراء موعد، والأرجوانية مناسبة، والكحلية أعمال صيانة في ذلك اليوم." to "A green dot is an appointment, purple an occasion, and navy maintenance work that day.",
            "اضغط أي يوم لعرض أعماله ومواعيده، وأيقونة البحث تجد يومًا بموعد أو عمل صيانة أو تاريخ." to "Tap any day to see its work and appointments, and the search icon finds a day by appointment, maintenance work or date.",
            "اضغط ＋ في الأعلى لإضافة موعد عمل أو دورة أو ملاحظة، واختر نوعه ليظهر بلونه." to "Tap ＋ at the top to add a work appointment, course or note, and pick its type so it shows in its colour.",
            "حدد وقت التذكير؛ بدون وقت يُحسب الموعد الساعة 8:00 صباحًا." to "Set the reminder time; without a time the appointment counts as 8:00 AM.",
            "تذكيرات الدوام والإجازة والمناسبات تلقائية، وتختار توقيتها من الإعدادات ← الإشعارات." to "Duty, leave and occasion reminders are automatic, and you choose their timing in Settings → Notifications."
        ),
        "الموقع الذي تكتبه للموعد يُفتح في الخرائط من الإشعار.",
        "The location you enter for an appointment opens in Maps from the notification.",
        Color(0xFF7652B5), SvgIcons.Calendar),
    HelpGuideTopic("appearance", "المظهر واللغة", "Appearance & language",
        "شكل التطبيق ولغته وحجم الكتابة ونوع الخط.",
        "How the app looks: theme, language, text size and font.",
        listOf(
            "«المظهر»: فاتح للنهار أو داكن مريح ليلًا." to "Theme: light for daytime or dark for night.",
            "«لغة الواجهة»: العربية أو English؛ الدليل يتبع اللغة نفسها." to "Interface language: Arabic or English; this guide follows the same language.",
            "«حجم الخط»: اسحب المؤشر لترى المعاينة، ويُطبَّق الحجم عند رفع إصبعك." to "Text size: drag the slider to preview; the size applies when you lift your finger.",
            "«نوع الخط»: اختر الخط الأوضح لك." to "Font: choose the font that reads best for you."
        ),
        "إن كانت النصوص تُقطع في شاشتك فقلّل حجم الخط قليلًا.",
        "If text gets cut off on your screen, reduce the text size a little.",
        Blue, SvgIcons.Palette),
    HelpGuideTopic("alerts", "الإشعارات والصوت", "Notifications & sound",
        "الأصوات والاهتزاز، وتشغيل أو إيقاف كل نوع من الإشعارات.",
        "Sounds and vibration, and turning each notification type on or off.",
        listOf(
            "«أصوات التطبيق»: أصوات الحفظ والرفع والتنبيه." to "App sounds: the save, upload and alert sounds.",
            "«الاهتزاز»: تشغيله وقوته عند الضغط على الأزرار." to "Vibration: on/off and its strength when you tap buttons.",
            "«أنواع الإشعارات»: قائمة بالأنواع (صيانة، مخزون، تسليم، أوامر عمل، إجازات، مواعيد، قطع، تحديثات)؛ أوقف ما لا يهمك." to "Notification types: a list of the types (maintenance, inventory, handover, work orders, leave, appointments, parts, updates); turn off what you don't need."
        ),
        "أبقِ إشعارات التسليم وأوامر العمل مفعّلة حتى لا يفوتك عمل موجّه إليك.",
        "Keep handover and work-order notifications on so you don't miss work sent to you.",
        Color(0xFF4F46E5), SvgIcons.Bell),
    HelpGuideTopic("motion", "الحركة والتنقل", "Motion & navigation",
        "سرعة الحركات في الشاشات، والقسم الذي يفتح عند تشغيل التطبيق.",
        "Screen animations, and which section opens when the app starts.",
        listOf(
            "«تقليل الحركة»: يوقف الحركات والانتقالات إن كانت تزعجك أو الجهاز بطيئًا." to "Reduce motion: stops animations and transitions if they bother you or the phone is slow.",
            "«فتح آخر قسم»: عند تشغيله يعود التطبيق إلى آخر قسم كنت فيه بدل الرئيسية." to "Reopen last section: when on, the app returns to the last section you used instead of Home."
        ),
        "فعّل «فتح آخر قسم» إن كنت تعمل غالبًا في قسم واحد.",
        "Turn on Reopen last section if you mostly work in one section.",
        Teal, SvgIcons.Motion),
    HelpGuideTopic("admin", "الإدارة", "Administration",
        "صفحات ضبط النظام لكل المستخدمين: إعدادات الصيانة، المستجدات، النسخ الاحتياطي، سلة التسليمات، وسجل الأعطال.",
        "System pages that affect every user: maintenance settings, updates, backup, handover trash and the error log.",
        listOf(
            "«إعدادات الصيانة»: الموقع وجهاز الحفر، أنواع العمل، أجزاء المضخة، وتاريخ بداية دوران الشفتات (يوم أحد)." to "Maintenance settings: site and rig, work types, pump parts, and the shift-rotation start date (a Sunday).",
            "«ملخص الأسبوع»: يصل كل أحد صباحًا لحسابات الإدارة والمراقبين، ويُفتح أيضًا من «التقارير»." to "Weekly summary: arrives every Sunday morning for management and observer accounts, and opens from Reports too.",
            "«قوائم الفحص»: «المجموعات» تختار أجزاءها بعلامة صح وكل جزء في مجموعة واحدة، و«المواقع والأجزاء» بأسمائها وصورها، و«الخيارات» لأنواع الفحص ووظائف المشاركين وأسباب العطل." to "Checklists: Groups tick their parts (each part in one group), Locations & parts hold names and photos, and Options set check types, crew roles and fault reasons.",
            "«الحسابات»: لكل حساب نوع: «موظف» يسجل ويعدّل، أو «مراقب» يشاهد ويستخدم التقويم فقط ولا يظهر في قوائم المنفذين ولا التسليمات؛ وللمراقب مفتاحان: تحميل التقارير، وطباعة المخزون." to "Accounts: each account has a type: Employee records and edits, or Viewer only views and uses the calendar and isn't listed among workers or handovers; a viewer has two switches: download reports, and print inventory.",
            "«الإعلانات والمستجدات»: إضافة بطاقة توعية أو تنبيه للرئيسية مع معاينة قبل الحفظ." to "Announcements: add an awareness or alert card to Home, with a preview before saving.",
            "«النسخة الاحتياطية»: نسخة من أصناف المخزون." to "Backup: a copy of the inventory items.",
            "«سلة محذوفات التسليمات»: استعادة تسليم محذوف خلال 30 يومًا." to "Handover trash: restore a deleted handover within 30 days.",
            "«سجل الأعطال»: أخطاء التطبيق التي حدثت على الأجهزة، لإرسالها للمطوّر." to "Error log: app errors that happened on devices, to send to the developer."
        ),
        "أي تغيير هنا يظهر عند كل المستخدمين؛ راجع المعاينة قبل الحفظ.",
        "Any change here shows for every user; check the preview before saving.",
        Color(0xFF7652B5), SvgIcons.Sliders, adminOnly = true),
    HelpGuideTopic("data", "البيانات والتطبيق", "Data & app",
        "ما يحفظه التطبيق على جهازك، والعمليات التي تنتظر الرفع، ومعلومات الإصدار.",
        "What the app keeps on your phone, the operations waiting to upload, and version information.",
        listOf(
            "«التخزين والمزامنة»: حجم البيانات والصور، والعمليات المنتظرة؛ ومنها تعيد المحاولة أو تتجاهل عملية متعارضة." to "Storage & sync: data and image size and pending operations; from here you retry or discard a conflicting one.",
            "«دليل الاستخدام»: هذا الدليل كاملًا." to "User guide: this full guide.",
            "«أزرار الدليل في الشاشات»: تظهر في الرئيسية والأقسام أول 10 أيام تستخدم فيها التطبيق ثم تختفي؛ اضغطه لإخفائها الآن أو لإعادتها 10 أيام. أزرار الإعدادات تبقى دائمًا." to "Guide buttons on screens: they show on Home and the sections for your first 10 days of use, then hide; tap it to hide them now or bring them back for 10 days. The Settings buttons always stay.",
            "«حول التطبيق»: رقم الإصدار والمطوّر. والتحديثات الجديدة تظهر في بطاقة أعلى الإعدادات." to "About: version number and developer. New updates appear in the card at the top of Settings.",
            "تسجيل الخروج من اسمك في أعلى الرئيسية؛ العمليات غير المرفوعة تبقى محفوظة لحسابك." to "Sign out from your name at the top of Home; operations not yet uploaded stay saved for your account."
        ),
        "إن ظهر شريط أحمر عن عملية متعارضة، افتح «التخزين والمزامنة» وراجعها.",
        "If a red bar mentions a conflicting operation, open Storage & sync and review it.",
        Color(0xFF0F766E), SvgIcons.Database)
)

internal fun helpGuideTopic(id: String): HelpGuideTopic? = HelpGuideTopics.firstOrNull { it.id == id }

/**
 * 1.0.170: أزرار الدليل في الرئيسية والأقسام تظهر لأول 10 أيام استخدام ثم تختفي؛ أزرار أقسام الإعدادات تبقى دائمًا.
 * يوم الاستخدام = يوم فُتح فيه التطبيق (أيام الإجازة لا تُحسب). العدّ لكل جهاز، و«إظهار مجددًا» في الإعدادات يعيد 10 أيام.
 */
internal object GuideButtons {
    const val DAYS = 10
    private const val PREFS = "guide_buttons"
    var daysLeft by mutableIntStateOf(DAYS)
        private set
    val visible: Boolean get() = daysLeft > 0
    private fun prefs(ctx: android.content.Context) = ctx.getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE)
    private fun today() = java.time.LocalDate.now().toString()
    /** يُستدعى عند كل فتح/عودة للتطبيق: أول فتح في يوم جديد ينقص يومًا. */
    fun recordUse(ctx: android.content.Context) {
        val p = prefs(ctx); val day = today()
        var left = p.getInt("left", DAYS)
        val last = p.getString("last", null)
        if (last != day) { if (last != null) left = (left - 1).coerceAtLeast(0); p.edit().putString("last", day).putInt("left", left).apply() }
        daysLeft = left
    }
    fun showAgain(ctx: android.content.Context) { prefs(ctx).edit().putString("last", today()).putInt("left", DAYS).apply(); daysLeft = DAYS }
    fun hideNow(ctx: android.content.Context) { prefs(ctx).edit().putString("last", today()).putInt("left", 0).apply(); daysLeft = 0 }
}

/** موضوع الدليل لكل تبويب صيانة (أرقام التبويبات الداخلية). */
internal fun maintenanceGuideTopic(tab: Int): String = when (tab) { 1 -> "orders"; 2 -> "assets"; 3 -> "reports"; 4 -> "insights"; 5 -> "partlife"; 6 -> "handovers"; 7 -> "checklists"; else -> "record" }

/** زر الدليل (يختفي بعد أيام الاستخدام إلا مع alwaysShow): دائرة بتدرّج لون القسم وأيقونة كتاب الدليل، بحجم صغير لا يزاحم ما حوله. */
@Composable internal fun GuideInfoButton(topicId: String, modifier: Modifier = Modifier, size: Dp = 30.dp, alwaysShow: Boolean = false) {
    if (!alwaysShow && !GuideButtons.visible) return
    val topic = helpGuideTopic(topicId) ?: return
    var open by remember { mutableStateOf(false) }
    Box(
        modifier.size(size).shadow(2.dp, CircleShape).clip(CircleShape)
            .background(Brush.linearGradient(listOf(lerp(topic.accent, Color.White, .18f), topic.accent)))
            .border(1.dp, Color.White.copy(alpha = .55f), CircleShape)
            .clickable { uiTick(); open = true },
        contentAlignment = Alignment.Center
    ) {
        Icon(SvgIcons.Guide, tr("دليل: " + topic.arTitle, "Guide: " + topic.enTitle), tint = Color.White, modifier = Modifier.size(size * .56f))
    }
    if (open) HelpGuideDialog(topic) { open = false }
}

/** سطر «آخر حفظ محلي» مع زر الدليل في طرفه — نفس المكان في المخزون وكل تبويبات الصيانة. */
@Composable internal fun CacheStampWithGuide(value: Long, topicId: String, text: (String, String) -> String) {
    Row(Modifier.fillMaxWidth().padding(end = 10.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) { LocalCacheTimestamp(value, text) }
        GuideInfoButton(topicId, size = 26.dp)
    }
}

@Composable internal fun HelpGuideDialog(topic: HelpGuideTopic, onDismiss: () -> Unit) {
    DetailDialogFrame(
        icon = topic.icon, accent = topic.accent,
        title = tr(topic.arTitle, topic.enTitle),
        subtitle = tr("دليل الاستخدام", "User guide"),
        onDismiss = onDismiss,
        footer = {
            Button(onClick = onDismiss, shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = topic.accent), modifier = Modifier.weight(1f)) {
                Text(tr("فهمت", "Got it"), fontWeight = FontWeight.Bold)
            }
        }
    ) {
        OrderSection(tr("ماذا يفعل؟", "What is it?"), topic.accent, icon = SvgIcons.Info, number = 1) {
            Text(tr(topic.arWhat, topic.enWhat), fontSize = 14.sp, lineHeight = 22.sp, color = MaterialTheme.colorScheme.onSurface)
        }
        OrderSection(tr("كيف تستخدمه؟", "How to use it"), topic.accent, icon = SvgIcons.Check, number = 2) {
            topic.steps.forEachIndexed { i, step ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    Box(Modifier.padding(top = 2.dp).size(20.dp).clip(CircleShape).background(topic.accent.copy(alpha = .14f)), contentAlignment = Alignment.Center) {
                        Text("${i + 1}", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = topic.accent)
                    }
                    Text(tr(step.first, step.second), Modifier.weight(1f).padding(start = 8.dp), fontSize = 13.sp, lineHeight = 20.sp, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
        OrderSection(tr("نصيحة", "Tip"), Warning, icon = SvgIcons.Star, number = 3) {
            Text(tr(topic.arTip, topic.enTip), Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Warning.copy(alpha = .08f)).padding(10.dp), fontSize = 13.sp, lineHeight = 20.sp, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

/** صفحة الدليل الكاملة: قائمة مرقّمة بالأقسام، كل سطر يفتح شرح قسمه. */
@Composable internal fun HelpGuideScreen(isAdmin: Boolean, onDismiss: () -> Unit) {
    var opened by remember { mutableStateOf<HelpGuideTopic?>(null) }
    val topics = remember(isAdmin) { HelpGuideTopics.filter { isAdmin || !it.adminOnly } }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    DetailDialogFrame(
        icon = SvgIcons.Guide, accent = BlueDeep,
        title = tr("دليل الاستخدام", "User guide"),
        subtitle = tr("اختر القسم لعرض شرحه وخطواته", "Pick a section to see its explanation and steps"),
        onDismiss = onDismiss,
        footer = {
            Button(onClick = onDismiss, shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = BlueDeep), modifier = Modifier.weight(1f)) {
                Text(tr("إغلاق", "Close"), fontWeight = FontWeight.Bold)
            }
        }
    ) {
        topics.forEachIndexed { idx, topic ->
            if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .5f))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { uiTick(); opened = topic }.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(24.dp).clip(CircleShape).background(topic.accent), contentAlignment = Alignment.Center) {
                    Text("${idx + 1}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Icon(topic.icon, null, tint = topic.accent, modifier = Modifier.padding(start = 8.dp).size(17.dp))
                Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                    Text(tr(topic.arTitle, topic.enTitle), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = topic.accent)
                    Text(tr(topic.arWhat, topic.enWhat), fontSize = 11.sp, lineHeight = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Icon(if (rtl) Icons.Default.ChevronLeft else Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
            }
        }
    }
    opened?.let { HelpGuideDialog(it) { opened = null } }
}
