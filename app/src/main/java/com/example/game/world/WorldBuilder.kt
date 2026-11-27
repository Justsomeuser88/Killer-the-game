package com.example.game.world

import com.example.game.model.AmbientVehicle
import com.example.game.model.Building
import com.example.game.model.DistrictZone
import com.example.game.model.NpcEntity
import com.example.game.model.NpcRole
import com.example.game.model.StreetLamp
import com.example.game.model.WorldMapData
import com.example.game.model.WorldMapType
import com.example.game.model.WorldRect

object WorldBuilder {

    fun buildWorld(type: WorldMapType, escalatedHundred: Boolean = false): WorldMapData {
        return when (type) {
            WorldMapType.MAIN_CITY -> buildMainCity(escalatedHundred)
            WorldMapType.PRISON -> buildPrison()
            WorldMapType.SURAT -> buildSurat()
        }
    }

    private fun buildMainCity(escalatedHundred: Boolean): WorldMapData {
        val districts = listOf(
            DistrictZone("old_quarter", "Old Quarter Residential", WorldRect(0f, 0f, 1050f, 1150f), 0xFF6366F1),
            DistrictZone("neon_ave", "Neon Commercial Avenue", WorldRect(1050f, 0f, 950f, 1050f), 0xFFD91E36),
            DistrictZone("precinct_9", "Precinct 9 Police HQ", WorldRect(2000f, 0f, 1000f, 1150f), 0xFF2D7FF9),
            DistrictZone("midtown_market", "Midtown Intersection", WorldRect(0f, 1150f, 1050f, 1250f), 0xFFF59E0B),
            DistrictZone("ashvale_park", "Central Ashvale Park", WorldRect(1050f, 1050f, 950f, 1350f), 0xFF10B981),
            DistrictZone("harbor_docks", "Harbor Industrial Docks", WorldRect(2000f, 1150f, 1000f, 1250f), 0xFF64748B)
        )

        val roads = listOf(
            // Horizontal main arteries
            WorldRect(0f, 440f, 3000f, 140f),
            WorldRect(0f, 1040f, 3000f, 140f),
            WorldRect(0f, 1740f, 3000f, 140f),
            // Vertical main arteries
            WorldRect(960f, 0f, 140f, 2400f),
            WorldRect(1940f, 0f, 140f, 2400f),
            // Narrow shadowy alleys
            WorldRect(420f, 120f, 70f, 920f),
            WorldRect(1480f, 120f, 65f, 920f),
            WorldRect(2440f, 1180f, 80f, 820f)
        )

        val parks = listOf(
            WorldRect(1140f, 1220f, 760f, 480f) // Central Ashvale Park
        )

        val waterZones = listOf(
            WorldRect(2120f, 2120f, 880f, 280f) // Harbor water & Surat Ferry Pier
        )

        val buildings = listOf(
            // Old Quarter Residential
            Building("b_apt_1", "Ashvale Tenements", "Old Quarter Residential", WorldRect(120f, 130f, 260f, 250f), 0xFF1E2430, 0xFF2B3445, isInteractive = true, interactionPrompt = "Rest & Heal (+35 HP)", interactionAction = "heal_safehouse"),
            Building("b_apt_2", "Rowhouse Block B", "Old Quarter Residential", WorldRect(540f, 140f, 340f, 240f), 0xFF232938, 0xFF333D52),
            Building("b_corner_deli", "24H Corner Bodega", "Old Quarter Residential", WorldRect(130f, 630f, 240f, 290f), 0xFF1F2937, 0xFF374151, neonSign = "OPEN 24H", neonColor = 0xFF10B981, isInteractive = true, interactionPrompt = "Buy Stamina Coffee", interactionAction = "refill_stamina"),
            Building("b_alley_garage", "South Alley Lockup", "Old Quarter Residential", WorldRect(550f, 650f, 320f, 270f), 0xFF181C26, 0xFF262D3D, isCoverZone = true),

            // Neon Commercial Avenue
            Building("b_reds_bar", "Red's Bar & Lounge", "Neon Commercial Avenue", WorldRect(1140f, 150f, 300f, 230f), 0xFF261621, 0xFF3B1F2E, neonSign = "RED'S BAR", neonColor = 0xFFD91E36, isInteractive = true, interactionPrompt = "Enter Red's Bar (Intel)", interactionAction = "reds_bar_intel"),
            Building("b_hotel_noir", "Hotel Noir", "Neon Commercial Avenue", WorldRect(1590f, 140f, 300f, 250f), 0xFF1D2231, 0xFF2F374C, neonSign = "HOTEL", neonColor = 0xFFFF4D64, isInteractive = true, interactionPrompt = "Hide Out (Drop Alert)", interactionAction = "drop_alert"),
            Building("b_pawn_shop", "Midnight Pawn & Liquors", "Neon Commercial Avenue", WorldRect(1150f, 630f, 290f, 280f), 0xFF212634, 0xFF32394A, neonSign = "LIQUOR", neonColor = 0xFFF59E0B, isInteractive = true, interactionPrompt = "Check Rumors", interactionAction = "pawn_rumors"),
            Building("b_arcade", "Starlight Arcade", "Neon Commercial Avenue", WorldRect(1590f, 640f, 300f, 270f), 0xFF1A2236, 0xFF283450, neonSign = "ARCADE", neonColor = 0xFF38BDF8),

            // Precinct 9 Police HQ
            Building("b_precinct_hq", "Precinct 9 Police HQ", "Precinct 9 Police HQ", WorldRect(2160f, 140f, 520f, 260f), 0xFF17223B, 0xFF23355A, neonSign = "POLICE HQ", neonColor = 0xFF2D7FF9, isInteractive = true, interactionPrompt = "Inspect Case Board", interactionAction = "precinct_board"),
            Building("b_evidence_wing", "Evidence Annex", "Precinct 9 Police HQ", WorldRect(2160f, 640f, 300f, 280f), 0xFF1B2436, 0xFF2A364F),
            Building("b_radio_tower", "Dispatch Center", "Precinct 9 Police HQ", WorldRect(2540f, 640f, 280f, 280f), 0xFF192030, 0xFF283147),

            // Midtown Intersection & Market
            Building("b_midtown_market", "Midtown Night Market", "Midtown Intersection", WorldRect(140f, 1250f, 360f, 360f), 0xFF24212E, 0xFF3A3447, neonSign = "MARKET", neonColor = 0xFFF59E0B, isInteractive = true, interactionPrompt = "Blend Into Crowd", interactionAction = "drop_alert"),
            Building("b_clinic", "St. Jude Night Clinic", "Midtown Intersection", WorldRect(570f, 1260f, 320f, 330f), 0xFF19282E, 0xFF273E47, neonSign = "CLINIC", neonColor = 0xFF10B981, isInteractive = true, interactionPrompt = "Treat Wounds (Full HP)", interactionAction = "heal_safehouse"),
            Building("b_subway", "Midtown Metro Station", "Midtown Intersection", WorldRect(160f, 1940f, 420f, 260f), 0xFF1E2533, 0xFF2D374A, neonSign = "METRO", neonColor = 0xFF60A5FA),

            // Park Pavilion
            Building("b_park_gazebo", "Ashvale Fountain Plaza", "Central Ashvale Park", WorldRect(1450f, 1390f, 150f, 140f), 0xFF243B34, 0xFF335249, isCoverZone = true),

            // Harbor Industrial Docks
            Building("b_warehouse_1", "Harbor Warehouse 4", "Harbor Industrial Docks", WorldRect(2140f, 1240f, 260f, 400f), 0xFF22262E, 0xFF333945),
            Building("b_warehouse_2", "Cargo Terminal B", "Harbor Industrial Docks", WorldRect(2560f, 1240f, 280f, 380f), 0xFF1F242C, 0xFF303742),
            Building("b_surat_pier", "Pier 4 Ferry Terminal", "Harbor Industrial Docks", WorldRect(2520f, 1920f, 310f, 160f), 0xFF2B211B, 0xFF453328, neonSign = "SURAT FERRY", neonColor = 0xFFE67E22, isInteractive = true, interactionPrompt = "Board Ferry to Surat", interactionAction = "launch_surat_escape")
        )

        val lamps = listOf(
            StreetLamp(490f, 430f), StreetLamp(940f, 430f), StreetLamp(1520f, 430f, 0xFFFF5A70),
            StreetLamp(2080f, 430f, 0xFF60A5FA), StreetLamp(2680f, 430f, 0xFF60A5FA),
            StreetLamp(490f, 1030f), StreetLamp(1080f, 1030f), StreetLamp(1640f, 1030f, 0xFF34D399),
            StreetLamp(2180f, 1030f), StreetLamp(620f, 1730f), StreetLamp(1480f, 1730f),
            StreetLamp(2460f, 1730f, 0xFFE67E22), StreetLamp(2660f, 1910f, 0xFFE67E22)
        )

        val vehicles = mutableListOf(
            AmbientVehicle("car_1", 300f, 475f, 130f, 0f, 84f, 40f, 0xFF334155, false, false, 60f, 2900f, true),
            AmbientVehicle("police_1", 1900f, 525f, -155f, 0f, 88f, 42f, 0xFF1E3A8A, true, false, 120f, 2880f, true),
            AmbientVehicle("car_2", 1010f, 700f, 0f, 125f, 40f, 84f, 0xFF475569, false, false, 80f, 2260f, false),
            AmbientVehicle("police_2", 2005f, 1400f, 0f, -165f, 42f, 88f, 0xFF1E3A8A, true, false, 120f, 2240f, false),
            AmbientVehicle("car_3", 1200f, 1085f, 145f, 0f, 84f, 40f, 0xFF52525B, false, false, 80f, 2860f, true)
        )
        if (escalatedHundred) {
            vehicles.add(
                AmbientVehicle("police_3", 800f, 1785f, 200f, 0f, 88f, 42f, 0xFF1E3A8A, true, false, 80f, 2880f, true)
            )
        }

        val npcs = mutableListOf(
            // Old Quarter NPCs & early marks
            NpcEntity("npc_oq_1", "Marcus Cole", NpcRole.TARGET, 740f, 595f, outfitColor = 0xFF4B5563, accentColor = 0xFFD91E36, patrolPoints = listOf(620f to 595f, 880f to 595f, 880f to 960f), dialogueLines = listOf("Rain's getting worse tonight.", "Did you hear footsteps in the alley?"), isMissionTarget = true),
            NpcEntity("npc_oq_2", "Elena Vance", NpcRole.CIVILIAN, 455f, 680f, outfitColor = 0xFF6D28D9, accentColor = 0xFFE2E8F0, patrolPoints = listOf(455f to 580f, 455f to 920f), dialogueLines = listOf("I just want to make it home dry.", "Careful near the south lockup.")),
            NpcEntity("npc_oq_3", "Ravi Kumar", NpcRole.SHOPKEEPER, 260f, 960f, outfitColor = 0xFF047857, accentColor = 0xFFFDE68A, patrolPoints = listOf(220f to 960f, 340f to 960f), dialogueLines = listOf("Fresh black coffee inside the bodega.", "Police cruisers have been circling all hour.")),
            NpcEntity("npc_oq_4", "Samir Joshi", NpcRole.TARGET, 460f, 340f, outfitColor = 0xFF374151, accentColor = 0xFFEF4444, patrolPoints = listOf(455f to 200f, 455f to 410f), dialogueLines = listOf("Nobody comes down this side street after ten."), isMissionTarget = true),

            // Neon Commercial Avenue NPCs
            NpcEntity("npc_neon_informant", "Slick Eddie", NpcRole.WITNESS, 1340f, 415f, outfitColor = 0xFF7C2D12, accentColor = 0xFFF59E0B, patrolPoints = listOf(1280f to 415f, 1430f to 415f), dialogueLines = listOf("You're the one from the Precinct bulletins, aren't you?", "Word is Detective Sharma set up a taskforce at Precinct 9. And if things get too hot, Pier 4 runs a night boat toward Gujarat.")),
            NpcEntity("npc_neon_2", "Maya Lin", NpcRole.CIVILIAN, 1680f, 600f, outfitColor = 0xFF9D174D, accentColor = 0xFFFBCFE8, patrolPoints = listOf(1580f to 600f, 1870f to 600f), dialogueLines = listOf("Neon Avenue looks brighter when the asphalt is wet.")),
            NpcEntity("npc_neon_3", "Vikram Seth", NpcRole.TARGET, 1510f, 820f, outfitColor = 0xFF1F2937, accentColor = 0xFFD91E36, patrolPoints = listOf(1510f to 620f, 1510f to 960f), dialogueLines = listOf("Keep your distance, pal."), isMissionTarget = true),

            // Central Ashvale Park NPCs
            NpcEntity("npc_park_1", "Arthur Bell", NpcRole.TARGET, 1320f, 1320f, outfitColor = 0xFF334155, accentColor = 0xFFD91E36, patrolPoints = listOf(1220f to 1320f, 1740f to 1320f, 1740f to 1600f), dialogueLines = listOf("Fog is thick in Ashvale Park tonight."), isMissionTarget = true),
            NpcEntity("npc_park_2", "Neha Shah", NpcRole.CIVILIAN, 1660f, 1560f, outfitColor = 0xFF0F766E, accentColor = 0xFFCCFBF1, patrolPoints = listOf(1260f to 1560f, 1760f to 1560f), dialogueLines = listOf("They say someone's been stalking the alleys.")),
            NpcEntity("npc_park_3", "Karan Gill", NpcRole.TARGET, 1360f, 1620f, outfitColor = 0xFF3F3F46, accentColor = 0xFFEF4444, patrolPoints = listOf(1200f to 1620f, 1620f to 1620f), dialogueLines = listOf("Just cutting through the park..."), isMissionTarget = true),

            // Midtown Intersection NPCs
            NpcEntity("npc_mid_1", "Priya Nair", NpcRole.CIVILIAN, 540f, 1660f, outfitColor = 0xFF4338CA, accentColor = 0xFFE0E7FF, patrolPoints = listOf(220f to 1660f, 880f to 1660f), dialogueLines = listOf("The night market closes early whenever sirens wail.")),
            NpcEntity("npc_mid_2", "Tomas Vega", NpcRole.TARGET, 760f, 1900f, outfitColor = 0xFF27272A, accentColor = 0xFFD91E36, patrolPoints = listOf(560f to 1900f, 920f to 1900f), dialogueLines = listOf("Metro's delayed again."), isMissionTarget = true),
            NpcEntity("npc_mid_3", "Dr. Kapoor", NpcRole.SHOPKEEPER, 720f, 1625f, outfitColor = 0xFF0E7490, accentColor = 0xFFFFFFFF, patrolPoints = listOf(680f to 1625f, 780f to 1625f), dialogueLines = listOf("St. Jude Clinic stays open for emergencies.")),

            // Harbor Docks NPCs
            NpcEntity("npc_dock_1", "Dockmaster Ali", NpcRole.SHOPKEEPER, 2480f, 1980f, outfitColor = 0xFF92400E, accentColor = 0xFFFDE68A, patrolPoints = listOf(2440f to 1980f, 2500f to 1980f), dialogueLines = listOf("Pier 4 ferry leaves for Surat at dusk.", "Finish your business in Ashvale before boarding.")),
            NpcEntity("npc_dock_2", "Harbor Lookout", NpcRole.TARGET, 2475f, 1480f, outfitColor = 0xFF1E293B, accentColor = 0xFFD91E36, patrolPoints = listOf(2475f to 1240f, 2475f to 1680f), dialogueLines = listOf("Nothing moves past Warehouse 4 without notice."), isMissionTarget = true),

            // Police & Detectives
            NpcEntity("cop_1", "Officer Patel", NpcRole.POLICE, 1020f, 520f, outfitColor = 0xFF1E3A8A, accentColor = 0xFF60A5FA, patrolPoints = listOf(520f to 520f, 1650f to 520f), speed = 88f, dialogueLines = listOf("Move along, citizen.", "Curfew advisory is in effect.")),
            NpcEntity("cop_2", "Officer Reyes", NpcRole.POLICE, 2240f, 520f, outfitColor = 0xFF1E3A8A, accentColor = 0xFF60A5FA, patrolPoints = listOf(2120f to 520f, 2780f to 520f, 2780f to 980f), speed = 92f, dialogueLines = listOf("Precinct 9 perimeter is restricted.")),
            NpcEntity("cop_3", "Officer Verma", NpcRole.POLICE, 1020f, 1520f, outfitColor = 0xFF1E3A8A, accentColor = 0xFF60A5FA, patrolPoints = listOf(1020f to 1120f, 1020f to 1920f), speed = 90f, dialogueLines = listOf("Stay out of Ashvale Park after midnight.")),
            NpcEntity("det_sharma", "Det. Vikram Sharma", NpcRole.DETECTIVE, 2380f, 430f, outfitColor = 0xFF78350F, accentColor = 0xFFFBBF24, patrolPoints = listOf(2150f to 430f, 2680f to 430f, 2460f to 1080f), speed = 102f, dialogueLines = listOf("I've studied every alley in this city. You won't slip past me forever."))
        )

        if (escalatedHundred) {
            // 100-Takedown Escalation adds elite tactical police & taskforce units!
            npcs.addAll(
                listOf(
                    NpcEntity("cop_hunt_1", "SWAT Sgt. Khan", NpcRole.POLICE, 1480f, 1090f, outfitColor = 0xFF172554, accentColor = 0xFFEF4444, patrolPoints = listOf(420f to 1090f, 2620f to 1090f), speed = 122f, dialogueLines = listOf("100-Mark Dragnet active! Visual search every block!")),
                    NpcEntity("cop_hunt_2", "Taskforce Agent Roy", NpcRole.DETECTIVE, 2000f, 1780f, outfitColor = 0xFF451A03, accentColor = 0xFFEF4444, patrolPoints = listOf(800f to 1780f, 2620f to 1780f), speed = 126f, dialogueLines = listOf("High Court warrant issued—no mercy!")),
                    NpcEntity("cop_hunt_3", "Officer Singh", NpcRole.POLICE, 990f, 940f, outfitColor = 0xFF172554, accentColor = 0xFF60A5FA, patrolPoints = listOf(990f to 300f, 990f to 1900f), speed = 118f, dialogueLines = listOf("Lock down all exits!"))
                )
            )
        }

        return WorldMapData(
            type = WorldMapType.MAIN_CITY,
            width = 3000f,
            height = 2400f,
            spawnX = 520f,
            spawnY = 520f,
            groundColor = 0xFF11151E,
            roadColor = 0xFF1D2330,
            buildings = buildings,
            roads = roads,
            parks = parks,
            waterZones = waterZones,
            districts = districts,
            lamps = lamps,
            vehicles = vehicles,
            initialNpcs = npcs
        )
    }

