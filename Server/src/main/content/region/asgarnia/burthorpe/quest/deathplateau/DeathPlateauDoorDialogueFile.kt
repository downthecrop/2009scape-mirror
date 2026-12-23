package content.region.asgarnia.burthorpe.quest.deathplateau

import content.data.Quests
import core.api.getQuestStage
import core.api.getScenery
import core.api.handleAutowalkDoor
import core.api.sendDialogue
import core.game.dialogue.DialogueFile
import core.game.dialogue.FacialExpression
import core.game.node.entity.npc.NPC
import core.game.node.scenery.Layer
import core.tools.END_DIALOGUE
import org.rs09.consts.NPCs

class DeathPlateauDoorDialogueFile(val door: Int) : DialogueFile() {
    override fun handle(componentID: Int, buttonID: Int) {
        if (door == 1) {
            npc = NPC(NPCs.HAROLD_1078)
            when (stage) {
                0 -> sendDialogue(player!!, "You knock on the door.").also { stage++ }
                1 -> npcl(FacialExpression.FRIENDLY, "Come on in!").also { stage++ }
                2 -> {
                    end()
                    handleAutowalkDoor(player!!, getScenery(2906, 3543, 1, Layer.WALL)!!)
                }
            }
        }
        if (door == 2) {
            npc = NPC(NPCs.TENZING_1071)

            if (player!!.location.x == 2822) {
                handleAutowalkDoor(player!!, getScenery(2823, 3555, 0, Layer.WALL)!!)
                return
            }
            when (getQuestStage(player!!, Quests.DEATH_PLATEAU)) {
                in 0 .. 19 -> {
                    when (stage) {
                        0 -> sendDialogue(player!!, "You knock on the door.").also { stage++ }
                        1 -> npcl(FacialExpression.FRIENDLY, "No milk today! Thank you!").also { stage = END_DIALOGUE }
                    }
                }
                20 -> {
                    when (stage) {
                        0 -> sendDialogue(player!!, "You knock on the door.").also { stage++ }
                        1 -> npcl(FacialExpression.FRIENDLY, "No milk today! Thank you!").also { stage++ }
                        2 -> playerl(FacialExpression.FRIENDLY, "I'm not the milkman, I need your help!").also { stage++ }
                        3 -> npcl(FacialExpression.FRIENDLY, "Oh...OK. You'd better come in then.").also { stage++ }
                        4 -> {
                            end()
                            handleAutowalkDoor(player!!, getScenery(2823, 3555, 0, Layer.WALL)!!)
                        }
                    }
                }
                in 21 .. 100 -> {
                    end()
                    handleAutowalkDoor(player!!, getScenery(2823, 3555, 0, Layer.WALL)!!)
                }
            }
        }
        if (door == 3) {
            npc = NPC(NPCs.TENZING_1071)
            when (getQuestStage(player!!, Quests.DEATH_PLATEAU)) {
                in 0..24 -> {
                    when (stage) {
                        0 -> npcl(FacialExpression.FRIENDLY, "Where do you think you're going? This is private property!").also { stage = END_DIALOGUE }
                    }
                }
                in 25..100 -> {
                    end()
                    handleAutowalkDoor(player!!, getScenery(2820, 3558, 0, Layer.WALL)!!)
                }
            }
        }
    }
}
