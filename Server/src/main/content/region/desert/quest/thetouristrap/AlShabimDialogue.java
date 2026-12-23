package content.region.desert.quest.thetouristrap;

import content.data.Quests;
import core.game.dialogue.DialoguePlugin;
import core.game.dialogue.FacialExpression;
import core.game.node.entity.npc.NPC;
import core.game.node.entity.player.Player;
import core.game.node.entity.player.link.quest.Quest;
import core.game.node.item.Item;

/**
 * The dialogue used for the al shabim npc.
 * @author 'Vexia
 * @version 1.0
 */
public final class AlShabimDialogue extends DialoguePlugin {

	/**
	 * The bronze darts item.
	 */
	private static final Item BRONZE_DARTS = new Item(806, 6);

	/**
	 * The quest instance.
	 */
	private Quest quest;

	/**
	 * Constructs a new {@code AlShabimDialogue} {@code Object}.
	 */
	public AlShabimDialogue() {
		/**
		 * empty.
		 */
	}

	/**
	 * Constructs a new {@code AlShabimDialogue} {@code Object}.
	 * @param player the player.
	 */
	public AlShabimDialogue(final Player player) {
		super(player);
	}

	@Override
	public DialoguePlugin newInstance(Player player) {
		return new AlShabimDialogue(player);
	}

	@Override
	public boolean open(Object... args) {
		npc = (NPC) args[0];
		quest = player.getQuestRepository().getQuest(Quests.THE_TOURIST_TRAP);
		switch (quest.getStage(player)) {
		default:
			npc(FacialExpression.NEUTRAL,"Hello Effendi!");
			break;
		}
		return true;
	}

