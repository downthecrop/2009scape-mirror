package content.region.desert.quest.thetouristrap;

import content.data.Quests;
import core.game.dialogue.DialoguePlugin;
import core.game.dialogue.FacialExpression;
import core.game.node.entity.npc.NPC;
import core.game.node.entity.player.Player;
import core.game.node.entity.player.link.quest.Quest;
import core.game.node.item.Item;
import core.game.system.task.Pulse;
import core.game.world.GameWorld;
import core.game.world.map.Location;
import core.tools.RandomFunction;

/**
 * The dialogue for the male slave at the desert camp.
 * @author 'Vexia
 * @version 1.0
 */
public final class MaleSlaveDialogue extends DialoguePlugin {

	/**
	 * The quest instance.
	 */
	private Quest quest;

	/**
	 * Constructs a new {@code MaleSlaveDialogue} {@code Object}.
	 */
	public MaleSlaveDialogue() {
		/**
		 * empty.
		 */
	}

	/**
	 * Constructs a new {@code MaleSlaveDialogue} {@code Object}.
	 * @param player the player.
	 */
	public MaleSlaveDialogue(final Player player) {
		super(player);
	}

	@Override
	public DialoguePlugin newInstance(Player player) {
		return new MaleSlaveDialogue(player);
	}

	@Override
	public boolean open(Object... args) {
		npc = (NPC) args[0];
		quest = player.getQuestRepository().getQuest(Quests.THE_TOURIST_TRAP);
		switch (npc.getShownNPC(player).getId()) {
		case 825: // Slave male miner in slave robes
			switch (quest.getStage(player)) {
			case 20: // First meet dialog
				npc(FacialExpression.NEUTRAL,"You look like a new 'recruit'. How long have you been", "here?");
				break;
			case 30: // Caught before unlocking of chains
				npc(FacialExpression.HAPPY,"Hello again, do you want to try and unlock my chains?", "I'd really appreciate it!");
				break;
			default:
				npc(FacialExpression.SAD,"Oh bother, I was caught by the guards again... Listen, if",
				"you can get me some Desert Clothes, I'll trade you for my", "slave clothes again... Do you want to trade?");
				break;
			}
			break;
		case 826: // Freed Slave NPC ID
			switch (quest.getStage(player)) {
				default: // In all situations he should be able to give you slave robes during and after quest is completed.
					// This will switch the escaped slave npc spawn with slave npc spawn.
					if (!TouristTrap.hasSlaveClothes(player)) {
						TouristTrap.addConfig(player, (1));
					}
					else {
						npc(FacialExpression.HAPPY,"Yay! I'm finally free.");
						stage = 0;
					}
					break;
			}
			break;
		}
		return true;
	}

	@Override
	public boolean handle(int interfaceId, int buttonId) {
		switch (npc.getShownNPC(player).getId()) {
		case 825: // Slave male miner in slave robes
			switch (quest.getStage(player)) {
			case 20: // First meetup with the miner in slave robes
				first_meet_SlaveMaleMiner();
				break;
			case 30: // caught and jailed before chains unlocked
				switch (stage) {
				case 0:
					player(FacialExpression.NEUTRAL,"Yeah, okay, let's give it a go.");
					stage++;
					break;
				case 1:
					quest.setStage(player, 35);
					npc(FacialExpression.HAPPY,"Great! You did it! Do you want to trade clothes now?");
					stage = 0;
					break;
				}
				break;
			case 35: // Second meet up with the slave miner
				try_to_get_SlaveRobes();
				break;
			case 100: // this is for when the quest is complete to get a new pair of slave robes
				try_to_get_SlaveRobes();
				break;
			default:
				end();
				break;
			}
			break;
		case 826: // Freed Slave male miner in dessert robes
			switch (quest.getStage(player)) {
				default:
					end();
					break;
			}
			break;
		}
		return true;
	}

	private void change_Clothes (Player player) {
		short indx_SlaveClothes = 0;
		for(Item i : TouristTrap.DESERT_CLOTHES){
			if (player.getEquipment().containsItem(i)) {
				player.getEquipment().remove(i);
				player.getEquipment().add(TouristTrap.SLAVE_CLOTHES[indx_SlaveClothes],true, false);
			} else if (player.getInventory().containsItem(i)) {
				player.getInventory().remove(i);
				player.getInventory().add(TouristTrap.SLAVE_CLOTHES[indx_SlaveClothes]);
			}
			indx_SlaveClothes++;
		}
	}
	private void try_to_get_SlaveRobes(){
		switch (stage) {
			case 0:
				player(FacialExpression.NEUTRAL,"Yes, I'll trade.");
				stage++;
				break;
			case 1:
				if (!TouristTrap.hasDesertClothes(player)) {
					npc(FacialExpression.NEUTRAL,"I need desert boots, a desert robe and a desert", "shirt if you want these clothes off me.");
					end();
					break;
				}
				npc(FacialExpression.HAPPY,"Great! You have the Desert Clothes! <col=08088A>-- the slave starts", "<col=08088A>undressing right in front of you --</col> Okay, here's the", "clothes, I won't need them anymore.");
				stage = 3;
				break;
			case 3:
				interpreter.sendItemMessage(1845, "The slave gives you his dirty, flea infested robe.");
				change_Clothes(player);
				stage++;
				break;
			case 4:
				interpreter.sendItemMessage(1844, "The slave gives you his muddy, sweat soaked shirt.");
				stage++;
				break;
			case 5:
				interpreter.sendItemMessage(1846, "The slave gives you a smelly pair of decomposing boots.");
				stage++;
				break;
			case 6:
				npc(FacialExpression.NEUTRAL,"Right, I'm off! Good luck!");
				TouristTrap.addConfig(player, (1 << 4));
				player.getPacketDispatch().sendMessages("The slave takes your desert robe.", "The slave takes your desert shirt.", "The slave takes your desert boots.");
				stage++;
				break;
			case 7:
				player(FacialExpression.NEUTRAL,"Yeah, good luck to you too!");
				break;
		}
	}

