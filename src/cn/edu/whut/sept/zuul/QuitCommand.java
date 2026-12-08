/**
 * quit 命令：退出游戏。
 * 如果用户在 quit 后面还跟了别的词（比如 "quit now"），则不退出并提示。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;

public class QuitCommand implements CommandAction
{
    public boolean execute(Command command)
    {
        if (command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        else {
            return true;  // 信号：游戏要结束了
        }
    }
}
