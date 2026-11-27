package com.example

import com.example.game.model.CutsceneId
import com.example.game.model.NpcRole
import com.example.game.model.StoryCatalog
import com.example.game.model.WorldMapType
import com.example.game.world.WorldBuilder
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun allCutscenesHaveValidScriptsAndBeats() {
        CutsceneId.entries.forEach { id ->
            val script = StoryCatalog.getCutsceneScript(id)
            assertTrue("Cutscene $id must have beats", script.beats.isNotEmpty())
        }
    }

    @Test
    fun allWorldsSpawnPlayerOutsideBuildingsAndContainKeyContent() {
        val city = WorldBuilder.buildWorld(WorldMapType.MAIN_CITY, escalatedHundred = false)
        assertFalse(city.buildings.any { it.rect.contains(city.spawnX, city.spawnY, padding = 10f) })
        assertTrue(city.districts.size == 6)

        val escalated = WorldBuilder.buildWorld(WorldMapType.MAIN_CITY, escalatedHundred = true)
        assertTrue(escalated.initialNpcs.size > city.initialNpcs.size)

        val prison = WorldBuilder.buildWorld(WorldMapType.PRISON)
        assertFalse(prison.buildings.any { it.rect.contains(prison.spawnX, prison.spawnY, padding = 10f) })
        assertTrue(prison.buildings.any { it.interactionAction == "minigame_yard" })
        assertTrue(prison.buildings.any { it.interactionAction == "minigame_workshop" })

        val surat = WorldBuilder.buildWorld(WorldMapType.SURAT)
        assertFalse(surat.buildings.any { it.rect.contains(surat.spawnX, surat.spawnY, padding = 10f) })
        assertTrue(surat.vehicles.any { it.isAutoRickshaw })
        assertTrue(surat.initialNpcs.any { it.role == NpcRole.VICTIM_FAMILY })
    }
}
