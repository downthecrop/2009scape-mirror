package core.net.packet.context;

import core.game.node.entity.player.Player;
import core.game.world.map.Location;

/**
 * Represents the packet context for the build dynamic scene graph packet.
 * @author Emperor
 */
public final class DynamicSceneContext extends SceneGraphContext {
	/**
	 * Constructs a new {@code DynamicSceneContext} {@code Object}.
	 * @param player The player.
	 * @param login If the player is logging in.
	 * @param center The chunk around which the scene graph is to be centered
	 */
	public DynamicSceneContext(Player player, boolean login, Location center) {
		super(player, login, center);
	}
}