/**
 * 该类是“World-of-Zuul”应用程序的主类。
 * 《World of Zuul》是一款简单的文本冒险游戏。用户可以在一些房间组成的迷宫中探险。
 * 你们可以通过扩展该游戏的功能使它更有趣!.
 *
 * 如果想开始执行这个游戏，用户需要创建Game类的一个实例并调用“play”方法。
 *
 * Game类的实例将创建并初始化所有其他类:它创建所有房间，并将它们连接成迷宫；它创建解析器
 * 接收用户输入，并将用户输入转换成命令后开始运行游戏。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.Stack;

public class Game
{
    private Parser parser;
    // 玩家对象，持有当前房间、背包和负重信息
    private Player player;
    // 命令词 -> 命令执行对象 的映射，用来分派命令，替代原来一长串 if-else
    private Map<String, CommandAction> commands;
    // 记录玩家走过的房间历史，供 back 命令逐层回退
    private Stack<Room> roomHistory;

    /**
     * 创建游戏并初始化内部数据和解析器.
     */
    public Game()
    {
        Room startRoom = createRooms();
        parser = new Parser();
        initCommands();
        roomHistory = new Stack<>();
        player = new Player("Hero", startRoom);
    }

    /**
     * 注册游戏里所有可用的命令。
     * 以后要新增命令，只要新建一个实现了 CommandAction 的类，
     * 并在这里 put 一行就可以了，不用再去改 processCommand。
     * 注意：新命令的命令词也要加到 CommandWords.validCommands 里，
     * 否则解析器会把它当成未知命令。
     */
    private void initCommands()
    {
        commands = new HashMap<>();
        commands.put("help", new HelpCommand(this));
        commands.put("go", new GoCommand(this));
        commands.put("look", new LookCommand(this));
        commands.put("back", new BackCommand(this));
        commands.put("take", new TakeCommand(this));
        commands.put("drop", new DropCommand(this));
        commands.put("items", new ItemsCommand(this));
        commands.put("eat", new EatCommand(this));
        commands.put("quit", new QuitCommand());
    }

    /**
     * 创建所有房间对象并连接其出口用以构建迷宫.
     */
    private Room createRooms()
    {
        Room outside, theater, pub, lab, office;

        // create the rooms
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        // initialise room exits
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        // 在部分房间里放一些物品，用来演示 look 命令
        outside.addItem(new Item("map", "a campus map", 1));
        pub.addItem(new Item("beer", "a cold beer", 2));
        lab.addItem(new Item("notebook", "a notebook", 1));
        // 一台很重的电脑，超过默认负重上限，用来演示负重限制
        lab.addItem(new Item("computer", "a heavy computer", 12));

        // 把魔法饼干随机放到某个房间里
        Room[] allRooms = { outside, theater, pub, lab, office };
        int randomIndex = new Random().nextInt(allRooms.length);
        allRooms[randomIndex].addItem(new Item("cookie", "a magic cookie", 1));

        return outside;  // 游戏从 outside 开始
    }

    /**
     *  游戏主控循环，直到用户输入退出命令后结束整个程序.
     */
    public void play()
    {
        printWelcome();

        // Enter the main command loop.  Here we repeatedly read commands and
        // execute them until the game is over.

        boolean finished = false;
        while (! finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户输出欢迎信息.
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 执行用户输入的游戏指令.
     * 现在不再用一长串 if-else 判断命令词，而是从 commands 映射里
     * 取出对应的命令对象来执行，加新命令时这里不用改。
     * @param command 待处理的游戏指令，由解析器从用户输入内容生成.
     * @return 如果执行的是游戏结束指令，则返回true，否则返回false.
     */
    private boolean processCommand(Command command)
    {
        if(command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        CommandAction action = commands.get(command.getCommandWord());
        if(action == null) {
            // 命令词合法但没找到对应执行对象（理论上不会发生）
            System.out.println("I don't know what you mean...");
            return false;
        }

        return action.execute(command);
    }

    // ===== 以下方法仅供本包内的各个命令类调用，设为包级私有 =====

    /**
     * 获取玩家当前所在的房间.
     * @return 当前房间
     */
    Room getCurrentRoom()
    {
        return player.getCurrentRoom();
    }

    /**
     * 设置玩家当前所在的房间.
     * @param room 要设置的房间
     */
    void setCurrentRoom(Room room)
    {
        player.setCurrentRoom(room);
    }

    /**
     * 获取玩家对象，供各个命令类操作玩家的背包和负重.
     * @return 玩家对象
     */
    Player getPlayer()
    {
        return player;
    }

    /**
     * 把当前房间压入历史栈，供 back 命令回退时使用.
     * 只有真正成功移动房间时才调用（没门的移动不算）.
     */
    void recordRoomHistory()
    {
        roomHistory.push(player.getCurrentRoom());
    }

    /**
     * 是否还有可以回退的房间（即是否不在起点）.
     * @return 有历史返回 true
     */
    boolean hasRoomHistory()
    {
        return !roomHistory.isEmpty();
    }

    /**
     * 弹出并返回上一个待过的房间.
     * 调用前应先用 hasRoomHistory() 判断是否有历史.
     * @return 上一个房间
     */
    Room popRoomHistory()
    {
        return roomHistory.pop();
    }

    /**
     * 打印当前所有可用的命令词，供 help 命令调用.
     */
    void showCommands()
    {
        parser.showCommands();
    }
}
