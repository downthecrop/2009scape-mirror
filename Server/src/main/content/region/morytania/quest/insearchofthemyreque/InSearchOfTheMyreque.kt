package content.region.morytania.quest.insearchofthemyreque

import content.data.Quests
import core.api.*
import core.api.getMapSquareBorders
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.quest.Quest
import core.game.node.entity.skill.Skills
import core.game.world.map.Location
import core.plugin.Initializable
import org.rs09.consts.Components
import org.rs09.consts.Items
import org.rs09.consts.Music
import org.rs09.consts.NPCs
import org.rs09.consts.Vars

/**
 * In Search of the Myreque quest.
 * @author oftheshire
 */

// Source: https://www.youtube.com/watch?v=pNz0_8VjqPc
// Quest journal sourced from other videos, and Lost City

@Initializable
class InSearchOfTheMyreque : Quest(Quests.IN_SEARCH_OF_THE_MYREQUE, 80, 79, 2, Vars.VARP_QUEST_IN_SEARCH_MYREQUE_387, 0, 1, 101) {

    companion object {

        // varbits inside the subvarp, 388
        const val ROUTE_QUESTIONS_CORRECT = Vars.VARBIT_QUEST_IN_SEARCH_MYREQUE_QUESTIONS_CORRECT_173 // 2 bits, keeps track of the correct answers to Curpile's questions
        const val BRIDGE_3428 = Vars.VARBIT_QUEST_IN_SEARCH_MYREQUE_BRIDGE_3428_176 // 1 bit, 0 broken bridge, 1 fixed bridge
        const val BRIDGE_3429 = Vars.VARBIT_QUEST_IN_SEARCH_MYREQUE_BRIDGE_3429_177 // 1 bit, 0 broken bridge, 1 fixed bridge
        const val BRIDGE_3430 = Vars.VARBIT_QUEST_IN_SEARCH_MYREQUE_BRIDGE_3430_178 // 1 bit, 0 broken bridge, 1 fixed bridge

        // attributes to track the myreque introductions. Authentically this might be done with varbit 2496, but it's way easier this way than bit shifts on a 5-bit number.
        const val ATTR_SANI = "/save:quest:route-sani"
        const val ATTR_HARO = "/save:quest:route-haro"
        const val ATTR_RADI = "/save:quest:route-radi"
        const val ATTR_POLM = "/save:quest:route-polm"
        const val ATTR_IVAN = "/save:quest:route-ivan"

        const val ATTR_MENTION_POUCH = "/save:quest:route-pouch" // after Cyreg says you need a druid pouch
        const val ATTR_MENTION_PLANK = "/save:quest:route-plank" // after Cyreg says you need planks
        const val ATTR_ROUTE_MAPAREA = "hellhound-map"

        // quest stages
        const val ROUTE_UNSTARTED = 0         // unstarted
        const val ROUTE_STARTED = 5           // after you've talked to the stranger (Vanstrom Klause) and agreed to help
        const val ROUTE_SPOKE_CYREG = 10      // after you've talked to Cyreg with all the weapons
        const val ROUTE_AGREED_CYREG = 15     // after Cyreg has agreed to tell you where the Myreque are
        const val ROUTE_REPAIRED_CYREG = 20   // after you've repaired the swamp boaty
        const val ROUTE_ENTERED_HOLLOWS = 25  // after you've taken boaty to the hollows
        const val ROUTE_FOUND_CURPILE = 52    // after you've talked to Curpile
        const val ROUTE_ANSWERED_CURPILE = 55 // after you've answered Curpile's questions correctly
        const val ROUTE_ENTERED_TUNNELS = 60  // after you've entered the Meiyerditch tunnels
        const val ROUTE_INTRO_VELIAF = 65     // after you've introduced yourself to Veliaf
        const val ROUTE_START_CUTSCENE = 70   // after the cutscene starts
        const val ROUTE_AMBUSH = 80           // after the cutscene ends
        const val ROUTE_SAVED_MYREQUE = 85    // after you kill the hellhound
        const val ROUTE_TOLD_EXIT = 90        // after Veliaf tells you about the secret wall
        const val ROUTE_DISCOVERED_WALL = 95  // after you go through the secret wall
        const val ROUTE_FOUND_EXIT = 97       // after you go up the ladder into Canifis
        const val ROUTE_SPOKE_STRANGER = 100  // after you speak to the stranger and complete the quest

        // logout listener for the hellhound fight instanced mapSquare
        const val ROUTE_HELL_FIGHT = "route-fight"

        // weapon check helper
        fun checkWeapons(player: Player) : Boolean {
            return (inInventory(player, Items.STEEL_LONGSWORD_1295)
                    && inInventory(player, Items.STEEL_SWORD_1281, 2)
                    && inInventory(player, Items.STEEL_DAGGER_1207)
                    && inInventory(player, Items.STEEL_MACE_1424)
                    && inInventory(player, Items.STEEL_WARHAMMER_1339))
        }

        // starts the hellhound fight in an instanced area. I presume it's instanced because there's no hint icon during the fight.
        fun startHellhoundFight(player: Player) {
            // set up the instanced mapSquare
            val mapSquare = createDynamicMapSquare(13977, musicID = Music.STILLNESS_319)
            val base = getMapSquareBase(mapSquare.id)
            setAttribute(player, ATTR_ROUTE_MAPAREA, mapSquare.id)

            // register the dynamic mapSquare in the MapArea so that leaving removes the void recovery logout listener
            registerMapArea(HellhoundFightZone(), getRegionBorders(mapSquare.id))

            // puts the player back at the entrance to the myreque cave
            registerLogoutListener(player, ROUTE_HELL_FIGHT) {
                player.location = Location(3491, 9824, 0)
            }

            // add the NPCs
            NPC.create(NPCs.VELIAF_HURTZ_1569, base.transform(50, 46, 0)).init()
            val pol = NPC.create(NPCs.POLMAFI_FERDYGRIS_1573, base.transform(54, 50, 0))
            pol.init()
            pol.isWalks = true
            val ivy = NPC.create(NPCs.IVAN_STROM_1574, base.transform(57, 48, 0))
            ivy.init()
            ivy.isWalks = true
            val rad = NPC.create(NPCs.RADIGAD_PONFIT_1572, base.transform(56, 41, 0))
            rad.init()
            rad.isWalks = true

            // move player into the instanced copy
            player.properties.teleportLocation = base.transform(51, 46, 0)

            // release the hound
            val hellHound = NPC.create(NPCs.SKELETON_HELLHOUND_1575, base.transform(50, 43, 0))
            hellHound.init()
            hellHound.isRespawn = false
            hellHound.isAggressive = true
            hellHound.attack(player)
        }
    }