	private void first_meet_SlaveMaleMiner(){
		switch (stage) {
			case 0:
				player(FacialExpression.ASKING,"I've just arrived.");
				stage++;
				break;
			case 1:
				npc(FacialExpression.HAPPY,"Yeah, it looks like it as well. It's a shame that I won't be", "around long enough to get to know you. I'm making a", "break for it today. I have a plan to get out of here! It's", "amazing in its sophistication.");
				stage++;
				break;
			case 2:
				player(FacialExpression.NEUTRAL,"Oh yes, that sounds interesting.");
				stage++;
				break;
			case 3:
				npc(FacialExpression.HAPPY,"Yes, it is actually. I have all the details figured out", "except for one.");
				stage++;
				break;
			case 4:
				player(FacialExpression.NEUTRAL,"What's that then?");
				stage++;
				break;
			case 5:
				npc(FacialExpression.NEUTRAL,"<col=08088A>-- The slave rattles the chains on his arms loudly. --", "</col>These bracelets, I can't seem to get them off. If I", "could get them off, I'd be able to climb my way out of", "here.");
				stage++;
				break;
			case 6:
				player(FacialExpression.NEUTRAL,"I can try to undo them for you.");
				stage++;
				break;
			case 7:
				npc(FacialExpression.ASKING,"Really, that would be great... <col=08088A>--The slave looks at you", "<col=08088A>strangely. --</col> Hang on a minute... I suppose you want", "something for doing this?");
				stage++;
				break;
			case 8:
				npc(FacialExpression.THINKING,"The last time I did a trade in this place, I nearly lost", "the shirt from my back!");
				stage++;
				break;
			case 9:
				player(FacialExpression.NEUTRAL,"It's funny you should say that actually.");
				stage++;
				break;
			case 10:
				npc(FacialExpression.NEUTRAL,"<col=08088A>-- the slave looks at you blankly. --");
				stage++;
				break;
			case 11:
				npc(FacialExpression.NEUTRAL,"Yeah, go on!");
				stage++;
				break;
			case 12:
				player(FacialExpression.ASKING,"If I can get the chains off, you have to give me", "something, okay?");
				stage++;
				break;
			case 13:
				npc(FacialExpression.ASKING,"Sure, what do you want?");
				stage++;
				break;
			case 14:
				player(FacialExpression.HAPPY,"I want your clothes!");
				stage++;
				break;
			case 15:
				npc(FacialExpression.AMAZED,"Blimey!");
				stage++;
				break;
			case 16:
				player(FacialExpression.ASKING,"I can dress like a slave and gain access to the mine", "area to scout it out.");
				stage++;
				break;
			case 17:
				npc(FacialExpression.NEUTRAL,"You're either incredibly brave or incredibly stupid. But", "what would I wear if you take my clothes? Get me", "some nice desert clothes and I'll think about it?");
				stage++;
				break;
			case 18:
				npc(FacialExpression.ASKING,"Do you still want to try and undo the locks for me?");
				stage++;
				break;
			case 19:
				player(FacialExpression.NEUTRAL,"Yeah, okay, let's give it a go.");
				stage++;
				break;
			case 20:
				npc(FacialExpression.NEUTRAL,"Great!");
				stage++;
				break;
			case 21:
				interpreter.sendDialogue("You use some nearby bits of wood and wire to try and pick the lock.");
				stage++;
				break;
			case 22:
				final int random = RandomFunction.random(3);
				if (random == 1) {
					interpreter.sendDialogue("You didn't manage to pick the lock this time would you like another", "go?");
					stage++;
				} else if (random == 2) {
					interpreter.sendDialogue("A nearby guard spots you!");
					stage = 24;
				} else {
					quest.setStage(player, 35);
					npc(FacialExpression.NEUTRAL,"Great! You did it! Do you want to trade clothes now?");
					stage = 0;
				}
				break;
			case 23:
				player(FacialExpression.NEUTRAL,"Yeah, I'll give it another go.");
				stage = 21;
				break;
			case 24:
				player.lock();
				interpreter.sendDialogues(getIds()[0], null, true, "Oh oh!");
				GameWorld.getPulser().submit(new Pulse(4, player) {
					int counter;

					@Override
					public boolean pulse() {
						switch (++counter) {
							case 1:
								interpreter.sendDialogues(4993, FacialExpression.ANGRY, true, "Oi, what are you two doing?");
								break;
							case 2:
								end();
								player.getPacketDispatch().sendMessage("Slave: Oh oh!");
								player.getPacketDispatch().sendMessage("Guard: Oi, what are you two doing?");
								player.getPacketDispatch().sendMessage("The guards search you!");
								break;
							case 3:
								player.getPacketDispatch().sendMessage("You are roughed up by the guards and manhandled into a cell.");
								break;
							case 4:
								player.unlock();
								quest.setStage(player, 30);
								player.getProperties().setTeleportLocation(Location.create(3285, 3034, 0));
								return true;
						}
						return false;
					}
				});
				stage++;
				break;
			case 25:
				interpreter.sendDialogues(4993, FacialExpression.ANGRY, true, "Oi, what are you two doing?");
				break;
		}
	}
	@Override
	public int[] getIds() {
		return new int[] { 825, 826, 4985 };
	}

}
