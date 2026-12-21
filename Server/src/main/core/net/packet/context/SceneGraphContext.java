package core.net.packet.context;

import core.game.node.entity.player.Player;
import core.game.world.map.Location;
import core.net.packet.Context;

/**
 * The update scene graph packet context.
 * @author Emperor
 */
public class SceneGraphContext implements Context {
	/**
	 * The player.
	 */
	private final Player player;

	/**
	 * If we are logging in.
	 */
	private final boolean login;

	/**
	 * The chunk around which the scene graph is to be centered.
	 */
	private final Location center;

	/**
	 * Constructs a new {@code SceneGraphContext} {@code Object}.
	 * @param player The player.
	 * @param login If we are logging in.
	 * @param center The chunk around which the scene graph is to be centered
	 */
	public SceneGraphContext(Player player, boolean login, Location center) {
		this.player = player;
		this.login = login;
		this.center = center;
	}

	@Override
	public Player getPlayer() {
		return player;
	}

	/**
	 * Gets the login.
	 * @return The login.
	 */
	public boolean isLogin() {
		return login;
	}

	/**
	 * Gets the center.
	 * @return The center.
	 */
	public Location getCenter() {
		return center;
	}
}