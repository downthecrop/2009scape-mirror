package core.net.packet.out;

import core.game.node.entity.player.Player;
import core.game.world.map.Location;
import core.net.packet.IoBuffer;
import core.net.packet.OutgoingPacket;
import core.net.packet.PacketHeader;
import core.net.packet.context.SceneGraphContext;
import core.game.system.config.XteaParser;

/**
 * The update scene graph outgoing packet.
 * @author Emperor
 */
public final class UpdateSceneGraph implements OutgoingPacket<SceneGraphContext> {
	@Override
	public void send(SceneGraphContext context) {
		IoBuffer buffer = new IoBuffer(162, PacketHeader.SHORT);
		Player player = context.getPlayer();
		buffer.cypherOpcode(player.getSession().getIsaacPair().getOutput());
		Location loc = player.getLocation();
		Location anchor = context.getCenter();
		player.getPlayerFlags().setLastSceneGraph(anchor);
		buffer.putShortA(loc.getSceneX(anchor));
		for (int regionX = (anchor.getRegionX() - 6) / 8; regionX <= ((anchor.getRegionX() + 6) / 8); regionX++) {
			for (int regionY = (anchor.getRegionY() - 6) / 8; regionY <= ((anchor.getRegionY() + 6) / 8); regionY++) {
				int[] keys = XteaParser.Companion.getRegionXTEA(regionX << 8 | regionY);
				for (int i = 0; i < 4; i++) {
						buffer.putIntB(keys[i]);
				}
			}
		}

		buffer.putS(loc.getZ());
		buffer.putShort(anchor.getRegionX());
		buffer.putShortA(anchor.getRegionY());
		buffer.putShortA(loc.getSceneY(anchor));
		player.getDetails().getSession().write(buffer);
	}

}