    private fun buildPrison(): WorldMapData {
        val districts = listOf(
            DistrictZone("cellblock_d", "Ironwall Cellblock D", WorldRect(0f, 0f, 650f, 1400f), 0xFFEA580C),
            DistrictZone("prison_yard", "Exercise Yard", WorldRect(650f, 0f, 650f, 1400f), 0xFF64748B),
            DistrictZone("prison_east", "Workshop & North Gate", WorldRect(1300f, 0f, 500f, 1400f), 0xFFD91E36)
        )

        val roads = listOf(
            WorldRect(100f, 520f, 1600f, 120f),
            WorldRect(560f, 140f, 120f, 1120f)
        )

        val buildings = listOf(
            Building("p_cell_d", "Cell D-104 (Your Bunk)", "Ironwall Cellblock D", WorldRect(120f, 140f, 360f, 260f), 0xFF1E242D, 0xFF2D3542, neonSign = "CELL D-104", neonColor = 0xFFEA580C, isInteractive = true, interactionPrompt = "Advance Daily Routine", interactionAction = "prison_advance_day"),
            Building("p_mess", "Prison Mess Hall", "Ironwall Cellblock D", WorldRect(120f, 760f, 380f, 340f), 0xFF222933, 0xFF333D4B, neonSign = "MESS HALL", neonColor = 0xFFF59E0B, isInteractive = true, interactionPrompt = "Eat Meal (+50 HP)", interactionAction = "heal_safehouse"),
            Building("p_yard_gym", "Yard Weight Station", "Exercise Yard", WorldRect(780f, 180f, 360f, 220f), 0xFF262E38, 0xFF3A4452, neonSign = "YARD GYM", neonColor = 0xFF10B981, isInteractive = true, interactionPrompt = "Play Yard Endurance Challenge", interactionAction = "minigame_yard"),
            Building("p_workshop", "Metal Workshop", "Workshop & North Gate", WorldRect(1320f, 180f, 360f, 260f), 0xFF282420, 0xFF3E3832, neonSign = "WORKSHOP", neonColor = 0xFF38BDF8, isInteractive = true, interactionPrompt = "Play Workshop Precision Craft", interactionAction = "minigame_workshop"),
            Building("p_warden", "Warden's Tower", "Exercise Yard", WorldRect(780f, 840f, 360f, 280f), 0xFF1A202C, 0xFF2B3548, neonSign = "WARDEN", neonColor = 0xFF2D7FF9),
            Building("p_escape_gate", "North Service Gate", "Workshop & North Gate", WorldRect(1340f, 860f, 340f, 240f), 0xFF2B1B1D, 0xFF45282C, neonSign = "NORTH GATE", neonColor = 0xFFD91E36, isInteractive = true, interactionPrompt = "Attempt Breakout (Need 50 Rep)", interactionAction = "prison_breakout")
        )

        val lamps = listOf(
            StreetLamp(320f, 510f, 0xFFF59E0B, 150f),
            StreetLamp(940f, 510f, 0xFFF59E0B, 165f),
            StreetLamp(1480f, 510f, 0xFFF59E0B, 150f),
            StreetLamp(940f, 760f, 0xFFE2E8F0, 160f)
        )

        val npcs = listOf(
            NpcEntity("inmate_kabir", "Kabir (Cellblock Boss)", NpcRole.INMATE, 620f, 480f, outfitColor = 0xFFEA580C, accentColor = 0xFFFED7AA, patrolPoints = listOf(580f to 480f, 700f to 480f), dialogueLines = listOf("Hit the Yard Gym and Workshop to build rep.", "Once you hit 50 Reputation, talk to me or hit the North Gate.")),
            NpcEntity("inmate_raju", "Raju 'Keys'", NpcRole.INMATE, 1260f, 560f, outfitColor = 0xFFEA580C, accentColor = 0xFFFED7AA, patrolPoints = listOf(1220f to 520f, 1290f to 620f), dialogueLines = listOf("Need patrol intel? Let's trade secrets in the Cellblock Intel challenge!")),
            NpcEntity("inmate_dev", "Inmate Dev", NpcRole.INMATE, 960f, 640f, outfitColor = 0xFFEA580C, accentColor = 0xFFFED7AA, patrolPoints = listOf(820f to 640f, 1140f to 640f), dialogueLines = listOf("Every bell counts inside Ironwall.")),
            NpcEntity("guard_1", "Guard Deshmukh", NpcRole.GUARD, 620f, 780f, outfitColor = 0xFF1E293B, accentColor = 0xFF38BDF8, patrolPoints = listOf(620f to 240f, 620f to 1140f), speed = 82f, dialogueLines = listOf("Stay inside your assigned zone, #409.")),
            NpcEntity("guard_2", "Guard Rathore", NpcRole.GUARD, 1280f, 740f, outfitColor = 0xFF1E293B, accentColor = 0xFF38BDF8, patrolPoints = listOf(1260f to 480f, 1260f to 1080f), speed = 85f, dialogueLines = listOf("Keep away from the North Service Gate."))
        )

        return WorldMapData(
            type = WorldMapType.PRISON,
            width = 1800f,
            height = 1400f,
            spawnX = 360f,
            spawnY = 470f,
            groundColor = 0xFF181C22,
            roadColor = 0xFF262C36,
            buildings = buildings,
            roads = roads,
            parks = listOf(WorldRect(720f, 440f, 480f, 340f)), // Exercise Yard dirt/turf
            waterZones = emptyList(),
            districts = districts,
            lamps = lamps,
            vehicles = emptyList(),
            initialNpcs = npcs
        )
    }

