package com.kichikan.ak1.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kichikan.ak1.R
import com.kichikan.ak1.data.AppRepository
import com.kichikan.ak1.data.DailyQuotes
import com.kichikan.ak1.domain.calendar.JalaliCalendar
import com.kichikan.ak1.domain.model.AttendanceStatus
import com.kichikan.ak1.domain.model.HistoryEvent
import com.kichikan.ak1.ui.AvatarRender
import com.kichikan.ak1.ui.MemberAvatar
import com.kichikan.ak1.ui.RingReportDialog
import com.kichikan.ak1.ui.theme.AppIcon
import com.kichikan.ak1.ui.theme.Card as AkCard
import com.kichikan.ak1.ui.theme.GlassIcon
import com.kichikan.ak1.ui.theme.GlassKind
import com.kichikan.ak1.ui.theme.Motion
import com.kichikan.ak1.ui.theme.AK1ColorTokens
import com.kichikan.ak1.ui.theme.AK1Spacing
import com.kichikan.ak1.ui.theme.AK1Shapes
import com.kichikan.ak1.ui.theme.Neon
import androidx.compose.runtime.setValue
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Composable
internal fun HomeDashboardScreen(
    repo: AppRepository,
    padding: PaddingValues,
    openMembers: () -> Unit,
    changed: () -> Unit,
    open: (Tab) -> Unit
) {
    val data by repo.homeState.collectAsState()
    var identityOpen by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("ak1_settings", android.content.Context.MODE_PRIVATE) }
    val photoUri = remember { prefs.getString("ring_profile_image", null) }
    val ringPhoto = remember(photoUri) {
        photoUri?.let { AvatarRender.decodeSampled(context, android.net.Uri.parse(it), 256)?.asImageBitmap() }
    }
    val bannerUri = remember { prefs.getString("ring_home_banner", null) }
    val ringBanner = remember(bannerUri) {
        bannerUri?.let { AvatarRender.decodeSampled(context, android.net.Uri.parse(it), 960)?.asImageBitmap() }
    }
    val today = LocalDate.now()
    val jalali = remember(today) { JalaliCalendar.fromGregorian(today) }
    val quote = remember(today) { DailyQuotes.today(context) }
    val quickShortcuts = HomeShortcutCatalog.all.filter { HomeShortcutCatalog.isEnabled(prefs, it) }

    Column(
        Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        HomeIdentityHero(
            ringName = data.ring?.ringName ?: "حلقه من",
            day = jalali.day,
            month = JalaliCalendar.MONTH_NAMES[jalali.month - 1],
            year = jalali.year,
            photo = ringPhoto,
            banner = ringBanner
        )
        WeeklyPulseCard(repo) { open(Tab.WEEKLY_PULSE) }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("مسیرهای سریع", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("دسترسی مستقیم به بخش‌های پرکاربرد", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.weight(1f))
                Surface(shape = RoundedCornerShape(50), color = AK1ColorTokens.accentPrimary.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, AK1ColorTokens.accentPrimary.copy(alpha = 0.25f))) {
                    Text("${quickShortcuts.size} میانبر", Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelSmall, color = AK1ColorTokens.accentPrimary,
                        fontWeight = FontWeight.SemiBold)
                }
            }
            quickShortcuts.chunked(2).forEach { rowItems ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowItems.forEach { shortcut ->
                        QuickLaunchItem(
                            shortcut.title, shortcut.icon,
                            when (shortcut.section) {
                                ShortcutSection.GENERAL -> AK1ColorTokens.accentPrimary
                                ShortcutSection.PROGRESS -> AK1ColorTokens.accentSecondary
                                ShortcutSection.REFINERY -> AK1ColorTokens.accentReward
                            },
                            {
                                when {
                                    shortcut.key == "home_members" -> openMembers()
                                    shortcut.key == "home_identity" -> identityOpen = true
                                    shortcut.target != null -> open(shortcut.target)
                                }
                            },
                            Modifier.weight(1f)
                        )
                    }
                    repeat(2 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            if (quickShortcuts.isEmpty()) {
                AkCard(Modifier.fillMaxWidth()) {
                    Text("از تنظیمات، میانبرهای موردنیازت را به خانه اضافه کن.", Modifier.padding(14.dp),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
    if (identityOpen) EconomyDialog(repo, changed) { identityOpen = false }
}

@Composable
private fun HomeIdentityHero(
    ringName: String, day: Int, month: String, year: Int,
    photo: androidx.compose.ui.graphics.ImageBitmap?, banner: androidx.compose.ui.graphics.ImageBitmap?
) {
    val accentPrimary = AK1ColorTokens.accentPrimary
    val accentSecondary = AK1ColorTokens.accentSecondary
    Box(
        Modifier.fillMaxWidth().heightIn(min = 142.dp).clip(RoundedCornerShape(AK1Shapes.hero))
            .background(Brush.linearGradient(listOf(
                AK1ColorTokens.surfaceHero, AK1ColorTokens.surfaceRaised, AK1ColorTokens.surface
            )))
    ) {
        if (banner != null) {
            Image(bitmap = banner, contentDescription = null, modifier = Modifier.matchParentSize(),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop, alpha = 0.22f)
        }
        Box(Modifier.matchParentSize().background(Brush.horizontalGradient(listOf(
            Color.Black.copy(alpha = 0.22f), Color.Transparent, accentPrimary.copy(alpha = 0.10f)
        ))))
        Box(Modifier.align(Alignment.TopEnd).size(118.dp).offset(x = 28.dp, y = (-34).dp)
            .background(accentSecondary.copy(alpha = 0.10f), CircleShape))
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(62.dp).drawBehind {
                    drawCircle(brush = Brush.sweepGradient(listOf(accentPrimary, accentSecondary, accentPrimary)),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx()))
                    drawCircle(color = accentPrimary.copy(alpha = 0.16f), radius = size.minDimension * 0.62f)
                }, contentAlignment = Alignment.Center) {
                    Surface(Modifier.size(52.dp), shape = CircleShape, color = AK1ColorTokens.surfaceRaised) {
                        if (photo != null) Image(photo, contentDescription = "نشان حلقه", modifier = Modifier.fillMaxSize())
                        else Box(contentAlignment = Alignment.Center) {
                            Text("AK1", color = accentPrimary, fontWeight = FontWeight.ExtraBold,
                                style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("حلقه تربیتی", color = accentPrimary, style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold)
                    Text(ringName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("فضای اختصاصی مدیریت و رشد اعضا", style = MaterialTheme.typography.labelSmall,
                        color = AK1ColorTokens.textSecondary)
                }
                Surface(shape = RoundedCornerShape(14.dp), color = AK1ColorTokens.surfaceRaised.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, accentPrimary.copy(alpha = 0.34f))) {
                    Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(day.toString(), color = accentPrimary, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                        Text("$month $year", color = AK1ColorTokens.textSecondary, fontSize = 9.sp)
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Box(Modifier.size(7.dp).background(AK1ColorTokens.success, CircleShape))
                Text("حلقه فعال", style = MaterialTheme.typography.labelSmall, color = AK1ColorTokens.textSecondary)
                Spacer(Modifier.weight(1f))
                Text("نگاه مربی", style = MaterialTheme.typography.labelSmall,
                    color = AK1ColorTokens.textSecondary, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
@Composable
private fun HeroMetricPill(label: String, value: String, tint: Color) {
    Surface(shape = RoundedCornerShape(12.dp), color = Color.White.copy(alpha = 0.07f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.30f))) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(value, color = tint, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(label, color = Neon.Ice.copy(alpha = 0.78f), fontSize = 10.sp)
        }
    }
}

@Composable
private fun TodayMissionBoard(
    sessionCount: Int, attendanceCount: Int, missionCount: Int,
    openSessions: () -> Unit, openWorkshop: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("عملیات امروز", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text("LIVE BOARD", color = Neon.Cyan, fontSize = 9.sp, letterSpacing = 1.3.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AkCard(onClick = openSessions, modifier = Modifier.weight(1.12f).heightIn(min = 126.dp), accent = Neon.Cyan) {
                Column(Modifier.fillMaxSize().padding(13.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    GlassIcon(GlassKind.MEMBERS, size = 30.dp, tint = Neon.Cyan)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(sessionCount.toString(), fontSize = 27.sp, fontWeight = FontWeight.Bold, color = Neon.Cyan)
                        Text("جلسه امروز", style = MaterialTheme.typography.labelMedium)
                        Text("$attendanceCount ثبت حضور امروز", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                    }
                }
            }
            AkCard(onClick = openWorkshop, modifier = Modifier.weight(0.88f).heightIn(min = 126.dp), accent = Neon.Gold) {
                Column(Modifier.fillMaxSize().padding(13.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    GlassIcon(GlassKind.POINTS, size = 30.dp, tint = Neon.Gold)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(missionCount.toString(), fontSize = 27.sp, fontWeight = FontWeight.Bold, color = Neon.Gold)
                        Text("مأموریت فعال", style = MaterialTheme.typography.labelMedium)
                        Text("ورود به پالایشگاه", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyPulseCard(repo: AppRepository, onClick: () -> Unit) {
    val observedDomainState = repo.homeState.collectAsState().value
    val zone = remember { ZoneId.systemDefault() }
    val today = LocalDate.now(zone)
    val days = remember(today) { (6 downTo 0).map { today.minusDays(it.toLong()) } }
    val counts = days.map { day ->
        observedDomainState.attendance.count {
            (it.status == AttendanceStatus.PRESENT || it.status == AttendanceStatus.LATE) &&
                Instant.ofEpochMilli(it.dateEpochMillis).atZone(zone).toLocalDate() == day
        }
    }
    val peak = (counts.maxOrNull() ?: 0).coerceAtLeast(1)
    AkCard(onClick = onClick, modifier = Modifier.fillMaxWidth(), accent = AK1ColorTokens.success) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("نبض هفتگی حلقه", style = MaterialTheme.typography.titleMedium)
                    Text("روند حضور ثبت‌شده اعضا", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                }
                Text(counts.sum().toString(), color = AK1ColorTokens.success, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Row(Modifier.fillMaxWidth().height(76.dp), horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom) {
                days.forEachIndexed { index, day ->
                    val fraction by animateFloatAsState(counts[index].toFloat() / peak,
                        animationSpec = tween(Motion.Medium), label = "pulse-bar-$index")
                    Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            Modifier.weight(1f).fillMaxWidth(),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            val barBrush = if (day == today) {
                                Brush.verticalGradient(listOf(AK1ColorTokens.accentPrimary, AK1ColorTokens.success))
                            } else {
                                Brush.verticalGradient(
                                    listOf(
                                        AK1ColorTokens.accentSecondary.copy(alpha = 0.8f),
                                        AK1ColorTokens.accentPrimary.copy(alpha = 0.42f)
                                    )
                                )
                            }
                            Box(
                                Modifier.fillMaxWidth()
                                    .fillMaxHeight(fraction.coerceAtLeast(0.035f))
                                    .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp))
                                    .background(barBrush)
                            )
                        }
                        Text(listOf("ی", "د", "س", "چ", "پ", "ج", "ش")[day.dayOfWeek.value % 7],
                            color = if (day == today) AK1ColorTokens.success else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun MentorSignalCard(
    insightCount: Int, highPriorityCount: Int, hasAttentionItems: Boolean, onClick: () -> Unit
) {
    AkCard(onClick = onClick, modifier = Modifier.fillMaxWidth(), accent = Neon.Magenta) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(Neon.Magenta.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center) {
                Text("✦", color = Neon.Magenta, fontSize = 27.sp)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("دستیار مربی", style = MaterialTheme.typography.titleMedium)
                Text(
                    if (hasAttentionItems) "$insightCount مورد برای بررسی • اولویت بالا: $highPriorityCount"
                    else "در داده‌های فعلی مورد مهمی برای پیگیری پیدا نشد",
                    color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall
                )
            }
            Text("←", color = Neon.Cyan, fontSize = 22.sp)
        }
    }
}

@Composable
private fun RecentActivitySection(events: List<HistoryEvent>) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("ردّ فعالیت‌ها", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text("RECENT LOG", color = Neon.Violet, fontSize = 9.sp, letterSpacing = 1.2.sp)
        }
        if (events.isEmpty()) {
            AkCard(modifier = Modifier.fillMaxWidth(), accent = Neon.Violet) {
                Text("هنوز رویدادی ثبت نشده است. با شروع فعالیت اعضا، گزارش اتفاقات اینجا دیده می‌شود.",
                    Modifier.padding(15.dp), color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall)
            }
        } else {
            AkCard(modifier = Modifier.fillMaxWidth(), accent = Neon.Violet) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 5.dp)) {
                    events.forEachIndexed { index, event ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(Modifier.size(8.dp).clip(CircleShape)
                                .background(if (index == 0) Neon.Cyan else Neon.Violet.copy(alpha = 0.72f)))
                            Text(event.title, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(event.amount?.let { if (it > 0) "+$it" else it.toString() } ?: "",
                                color = Neon.Green, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        if (index != events.lastIndex) Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.06f)))
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickLaunchStrip(onSessions: () -> Unit, onCompetition: () -> Unit, onWorkshop: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Text("دسترسی عملیاتی", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            QuickLaunchItem("جلسات", R.drawable.icon_services_sessions, Neon.Cyan, onSessions, Modifier.weight(1f))
            QuickLaunchItem("رقابت", R.drawable.icon_services_competition, Neon.Gold, onCompetition, Modifier.weight(1f))
            QuickLaunchItem("پالایشگاه", R.drawable.icon_services_workshop, Neon.Coral, onWorkshop, Modifier.weight(1f))
        }
    }
}

@Composable
private fun QuickLaunchItem(
    title: String, icon: Int, accent: Color, onClick: () -> Unit, modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(88.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(19.dp),
        color = AK1ColorTokens.surfaceRaised,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.30f)),
        shadowElevation = 3.dp
    ) {
        Row(Modifier.fillMaxSize().padding(horizontal = 11.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(46.dp).clip(RoundedCornerShape(15.dp))
                .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.22f), accent.copy(alpha = 0.07f)))),
                contentAlignment = Alignment.Center) {
                AppIcon(icon, 31.dp)
            }
            Text(title, Modifier.weight(1f), fontSize = 12.sp, lineHeight = 17.sp,
                color = AK1ColorTokens.textPrimary, fontWeight = FontWeight.Bold,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text("‹", color = accent, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun WeeklyPulseDetailScreen(repo: AppRepository, padding: PaddingValues, back: () -> Unit) {
    val data by repo.homeState.collectAsState()
    val memberData by repo.membersState.collectAsState()
    val zone = remember { ZoneId.systemDefault() }
    val today = LocalDate.now(zone)
    val days = remember(today) { (6 downTo 0).map { today.minusDays(it.toLong()) } }
    val counts = days.map { day ->
        data.attendance.count {
            it.status in setOf(AttendanceStatus.PRESENT, AttendanceStatus.LATE) &&
                Instant.ofEpochMilli(it.dateEpochMillis).atZone(zone).toLocalDate() == day
        }
    }
    val peak = (counts.maxOrNull() ?: 0).coerceAtLeast(1)
    val now = System.currentTimeMillis()
    val activeMissions = data.missions.count {
        it.active && !it.hidden && (it.startAt == null || it.startAt <= now) && (it.endAt == null || it.endAt >= now)
    }
    val totalXp = data.members.sumOf { it.economy.xp }
    val totalPoints = data.members.sumOf { it.economy.spendablePoints }
    val totalDiamonds = data.members.sumOf { it.economy.diamonds }
    var trailOpen by remember { mutableStateOf(false) }
    if (trailOpen) ActivityTrailDialog(data.history, memberData.members, close = { trailOpen = false })

    Column(
        Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = back) { Text("بازگشت") }
            Spacer(Modifier.weight(1f))
            Text("گزارش عملکرد حلقه", color = Neon.Green, style = MaterialTheme.typography.labelMedium)
        }
        Text("نبض هفتگی حلقه", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("نمای کلی فعالیت‌ها، اعضا و دستاوردهای ثبت‌شده", color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall)

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HeroMetricPill("اعضا", data.members.size.toString(), Neon.Violet)
            HeroMetricPill("XP", totalXp.toString(), Neon.Cyan)
            HeroMetricPill("امتیاز", totalPoints.toString(), Neon.Gold)
            HeroMetricPill("الماس", totalDiamonds.toString(), Neon.Sky)
        }

        AkCard(Modifier.fillMaxWidth(), accent = Neon.Violet) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("اعضای حلقه", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.weight(1f))
                    Text("${data.members.size} عضو", color = Neon.Violet, style = MaterialTheme.typography.labelMedium)
                }
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    data.members.take(12).forEach { member ->
                        val avatarPath = memberData.shop.firstOrNull { it.id == member.avatarItemId }?.imagePath
                        val framePath = memberData.shop.firstOrNull { it.id == member.frameItemId }?.imagePath
                        MemberAvatar(avatarPath, framePath, 44.dp, member.name)
                    }
                }
            }
        }

        AkCard(Modifier.fillMaxWidth(), accent = Neon.Green) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("روند هفت روز اخیر", style = MaterialTheme.typography.titleMedium)
                        Text("حضورهای ثبت‌شده", style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(counts.sum().toString(), color = Neon.Green, fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineSmall)
                }
                Row(Modifier.fillMaxWidth().height(132.dp), horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom) {
                    days.forEachIndexed { index, day ->
                        Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(counts[index].toString(), style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
                                Box(Modifier.fillMaxWidth().fillMaxHeight((counts[index].toFloat() / peak).coerceAtLeast(0.035f))
                                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                    .background(Brush.verticalGradient(listOf(AK1ColorTokens.accentPrimary, AK1ColorTokens.success))))
                            }
                            Text(listOf("ی", "د", "س", "چ", "پ", "ج", "ش")[day.dayOfWeek.value % 7],
                                color = if (day == today) Neon.Green else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        AkCard(Modifier.fillMaxWidth(), accent = Neon.Gold) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("مأموریت فعال امروز", style = MaterialTheme.typography.titleMedium)
                Text(activeMissions.toString(), color = Neon.Gold, style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold)
                Text("مأموریت فعال در حلقه", color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall)
            }
        }

        Button(onClick = { trailOpen = true }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text("📜  ردّ فعالیت‌ها و سوابق  (${data.history.size})")
        }

        Text("کارنامه حلقه", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        AkCard(Modifier.fillMaxWidth(), accent = Neon.Cyan) {
            com.kichikan.ak1.ui.ReportPanel(repo, null, Modifier.fillMaxWidth().padding(14.dp))
        }
        Spacer(Modifier.height(24.dp))
    }
}
