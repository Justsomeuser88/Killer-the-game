package com.example.game.model

import com.example.audio.MusicMood

object StoryCatalog {

    val missions: List<MissionDef> = listOf(
        MissionDef(
            id = "m1_first_shadow",
            chapter = 1,
            title = "Ch. 1: First Trace",
            objective = "Crouch into the Old Quarter alley and complete 2 stealth takedowns.",
            world = WorldMapType.MAIN_CITY,
            targetX = 760f,
            targetY = 640f,
            targetDistrict = "Old Quarter Residential",
            requiredTakedowns = 2,
            rewardText = "Neon Commercial Avenue intel unlocked"
        ),
        MissionDef(
            id = "m2_neon_whisper",
            chapter = 1,
            title = "Ch. 1: Neon Whisper",
            objective = "Reach Red's Bar on Neon Avenue and question the Informant.",
            world = WorldMapType.MAIN_CITY,
            targetX = 1480f,
            targetY = 690f,
            targetDistrict = "Neon Commercial Avenue",
            requiresReachLocation = true,
            rewardText = "Central Ashvale Park routes revealed"
        ),
        MissionDef(
            id = "m3_park_ambush",
            chapter = 2,
            title = "Ch. 2: Mist in Ashvale Park",
            objective = "Use park foliage for cover and neutralize 3 targets (Total: 5 takedowns).",
            world = WorldMapType.MAIN_CITY,
            targetX = 1520f,
            targetY = 1420f,
            targetDistrict = "Central Ashvale Park",
            requiredTakedowns = 5,
            rewardText = "Detective Sharma opens a city taskforce"
        ),
        MissionDef(
            id = "m4_precinct_dossier",
            chapter = 2,
            title = "Ch. 2: Precinct Shadow",
            objective = "Infiltrate the perimeter of Precinct 9 HQ without getting captured.",
            world = WorldMapType.MAIN_CITY,
            targetX = 2360f,
            targetY = 690f,
            targetDistrict = "Precinct 9 Police HQ",
            requiresReachLocation = true,
            rewardText = "Precinct patrol timetable acquired"
        ),
        MissionDef(
            id = "m5_midtown_sweep",
            chapter = 3,
            title = "Ch. 3: Midtown Blackout",
            objective = "Evade rising patrols in Midtown Market and reach 10 total takedowns.",
            world = WorldMapType.MAIN_CITY,
            targetX = 640f,
            targetY = 1650f,
            targetDistrict = "Midtown Intersection",
            requiredTakedowns = 10,
            rewardText = "Harbor Escape Route unlocked"
        ),
        MissionDef(
            id = "m6_investigation_hunt",
            chapter = 4,
            title = "Ch. 4: The 100-Mark Dragnet",
            objective = "Special Investigation: Evade Detective Sharma's elite taskforce and reach Harbor Docks.",
            world = WorldMapType.MAIN_CITY,
            targetX = 2520f,
            targetY = 1920f,
            targetDistrict = "Harbor Industrial Docks",
            requiresReachLocation = true,
            isInvestigationMission = true,
            rewardText = "Ferry passage to Surat, Gujarat ready!"
        ),
        MissionDef(
            id = "m7_escape_to_surat",
            chapter = 5,
            title = "Ch. 5: Passage to Surat",
            objective = "Interact with Pier 4 Ferry Terminal at Harbor Docks to flee to Surat, Gujarat.",
            world = WorldMapType.MAIN_CITY,
            targetX = 2660f,
            targetY = 2040f,
            targetDistrict = "Harbor Industrial Docks",
            requiresReachLocation = true,
            rewardText = "Unlocks the Surat Ending Chapter"
        ),
        MissionDef(
            id = "m_surat_reckoning",
            chapter = 5,
            title = "Epilogue: Streets of Surat",
            objective = "Walk through the Surat Textile Bazaar toward Tapi Riverfront.",
            world = WorldMapType.SURAT,
            targetX = 1120f,
            targetY = 680f,
            targetDistrict = "Surat Textile Bazaar",
            requiresReachLocation = true,
            isSuratMission = true,
            rewardText = "Triggers the Surat Ending Confrontation"
        ),
        MissionDef(
            id = "m_prison_routine",
            chapter = 4,
            title = "Prison Ch. 1: Ironwall Routine",
            objective = "Complete 2 prison activities (Yard, Workshop, or Intel Trade) to earn inmate respect.",
            world = WorldMapType.PRISON,
            targetX = 900f,
            targetY = 740f,
            targetDistrict = "Exercise Yard",
            isPrisonMission = true,
            rewardText = "Unlocks Cellblock D Escape Plan"
        ),
        MissionDef(
            id = "m_prison_breakout",
            chapter = 4,
            title = "Prison Ch. 2: Warden's Key",
            objective = "Reach 50 Reputation and interact with the Service Gate in the Yard to break out!",
            world = WorldMapType.PRISON,
            targetX = 1520f,
            targetY = 1040f,
            targetDistrict = "North Perimeter Gate",
            isPrisonMission = true,
            rewardText = "Return to Ashvale Metro as a fugitive"
        )
    )