    override fun drawJournal(player: Player, stage: Int) {
        super.drawJournal(player, stage)
        var line = 12
        val stage = getQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE)

        // before quest
        if (stage == ROUTE_UNSTARTED) {
            line(player, "I can start this quest by talking to a !!stranger?? in the '!!Hair??", line++, false)
            line(player, "!!of the Dog Inn??' located in the town of !!Canifis?? in the land of", line++, false)
            line(player, "!!Morytania.??", line++, false)
            line(player, "", line++, false)
            line(player, "I need to complete the following quest:-", line++, false) // authentic dash -
            line(player, "Nature Spirit", line++, isQuestComplete(player, Quests.NATURE_SPIRIT))
            line(player, "I also need to be able to defeat a level 97 foe.", line++, false)
            limitScrolling(player, line, true)
        }

        // after quest
        if (stage >= ROUTE_SPOKE_STRANGER) {
            line(player, "I was set a quest by Vanstrom Klause to deliver weapons", line++, false)
            line(player, "to a group called the Myreque. After negotiating with", line++, false)
            line(player, "a boatman, fixing a broken rope bridge and answering", line++, false)
            line(player, "a guard's questions I eventually found the group called", line++, false)
            line(player, "the Myreque. However, it seems that I was tricked by", line++, false)
            line(player, "Vanstrom who turned out to be a vampyre following me to", line++, false)
            line(player, "the Myreque's hideout. He killed Sani and Harold, both", line++, false)
            line(player, "young members of the Myreque. During the quest I found", line++, false)
            line(player, "a quicker route between Mort'ton and Canifis, and I", line++, false)
            line(player, "feel that I better understand the reason for the", line++, false)
            line(player, "darkness of Morytania.", line++, false)
            line++
            line(player, "Perhaps in the future, I can offer help to the Myreque?", line++, false) // offer AID???? perhaps?
            line++
            line(player, "<col=FF0000>QUEST COMPLETE!</col>", line)
            limitScrolling(player, line, true)

        // during quest
        } else {

            if (stage >= ROUTE_STARTED) {
                line(player, "I talked to a stranger called Vanstrom Klause in the 'Hair of", line++, true)
                line(player, "the Dog Inn' located in the town of Canifis.", line++, true)
                line(player, "!!Vanstrom Klause?? asked me to take some !!weapons?? to a group called", line++, stage >= ROUTE_START_CUTSCENE)
                line(player, "!!'The Myreque'??.", line++, stage >= ROUTE_START_CUTSCENE)
                line(player, "The weapons I need to collect are:", line++, stage >= ROUTE_START_CUTSCENE)

                if (stage < ROUTE_START_CUTSCENE) {
                    line(player, "1 x Steel Longsword", line++, inInventory(player, Items.STEEL_LONGSWORD_1295))
                    line(player, "2 x Steel sword", line++, inInventory(player, Items.STEEL_SWORD_1281, 2))
                    line(player, "1 x Steel dagger", line++, inInventory(player, Items.STEEL_DAGGER_1207))
                    line(player, "1 x Steel mace", line++, inInventory(player, Items.STEEL_MACE_1424))
                    line(player, "1 x Steel warhammer", line++, inInventory(player, Items.STEEL_WARHAMMER_1339))
                    if (checkWeapons(player)) {
                        line(player, "Vanstrom Klause asked me to take some weapons to a group called", line++, true)
                        line(player, "'The Myreque'.", line++, true)
                        line(player, "I have all the weapons !!Vanstrom?? asked me to get. Vanstrom said", line++, false)
                        line(player, "that the !!boatman?? in !!Mort'ton?? should be able to help.", line++, false)
                    }
                } else {
                    line(player, "1 x Steel Longsword", line++, true)
                    // "2 x Steel sword" missing is authentic
                    line(player, "1 x Steel dagger", line++, true)
                    line(player, "1 x Steel mace", line++, true)
                    line(player, "1 x Steel warhammer", line++, true)
                }
            }

            if (stage >= ROUTE_SPOKE_CYREG) {
                line(player, "The boatman says he won't take me to the Myreque.", line++, stage >= ROUTE_AGREED_CYREG)
                line(player, "Vanstrom did say that I have to be persuasive.", line++, stage >= ROUTE_AGREED_CYREG)
            }

            val pouch = getAttribute(player, ATTR_MENTION_POUCH, false)
            val plank = getAttribute(player, ATTR_MENTION_PLANK, false)

            if (stage >= ROUTE_AGREED_CYREG) {
                if (stage < ROUTE_REPAIRED_CYREG) {
                    line(player, "I've persuaded the boatman to help me find the Myreque.", line++, false)

                    if (pouch) {
                        if (inInventory(player, Items.DRUID_POUCH_2957, 5)) {
                            line(player, "I have the druid pouch as defence against the ghasts.", line++, true)
                        } else {
                            line(player, "He won't lend me the boat unless I can defend against the !!Ghasts??", line++, false)
                            line(player, "", line++, false)
                        }
                    }

                    if (plank) {
                        if (inInventory(player, Items.PLANK_960, 6)) {
                            line(player, "I've got six planks. I should give them to the boatman.", line++, false)
                        } else {
                            line(player, "The boatman says I need to collect 6 wooden planks before", line++, false)
                            line(player, "he will let me use his boat.", line++, false)
                        }
                    }
                } else {
                    line(player, "I've persuaded the boatman to help me find the Myreque.", line++, true)
                }
            }

            if (stage >= ROUTE_REPAIRED_CYREG) {
                if (stage < ROUTE_ENTERED_HOLLOWS) {
                    line(player, "The boatman won't take me to the Myreque, but I can use his boat.", line++, false)
                } else {
                    line(player, "The boatman loaned me the use of his boat.", line++, true)
                }
            }

            if (stage >= ROUTE_ENTERED_HOLLOWS) {
                if (stage < ROUTE_FOUND_CURPILE) {
                    line(player, "I borrowed the !!boat?? and travelled to the '!!Hollows??' in the", line++, false)
                    line(player, "middle of !!Mort Myre?? in search of the !!Myreque??.", line++, false)
                } else {
                    line(player, "I borrowed the boat and travelled to the 'Hollows' in the", line++, true)
                    line(player, "middle of Mort Myre in search of the Myreque.", line++, true)
                    line(player, "While looking for the hideout, I came across a guard called", line++, true)
                    line(player, "Curpile, he may know where the Myreque are hidden.", line++, true)
                }
            }

            if (stage >= ROUTE_FOUND_CURPILE) {
                if (stage < ROUTE_ANSWERED_CURPILE) {
                    line(player, "A guard named !!Curpile?? asked me to answer some questions.", line++, false)
                    line(player, "before he'll let me continue my search for the !!Myreque??.", line++, false)
                } else {
                    line(player, "A guard called Curpile asked me some questions about the", line++, true)
                    line(player, "Myreque which I answered, he'll unlock the door for me now.", line++, true)
                }
            }

            if (stage >= ROUTE_ANSWERED_CURPILE) {
                if (stage < ROUTE_ENTERED_TUNNELS) {
                    line(player, "I need to find the !!entrance?? to the !!Myreque's hideout??.", line++, false)
                } else {
                    line(player, "I entered an underground area, It might be the Myreque", line++, true)
                    line(player, "hideout. I'd better look around fully to try and find them.", line++, true)
                }
            }

            if (stage >= ROUTE_ENTERED_TUNNELS) {
                if (stage < ROUTE_INTRO_VELIAF) {
                    line(player, "I need to look for the !!members?? of the !!Myreque?? now.", line++, false)
                } else {
                    line(player, "I met Veliaf, he seems to be the leader of the Myreque.", line++, true)
                }
            }

            if (stage >= ROUTE_INTRO_VELIAF) {
                val saniIntro = getAttribute(player, ATTR_SANI, false)
                val haroIntro = getAttribute(player, ATTR_HARO, false)
                val radiIntro = getAttribute(player, ATTR_RADI, false)
                val polmIntro = getAttribute(player, ATTR_POLM, false)
                val ivanIntro = getAttribute(player, ATTR_IVAN, false)

                if (stage < ROUTE_START_CUTSCENE) {
                    line(player, "!!Veliaf?? is busy, he's asked me to introduce myself to the.", line++, false)
                    line(player, "other !!members?? of the !!Myreque??.", line++, false)
                    line(player, "I need to talk to:", line++, false)
                    line(player, "Sani Piliu", line++, saniIntro)
                    line(player, "Harold Evans", line++, haroIntro)
                    line(player, "Radigad Ponfit", line++, radiIntro)
                    line(player, "Polmafi Fredygris", line++, polmIntro)
                    line(player, "Ivan Strom", line++, ivanIntro)

                    if (saniIntro && haroIntro && radiIntro && polmIntro && ivanIntro) {
                        line(player, "Veliaf was busy, so I introduced myself to the other", line++, true)
                        line(player, "members of the Myreque.", line++, true)
                        line(player, "I've introduced myself to all the members now", line++, false)
                        line(player, "perhaps I should talk to !!Veliaf?? again.", line++, false)
                    }
                } else {
                    line(player, "Veliaf was busy, so I introduced myself to the other", line++, true)
                    line(player, "members of the Myreque.", line++, true)
                }
            }

            if (stage >= ROUTE_START_CUTSCENE) {
                line(player, "I tried talking to Veliaf but he was still busy.", line++, true)
                if (stage < ROUTE_AMBUSH) {
                    line(player, "I should try !!alking?? to !!Veliaf?? in a !!few minutes??", line++, false)
                    line(player, "when he's less busy.", line++, false)
                }
            }

            if (stage >= ROUTE_AMBUSH) {
                line(player, "Veliaf was busy, so I introduced myself to the other", line++, true)
                line(player, "members of the Myreque.", line++, true)
                line(player, "While talking to Veliaf a mist cloud appeared in the room.", line++, true)
                line(player, "The mist transformed into Vanstrom, he's a vampire!", line++, true)
                line(player, "Vanstrom killed Sani and Harold then summoned a hell hound!", line++, true)
                if (stage < ROUTE_SAVED_MYREQUE) {
                    line(player, "I have to try and kill the !!hell hound?? to save the !!Myreque??.", line++, false)
                } else {
                    line(player, "I killed the hell hound and saved the rest of the Myreque.", line++, true)
                }
            }

            if (stage >= ROUTE_SAVED_MYREQUE) {
                line(player, "I was tricked by !!Vanstrom??, he was a !!vampire?? after all!", line++, stage >= ROUTE_TOLD_EXIT)
                line(player, "Maybe someone can show me the !!way out?? of here?", line++, stage >= ROUTE_TOLD_EXIT)
            }

            if (stage >= ROUTE_TOLD_EXIT) {
                if (stage < ROUTE_DISCOVERED_WALL) {
                    line(player, "I talked to !!Veliaf??, he says I can get into the !!basement??", line++, false)
                    line(player, "of the !!Inn?? through a !!secret wall??.", line++, false)
                } else {
                    line(player, "I went through the secret wall Veliaf told me about", line++, true)
                    line(player, "into the basement of the inn.", line++, true)
                }
            }

            if (stage >= ROUTE_DISCOVERED_WALL) {
                if (stage < ROUTE_FOUND_EXIT) {
                    line(player, "I should try to find a way up to the !!surface??", line++, false)
                    line(player, "from the !!basement?? of the !!Inn??.", line++, false)
                } else {
                    line(player, "I climbed up the ladder in the Inn basement to try find my", line++, true)
                    line(player, "way out.", line++, true)
                }
            }

            if (stage >= ROUTE_FOUND_EXIT) {
                line(player, "I climbed out of the !!basement?? of the !!Inn?? to find myself in", line++, false)
                line(player, "the town of !!Canifis?? where I first met that double crossing", line++, false) // authentic non-hyphenated double-crossing
                line(player, "!!Vanstrom??. I wonder if I can still find him there?", line++, false)
            }

            limitScrolling(player, line, true)
        }
    }

    override fun finish(player: Player) {
        var ln = 10
        super.finish(player)
        sendString(player, "'In Search of the Myreque' completed!", Components.QUEST_COMPLETE_SCROLL_277, 4) // szu lied to me and said HftD was the only quest with a unique line here
        sendItemZoomOnInterface(player, Components.QUEST_COMPLETE_SCROLL_277, 5, Items.STEEL_LONGSWORD_1295)

        drawReward(player, "2 Quest Points", ln++)
        drawReward(player, "Quick Route to Mort'ton", ln++)
        drawReward(player, "600 XP in each of: Attack,", ln++)
        drawReward(player, "Defence, Strength, Hitpoints,", ln++)
        drawReward(player, "Crafting", ln++)

        rewardXP(player, Skills.ATTACK, 600.0)
        rewardXP(player, Skills.DEFENCE, 600.0)
        rewardXP(player, Skills.STRENGTH, 600.0)
        rewardXP(player, Skills.HITPOINTS, 600.0)
        rewardXP(player, Skills.CRAFTING, 600.0)

        // remove attributes used during quest that aren't needed now
        removeAttribute(player, ATTR_SANI)
        removeAttribute(player, ATTR_HARO)
        removeAttribute(player, ATTR_IVAN)
        removeAttribute(player, ATTR_POLM)
        removeAttribute(player, ATTR_RADI)
        removeAttribute(player, ATTR_MENTION_POUCH)
        removeAttribute(player, ATTR_MENTION_PLANK)
    }

    // reset the quest with ::setqueststage 80 0
    override fun reset(player: Player) {
        // reset the varps, this wipes all the varbits
        setVarp(player, Vars.VARP_QUEST_IN_SEARCH_MYREQUE_387, 0, true)
        setVarp(player, Vars.VARP_QUEST_IN_SEARCH_MYREQUE_SUBVARP_388, 0, true)

        // remove attributes
        removeAttribute(player, ATTR_SANI)
        removeAttribute(player, ATTR_HARO)
        removeAttribute(player, ATTR_IVAN)
        removeAttribute(player, ATTR_POLM)
        removeAttribute(player, ATTR_RADI)
        removeAttribute(player, ATTR_MENTION_POUCH)
        removeAttribute(player, ATTR_MENTION_PLANK)

        // update the tab
        player.questRepository.syncronizeTab(player)
    }

    // runs every time setqueststage is called
    override fun updateVarps(player: Player) {
        val stage = getQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE)

        // quest varp is 101 if quest is complete, but otherwise matches the quest stage
        if (stage >= 100) {
            setVarp(player, Vars.VARP_QUEST_IN_SEARCH_MYREQUE_387, 101, true)
        } else {
            setVarp(player, Vars.VARP_QUEST_IN_SEARCH_MYREQUE_387, stage, true)
        }

        // after you kill the hellhound, vanstrom switches to stranger
        // I'm not exactly sure at what point in stages ROUTE_SAVED_MYREQUE..ROUTE_FOUND_EXIT this should happen
        if (stage >= ROUTE_SAVED_MYREQUE) setVarbit(player, Vars.VARBIT_QUEST_IN_SEARCH_MYREQUE_VANSTROM_STATE_396, 1, true)
    }

    override fun newInstance(`object`: Any?): Quest {
        return this
    }
}