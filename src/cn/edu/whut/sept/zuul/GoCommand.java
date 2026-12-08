/**
 * go 命令：让玩家往指定方向移动到相邻的房间。
 * 如果没写方向，或者该方向没有出口，会给出相应提示。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;

public class GoCommand implements CommandAction
{
    private Game game;

    public GoCommand(Game game)
    {
        this.game = game;
    }

    public boolean execute(Command command)
    {
        if (!command.hasSecondWord()) {
            // 没有第二词就不知道要往哪走
            System.out.println("Go where?");
            return false;
        }

        String direction = command.getSecondWord();

        // 试着从当前房间往指定方向走
        Room nextRoom = game.getCurrentRoom().getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        }
        else {
            // 移动成功，先把当前房间记到历史里，之后才能用 back 退回来
            game.recordRoomHistory();
            game.setCurrentRoom(nextRoom);
            System.out.println(nextRoom.getLongDescription());
        }
        return false;
    }
}
