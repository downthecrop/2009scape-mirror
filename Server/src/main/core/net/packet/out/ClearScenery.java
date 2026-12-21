package core.net.packet.out;

import core.game.node.entity.player.Player;
import core.game.node.scenery.Scenery;
import core.net.packet.IoBuffer;
import core.net.packet.OutgoingPacket;
import core.net.packet.context.BuildSceneryContext;

/**
 * The clear scenery outgoing packet.
 * @author Emperor
 */
public final class ClearScenery implements OutgoingPacket<BuildSceneryContext> {

	/**
	 * Writes the packet.
	 * @param buffer The buffer.
	 * @param type The type.
	 * @param rotation The rotation.
	 * @param chunkOffsetX The x position on the chunk.
	 * @param chunkOffsetY The y position on the chunk.
	 */
	public static IoBuffer write(IoBuffer buffer, int type, int rotation, int chunkOffsetX, int chunkOffsetY) {
		buffer.put(195) // Opcode
				.putC((type << 2) + (rotation & 3)).put((chunkOffsetX << 4) | (chunkOffsetY & 0x7));
		return buffer;
	}

	@Override
	public void send(BuildSceneryContext context) {
		Player player = context.getPlayer();
		Scenery o = context.getScenery();
		IoBuffer buffer1 = UpdateAreaPosition.getBuffer(player, o.getLocation().getChunkBase());
		IoBuffer buffer = write(buffer1, o.getType(), o.getRotation().ordinal(), o.getLocation().getChunkOffsetX(), o.getLocation().getChunkOffsetY());
		buffer.cypherOpcode(context.getPlayer().getSession().getIsaacPair().getOutput());player.getSession().write(buffer);

	}
}