    private fun buildSurat(): WorldMapData {
        val districts = listOf(
            DistrictZone("surat_bazaar", "Surat Textile Bazaar", WorldRect(0f, 0f, 1000f, 1400f), 0xFFE67E22),
            DistrictZone("surat_riverfront", "Tapi Riverfront & Chowk", WorldRect(1000f, 0f, 1000f, 1400f), 0xFFF59E0B)
        )

        val roads = listOf(
            WorldRect(0f, 580f, 2000f, 190f),
            WorldRect(940f, 140f, 150f, 1140f)
        )

        val waterZones = listOf(
            WorldRect(1480f, 0f, 520f, 1400f) // Tapi River glowing at dusk
        )

        val buildings = listOf(
            Building("s_textiles", "Gujarat Textiles", "Surat Textile Bazaar", WorldRect(120f, 220f, 320f, 280f), 0xFF3B2820, 0xFF5A3D2E, neonSign = "GUJARAT TEXTILES", neonColor = 0xFFF59E0B),
            Building("s_sarees", "Surat Sarees Emporium", "Surat Textile Bazaar", WorldRect(520f, 220f, 340f, 280f), 0xFF3F2323, 0xFF613636, neonSign = "SURAT SAREES", neonColor = 0xFFE67E22),
            Building("s_fabrics", "Zari & Fabrics House", "Surat Textile Bazaar", WorldRect(140f, 840f, 320f, 300f), 0xFF33261E, 0xFF4F3B2E, neonSign = "FABRICS", neonColor = 0xFFFBBF24),
            Building("s_chai", "Tapi Chai & Snacks", "Surat Textile Bazaar", WorldRect(540f, 840f, 320f, 290f), 0xFF2E2A22, 0xFF474135, neonSign = "CHAI HOUSE", neonColor = 0xFF10B981, isInteractive = true, interactionPrompt = "Order Hot Masala Chai", interactionAction = "heal_safehouse"),
            Building("s_ghat", "Tapi Bridge Overlook", "Tapi Riverfront & Chowk", WorldRect(1180f, 240f, 240f, 260f), 0xFF3A2C24, 0xFF544035, neonSign = "TAPI GHAT", neonColor = 0xFFE67E22, isInteractive = true, interactionPrompt = "Look Out Over Tapi Bridge", interactionAction = "trigger_surat_ending")
        )

        val lamps = listOf(
            StreetLamp(240f, 560f, 0xFFFFB74D, 165f),
            StreetLamp(640f, 560f, 0xFFFFB74D, 165f),
            StreetLamp(1020f, 560f, 0xFFFF9800, 185f),
            StreetLamp(1340f, 560f, 0xFFFFA726, 195f),
            StreetLamp(260f, 790f, 0xFFFFB74D, 160f),
            StreetLamp(720f, 790f, 0xFFFFB74D, 160f)
        )

        val vehicles = listOf(
            AmbientVehicle("auto_1", 200f, 620f, 115f, 0f, 64f, 36f, 0xFFFACC15, isAutoRickshaw = true, minBound = 40f, maxBound = 1360f, horizontal = true),
            AmbientVehicle("auto_2", 1180f, 710f, -108f, 0f, 64f, 36f, 0xFF22C55E, isAutoRickshaw = true, minBound = 40f, maxBound = 1360f, horizontal = true),
            AmbientVehicle("auto_3", 995f, 360f, 0f, 96f, 36f, 64f, 0xFFFACC15, isAutoRickshaw = true, minBound = 140f, maxBound = 1220f, horizontal = false)
        )

        val npcs = listOf(
            NpcEntity("surat_local_1", "Kiranbhai", NpcRole.SURAT_LOCAL, 460f, 540f, outfitColor = 0xFFD97706, accentColor = 0xFFFEF3C7, patrolPoints = listOf(300f to 540f, 640f to 540f), dialogueLines = listOf("Kem cho! Welcome to Surat's Textile Market.", "The Tapi Bridge lights look unforgettable at sunset.")),
            NpcEntity("surat_local_2", "Meera Ben", NpcRole.SURAT_LOCAL, 780f, 800f, outfitColor = 0xFFBE185D, accentColor = 0xFFFDE68A, patrolPoints = listOf(580f to 800f, 860f to 800f), dialogueLines = listOf("Busy evening in the bazaar!")),
            NpcEntity(
                id = "rohan_mehta",
                name = "Rohan Mehta",
                role = NpcRole.VICTIM_FAMILY,
                x = 1140f,
                y = 670f,
                outfitColor = 0xFF9A3412,
                accentColor = 0xFFFDE047,
                patrolPoints = listOf(1120f to 650f, 1160f to 690f),
                speed = 45f,
                dialogueLines = listOf("Wait... I know your face from the Ashvale news! You can't hide in Surat!"),
                isMissionTarget = true
            )
        )

        return WorldMapData(
            type = WorldMapType.SURAT,
            width = 2000f,
            height = 1400f,
            spawnX = 280f,
            spawnY = 670f,
            groundColor = 0xFF221C18,
            roadColor = 0xFF332A24,
            buildings = buildings,
            roads = roads,
            parks = emptyList(),
            waterZones = waterZones,
            districts = districts,
            lamps = lamps,
            vehicles = vehicles,
            initialNpcs = npcs
        )
    }
}
