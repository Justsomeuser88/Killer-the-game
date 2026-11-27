package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.model.GameUiState
import com.example.game.model.ProtagonistOutfit
import com.example.game.render.ProtagonistCompositeCard
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CourtGold
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.NoirCarbon
import com.example.ui.theme.NoirObsidian

@Composable
fun CourtroomScreen(
    uiState: GameUiState,
    onHearVerdict: () -> Unit
) {
    val isHundredDeathVerdict = uiState.courtroomIsDeathSentence || uiState.takedownCount >= 100

    Box(modifier = Modifier.fillMaxSize().background(NoirObsidian)) {
        Image(
            painter = painterResource(id = R.drawable.img_court_backdrop_1795783318003),
            contentDescription = "Ashvale High Courtroom",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(NoirObsidian.copy(alpha = 0.55f), NoirObsidian.copy(alpha = 0.90f))
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "ASHVALE HIGH CRIMINAL TRIBUNAL",
                style = MaterialTheme.typography.labelLarge,
                color = CourtGold
            )
            Text(
                text = "SENTENCING HEARING",
                style = MaterialTheme.typography.displayMedium,
                color = BoneWhite
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Defendant Dock featuring Protagonist's ACTUAL uploaded face in Courtroom Suit
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(NoirCarbon.copy(alpha = 0.92f))
                    .border(1.5.dp, if (isHundredDeathVerdict) CrimsonGlow else CourtGold, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                ProtagonistCompositeCard(
                    outfit = ProtagonistOutfit.COURT_SUIT,
                    size = 96.dp,
                    borderColor = if (isHundredDeathVerdict) CrimsonGlow else CourtGold
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "DEFENDANT DOCKET #DR-09",
                        style = MaterialTheme.typography.labelSmall,
                        color = CourtGold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Confirmed Takedowns: ${uiState.takedownCount}",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isHundredDeathVerdict) CrimsonGlow else BoneWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Precinct Arrests: ${uiState.arrestCount.coerceAtLeast(1)}  •  Chapter ${uiState.chapterIndex}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSteel
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isHundredDeathVerdict) {
                            "STATUTE TRIGGERED: 100+ Takedowns recorded. Predetermined fictional death sentence applies."
                        } else {
                            "RECOMMENDED SENTENCE: ${uiState.courtroomSentenceYears} Years at Ironwall Penitentiary."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isHundredDeathVerdict) CrimsonGlow else CourtGold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Judge & Prosecutor Statements
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NoirCarbon.copy(alpha = 0.85f))
                    .padding(16.dp)
            ) {
                Text(
                    text = "HON. JUDGE DESAI",
                    style = MaterialTheme.typography.labelLarge,
                    color = CourtGold
                )
                Text(
                    text = if (isHundredDeathVerdict) {
                        "\"One hundred confirmed marks across Ashvale Metro. The gallery is silent because the law leaves only one predetermined ruling before this bench.\""
                    } else {
                        "\"The evidence submitted by Detective Sharma is clear. You will be remanded to Ironwall Penitentiary to serve your sentence under full security.\""
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = BoneWhite
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onHearVerdict,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isHundredDeathVerdict) CrimsonPrimary else CourtGold
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("btn_hear_court_verdict")
            ) {
                Icon(
                    imageVector = Icons.Filled.Gavel,
                    contentDescription = null,
                    tint = if (isHundredDeathVerdict) BoneWhite else NoirObsidian
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (isHundredDeathVerdict) {
                        "HEAR 100-TAKEDOWN VERDICT"
                    } else {
                        "ACCEPT SENTENCE → ENTER IRONWALL PRISON"
                    },
                    color = if (isHundredDeathVerdict) BoneWhite else NoirObsidian,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
