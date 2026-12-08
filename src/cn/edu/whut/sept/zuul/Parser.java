/**
 * 解析器类，负责读取玩家在控制台输入的内容，并把它解析成一条 Command。
 * 解析时只取输入的前两个单词：第一个作为命令词，第二个作为参数。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;

import java.util.Scanner;

public class Parser
{
    // 用来判断命令词是否合法
    private CommandWords commands;
    // 读取控制台输入
    private Scanner reader;

    /**
     * 构造解析器，初始化命令词集合和输入读取器。
     */
    public Parser()
    {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 从控制台读取一行输入，取前两个单词并返回一条 Command。
     * 如果第一个单词不是合法命令，则返回命令词为 null 的未知命令。
     * @return 解析得到的 Command 对象
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        System.out.print("> ");

        inputLine = reader.nextLine();

        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            return new Command(null, word2);
        }
    }

    /**
     * 打印当前所有可用的命令词，供 help 命令调用。
     */
    public void showCommands()
    {
        commands.showAll();
    }
}
