/**
 * back 命令：回到上一个待过的房间。
 * 可以重复使用，逐层回退，一直退回到游戏起点；
 * 如果已经在起点（没有可回退的房间），会给出提示。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;

public class BackCommand implements CommandAction
{
    private Game game;

    public BackCommand(Game game)
    {
        this.game = game;
    }

    public boolean execute(Command command)
    {
        if (!game.hasRoomHistory()) {
            System.out.println("You are already at the start; there is no room to go back to.");
            return false;
        }

        Room previous = game.popRoomHistory();
        game.setCurrentRoom(previous);
        System.out.println(previous.getLongDescription());
        return false;
    }
}
