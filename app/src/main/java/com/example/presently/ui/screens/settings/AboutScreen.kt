package com.example.presently.ui.screens.settings

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.example.presently.BuildConfig
import com.example.presently.R
import com.example.presently.ui.components.GlassCard
import com.example.presently.ui.theme.AuroraLavender
import com.example.presently.ui.theme.AuroraRose
import com.example.presently.ui.theme.AuroraTealAccent
import com.example.presently.ui.theme.TextMuted
import com.example.presently.ui.theme.TextPrimary
import com.example.presently.ui.theme.TextSecondary

private const val DEVELOPER_EMAIL = "warisn38@gmail.com"

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var emailError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .padding(top = 10.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }
                Text(
                    text = "About Presently",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 10.dp, bottom = 36.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // App Identity Card
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    contentPadding = PaddingValues(24.dp),
                    borderHighlight = AuroraTealAccent.copy(alpha = 0.45f)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(82.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(22.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_launcher_background),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Image(
                                painter = painterResource(R.drawable.ic_launcher_foreground),
                                contentDescription = "Presently app logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Text(
                            text = "Presently",
                            style = MaterialTheme.typography.headlineLarge
                        )

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(AuroraTealAccent.copy(alpha = 0.14f))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Version ${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = AuroraTealAccent
                            )
                        }

                        Text(
                            text = "An offline student attendance tracker designed to keep your classes, timetable, marks, and deadlines organized in one calm place.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Main Features
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Main Features",
                            style = MaterialTheme.typography.titleMedium
                        )
                        val features = listOf(
                            "Subjects & weekly timetable with adaptive phone and tablet views",
                            "Class-time & morning notifications with instant Attended / Not attended / Cancelled actions",
                            "Monthly attendance calendar with editing of past records & holiday exclusions",
                            "Adjustable-target bunk calculator with skip counts & what-if simulator",
                            "Test marks per subject with percentages and input validation",
                            "Exam countdowns and assignment deadlines with local reminders",
                            "Home screen widget showing today's classes",
                            "PDF attendance report export/share and validated JSON backup & restore"
                        )
                        features.forEach { feature ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 7.dp)
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(AuroraTealAccent)
                                )
                                Text(
                                    text = feature,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Developer & Contact Card
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        AboutMetaRow(
                            icon = Icons.Rounded.Person,
                            tint = AuroraLavender,
                            label = "Developer",
                            value = "Developed by Waris Ahmad Khan"
                        )

                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    emailError = null
                                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                                        data = "mailto:$DEVELOPER_EMAIL".toUri()
                                        putExtra(
                                            Intent.EXTRA_SUBJECT,
                                            "Presently v${BuildConfig.VERSION_NAME} Feedback"
                                        )
                                    }
                                    runCatching {
                                        context.startActivity(intent)
                                    }.onFailure {
                                        emailError = "No email app found. You can reach out at $DEVELOPER_EMAIL."
                                    }
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AuroraTealAccent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Email,
                                    contentDescription = null,
                                    tint = AuroraTealAccent,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Contact",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                                Text(
                                    text = DEVELOPER_EMAIL,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AuroraTealAccent
                                )
                            }
                        }

                        emailError?.let { err ->
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = AuroraRose
                            )
                        }
                    }
                }

                // Privacy Card (matches actual manifest permissions, libraries & allowBackup)
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AuroraTealAccent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = null,
                                    tint = AuroraTealAccent,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Text(
                                text = "Privacy",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        Text(
                            text = "All your subjects, timetables, attendance records, marks, exams, and assignments are stored locally on this device. Presently does not request internet access and includes no ads, analytics, or tracking libraries, so the developer does not collect your data.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        Text(
                            text = "Manual PDF reports and JSON backups are saved or shared only when you choose. Note that Android system Auto Backup is enabled for this app (allowBackup = true), so Android may include your app data in your personal Google account backup or device-to-device transfer if Auto Backup is turned on in your phone's settings.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )

                        Text(
                            text = "Permissions used: Notifications (alerts), Exact Alarms (on-time reminders), Run at Startup (reschedule local alarms after reboot), and Battery Optimisation exemption (optional reliability setting).",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }

                // Open-Source Libraries & Font Licences
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AuroraLavender.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Code,
                                    contentDescription = null,
                                    tint = AuroraLavender,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Text(
                                text = "Open-Source Libraries & Fonts",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        val licences = listOf(
                            "Kotlin & Kotlin Coroutines" to "Apache License 2.0",
                            "Jetpack Compose & Material 3" to "Apache License 2.0",
                            "AndroidX Room (SQLite ORM)" to "Apache License 2.0",
                            "AndroidX Navigation Compose" to "Apache License 2.0",
                            "AndroidX Lifecycle & Activity Compose" to "Apache License 2.0",
                            "AndroidX Core KTX & SplashScreen" to "Apache License 2.0",
                            "AndroidX Glance AppWidget" to "Apache License 2.0",
                            "Haze (dev.chrisbanes.haze)" to "Apache License 2.0",
                            "Android Desugar JDK Libs" to "GPLv2 with Classpath Exception",
                            "Space Grotesk (Florian Karsten)" to "SIL Open Font License 1.1",
                            "Inter (Rasmus Andersson)" to "SIL Open Font License 1.1"
                        )

                        licences.forEachIndexed { idx, (name, licence) ->
                            Column {
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = licence,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                            if (idx != licences.lastIndex) {
                                Spacer(modifier = Modifier.height(2.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutMetaRow(
    icon: ImageVector,
    tint: Color,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(19.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
        }
    }
}
