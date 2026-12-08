/**
 * 维护游戏中所有合法命令词的类。
 * Parser 在解析用户输入时，会用它来判断某个单词是不是合法的命令。
 * 以后要新增命令，只要往 validCommands 数组里加一个词即可。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;

public class CommandWords
{
    private static final String[] validCommands = {
            "go", "quit", "help", "look", "back", "take", "drop", "items", "eat"
    };

    /**
     * 构造方法，目前没有需要初始化的内容。
     */
    public CommandWords()
    {
        // nothing to do at the moment...
    }

    /**
     * 判断给定的字符串是不是一个合法命令词。
     * @param aString 待判断的字符串
     * @return 如果是合法命令词返回 true，否则返回 false
     */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    /**
     * 在控制台打印出所有合法的命令词。
     */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
