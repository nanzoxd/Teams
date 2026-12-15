package teams.cost;

import lombok.Getter;
import org.bukkit.entity.Player;

@Getter
public class CommandCost {

	private final double cost;
	private final String command;

	/**
	 * Used within Cost manager to track a new commands Cost
	 *
	 * @param command the reference for the command
	 * @param cost    how long of a Cost that command has (in seconds)
	 */
	public CommandCost(String command, double cost) {
		this.command = command;
		this.cost = cost;
	}

	/**
	 * Run when a player runs the command to subtract the cost of the command
	 *
	 * @param player the player to add a Cost for
	 * @return If the player can run the command (if the transaction is a success or
	 * failure)
	 */
	public boolean runCommand(Player player) {
		return true;
	}

	/**
	 * @param player the player to check for
	 * @return always true, there is no economy
	 */
	public boolean hasBalance(Player player) {
		return true;
	}

}
