package core.game.world.update.flag.chunk;

import core.game.node.entity.Entity;
import core.game.node.entity.player.Player;
import core.game.node.item.GroundItem;
import core.game.world.update.flag.UpdateFlag;
import core.net.packet.IoBuffer;
import core.net.packet.out.ClearGroundItem;
import core.net.packet.out.ConstructGroundItem;
import core.net.packet.out.UpdateGroundItemAmount;

/**
 * Handles an item update flag.
 * @author Emperor
 */
public final class ItemUpdateFlag extends UpdateFlag<Object> {
	/**
	 * The construct update type.
	 */
	public static final int CONSTRUCT_TYPE = 0;

	/**
	 * The remove update type.
	 */
	public static final int REMOVE_TYPE = 1;

	/**
	 * The update amount update type.
	 */
	public static final int UPDATE_AMOUNT_TYPE = 2;

	/**
	 * The publicize type.
	 */
	public static final int PUBLICIZE_TYPE = 3;

	/**
	 * The ground item to update.
	 */
	private final GroundItem item;

	/**
	 * The update type
	 */
	private final int type;

	/**
	 * The old amount.
	 */
	private final int oldAmount;

	/**
	 * Constructs a new {@code ItemContext} {@code Object}.
	 * @param item The ground item to update.
	 * @param type The update type.
	 */
	public ItemUpdateFlag(GroundItem item, int type) {
		this(item, type, 0);
	}

	/**
	 * Constructs a new {@code ItemContext} {@code Object}.
	 * @param item The ground item to update.
	 * @param type The update type.
	 */
	public ItemUpdateFlag(GroundItem item, int type, int oldAmount) {
		super(null);
		this.item = item;
		this.type = type;
		this.oldAmount = oldAmount;
	}

	@Override
	public void writeDynamic(IoBuffer buffer, Entity e) {
		boolean mine = item.droppedBy((Player) e);
		if (item.isPrivate() && !mine) {
			return; // nobody but the dropper sees private items (construct, remove or amount)
		}
		if (type == PUBLICIZE_TYPE && mine) {
			return; // dropper has had it all along
		}
		write(buffer);
	}

	@Override
	public void write(IoBuffer buffer) {
		switch (type) {
			case REMOVE_TYPE:
				ClearGroundItem.write(buffer, item);
				return;
			case UPDATE_AMOUNT_TYPE:
				UpdateGroundItemAmount.write(buffer, item, oldAmount);
				return;
			default:
				ConstructGroundItem.write(buffer, item);
		}
	}

	@Override
	public int data() {
		return 0;
	}

	@Override
	public int ordinal() {
		return 1;
	}
}