/**
 * eat 命令：吃掉魔法饼干，提升玩家的负重上限。
 * 用法：eat cookie。只有背包里有饼干时才有效。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;

public class EatCommand implements CommandAction
{
    private Game game;

    public EatCommand(Game game)
    {
        this.game = game;
    }

    public boolean execute(Command command)
    {
        if (!command.hasSecondWord() || !command.getSecondWord().equals("cookie")) {
            System.out.println("Eat what? Try 'eat cookie'.");
            return false;
        }

        Player player = game.getPlayer();
        if (player.eatCookie()) {
            System.out.println("You eat the magic cookie. Your carry capacity increases to "
                    + player.getMaxCarryWeight() + "kg!");
        }
        else {
            System.out.println("You don't have a cookie to eat.");
        }
        return false;
    }
}
