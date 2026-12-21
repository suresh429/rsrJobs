package com.suresh.rsr.ui.candidate

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.Image
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.suresh.rsr.R
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.suresh.rsr.Constants
import com.suresh.rsr.ui.components.GradientTopBar
import com.suresh.rsr.ui.navigation.NavRoutes
import com.suresh.rsr.ui.theme.AppGradients
import com.suresh.rsr.ui.theme.CardDark1
import com.suresh.rsr.ui.theme.DividerDark
import com.suresh.rsr.ui.theme.DividerLight
import com.suresh.rsr.ui.theme.TextOnDark
import com.suresh.rsr.ui.theme.TextOnLight
import com.suresh.rsr.ui.theme.TextSub
import com.suresh.rsr.ui.theme.White
import kotlinx.coroutines.tasks.await

@Composable
fun CandidateProfileScreen(
    navController: NavController,
    isShellTab: Boolean = false
) {
    val isDark      = isSystemInDarkTheme()
    val textPrimary = if (isDark) TextOnDark else TextOnLight
    val cardBg      = if (isDark) CardDark1 else White
    val divider     = if (isDark) DividerDark else DividerLight

    val currentUser = FirebaseAuth.getInstance().currentUser

    var candidateName          by remember { mutableStateOf("") }
    var candidateEmail         by remember { mutableStateOf(currentUser?.email ?: "") }
    var candidatePhone         by remember { mutableStateOf("") }
    var candidateAddress       by remember { mutableStateOf("") }
    var candidateQualification by remember { mutableStateOf("") }
    var candidateExperience    by remember { mutableStateOf("") }
    var isLoading              by remember { mutableStateOf(true) }

    LaunchedEffect(currentUser?.uid) {
        val uid = currentUser?.uid
        if (uid != null) {
            try {
                val doc = FirebaseFirestore.getInstance()
                    .collection(Constants.FIRESTORE_CANDIDATES_COLLECTION)
                    .document(uid).get().await()
                candidateName          = doc.getString("name")          ?: currentUser?.displayName ?: ""
                candidateEmail         = doc.getString("email")         ?: currentUser?.email ?: ""
                candidatePhone         = doc.getString("phone")         ?: ""
                candidateAddress       = doc.getString("address")       ?: ""
                candidateQualification = doc.getString("qualification") ?: ""
                candidateExperience    = doc.getString("experience")    ?: ""
            } catch (_: Exception) {
                candidateName  = currentUser?.displayName ?: ""
                candidateEmail = currentUser?.email ?: ""
            }
        }
        isLoading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppGradients.backgroundBrush(isDark))
    ) {
        GradientTopBar(
            title    = "My Profile",
            isDark   = isDark,
            onBackClick = if (isShellTab) null else ({ navController.popBackStack() })
        )

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF1A73E8))
            }
            return@Column
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(top = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // ── Hero avatar card ─────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(20.dp))
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF1B3A6B), Color(0xFF1769D2), Color(0xFF2196F3))
                        )
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp, horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Initials circle
                    val initials = candidateName
                        .trim().split(" ").filter { it.isNotBlank() }.take(2)
                        .joinToString("") { it.first().uppercase() }
                        .ifBlank { "JS" }

                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .background(White.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text       = initials,
                            fontSize   = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color      = White
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text       = candidateName.ifBlank { "Job Seeker" },
                            fontSize   = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color      = White
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text     = candidateEmail,
                            fontSize = 13.sp,
                            color    = White.copy(alpha = 0.75f)
                        )
                    }

                    // Job Seeker badge
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(White.copy(alpha = 0.15f))
                            .padding(horizontal = 14.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF4CAF50))
                        )
                        Text(
                            text       = "Job Seeker",
                            fontSize   = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color      = White
                        )
                    }
                }
            }

            // ── Contact information ──────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(cardBg)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Contact Information",
                        fontSize   = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color      = TextSub,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(Modifier.height(12.dp))

                    ProfileRow(
                        icon  = { Icon(Icons.Default.Email, null, tint = Color(0xFF1A73E8), modifier = Modifier.size(18.dp)) },
                        label = "Email",
                        value = candidateEmail.ifBlank { "—" },
                        textPrimary = textPrimary,
                        iconBg = Color(0xFF1A73E8).copy(alpha = if (isDark) 0.2f else 0.08f)
                    )

                    if (candidatePhone.isNotBlank()) {
                        Box(Modifier.fillMaxWidth().height(0.8.dp).background(divider).padding(vertical = 2.dp))
                        ProfileRow(
                            icon  = { Icon(Icons.Default.Phone, null, tint = Color(0xFF1A73E8), modifier = Modifier.size(18.dp)) },
                            label = "Mobile",
                            value = candidatePhone,
                            textPrimary = textPrimary,
                            iconBg = Color(0xFF1A73E8).copy(alpha = if (isDark) 0.2f else 0.08f)
                        )
                    }
                    if (candidateAddress.isNotBlank()) {
                        Box(Modifier.fillMaxWidth().height(0.8.dp).background(divider).padding(vertical = 2.dp))
                        ProfileRow(
                            icon  = { Icon(Icons.Default.LocationOn, null, tint = Color(0xFF1A73E8), modifier = Modifier.size(18.dp)) },
                            label = "Address",
                            value = candidateAddress,
                            textPrimary = textPrimary,
                            iconBg = Color(0xFF1A73E8).copy(alpha = if (isDark) 0.2f else 0.08f)
                        )
                    }
                }
            }

            // ── Professional Details ──────────────────────────────────────────
            if (candidateQualification.isNotBlank() || candidateExperience.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(3.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(cardBg)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Professional Details",
                            fontSize   = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color      = TextSub,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        if (candidateQualification.isNotBlank()) {
                            ProfileRow(
                                icon  = { Icon(Icons.Default.School, null, tint = Color(0xFF1A73E8), modifier = Modifier.size(18.dp)) },
                                label = "Qualification",
                                value = candidateQualification,
                                textPrimary = textPrimary,
                                iconBg = Color(0xFF1A73E8).copy(alpha = if (isDark) 0.2f else 0.08f)
                            )
                        }
                        if (candidateExperience.isNotBlank()) {
                            if (candidateQualification.isNotBlank())
                                Box(Modifier.fillMaxWidth().height(0.8.dp).background(divider).padding(vertical = 2.dp))
                            ProfileRow(
                                icon  = { Icon(Icons.Default.Work, null, tint = Color(0xFF1A73E8), modifier = Modifier.size(18.dp)) },
                                label = "Experience",
                                value = candidateExperience,
                                textPrimary = textPrimary,
                                iconBg = Color(0xFF1A73E8).copy(alpha = if (isDark) 0.2f else 0.08f)
                            )
                        }
                    }
                }
            }

            // ── Company card ─────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(cardBg)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.rsr_logo),
                        contentDescription = "RSR Logo",
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("RSR Consultancy", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                        Text("Visakhapatnam, Andhra Pradesh", fontSize = 12.sp, color = TextSub)
                        Spacer(Modifier.height(2.dp))
                        Text("RSR Jobs v4.1", fontSize = 11.sp, color = TextSub.copy(alpha = 0.6f))
                    }
                }
            }

            // ── Logout button ────────────────────────────────────────────────
            Spacer(Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .shadow(3.dp, RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFFFF6D00), Color(0xFFFF9800)))
                    )
                    .clickable {
                        FirebaseAuth.getInstance().signOut()
                        navController.navigate(NavRoutes.UserMain.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        tint = White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text       = "Sign Out",
                        color      = White,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileRow(
    icon: @Composable () -> Unit,
    label: String,
    value: String,
    textPrimary: Color,
    iconBg: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) { icon() }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, fontSize = 11.sp, color = TextSub)
            Text(value, fontSize = 13.sp, color = textPrimary, fontWeight = FontWeight.Medium)
        }
    }
}