    val achievements: List<AchievementDef> = listOf(
        AchievementDef("ach_first_step", "Into the Rain", "Begin your journey in Ashvale Metro.", "Story"),
        AchievementDef("ach_first_takedown", "Silent Approach", "Complete your first stylized stealth takedown.", "Stealth"),
        AchievementDef("ach_ten_takedowns", "Urban Legend", "Reach 10 total takedowns across Ashvale.", "Progression"),
        AchievementDef("ach_fifty_takedowns", "Ghost of Precinct 9", "Reach 50 total takedowns while evading capture.", "Progression"),
        AchievementDef("ach_hundred_takedowns", "The Hundredth Mark", "Trigger the 100-Takedown Investigation Escalation.", "Milestone"),
        AchievementDef("ach_shadow_walker", "Unseen in the Fog", "Use park cover or alleys to drop Alert back to 0%.", "Stealth"),
        AchievementDef("ach_explorer", "Know Every Alley", "Visit all 6 neighborhoods of Ashvale Metro.", "Exploration"),
        AchievementDef("ach_courtroom", "Before the Bench", "Experience the full Police Capture & Courtroom trial.", "Story"),
        AchievementDef("ach_death_verdict", "Sealed Ledger", "Witness the special 100-Takedown High Court Verdict.", "Ending"),
        AchievementDef("ach_prison_survivor", "Ironwall Routine", "Complete 3 prison activities inside Ironwall Penitentiary.", "Prison"),
        AchievementDef("ach_prison_escape", "Ghost of Ironwall", "Break out of Ironwall Penitentiary.", "Ending"),
        AchievementDef("ach_surat_ending", "Reckoning in Surat", "Reach Surat, Gujarat and experience the special Surat Ending.", "Ending")
    )

    val teleportLocations: List<TeleportLocation> = listOf(
        TeleportLocation("old_quarter", "Old Quarter Residential", WorldMapType.MAIN_CITY, 520f, 520f),
        TeleportLocation("neon_ave", "Neon Commercial Avenue", WorldMapType.MAIN_CITY, 1460f, 640f),
        TeleportLocation("ashvale_park", "Central Ashvale Park", WorldMapType.MAIN_CITY, 1520f, 1420f),
        TeleportLocation("precinct_9", "Precinct 9 Police HQ", WorldMapType.MAIN_CITY, 2320f, 700f),
        TeleportLocation("midtown_market", "Midtown Intersection", WorldMapType.MAIN_CITY, 640f, 1650f),
        TeleportLocation("harbor_docks", "Harbor Docks (Surat Pier)", WorldMapType.MAIN_CITY, 2540f, 1960f),
        TeleportLocation("prison_yard", "Ironwall Prison Yard", WorldMapType.PRISON, 900f, 740f),
        TeleportLocation("prison_cell", "Ironwall Cellblock D", WorldMapType.PRISON, 360f, 420f),
        TeleportLocation("surat_bazaar", "Surat Textile Bazaar", WorldMapType.SURAT, 420f, 720f),
        TeleportLocation("surat_riverfront", "Surat Tapi Riverfront", WorldMapType.SURAT, 1140f, 620f)
    )

    fun getMissionById(id: String): MissionDef = missions.firstOrNull { it.id == id } ?: missions.first()

    fun getCutsceneScript(id: CutsceneId): CutsceneScript = cutscenes.first { it.id == id }

