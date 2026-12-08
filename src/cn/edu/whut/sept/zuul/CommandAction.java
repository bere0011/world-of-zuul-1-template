/**
 * 命令执行接口（命令模式）。
 * 每一种具体命令都实现这个接口，把该命令要做的事情封装在 execute 方法里。
 * 这样 Game 在处理命令时就不用写一长串 if-else 来判断该调用哪个方法了，
 * 而是直接根据命令词找到对应的命令对象执行即可。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;

public interface CommandAction
{
    /**
     * 执行这条命令。
     * @param command 解析后的命令对象，里面有命令词和第二词
     * @return 如果这条命令要求结束游戏就返回 true，否则返回 false
     */
    boolean execute(Command command);
}