	@Override
	public boolean handle(int interfaceId, int buttonId) {
		switch (quest.getStage(player)) {
		case 40: // First meet with Al Shabim for bedabin key
			switch (stage) {
			case 0:
				npc(FacialExpression.NEUTRAL,"I am Al Shabim, greetings on behalf of the Bedabin", "nomads. Now... what can I do for you?");
				stage++;
				break;
			case 1:
				player(FacialExpression.NEUTRAL,"I am looking for a pineapple.");
				stage++;
				break;
			case 2:
				npc(FacialExpression.HALF_ASKING,"Oh yes, well that is interesting. Our sweet pineapples", "are renowned throughout the whole of Kharid! and I'll", "give you one if you do me a favour?");
				stage++;
				break;
			case 3:
				player(FacialExpression.SUSPICIOUS,"Oh yes?");
				stage++;
				break;
			case 4:
				npc(FacialExpression.NEUTRAL,"Captain Siad at the mining camp is holding some secret", "information. It is very important to us and we would", "like you to get it for us. It gives details of an", "interesting, yet ancient weapon.");
				stage++;
				break;
			case 5:
				npc(FacialExpression.NEUTRAL,"We would gladly share this information with you. All", "you have to do is gain access to his private room", "upstairs. We have a key for the chest that contains this", "information. Are you interested in our deal?");
				stage++;
				break;
			case 6:
				player(FacialExpression.SUSPICIOUS,"Yes, I'm interested.");
				stage++;
				break;
			case 7:
				npc(FacialExpression.HAPPY,"That's great Effendi!");
				stage++;
				break;
			case 8:
				npc(FacialExpression.NEUTRAL,"Here is a copy of the key that should give you access", "to the chest.");
				stage++;
				break;
			case 9:
				quest.setStage(player, 41);
				player.getInventory().add(TouristTrap.BEDABIN_KEY, player);
				interpreter.sendItemMessage(TouristTrap.BEDABIN_KEY, "Al Shabim gives you a key.");
				end();
				break;
			}
			break;
		case 41: // needed 41-42-43
		case 42: // needed 41-42-43
		case 43: // Player has gotten the plans from the chest
			switch (stage) {
			case 0:
				if (player.getInventory().containsItem(TouristTrap.TECHNICAL_PLANS)) {
					npc(FacialExpression.NEUTRAL,"Aha! I see you have the plans. This is great! However,", "these plans do indeed look very technical. My people", "have further need of your skills.");
					stage = 20;
				} else {
					if (!player.hasItem(TouristTrap.BEDABIN_KEY)) {
						player(FacialExpression.SAD,"I seemed to have lost the key...");
						stage++;
					} else {
						npc(FacialExpression.NEUTRAL,"Have you found the plans yet?");
						stage = 3;
					}
				}
				break;
			case 1:
				npc(FacialExpression.NEUTRAL,"Ahh Effendi, it's a good thing I have a spare!");
				stage++;
				break;
			case 2:
				player.getInventory().add(TouristTrap.BEDABIN_KEY, player);
				interpreter.sendItemMessage(TouristTrap.BEDABIN_KEY, "Al Shabim gives you a key.");
				stage = 6;
				break;
			case 3:
				player(FacialExpression.NEUTRAL,"No, sorry. I'm still looking for them.");
				stage++;
				break;
			case 4:
				npc(FacialExpression.NEUTRAL,"Okay, Effendi!");
				stage++;
				break;
			case 5:
				npc(FacialExpression.HAPPY,"Bring us back the plans inside the chest, they should be", "sealed. All haste to you Effendi!");
				stage = 6; // to end
				break;
			case 6:
				end();
				break;
			case 20:
				npc(FacialExpression.NEUTRAL,"If you can help us to manufacture this item, we will", "share its secret with you. Does this deal interest you", "effendi?");
				stage++;
				break;
			case 21:
				player(FacialExpression.NEUTRAL,"Yes, I'm very interested.");
				stage++;
				break;
			case 22:
				npc(FacialExpression.NEUTRAL,"Okay Effendi, you need to follow the plans. You will",
				"need some special tools for this...  There is an anvil in",
				"the other tent. You have my permission to use it, but", "show the plans to the guard.");
				stage++;
				break;
			case 23:
				quest.setStage(player, 44);
				end();
				break;
			}
			break;
			case 45: // made dart tip. needs 45-46
			case 46: // made whole dart
			switch (stage) {
				case 0:
					if (player.getInventory().containsItem(TouristTrap.PROTOTYPE_DART)) {
						npc(FacialExpression.NEUTRAL,"Wonderful, I see you have made the new weapon!");
						stage = 20;
					} else {
						if (!player.hasItem(TouristTrap.BEDABIN_KEY)) {
							player("I seemed to have lost the key...");
							stage++;
						} else {
							npc("Have you figured out the plans yet?");
							stage = 3;
						}
					}
					break;
				case 1:
					npc("Ahh Effendi, it's a good thing I have a spare!");
					stage++;
					break;
				case 2:
					player.getInventory().add(TouristTrap.BEDABIN_KEY, player);
					interpreter.sendItemMessage(TouristTrap.BEDABIN_KEY, "Al Shabim gives you a key.");
					stage = 4;
					break;
				case 3:
					player("No, not yet.");
					stage = 4;
					break;
				case 4:
					end();
					break;
				case 20:
					interpreter.sendItemMessage(TouristTrap.PROTOTYPE_DART, "You show Al Shabim the prototype dart.");
					stage++;
					break;
				case 21:
					npc("This is truly fantastic Effendi!");
					stage++;
					break;
				case 22:
					if (player.getInventory().containsItem(TouristTrap.TECHNICAL_PLANS)) {
						npc(FacialExpression.NEUTRAL,"We will take the technical plans for the weapon as well.");
						stage++;
					} else {
						npc(FacialExpression.NEUTRAL,"We are forever grateful for this gift. My advisor have", "discovered some secrets which we will share with you.");
						stage = 25;
					}
					break;
				case 23:
					player.getInventory().remove(TouristTrap.TECHNICAL_PLANS);
					interpreter.sendItemMessage(TouristTrap.TECHNICAL_PLANS, "You hand over the technical plans for the weapon.");
					stage++;
					break;
				case 24:
					npc(FacialExpression.NEUTRAL,"We are forever grateful for this gift. My advisor have", "discovered some secrets which we will share with you.");
					stage++;
					break;
				case 25:
					interpreter.sendDialogue("Al Shabim's advisors show you some advanced techniques for making", "the new weapon.");
					stage++;
					break;
				case 26:
					npc(FacialExpression.HAPPY,"Please accept this selection of six bronze throwing darts", "as a token of our appreciation.");
					stage++;
					break;
				case 27:
					quest.setStage(player, 47);
					player.getInventory().remove(TouristTrap.PROTOTYPE_DART);
					player.getInventory().add(BRONZE_DARTS, player);
					interpreter.sendItemMessage(806, "You receive six bronze throwing darts from Al Shabim.");
					stage = player.getInventory().containsItem(TouristTrap.BEDABIN_KEY) ? 28 : 29;
					break;
				case 28:
					player.getInventory().remove(TouristTrap.BEDABIN_KEY);
					npc(FacialExpression.NEUTRAL,"I'll take that key off your hands as well effendi! Many", "thanks.");
					stage++;
					break;
				case 29:
					interpreter.sendItemMessage(806, "<col=08088A>*** Dart Construction ***", "Congratulations! You can now construct darts.");
					stage++;
					break;
				case 30:
					npc(FacialExpression.NEUTRAL,"Oh, and here is your pineapple!");
					stage++;
					break;
				case 31:
					player.getInventory().add(TouristTrap.TENTI_PINEAPPLE);
					interpreter.sendItemMessage(TouristTrap.TENTI_PINEAPPLE, "You receive a tasty looking pineapple from Al Shabim.");
					stage = 4; // to end dialog
					break;
			}
			break;
		case 47: // gotten the pineapple
		case 50:
		case 51:
		case 52:
		case 53:
		case 54:
		case 60:
		case 70:
		case 80:
		case 90:
			switch (stage) {
				case 0:
					npc(FacialExpression.HAPPY,"Many thanks with helping previously Effendi!");
					if (!player.hasItem(TouristTrap.TENTI_PINEAPPLE)) {
						stage++;
					} else {
						stage = 5;
					}
					break;
				case 1:
					player(FacialExpression.NEUTRAL,"I am looking for a pineapple.");
					stage++;
					break;
				case 2:
					npc(FacialExpression.NEUTRAL,"Here is another pineapple, try not to lose this one.");
					stage++;
					break;
				case 3:
					interpreter.sendItemMessage(TouristTrap.TENTI_PINEAPPLE, "Al Shabim gives you another pineapple.");
					player.getInventory().add(TouristTrap.TENTI_PINEAPPLE, player);
					stage++;
					break;
				case 4:
					end();
					break;
				case 5 :
					player(FacialExpression.NEUTRAL,"Goodbye!");
					stage++;
					break;
				case 6 :
					npc(FacialExpression.NEUTRAL,"Very well, good day Effendi!");
					stage = 4; // end dialog
					break;
			}
			break;
		default:
			switch (stage) {
			case 0:
				player(FacialExpression.NEUTRAL,"Hi");
				stage++;
				break;
			case 1:
				end();
				break;
			}
			break;
		}
		return true;
	}

	@Override
	public int[] getIds() {
		return new int[] { 832 };
	}

}
