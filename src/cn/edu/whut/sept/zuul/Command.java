/**
 * 表示一条用户输入并解析后的命令。
 * 一条命令由两部分组成：命令词（如 "go"）和第二词（如方向 "east"）。
 * 如果命令词为 null，说明这是一条无法识别的命令。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;

public class Command
{
    // 命令词，例如 "go"、"help"
    private String commandWord;
    // 命令的第二个单词，例如方向 "east"；可能为 null
    private String secondWord;

    /**
     * 构造一条命令。
     * @param firstWord  命令词
     * @param secondWord 命令的第二词
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 获取命令词。
     * @return 命令词
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 获取命令的第二词。
     * @return 第二词；如果没有则为 null
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断这条命令是否是未知命令（即命令词为空）。
     * @return 如果命令词为 null 则返回 true
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断这条命令是否带有第二词。
     * @return 如果有第二词则返回 true
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}
