/**
 * look 命令：查看当前房间的信息以及房间里的所有物品。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;

public class LookCommand implements CommandAction
{
    private Game game;

    public LookCommand(Game game)
    {
        this.game = game;
    }

    public boolean execute(Command command)
    {
        Room room = game.getCurrentRoom();
        System.out.println(room.getLongDescription());
        System.out.println(room.getItemsDescription());
        return false;
    }
}
