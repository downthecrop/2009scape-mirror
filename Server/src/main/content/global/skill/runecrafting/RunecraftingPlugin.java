package content.global.skill.runecrafting;

import content.global.travel.EssenceTeleport;
import core.cache.def.impl.ItemDefinition;
import core.cache.def.impl.NPCDefinition;
import core.cache.def.impl.SceneryDefinition;
import core.game.component.Component;
import core.game.global.action.ClimbActionHandler;
import core.game.interaction.OptionHandler;
import core.game.node.Node;
import core.game.node.entity.npc.NPC;
import core.game.node.entity.player.Player;
import core.game.node.entity.player.info.Rights;
import core.game.node.item.Item;
import core.game.node.scenery.Scenery;
import core.game.system.task.Pulse;
import core.game.world.map.Location;
import core.plugin.ClassScanner;
import core.plugin.Initializable;
import core.plugin.Plugin;

import static content.global.travel.EssenceTeleport.home;
import static content.global.travel.EssenceTeleport.teleport;
import static core.api.ContentAPIKt.hasRequirement;
import static core.api.ContentAPIKt.sendMinimapState;
import static core.game.world.GameWorld.getPulser;
import static core.net.packet.PacketRepository.send;
import static core.net.packet.context.MinimapStateContext.States;
import static core.net.packet.context.MinimapStateContext.States.FULLY_VISIBLE;
import static core.net.packet.context.MinimapStateContext.States.ONLY_DOTS;

import content.data.Quests;

/**
 * Handles runecraftign related options.
 * @author Vexia
 */
@Initializable
public class RunecraftingPlugin extends OptionHandler {

	@Override
	public Plugin<Object> newInstance(Object arg) throws Throwable {
		addNodes();
		ClassScanner.definePlugin(new RunePouchPlugin());
		ClassScanner.definePlugin(new CombinationRunePlugin());
		SceneryDefinition.forId(2492).getHandlers().put("option:use", this);
		NPCDefinition.forId(553).getHandlers().put("option:teleport", this);
		NPCDefinition.forId(2328).getHandlers().put("option:teleport", this);
		SceneryDefinition.forId(26849).getHandlers().put("option:climb", this);
		SceneryDefinition.forId(26850).getHandlers().put("option:climb", this);
		SceneryDefinition.forId(268).getHandlers().put("option:climb", this);
		SceneryDefinition.forId(26844).getHandlers().put("option:squeeze-through", this);
		SceneryDefinition.forId(26845).getHandlers().put("option:squeeze-through", this);
		return this;
	}

	@Override
	public boolean handle(final Player player, Node node, String option) {
		if (!player.getQuestRepository().isComplete(Quests.RUNE_MYSTERIES) && player.getDetails().getRights() != Rights.ADMINISTRATOR) {
			player.getPacketDispatch().sendMessage("You need to finish the Rune Mysteries Quest in order to do this.");
			return true;
		}
		switch (node.getId()) {
		case 2492:
			home(player,node);
			return true;
		case 26844:
		case 26845:
			final Location location = node.getId() == 26845 ? new Location(3309, 4820, 0) : new Location(3311, 4817, 0);
			player.lock(4);
			player.getInterfaceManager().openOverlay(new Component(115));
			sendMinimapState(player, ONLY_DOTS);
			getPulser().submit(new Pulse(4, player) {

				@Override
				public boolean pulse() {
					player.teleport(location);
					player.getInterfaceManager().close();
					player.getInterfaceManager().closeOverlay();
					sendMinimapState(player, FULLY_VISIBLE);
					return true;
				}

			});
			return true;
		case 553:
		case 2328:
		case 844:
			teleport(((NPC) node), player);
			return true;
		}
		switch (option) {
		case "use":
			final Altar altar = Altar.forObject(((Scenery) node));
			if (altar != null && altar.getRuin() != null) {
				player.getProperties().setTeleportLocation(altar.getRuin().getBase());
			}
			break;
		case "craft-rune":
			if(node.getLocation().equals(new Location(3151, 3484))){
				player.sendMessage("You can only craft Astral runes on Lunar Isle.");
				return true;
			}
			Altar a = Altar.forObject(((Scenery) node));
			if (a != null) {
				if (a == Altar.ASTRAL) {
					if (!hasRequirement(player, Quests.LUNAR_DIPLOMACY))
						return true;
				}
				player.getPulseManager().run(new RuneCraftPulse(player, null, a, false, null));
			}
			break;
		case "locate":
			final Talisman talisman = Talisman.forItem(((Item) node));
			if (talisman != null) {
				talisman.locate(player);
			}
			break;
		case "climb":
			int id = (node).getId();
			switch (id) {
			case 26849:
				ClimbActionHandler.climb(player, null, new Location(3271, 4861, 0));
				break;
			case 26850:
				ClimbActionHandler.climb(player, null, new Location(2452, 3230, 0));
				break;
			}
			break;
		}
		return true;
	}

	/**
	 * Adds the nodes to this plugin.
	 */
	private void addNodes() {
		for (Altar altar : Altar.values()) {
			if (altar.getObjectId() > 0) {
				SceneryDefinition.forId(altar.getObjectId()).getHandlers().put("option:craft-rune", this);
			}
			if (altar.getPortal() > 0) {
				SceneryDefinition.forId(altar.getPortal()).getHandlers().put("option:use", this);
			}
		}
		for (Talisman talisman : Talisman.values()) {
			talisman.getItem();
			ItemDefinition.forId(talisman.getItem().getId()).getHandlers().put("option:locate", this);
		}
	}

	@Override
	public boolean isWalk() {
		return false;
	}

	@Override
	public boolean isWalk(final Player player, final Node node) {
		return !(node instanceof Item);
	}

}
