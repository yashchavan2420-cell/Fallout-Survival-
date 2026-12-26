package com.aistudio.nuclearfallout.game.data

import com.aistudio.nuclearfallout.game.model.*

object GameRepository {

    val zones = listOf(
        Zone(1, "Zone 1: The First Warning", "Normal life abruptly shatters as emergency missile alerts echo across the city.", 1, 10),
        Zone(2, "Zone 2: The Shelter", "Deep underground, the fight for survival begins amidst darkness and limited supplies.", 11, 20),
        Zone(3, "Zone 3: The Wasteland", "Stepping out into the ash-choked surface where toxic rain and ruins await.", 21, 30),
        Zone(4, "Zone 4: The Dead City", "Navigating skyscrapers, abandoned hospitals, and dangerous urban hazards.", 31, 40),
        Zone(5, "Zone 5: Underground Secrets", "Uncovering military bunkers, classified documents, and clandestine laboratories.", 41, 50),
        Zone(6, "Zone 6: The Research Facility", "Unraveling the truth behind the nuclear cataclysm in automated labs.", 51, 60),
        Zone(7, "Zone 7: The Dead Zone", "Enduring deep fallout, nomadic caravans, and hostile wilderness territories.", 61, 70),
        Zone(8, "Zone 8: Final Resistance", "Joining freedom fighters for a final counter-offensive against tyranny.", 71, 80),
        Zone(9, "Zone 9: The Last Hope", "The ultimate journey to ground zero to secure humanity's future.", 81, 90)
    )

    fun getAllChapters(): List<Chapter> {
        val list = mutableListOf<Chapter>()
        for (i in 1..90) {
            list.add(generateChapter(i))
        }
        return list
    }

