package content.region.morytania.quest.insearchofthemyreque

import content.data.Quests
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_AMBUSH
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_SAVED_MYREQUE
import core.api.getQuestStage
import core.api.produceGroundItem
import core.api.setQuestStage
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.npc.NPCBehavior
import org.rs09.consts.Items
import org.rs09.consts.NPCs

/**
 * Skeleton Hellhound fought during In Search of the Myreque.
 */

class SkeletonHellhoundNPC : NPCBehavior(NPCs.SKELETON_HELLHOUND_1575) {

    override fun onDeathFinished(self: NPC, killer: Entity) {
        if (killer.isPlayer) {
            val stage = getQuestStage(killer.asPlayer(), Quests.IN_SEARCH_OF_THE_MYREQUE)
            if (stage == ROUTE_AMBUSH) setQuestStage(killer.asPlayer(), Quests.IN_SEARCH_OF_THE_MYREQUE, ROUTE_SAVED_MYREQUE)

            /**
             * ground items are created in the below pattern: (B: big bones, R: uncut ruby)
             *   B  B
             *   B  B  R
             *      R
             */

            // per 6 May 2009 update notes, these can authentically spawn in a wall during our January 2009 era:
            // "Skeletal hellhounds should no longer drop their loot in a wall if they were next to one when they died."
            produceGroundItem(killer.asPlayer(), Items.BIG_BONES_532, 1, self.location.transform(0, 0, 0))
            produceGroundItem(killer.asPlayer(), Items.BIG_BONES_532, 1, self.location.transform(-1, 0, 0))
            produceGroundItem(killer.asPlayer(), Items.BIG_BONES_532, 1, self.location.transform(0, 1, 0))
            produceGroundItem(killer.asPlayer(), Items.BIG_BONES_532, 1, self.location.transform(-1, 1, 0))
            produceGroundItem(killer.asPlayer(), Items.UNCUT_RUBY_1619, 1, self.location.transform(0, -1, 0))
            produceGroundItem(killer.asPlayer(), Items.UNCUT_RUBY_1619, 1, self.location.transform(1, 0, 0))
        }
        super.onDeathFinished(self, killer)
    }
}