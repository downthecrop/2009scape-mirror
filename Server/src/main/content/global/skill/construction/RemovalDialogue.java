package content.global.skill.construction;


import core.game.dialogue.DialogueInterpreter;
import core.game.dialogue.DialoguePlugin;
import core.game.node.entity.player.Player;
import core.game.node.scenery.Scenery;
import core.game.world.map.Region;
import core.game.world.map.RegionChunk;
import core.plugin.Initializable;

import java.util.ArrayList;

/**
 * Removal dialogue for room & decorations in construction
 * @author Clayton Williams
 * @author Emperor
 * @date Jun-30-2015
 */
@Initializable
public final class RemovalDialogue extends DialoguePlugin {
	/**
	 * The room position.
	 */
	private int[] pos;

	/**
	 * The room z in HouseManager layout terms.
	 */
	private int roomZ;

	/**
	 * The room to remove.
	 */
	private Room room;

	/**
	 * Removal Dialogue
	 */
	public RemovalDialogue() {
		super();
	}
	
	/**
	 * Removal Dialogue
	 * @param player
	 */
	public RemovalDialogue(Player player) {
		super(player);
	}
	
	@Override
	public DialoguePlugin newInstance(Player player) {
		return new RemovalDialogue(player);
	}

	@Override
	public boolean open(Object... args) {
		pos = (int[]) args[1];

        if (args.length > 2 && args[2] instanceof Integer) {
            roomZ = (Integer) args[2];
        } else {
            roomZ = player.getLocation().getRegion() == player.getHouseManager().getDungeonRegion() ? 2 : player.getLocation().getZ();
        }

        // check if room exists
        room = player.getHouseManager().getRooms()[pos[0]][pos[1]][roomZ];
        if (room == null || room.getProperties().isRoof()) {
            interpreter.sendPlainMessage(false, "There is no room there to remove.");
            return false;
        }

		room = player.getHouseManager().getRooms()[pos[0]][pos[1]][roomZ];
		if (room != null && roomZ == 2) {
			switch (room.getProperties()) {
				case DUNGEON_STAIRS:
				case SKILL_HALL:
				case QUEST_HALL:
					player.getDialogueInterpreter().sendPlainMessage(false, "<col=8A0808>Warning:</col> If you remove this room you may be unable to access the", "basement from the ground floor.");
					stage = 10;
					return true;
			}
		}
		player.getDialogueInterpreter().sendOptions("Remove the " + (room != null ? room.getProperties().getName() : "room") + "?", "Yes", "No");
		stage = 20;
		return true;
	}

	@Override
	public boolean handle(int interfaceId, int buttonId) {
		if (stage == 10) {
			player.getDialogueInterpreter().sendOptions("Remove the " + (room != null ? room.getProperties().getName() : "room") + "?", "Yes", "No");
			stage = 20;
			return true;
		}
		if (stage == 20) {
			if (buttonId == 1) {
				if (roomZ == 0 && player.getHouseManager().hasRoomAt(1, pos[0], pos[1])) {
					interpreter.sendPlainMessage(false, "You can't remove a room supporting another room.");
					stage = 30;
					return true;
				}
				if (room != null && room.getProperties().isLand()) {
					Hotspot h = room.getHotspots()[0];
					if (h.getDecorationIndex() == 0 && player.getHouseManager().getPortalAmount() <= 1) {
						interpreter.sendPlainMessage(false, "You can't remove the garden with your portal in it.");
						stage = 30;
						return true;
					}
				}
				int roomX = pos[0];
				int roomY = pos[1];
				int chunkZ = roomZ;
				Region region = player.getHouseManager().getHouseRegion();
				if (roomZ == 2) {
					chunkZ = 0;
					region = player.getHouseManager().getDungeonRegion();
				}
				RegionChunk chunk = region.getChunks()[roomX][roomY][chunkZ];
				for (Scenery obj : new ArrayList<>(chunk.getObjects())) {
					BuildingUtils.removeDecoration(player, region, room, obj, false);
				}
				player.getHouseManager().getRooms()[roomX][roomY][roomZ] = null;
				player.sendMessage("Room deleted!");
				player.getHouseManager().reload(player, player.getHouseManager().isBuildingMode(), true);
			}
		}
		end();
		return true;
	}

	@Override
	public int[] getIds() {
		return new int[]{ DialogueInterpreter.getDialogueKey("con:remove") };
	}
	
}