    private fun generateChapter(id: Int): Chapter {
        val zoneId = ((id - 1) / 10) + 1
        val zone = zones.first { it.id == zoneId }
        
        return when (id) {
            1 -> Chapter(
                1, 1, zone.title, "Normal Life", "An ordinary morning before disaster strikes.",
                "You are adjusting your yellow survival jacket and orange safety helmet in your apartment. The morning news broadcasts a sudden international security bulletin.",
                EnvironmentType.STREETS,
                listOf(
                    Choice("c1_a", "Head straight to work at the supermarket", "Stick to your daily routine.", 0, 0, 0.0, 10, 0, 0, 2, 0, -10, 0, 0, null, 2),
                    Choice("c1_b", "Check emergency radio channels", "Listen for military bulletins.", 0, 0, 0.0, 5, 1, 0, 5, 0, -5, 0, 5, "Portable Radio", 2)
                )
            )
            2 -> Chapter(
                2, 1, zone.title, "Missile Alert", "A piercing wail shatters the morning calm.",
                "Suddenly, emergency sirens blare across the city. Red banners flash on screens: INCOMING ICBM STRIKE DETECTED. SEEK IMMEDIATE SHELTER.",
                EnvironmentType.STREETS,
                listOf(
                    Choice("c2_a", "Run home immediately to find family", "Risk everything to reach loved ones.", -10, 0, -0.5, 0, 0, 0, -5, 0, -20, 10, 0, null, 3),
                    Choice("c2_b", "Take immediate cover inside the supermarket", "Use the commercial building's structure.", 0, -2, -0.5, 15, 0, 0, 5, 0, -10, 5, 10, null, 3)
                )
            )
            3 -> Chapter(
                3, 1, zone.title, "Run or Stay", "Decisions made in seconds dictate whether you live or perish.",
                "Crowds stampede in panic. You stand at the crossroads outside the supermarket entrance with your orange helmet and yellow jacket.",
                EnvironmentType.SUPERMARKET,
                listOf(
                    Choice("c3_a", "Sprint down the alley toward residential blocks", "Fastest route home, but exposed.", -15, 0, -1.0, 0, 0, 0, -10, 5, -25, 15, 0, null, 4),
                    Choice("c3_b", "Secure yourself inside the supermarket aisles", "Stay put and access food reserves.", 0, 4, 1.0, 20, 0, 0, 10, 0, -5, 0, 10, "Canned Beans", 4)
                )
            )
            4 -> Chapter(
                4, 1, zone.title, "Empty Streets", "The streets grow terrifyingly quiet as the countdown ticks down.",
                "Sirens echo in the distance. The sky above takes on an unnatural amber tint.",
                EnvironmentType.STREETS,
                listOf(
                    Choice("c4_a", "Scavenge an abandoned delivery bicycle", "Move faster through asphalt.", 0, 0, -0.5, 10, 1, 0, 5, 0, -15, 0, 5, "Bicycle", 5),
                    Choice("c4_b", "Move cautiously on foot keeping near concrete walls", "Safer against initial blast wave.", -5, 0, 0.0, 0, 0, 0, 0, 0, -10, 5, 10, null, 5)
                )
            )
            5 -> Chapter(
                5, 1, zone.title, "The Last Supermarket", "Shelves are half-empty as desperate shoppers fight for supplies.",
                "Inside MegaMart, panic is palpable. Bottled water and canned rations are up for grabs.",
                EnvironmentType.SUPERMARKET,
                listOf(
                    Choice("c5_a", "Loot as much bottled water and canned rations as possible", "Stock up for the long haul.", 0, 8, 3.5, 25, 0, 0, 5, 0, -15, -10, 5, "Water Bottles", 6),
                    Choice("c5_b", "Help an injured store clerk to safety", "Show humanity despite terror.", -5, 0, 0.0, 10, 0, 0, 15, 0, -20, 25, 0, "First Aid Kit", 6)
                )
            )
            6 -> Chapter(
                6, 1, zone.title, "Emergency Broadcast", "The automated broadcast cuts out with a deafening screech.",
                "Flash warnings indicate less than five minutes until detonation across major sectors.",
                EnvironmentType.SUPERMARKET,
                listOf(
                    Choice("c6_a", "Hunker down in the supermarket's reinforced freezer", "Thick insulated walls offer radiation protection.", 0, 2, 0.5, 5, 1, 5, 10, -5, -5, 5, 15, null, 7),
                    Choice("c6_b", "Race toward the municipal subway entrance down the block", "Deeper underground is safer long-term.", -10, 0, 0.0, 0, 0, 0, 0, 0, -25, 0, 20, null, 7)
                )
            )
            7 -> Chapter(
                7, 1, zone.title, "Finding Shelter", "The horizon flashes blinding white. The sky tears open.",
                "A distant pillar of fire erupts. The shockwave shatters glass into sparkling cascades.",
                EnvironmentType.SHELTER_ENTRANCE,
                listOf(
                    Choice("c7_a", "Dive into heavy steel basement bulkhead doors", "Secure heavy latches just in time.", -15, 0, 0.0, 0, 0, 0, 5, 10, -30, 0, 25, "Steel Barricade", 8),
                    Choice("c7_b", "Take refuge in a concrete drainage culvert", "Narrow escape from thermal blast.", -25, 0, -0.5, 0, -1, 0, -5, 15, -35, 0, 10, null, 8)
                )
            )
            8 -> Chapter(
                8, 1, zone.title, "First Supplies", "Assessing what remains in your pack after the initial tremor.",
                "Silence settles outside—an eerie, heavy quiet broken only by distant rumbling.",
                EnvironmentType.UNDERGROUND_SHELTER,
                listOf(
                    Choice("c8_a", "Carefully catalog and ration food and water", "Ensure long-term survival discipline.", 0, 0, 0.0, 10, 0, 0, 5, 0, -5, 5, 10, "Ration Book", 9),
                    Choice("c8_b", "Share rations with fellow stranded refugees", "Build trust and community support.", 0, -4, -1.0, 0, 0, 0, 15, 0, -10, 30, 5, null, 9)
                )
            )
            9 -> Chapter(
                9, 1, zone.title, "Locked Doors", "Heavy metallic thuds echo from the outer blast barrier.",
                "Someone is pounding on the exterior hatch, begging for entry as fallout dust settles.",
                EnvironmentType.UNDERGROUND_SHELTER,
                listOf(
                    Choice("c9_a", "Open the hatch and pull the survivor inside", "Gain a loyal companion at the cost of resources.", 0, -5, -1.5, 0, 0, 0, 10, 5, -10, 35, -10, "Survivor Ally", 10),
                    Choice("c9_b", "Keep the heavy steel doors sealed tight", "Protect your stockpile and security.", 0, 0, 0.0, 5, 0, 0, -5, 0, -5, -15, 25, null, 10)
                )
            )
            10 -> Chapter(
                10, 1, zone.title, "The First Night", "Darkness consumes the underground shelter as night falls.",
                "You check your orange helmet and yellow jacket hanging by the cot. Zone 1 is behind you.",
                EnvironmentType.UNDERGROUND_SHELTER,
                listOf(
                    Choice("c10_a", "Set up a reliable watch schedule and rest", "Prepare for Zone 2: The Shelter.", 5, 0, 0.0, 15, 1, 0, 10, -5, 20, 10, 15, "Flashlight", 11),
                    Choice("c10_b", "Stay awake monitoring Geiger counter frequency", "Watch for radiation spikes.", -5, 0, 0.0, 10, -1, 0, -5, 5, -15, 5, 20, "Geiger Counter", 11)
                )
            )
            else -> {
                val zoneNameStr = zone.title
                Chapter(
                    id = id,
                    zoneId = zoneId,
                    zoneName = zoneNameStr,
                    title = "Chapter $id: Sector Operation $id",
                    subtitle = "Navigating hazards and scavenging ruins",
                    narrative = "Day ${id + 10}: Your Geiger counter clicks steadily in ${zone.title.lowercase()}. Your yellow jacket is dusty, and your orange helmet reflects the dim light.",
                    environmentType = when (zoneId) {
                        2 -> EnvironmentType.UNDERGROUND_SHELTER
                        3 -> EnvironmentType.WASTELAND
                        4 -> EnvironmentType.DEAD_CITY
                        5 -> EnvironmentType.UNDERGROUND_BUNKER
                        6 -> EnvironmentType.RESEARCH_LAB
                        7 -> EnvironmentType.DEAD_ZONE
                        8 -> EnvironmentType.RESISTANCE_HQ
                        else -> EnvironmentType.LAST_HOPE
                    },
                    choices = listOf(
                        Choice(
                            id = "c${id}_a",
                            text = "Proceed cautiously along secured path",
                            description = "Minimize risks and preserve health.",
                            healthDelta = -2,
                            foodDelta = -1,
                            waterDelta = -0.3,
                            coinsDelta = 5,
                            batteryDelta = 0,
                            airDelta = 0,
                            hopeDelta = 2,
                            radiationDelta = 2,
                            energyDelta = -10,
                            trustDelta = 2,
                            securityDelta = 5,
                            itemAdded = if (id % 5 == 0) "Survival Kit" else null,
                            nextChapterId = if (id < 90) id + 1 else 90
                        ),
                        Choice(
                            id = "c${id}_b",
                            text = "Take a high-risk shortcut through ruins",
                            description = "Save time and energy, but expose yourself to radiation.",
                            healthDelta = -8,
                            foodDelta = -1,
                            waterDelta = -0.2,
                            coinsDelta = 10,
                            batteryDelta = -1,
                            airDelta = 0,
                            hopeDelta = -2,
                            radiationDelta = 8,
                            energyDelta = -5,
                            trustDelta = 0,
                            securityDelta = -5,
                            itemAdded = if (id % 7 == 0) "Scavenged Parts" else null,
                            nextChapterId = if (id < 90) id + 1 else 90
                        )
                    )
                )
            }
        }
    }
}
