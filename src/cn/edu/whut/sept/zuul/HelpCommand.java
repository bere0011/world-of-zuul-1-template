/**
 * help 命令：打印一段帮助文字，并列出当前所有可用的命令。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;

public class HelpCommand implements CommandAction
{
    private Game game;

    public HelpCommand(Game game)
    {
        this.game = game;
    }

    public boolean execute(Command command)
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        game.showCommands();
        return false;
    }
}
