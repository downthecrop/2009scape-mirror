package content.global.skill.skillcapeperks

import content.data.Quests
import content.global.handlers.item.withitem.AAAAvasOnCape
import content.global.skill.farming.Plantable
import content.global.skill.farming.Seedling.Companion.saplingToSeed
import content.global.skill.runecrafting.Altar
import content.global.skill.runecrafting.MysteriousRuinListener
import core.ServerStore
import core.ServerStore.Companion.getBoolean
import core.ServerStore.Companion.getInt
import core.api.addItemOrDrop
import core.api.closeDialogue
import core.api.getAttribute
import core.api.hasRequirement
import core.api.isQuestComplete
import core.api.sendDialogue
import core.api.sendMessage
import core.api.teleport
import core.game.component.Component
import core.game.event.SpellbookChangeEvent
import core.game.node.entity.combat.equipment.WeaponInterface
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.SpellBookManager
import core.game.node.entity.player.link.TeleportManager
import core.game.world.GameWorld
import core.game.world.map.Location
import core.game.world.map.zone.impl.DarkZone
import core.plugin.Initializable

enum class SkillcapePerks(val attribute: String, val effect: ((Player) -> Unit)? = null) {
    BAREFISTED_SMITHING("cape_perks:barefisted-smithing"),
    DIVINE_FAVOR("cape_perks:divine-favor"),
    CONSTANT_GLOW("cape_perks:eternal-glow"),
    PRECISION_MINER("cape_perks:precision-miner"),
    GREAT_AIM("cape_perks:great-aim"),
    NEST_HUNTER("cape_perks:nest-hunter"),
    PRECISION_STRIKES("cape_perks:precision-strikes"),
    FINE_ATTUNEMENT("cape_perks:fine-attunement"),
    GRAND_BULLWARK("cape_perks:grand-bullwark"),
    ACCURATE_MARKSMAN("cape_perks:accurate-marksman"),
    DAMAGE_SPONG("cape_perks:damage-sponge"),
    MARATHON_RUNNER("cape_perks:marathon-runner"),
    LIBRARIAN_MAGUS("cape_perks:librarian-magus",{ player ->
        val store = ServerStore.getArchive("daily-librarian-magus")
        val used = store.getInt(player.name,0)
        if (used >= 3) {
            player.dialogueInterpreter.sendDialogue("Your cape is still on cooldown.")
        } else {
            player.dialogueInterpreter.open(509871234)
        }
    }),
    ABYSS_WARPING("cape_perks:abyss_warp",{player ->
        val store = ServerStore.getArchive("daily-abyss-warp")
        val used = store.getInt(player.name,0)
        if (used >= 3) {
            player.dialogueInterpreter.sendDialogue("Your cape is still on cooldown.")
        } else {
            player.dialogueInterpreter.open(509871233)
        }
    }),
    SEED_ATTRACTION("cape_perks:seed_attract",{player ->
        val store = ServerStore.getArchive("daily-seed-attract")
        if (store.getBoolean(player.name)) {
            player.dialogueInterpreter.sendDialogue("Your cape is still on cooldown.")
        } else {
            val possibleSeeds = Plantable.values()
                .filter { it != Plantable.SCARECROW }
                .filter { it.ordinal < Plantable.CALQUAT_SAPLING.ordinal }
                .map { if (it.displayName.contains("sapling")) saplingToSeed(it.itemID) else it.itemID }
            repeat(10) {
                addItemOrDrop(player, possibleSeeds.random())
            }
            sendMessage(player, "You pluck off the seeds that were stuck to your cape.")
            store[player.name] = true
        }
    }),
    TRICKS_OF_THE_TRADE("cape_perks:tott",{player ->
        val hasHelmetBonus = getAttribute(player, "cape_perks:tott:helmet-stored", false)
        if(hasHelmetBonus){
            sendDialogue(player, "Your cape's pockets are lined with all the utilities you need for slayer.")
        } else {
            sendDialogue(player, "Your cape is lined with empty pockets shaped like various utilities needed for slayer.")
        }
    }),
    HASTY_COOKING("cape_perks:hasty-cooking"),
    SMOOTH_HANDS("cape_perks:smooth-hands"),
    PET_MASTERY("cape_perks:pet-mastery"),
    BREWMASTER("cape_perks:brewmaster"),
    AN_ARROW_ATTRACTOR("cape_perks:an-arrow-attractor", { player ->
        val hasAvasBonus = getAttribute(player, AAAAvasOnCape.ATTRIBUTE, false)
        if (hasAvasBonus) {
            sendDialogue(player, "Your very fetching cape looks like an arrow attractor of triple-A quality, just like you.")
        } else {
            sendDialogue(player, "Your not-so-fetching cape does not look like it's an arrow attractor of triple-A quality. You wonder if some object could change that.")
        }
    }),
    NONE("cape_perks:none")
    ;

