/**
 * take 命令：从当前房间捡起一件物品放进背包。
 * 用法：take <物品名>，例如 "take map"。
 * 如果房间里没有该物品，或者拿了会超过负重上限，会给出提示。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;

public class TakeCommand implements CommandAction
{
    private Game game;

    public TakeCommand(Game game)
    {
        this.game = game;
    }

    public boolean execute(Command command)
    {
        if (!command.hasSecondWord()) {
            System.out.println("Take what?");
            return false;
        }

        String name = command.getSecondWord();
        Room room = game.getCurrentRoom();

        // 先在房间里找找有没有这件物品
        Item target = null;
        for (Item item : room.getItems()) {
            if (item.getName().equals(name)) {
                target = item;
                break;
            }
        }

        if (target == null) {
            System.out.println("There is no such item here.");
            return false;
        }

        Player player = game.getPlayer();
        if (!player.canTake(target)) {
            System.out.println("It's too heavy! You can carry " + player.getFreeWeight() + "kg more.");
            return false;
        }

        room.removeItem(name);
        player.take(target);
        System.out.println("You picked up " + target.toString() + ".");
        return false;
    }
}
