/**
 * items 命令：查看玩家背包里的物品，以及当前的负重情况。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;

import java.util.List;

public class ItemsCommand implements CommandAction
{
    private Game game;

    public ItemsCommand(Game game)
    {
        this.game = game;
    }

    public boolean execute(Command command)
    {
        Player player = game.getPlayer();
        List<Item> inventory = player.getInventory();

        if (inventory.isEmpty()) {
            System.out.println("You are not carrying anything.");
        }
        else {
            System.out.println("You are carrying:");
            for (Item item : inventory) {
                System.out.println("  " + item.toString());
            }
        }
        System.out.println("Carrying " + player.getCarriedWeight()
                + "/" + player.getMaxCarryWeight() + "kg.");
        return false;
    }
}