    companion object{
        @JvmStatic
        fun isActive(perk: SkillcapePerks, player: Player): Boolean{
            return player.getAttribute(perk.attribute,false)
        }

        fun forSkillcape(skillcape: Skillcape): SkillcapePerks{
            return when(skillcape){
                Skillcape.ATTACK -> PRECISION_STRIKES
                Skillcape.STRENGTH -> FINE_ATTUNEMENT
                Skillcape.DEFENCE -> GRAND_BULLWARK
                Skillcape.RANGING -> ACCURATE_MARKSMAN
                Skillcape.PRAYER -> DIVINE_FAVOR
                Skillcape.MAGIC -> LIBRARIAN_MAGUS
                Skillcape.RUNECRAFTING -> ABYSS_WARPING
                Skillcape.HITPOINTS -> DAMAGE_SPONG
                Skillcape.AGILITY -> MARATHON_RUNNER
                Skillcape.HERBLORE -> BREWMASTER
                Skillcape.THIEVING -> SMOOTH_HANDS
                Skillcape.CRAFTING -> NONE // TODO
                Skillcape.FLETCHING -> AN_ARROW_ATTRACTOR
                Skillcape.SLAYER -> TRICKS_OF_THE_TRADE
                Skillcape.CONSTRUCTION -> NONE // TODO
                Skillcape.MINING -> PRECISION_MINER
                Skillcape.SMITHING -> BAREFISTED_SMITHING
                Skillcape.FISHING -> GREAT_AIM
                Skillcape.COOKING -> HASTY_COOKING
                Skillcape.FIREMAKING -> CONSTANT_GLOW
                Skillcape.WOODCUTTING -> NEST_HUNTER
                Skillcape.FARMING -> SEED_ATTRACTION
                Skillcape.HUNTING -> NONE // TODO
                Skillcape.SUMMONING -> PET_MASTERY
                else -> NONE
            }
        }
    }

    fun activate(player: Player){
        if(GameWorld.settings?.skillcape_perks != true){
            return
        }
        if(!isActive(this,player)){
            player.setAttribute("/save:$attribute",true)
        }
        player.debug("Activated ${this.name}")
        if(this == CONSTANT_GLOW) {
            DarkZone.checkDarkArea(player)
            // For Temple of Ikov - if you are in the dark basement and put on the firemaking cape with its 2009Scape light source perk, switch to the light basement.
            // For the listener that teleports if you light a normal light source, see content.global.skill.crafting.lightsources.LightSourceLighter.kt
            if(player.location.isInRegion(10648) && player.location.withinDistance(Location(2639,9738,0), 8)) {
                teleport(player, Location.create(player.getLocation().x, player.getLocation().y + 23, player.getLocation().z))
                closeDialogue(player)
            }
        }
    }

    fun operate(player: Player){
        if(GameWorld.settings?.skillcape_perks != true){
            player.sendMessage("This item can not be operated.")
            return
        }
        effect?.invoke(player)
    }

    fun deactivate(player: Player){
        player.removeAttribute(attribute)
        if(this == CONSTANT_GLOW)
            DarkZone.checkDarkArea(player)
    }

    @Initializable
    class MagicCapeDialogue(player : Player? = null) : core.game.dialogue.DialoguePlugin(player) {
        override fun newInstance(player: Player?): core.game.dialogue.DialoguePlugin {
            return MagicCapeDialogue(player)
        }

        override fun open(vararg args: Any?): Boolean {
            when (player.spellBookManager.spellBook) {
                SpellBookManager.SpellBook.ANCIENT.interfaceId -> options("Modern", "Lunar")
                SpellBookManager.SpellBook.MODERN.interfaceId -> options("Ancient", "Lunar")
                SpellBookManager.SpellBook.LUNAR.interfaceId -> options("Modern", "Ancient")
            }
            return true
        }