    val cutscenes: List<CutsceneScript> = listOf(
        CutsceneScript(
            id = CutsceneId.INTRO_SHADOWS,
            backdropResName = "menu",
            musicMood = MusicMood.MENU_NOIR,
            previewTagline = "Midnight rain washes Ashvale Metro as the dark ledger begins.",
            beats = listOf(
                CutsceneBeat(
                    speaker = "NARRATOR",
                    dialogue = "Ashvale Metro never sleeps. Beneath the red neon and pouring rain, every alley hides a score left unsettled.",
                    showProtagonist = true,
                    protagonistOutfit = ProtagonistOutfit.NOIR_COAT,
                    cameraZoom = 1.04f,
                    cameraPanX = -20f
                ),
                CutsceneBeat(
                    speaker = "PROTAGONIST",
                    dialogue = "They think the rain hides everything. Tonight, I walk these streets on my own terms.",
                    showProtagonist = true,
                    protagonistOutfit = ProtagonistOutfit.NOIR_COAT,
                    cameraZoom = 1.18f,
                    cameraPanX = 10f
                ),
                CutsceneBeat(
                    speaker = "POLICE RADIO",
                    dialogue = "All units in Old Quarter—keep eyes open. Unidentified figure spotted near the south alleyways.",
                    showProtagonist = true,
                    protagonistOutfit = ProtagonistOutfit.NOIR_COAT,
                    secondaryActorName = "Officer Patel",
                    secondaryActorColor = 0xFF1D4ED8,
                    cameraZoom = 1.08f,
                    flashSirens = true
                )
            )
        ),
        CutsceneScript(
            id = CutsceneId.FIRST_TAKEDOWN,
            backdropResName = "menu",
            musicMood = MusicMood.CITY_AMBIENT,
            previewTagline = "The first alley encounter puts Precinct 9 on edge.",
            beats = listOf(
                CutsceneBeat(
                    speaker = "WITNESS",
                    dialogue = "Wait—who's there?! Stay back, I didn't see anything!",
                    showProtagonist = true,
                    secondaryActorName = "Alley Witness",
                    secondaryActorColor = 0xFF64748B,
                    cameraZoom = 1.1f
                ),
                CutsceneBeat(
                    speaker = "PROTAGONIST",
                    dialogue = "Quiet. Keep walking and forget my face.",
                    showProtagonist = true,
                    cameraZoom = 1.22f
                )
            )
        ),
        CutsceneScript(
            id = CutsceneId.DETECTIVE_TASKFORCE,
            backdropResName = "menu",
            musicMood = MusicMood.PURSUIT_SIREN,
            previewTagline = "Detective Vikram Sharma pins your photograph to the case board.",
            beats = listOf(
                CutsceneBeat(
                    speaker = "DET. VIKRAM SHARMA",
                    dialogue = "Same pattern across three neighborhoods. CCTV caught a clear frame near Neon Avenue.",
                    showProtagonist = true,
                    secondaryActorName = "Det. Sharma",
                    secondaryActorColor = 0xFF92400E,
                    showMugshotOverlay = true,
                    cameraZoom = 1.1f
                ),
                CutsceneBeat(
                    speaker = "DET. VIKRAM SHARMA",
                    dialogue = "Double patrols in Ashvale Park and Midtown. Nobody leaves the city unchecked.",
                    showProtagonist = false,
                    secondaryActorName = "Det. Sharma",
                    secondaryActorColor = 0xFF92400E,
                    flashSirens = true,
                    cameraZoom = 1.15f
                )
            )
        ),
        CutsceneScript(
            id = CutsceneId.HUNDREDTH_MILESTONE,
            backdropResName = "menu",
            musicMood = MusicMood.HUNDRED_ESCALATION,
            previewTagline = "100 takedowns reached—Ashvale enters full emergency lockdown!",
            beats = listOf(
                CutsceneBeat(
                    speaker = "EMERGENCY BROADCAST",
                    dialogue = "BREAKING NEWS: One hundred incidents linked to the Ashvale Phantom. Citywide state of alert declared!",
                    showProtagonist = true,
                    showMugshotOverlay = true,
                    flashSirens = true,
                    cameraZoom = 1.12f
                ),
                CutsceneBeat(
                    speaker = "DET. VIKRAM SHARMA",
                    dialogue = "One hundred marks. The Prosecutor just signed an extraordinary mandate—if we bring him in now, the High Court won't grant prison.",
                    showProtagonist = true,
                    secondaryActorName = "Det. Sharma",
                    secondaryActorColor = 0xFF92400E,
                    flashSirens = true,
                    cameraZoom = 1.2f
                ),
                CutsceneBeat(
                    speaker = "PROTAGONIST",
                    dialogue = "A hundred shadows behind me... and every siren in the city ahead. The Harbor ferry to Surat is my only way out.",
                    showProtagonist = true,
                    cameraZoom = 1.26f
                )
            )
        ),
        CutsceneScript(
            id = CutsceneId.CITYWIDE_MANHUNT,
            backdropResName = "menu",
            musicMood = MusicMood.PURSUIT_SIREN,
            previewTagline = "Armored cruisers lock down every bridge and avenue.",
            beats = listOf(
                CutsceneBeat(
                    speaker = "PRECINCT COMMANDER",
                    dialogue = "Seal the Midtown intersections! Tactical patrols authorized across all six districts!",
                    showProtagonist = false,
                    secondaryActorName = "Commander Rao",
                    secondaryActorColor = 0xFF1E3A8A,
                    flashSirens = true,
                    cameraZoom = 1.08f
                ),
                CutsceneBeat(
                    speaker = "PROTAGONIST",
                    dialogue = "Stay low, stick to the alleys, and keep moving toward the docks.",
                    showProtagonist = true,
                    cameraZoom = 1.18f
                )
            )
        ),
        CutsceneScript(
            id = CutsceneId.POLICE_CAPTURE,
            backdropResName = "menu",
            musicMood = MusicMood.PURSUIT_SIREN,
            previewTagline = "Cruisers box in the alley as red and blue strobes blind the night.",
            beats = listOf(
                CutsceneBeat(
                    speaker = "OFFICER PATEL",
                    dialogue = "FREEZE! Hands where we can see them! You're surrounded on all sides!",
                    showProtagonist = true,
                    secondaryActorName = "Officer Patel",
                    secondaryActorColor = 0xFF1D4ED8,
                    flashSirens = true,
                    cameraZoom = 1.14f
                ),
                CutsceneBeat(
                    speaker = "DET. VIKRAM SHARMA",
                    dialogue = "It's over. No more alleys, no more rain to hide in. Cuff him.",
                    showProtagonist = true,
                    secondaryActorName = "Det. Sharma",
                    secondaryActorColor = 0xFF92400E,
                    flashSirens = true,
                    cameraZoom = 1.22f
                )
            )
        ),
        CutsceneScript(
            id = CutsceneId.POLICE_STATION_BOOKING,
            backdropResName = "prison",
            musicMood = MusicMood.PRISON_INDUSTRIAL,
            previewTagline = "Cold fluorescent lights at Precinct 9—mugshot and interrogation.",
            beats = listOf(
                CutsceneBeat(
                    speaker = "BOOKING SERGEANT",
                    dialogue = "Step up to the height chart. Look straight at the camera—Case File #DR-09.",
                    showProtagonist = true,
                    protagonistOutfit = ProtagonistOutfit.NOIR_COAT,
                    showMugshotOverlay = true,
                    cameraZoom = 1.18f
                ),
                CutsceneBeat(
                    speaker = "DET. VIKRAM SHARMA",
                    dialogue = "The prosecutor has your complete record. Every street, every witness, every number. The court convenes at dawn.",
                    showProtagonist = true,
                    secondaryActorName = "Det. Sharma",
                    secondaryActorColor = 0xFF92400E,
                    cameraZoom = 1.1f
                )
            )
        ),
        CutsceneScript(
            id = CutsceneId.COURT_TRANSPORT,
            backdropResName = "menu",
            musicMood = MusicMood.COURTROOM_SOLEMN,
            previewTagline = "An armored transport van crosses Ashvale toward the High Court.",
            beats = listOf(
                CutsceneBeat(
                    speaker = "ESCORT GUARD",
                    dialogue = "Convoy Alpha entering Courthouse Square. Reporters are lined up outside the steps.",
                    showProtagonist = true,
                    protagonistOutfit = ProtagonistOutfit.COURT_SUIT,
                    secondaryActorName = "Escort Guard",
                    secondaryActorColor = 0xFF334155,
                    flashSirens = true,
                    cameraZoom = 1.06f
                ),
                CutsceneBeat(
                    speaker = "PROTAGONIST",
                    dialogue = "The whole city is watching through the glass. Let's see what the judge decides.",
                    showProtagonist = true,
                    protagonistOutfit = ProtagonistOutfit.COURT_SUIT,
                    cameraZoom = 1.2f
                )
            )
        ),
        CutsceneScript(
            id = CutsceneId.COURTROOM_TRIAL,
            backdropResName = "court",
            musicMood = MusicMood.COURTROOM_SOLEMN,
            previewTagline = "The High Court weighs your record before pronouncing a prison sentence.",
            beats = listOf(
                CutsceneBeat(
                    speaker = "PUBLIC PROSECUTOR",
                    dialogue = "Your Honor, the defendant terrorized Ashvale Metro under cover of night. The evidence from Precinct 9 is indisputable.",
                    showProtagonist = true,
                    protagonistOutfit = ProtagonistOutfit.COURT_SUIT,
                    secondaryActorName = "Prosecutor Nair",
                    secondaryActorColor = 0xFF475569,
                    cameraZoom = 1.08f
                ),
                CutsceneBeat(
                    speaker = "HON. JUDGE DESAI",
                    dialogue = "Having reviewed the full docket, this Court sentences the defendant to maximum-security confinement at Ironwall Penitentiary.",
                    showProtagonist = true,
                    protagonistOutfit = ProtagonistOutfit.COURT_SUIT,
                    secondaryActorName = "Judge Desai",
                    secondaryActorColor = 0xFF78350F,
                    gavelBang = true,
                    cameraZoom = 1.18f
                ),
                CutsceneBeat(
                    speaker = "BAILIFF",
                    dialogue = "Order in the court! Remand the prisoner to Ironwall Cellblock D immediately.",
                    showProtagonist = true,
                    protagonistOutfit = ProtagonistOutfit.COURT_SUIT,
                    cameraZoom = 1.12f
                )
            )
        ),
        CutsceneScript(
            id = CutsceneId.COURTROOM_100_VERDICT,
            backdropResName = "court",
            musicMood = MusicMood.COURTROOM_SOLEMN,
            previewTagline = "SPECIAL 100-TAKEDOWN ENDING: The Judge announces the predetermined verdict.",
            beats = listOf(
                CutsceneBeat(
                    speaker = "PUBLIC PROSECUTOR",
                    dialogue = "Your Honor, the docket records one hundred confirmed takedowns across Ashvale. Under the Extraordinary Tribunal Statute, no prison term applies.",
                    showProtagonist = true,
                    protagonistOutfit = ProtagonistOutfit.COURT_SUIT,
                    secondaryActorName = "Prosecutor Nair",
                    secondaryActorColor = 0xFF475569,
                    cameraZoom = 1.08f
                ),
                CutsceneBeat(
                    speaker = "COURTROOM GALLERY",
                    dialogue = "(A stunned hush falls over the packed gallery as reporters lean forward in silence.)",
                    showProtagonist = true,
                    protagonistOutfit = ProtagonistOutfit.COURT_SUIT,
                    cameraZoom = 1.14f
                ),
                CutsceneBeat(
                    speaker = "HON. JUDGE DESAI",
                    dialogue = "The record of one hundred marks leaves no discretion before the law. The predetermined sentence of this fictional tribunal is the ultimate penalty—death.",
                    showProtagonist = true,
                    protagonistOutfit = ProtagonistOutfit.COURT_SUIT,
                    secondaryActorName = "Judge Desai",
                    secondaryActorColor = 0xFF78350F,
                    gavelBang = true,
                    cameraZoom = 1.24f
                ),
                CutsceneBeat(
                    speaker = "PROTAGONIST",
                    dialogue = "A hundred shadows... and the gavel brings the curtain down.",
                    showProtagonist = true,
                    protagonistOutfit = ProtagonistOutfit.COURT_SUIT,
                    cameraZoom = 1.28f
                )
            )
        ),
        CutsceneScript(
            id = CutsceneId.PRISON_ARRIVAL,
            backdropResName = "prison",
            musicMood = MusicMood.PRISON_INDUSTRIAL,
            previewTagline = "Ironwall's heavy steel doors slam shut—a new chapter begins inside.",
            beats = listOf(
                CutsceneBeat(
                    speaker = "WARDEN KULKARNI",
                    dialogue = "Welcome to Ironwall Penitentiary, Inmate #409. Out there you were a headline. In here, you follow the bell.",
                    showProtagonist = true,
                    protagonistOutfit = ProtagonistOutfit.PRISON_UNIFORM,
                    secondaryActorName = "Warden Kulkarni",
                    secondaryActorColor = 0xFF334155,
                    cameraZoom = 1.1f
                ),
                CutsceneBeat(
                    speaker = "CELLMATE KABIR",
                    dialogue = "Keep your head up, newcomer. Work the Yard, earn respect in the Workshop, and listen closely—there's always a way past the north fence.",
                    showProtagonist = true,
                    protagonistOutfit = ProtagonistOutfit.PRISON_UNIFORM,
                    secondaryActorName = "Inmate Kabir",
                    secondaryActorColor = 0xFFEA580C,
                    cameraZoom = 1.18f
                )
            )
        ),
        CutsceneScript(
            id = CutsceneId.SURAT_ARRIVAL,
            backdropResName = "surat",
            musicMood = MusicMood.SURAT_DUSK,
            previewTagline = "You escape Ashvale and arrive at dusk in Surat, Gujarat.",
            beats = listOf(
                CutsceneBeat(
                    speaker = "NARRATOR",
                    dialogue = "Hundreds of miles from Ashvale's sirens, the warm glow of the Tapi River Bridge welcomes a stranger to Surat, Gujarat.",
                    showProtagonist = true,
                    protagonistOutfit = ProtagonistOutfit.SURAT_TRAVEL,
                    cameraZoom = 1.05f
                ),
                CutsceneBeat(
                    speaker = "PROTAGONIST",
                    dialogue = "Saffron dusk, textile markets, auto-rickshaws humming down the street... Maybe here I can disappear for good.",
                    showProtagonist = true,
                    protagonistOutfit = ProtagonistOutfit.SURAT_TRAVEL,
                    cameraZoom = 1.18f
                )
            )
        ),
        CutsceneScript(
            id = CutsceneId.SURAT_CONFRONTATION,
            backdropResName = "surat",
            musicMood = MusicMood.SURAT_DUSK,
            previewTagline = "SURAT ENDING: A victim's brother recognizes your face in the bazaar.",
            beats = listOf(
                CutsceneBeat(
                    speaker = "ROHAN MEHTA",
                    dialogue = "Wait... STOP! Turn around! I know that face—I stared at that photograph on the news for six months!",
                    showProtagonist = true,
                    protagonistOutfit = ProtagonistOutfit.SURAT_TRAVEL,
                    secondaryActorName = "Rohan Mehta",
                    secondaryActorColor = 0xFFD97706,
                    cameraZoom = 1.14f
                ),
                CutsceneBeat(
                    speaker = "ROHAN MEHTA",
                    dialogue = "My brother worked the night shift in Ashvale! You thought you could run all the way to Surat and start over?!",
                    showProtagonist = true,
                    protagonistOutfit = ProtagonistOutfit.SURAT_TRAVEL,
                    secondaryActorName = "Rohan Mehta",
                    secondaryActorColor = 0xFFD97706,
                    cameraZoom = 1.22f
                ),
                CutsceneBeat(
                    speaker = "PROTAGONIST",
                    dialogue = "Look—I didn't come here to fight you...",
                    showProtagonist = true,
                    protagonistOutfit = ProtagonistOutfit.SURAT_TRAVEL,
                    secondaryActorName = "Rohan Mehta",
                    secondaryActorColor = 0xFFD97706,
                    cameraZoom = 1.24f
                ),
                CutsceneBeat(
                    speaker = "ROHAN MEHTA",
                    dialogue = "No more running! For my brother—your trail ends right here under the Tapi lights!",
                    showProtagonist = true,
                    protagonistOutfit = ProtagonistOutfit.SURAT_TRAVEL,
                    secondaryActorName = "Rohan Mehta",
                    secondaryActorColor = 0xFFD97706,
                    protagonistDefeatedPose = true,
                    cameraZoom = 1.28f
                ),
                CutsceneBeat(
                    speaker = "NARRATOR",
                    dialogue = "As evening bells echo along the Surat riverfront, the fugitive falls—defeated not by sirens, but by memory itself.",
                    showProtagonist = true,
                    protagonistOutfit = ProtagonistOutfit.SURAT_TRAVEL,
                    protagonistDefeatedPose = true,
                    cameraZoom = 1.16f
                )
            )
        )
    )
}
