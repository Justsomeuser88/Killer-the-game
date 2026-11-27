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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.model.EndingType
import com.example.game.model.GameUiState
import com.example.game.model.ProtagonistOutfit
import com.example.game.render.ProtagonistCompositeCard
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CourtGold
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldStealth
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.NoirCarbon
import com.example.ui.theme.NoirObsidian
import com.example.ui.theme.SuratSaffron

@Composable
fun GameOverScreen(
    uiState: GameUiState,
    onContinueInAshvale: () -> Unit,
    onLoadGame: () -> Unit,
    onMainMenu: () -> Unit
) {
    val ending = uiState.activeEnding ?: EndingType.CAPTURED_FALL
    val (backdropRes, accentColor, outfit, badgeText) = when (ending) {
        EndingType.SURAT_RECKONING -> EndingVisuals(
            R.drawable.img_surat_backdrop_1795783321850,
            SuratSaffron,
            ProtagonistOutfit.SURAT_TRAVEL,
            "SPECIAL SURAT ENDING • GAME OVER"
        )
        EndingType.HUNDRED_DEATH_SENTENCE -> EndingVisuals(
            R.drawable.img_court_backdrop_1795783318003,
            CourtGold,
            ProtagonistOutfit.COURT_SUIT,
            "SPECIAL 100-TAKEDOWN ENDING • CASE CLOSED"
        )
        EndingType.PRISON_BREAK_LEGEND -> EndingVisuals(
            R.drawable.img_prison_backdrop_1795783408829,
            EmeraldStealth,
            ProtagonistOutfit.PRISON_UNIFORM,
            "IRONWALL BREAKOUT ENDING"
        )
        EndingType.CAPTURED_FALL -> EndingVisuals(
            R.drawable.img_menu_backdrop_1795783319967,
            CrimsonPrimary,
            ProtagonistOutfit.NOIR_COAT,
            "GAME OVER"
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(NoirObsidian)) {
        Image(
            painter = painterResource(id = backdropRes),
            contentDescription = ending.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(NoirObsidian.copy(alpha = 0.62f), NoirObsidian.copy(alpha = 0.94f))
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
                .testTag("game_over_screen")
        ) {
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelLarge,
                color = accentColor
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = ending.title,
                style = MaterialTheme.typography.displayLarge,
                color = BoneWhite,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))

            ProtagonistCompositeCard(
                outfit = outfit,
                size = 112.dp,
                borderColor = accentColor
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = ending.subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = BoneWhite.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 460.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Final Dossier Stats Card
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .widthIn(max = 440.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NoirCarbon.copy(alpha = 0.88f))
                    .border(1.dp, accentColor.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                    .padding(14.dp)
            ) {
                EndingStat("TAKEDOWNS", "${uiState.takedownCount}")
                EndingStat("MISSIONS", "${uiState.completedMissionIds.size}")
                EndingStat("ENDINGS", "${uiState.unlockedEndingIds.size}/4")
            }

            Spacer(modifier = Modifier.height(22.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth()
            ) {
                if (ending == EndingType.PRISON_BREAK_LEGEND) {
                    Button(
                        onClick = onContinueInAshvale,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldStealth),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("btn_return_ashvale")
                    ) {
                        Text("RETURN TO ASHVALE METRO", fontWeight = FontWeight.Bold)
                    }
                }
                Button(
                    onClick = onLoadGame,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("btn_gameover_load")
                ) {
                    Text("LOAD SAVED GAME", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onMainMenu,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("btn_gameover_menu")
                ) {
                    Text("RETURN TO MAIN MENU", color = BoneWhite)
                }
            }
        }
    }
}

private data class EndingVisuals(
    val backdropRes: Int,
    val accent: androidx.compose.ui.graphics.Color,
    val outfit: ProtagonistOutfit,
    val badge: String
)

@Composable
private fun EndingStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = CrimsonGlow)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MutedSteel)
    }
}