        override fun handle(interfaceId: Int, buttonId: Int): Boolean {
            val spellbook = when (player.spellBookManager.spellBook) {
                SpellBookManager.SpellBook.ANCIENT.interfaceId -> {
                    when (buttonId) {
                        1 -> SpellBookManager.SpellBook.MODERN
                        2 -> SpellBookManager.SpellBook.LUNAR
                        else -> null
                    }
                }
                SpellBookManager.SpellBook.MODERN.interfaceId -> {
                    when (buttonId) {
                        1 -> SpellBookManager.SpellBook.ANCIENT
                        2 -> SpellBookManager.SpellBook.LUNAR
                        else -> null
                    }
                }
                SpellBookManager.SpellBook.LUNAR.interfaceId -> {
                    when (buttonId) {
                        1 -> SpellBookManager.SpellBook.MODERN
                        2 -> SpellBookManager.SpellBook.ANCIENT
                        else -> null
                    }
                }
                else -> null
            }
            end()
            if (spellbook != null) {
                if (spellbook == SpellBookManager.SpellBook.ANCIENT) {
                    if (!isQuestComplete(player, Quests.DESERT_TREASURE)) {
                        sendMessage(player, "You need to complete Desert Treasure to be able to use Ancient Magicks.")
                        return true
                    }
                } else if (spellbook == SpellBookManager.SpellBook.LUNAR) {
                    if (!hasRequirement(player, Quests.LUNAR_DIPLOMACY)) {
                        // hasRequirement already sends a message
                        return true
                    }
                }
                val weaponInterface = player.getExtension<WeaponInterface>(WeaponInterface::class.java)
                if (weaponInterface != null && player.properties.autocastSpell != null) {
                    weaponInterface.selectAutoSpell(-1, true, true)
                }
                player.dispatch(SpellbookChangeEvent(SpellBookManager.SpellBook.forInterface(player.spellBookManager.spellBook), spellbook, SpellBookManager.SpellbookChangeSource.MAGIC_CAPE_PERK))
                player.spellBookManager.setSpellBook(spellbook)
                player.interfaceManager.openTab(Component(spellbook.interfaceId))
                val store = ServerStore.getArchive("daily-librarian-magus")
                val used = store.getInt(player.name,0)
                store[player.name] = used + 1
            }
            return true
        }

        override fun getIds(): IntArray {
            return intArrayOf(509871234)
        }
    }

    @Initializable
    class RCCapeDialogue(player: Player? = null) : core.game.dialogue.DialoguePlugin(player){
        override fun newInstance(player: Player?): core.game.dialogue.DialoguePlugin {
            return RCCapeDialogue(player)
        }

        override fun open(vararg args: Any?): Boolean {
            altarList(0)
            stage = 0
            return true
        }

        override fun handle(interfaceId: Int, buttonId: Int): Boolean {
            when (stage) {
                0 -> when(buttonId) {
                    1 -> sendAltar(player, Altar.AIR)
                    2 -> sendAltar(player, Altar.MIND)
                    3 -> sendAltar(player, Altar.WATER)
                    4 -> sendAltar(player, Altar.EARTH)
                    5 -> altarList(++stage)
                }
                1 -> when(buttonId) {
                    1 -> altarList(--stage)
                    2 -> sendAltar(player, Altar.FIRE)
                    3 -> sendAltar(player, Altar.BODY)
                    4 -> sendAltar(player, Altar.COSMIC)
                    5 -> altarList(++stage)
                }
                2 -> when(buttonId) {
                    1 -> altarList(--stage)
                    2 -> sendAltar(player, Altar.CHAOS)
                    3 -> sendAltar(player, Altar.ASTRAL)
                    4 -> sendAltar(player, Altar.NATURE)
                    5 -> altarList(++stage)
                }
                3 -> when(buttonId) {
                    1 -> altarList(--stage)
                    2 -> sendAltar(player, Altar.LAW)
                    3 -> sendAltar(player, Altar.DEATH)
                    4 -> sendAltar(player, Altar.BLOOD)
                    5 -> altarList(0).also { stage = 0 }
                }
            }
            return true
        }

        fun altarList(stage: Int) {
            when (stage) {
                0 -> options("Air", "Mind", "Water", "Earth", "More...")
                1 -> options("Back...", "Fire", "Body", "Cosmic", "More...")
                2 -> options("Back...", "Chaos", "Astral", "Nature", "More...")
                3 -> options("Back...", "Law", "Death", "Blood", "More...")
            }
        }

        fun sendAltar(player: Player,altar: Altar) {
            end()
            if (MysteriousRuinListener.checkReq(player, altar)) {
                // astral altar has no ruin
                val endLoc = if (altar == Altar.ASTRAL) {
                    Location.create(2151, 3864, 0)
                } else {
                    altar.ruin?.end ?: return
                }
                val store = ServerStore.getArchive("daily-abyss-warp")
                val used = store.getInt(player.name,0)
                store[player.name] = used + 1
                player.teleporter.send(endLoc, TeleportManager.TeleportType.TELE_OTHER)
            }
        }

        override fun getIds(): IntArray {
            return intArrayOf(509871233)
        }
    }
}
