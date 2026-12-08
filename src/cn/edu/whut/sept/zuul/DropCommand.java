/**
 * drop 命令：把背包里的一件物品丢到当前房间。
 * 用法：drop <物品名>，例如 "drop map"。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;

public class DropCommand implements CommandAction
{
    private Game game;

    public DropCommand(Game game)
    {
        this.game = game;
    }

    public boolean execute(Command command)
    {
        if (!command.hasSecondWord()) {
            System.out.println("Drop what?");
            return false;
        }

        String name = command.getSecondWord();
        Player player = game.getPlayer();
        Item item = player.drop(name);

        if (item == null) {
            System.out.println("You don't have that item.");
            return false;
        }

        game.getCurrentRoom().addItem(item);
        System.out.println("You dropped " + item.toString() + ".");
        return false;
    }
}
