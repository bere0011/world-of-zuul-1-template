# 软件工程实践一 报告

> 本报告对应「软件工程实践一」的实训任务，记录对 world-of-zuul 样例工程的代码结构分析、设计改进与功能扩充。

## 一、样例工程代码结构分析

### 1.1 工程概述

`world-of-zuul` 是一款基于 Java 实现的**纯文本冒险游戏**。玩家在由若干房间组成的迷宫中，通过输入命令（如 `go`、`help`、`look`、`quit`）在预设地图上移动。工程采用**命令行交互**方式，整体规模较小，是学习面向对象设计与代码规范的基础样例。

工程为标准的 IntelliJ IDEA Java 工程，源码位于 `src/` 目录下，统一归属包 `cn.edu.whut.sept.zuul`。当前共包含 **6 个类**：

| 类名 | 职责简述 |
| --- | --- |
| `Main` | 程序入口，创建 `Game` 实例并启动游戏 |
| `Game` | 游戏主类，负责初始化房间（构建迷宫）、主控循环与命令分派 |
| `Parser` | 解析器，读取用户输入并解析为 `Command` 对象 |
| `CommandWords` | 维护所有合法命令词的列表，并提供校验与展示 |
| `Command` | 封装一条解析后的命令（命令词 + 第二词） |
| `Room` | 表示一个房间，持有房间描述与各方向出口（指向其它房间） |

### 1.2 各类详细说明

#### Main 类
程序入口。`main` 方法仅做两件事：实例化 `Game`，调用其 `play()` 方法启动游戏主循环。本身不包含任何游戏逻辑。

#### Game 类（核心）
游戏的主控类，承担的职责较多：
- **初始化**：构造方法中调用 `createRooms()` 构建迷宫（创建房间并设置出口），并创建 `Parser` 解析器。
- **主循环**：`play()` 方法打印欢迎信息后，循环读取命令并调用 `processCommand()` 处理，直到收到退出指令。
- **命令分派**：`processCommand()` 通过一长串 `if-else` 判断命令词，分别调用 `printHelp()`、`goRoom()`、`lookRoom()`、`quit()` 等方法。
- **状态维护**：以字段 `currentRoom` 记录玩家当前所在房间。

#### Parser 类
负责与用户交互。内部持有一个 `CommandWords` 实例用于校验命令词、一个 `Scanner` 用于读取控制台输入。`getCommand()` 读取一行输入，拆分为前两个单词，若第一个单词是合法命令则构造对应的 `Command`，否则构造命令词为 `null` 的未知命令。

#### CommandWords 类
以字符串数组 `validCommands` 集中维护所有合法命令词（当前为 `go`、`quit`、`help`、`look`）。提供 `isCommand()` 校验、`showAll()` 打印全部命令。

#### Command 类
一条命令的数据载体，仅包含两个字段 `commandWord` 与 `secondWord`，以及相应的访问器和判断方法（`isUnknown()`、`hasSecondWord()`），不包含行为逻辑。

#### Room 类
表示迷宫中的一个房间。字段 `description` 为房间描述，字段 `exits` 是一个 `HashMap<String, Room>`，保存「方向 → 邻接房间」的映射。提供设置出口、获取短/长描述、获取某方向出口等方法。房间之间通过 `exits` 互相引用，形成迷宫图。

### 1.3 类之间的关系

- `Main` → `Game`：`Main` 创建并调用 `Game`（依赖关系）。
- `Game` → `Parser`：`Game` 持有一个 `Parser` 实例（组合/关联）。
- `Game` → `Room`：`Game` 创建所有房间并持有当前房间 `currentRoom`（关联）。
- `Game` → `Command`：`Game` 在 `processCommand` 等方法中使用 `Command`（依赖）。
- `Parser` → `CommandWords`：`Parser` 持有一个 `CommandWords` 实例（组合/关联）。
- `Parser` → `Command`：`Parser` 在 `getCommand()` 中创建并返回 `Command`（依赖）。
- `Room` → `Room`：`Room` 通过 `exits`（`HashMap<String, Room>`）引用其它 `Room`，形成房间的自关联（迷宫图）。

### 1.4 UML 类图

下方类图展示了样例工程的全部类、类的成员以及类之间的关系：

```mermaid
classDiagram
    class Main {
        +main(String[] args) void
    }

    class Game {
        -Parser parser
        -Room currentRoom
        +Game()
        +play() void
        -createRooms() void
        -printWelcome() void
        -processCommand(Command command) boolean
        -printHelp() void
        -goRoom(Command command) void
        -lookRoom() void
        -quit(Command command) boolean
    }

    class Parser {
        -CommandWords commands
        -Scanner reader
        +Parser()
        +getCommand() Command
        +showCommands() void
    }

    class CommandWords {
        -String[] validCommands
        +CommandWords()
        +isCommand(String aString) boolean
        +showAll() void
    }

    class Command {
        -String commandWord
        -String secondWord
        +Command(String firstWord, String secondWord)
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }

    class Room {
        -String description
        -HashMap exits
        +Room(String description)
        +setExit(String direction, Room neighbor) void
        +getShortDescription() String
        +getLongDescription() String
        -getExitString() String
        +getExit(String direction) Room
    }

    Main --> Game : 创建 / 启动
    Game --> Parser : 持有
    Game --> Room : 持有当前房间 / 创建房间
    Game ..> Command : 使用
    Parser --> CommandWords : 持有
    Parser ..> Command : 创建
    Room "1" --> "*" Room : 出口邻接房间
```

> 说明：实线箭头表示关联/组合关系（持有或创建），虚线箭头表示依赖关系（使用）。`Room` 与自身的连线表示通过 `exits` 字典形成的房间间自关联。

---

## 二、设计改进：命令分派的重构

### 2.1 原设计的问题

原来的 `Game.processCommand()` 方法用一长串 `if-else` 来判断命令词并分派到不同的处理方法：

```java
if (commandWord.equals("help")) {
    printHelp();
}
else if (commandWord.equals("go")) {
    goRoom(command);
}
else if (commandWord.equals("quit")) {
    wantToQuit = quit(command);
}
```

这种写法的问题是：**每加一个新命令，就得在这串 `if-else` 里再加一个分支**。命令一多，这个方法会越来越臃肿，而且所有命令的逻辑都堆在 `Game` 类里，`Game` 的职责越来越重，不符合面向对象“单一职责”和“开闭原则”（对扩展开放、对修改关闭）。

### 2.2 改进思路：命令模式

引入**命令模式（Command Pattern）**，把每条命令的处理逻辑单独封装成一个类，让 `Game` 只负责“找到对应命令并执行”，不再关心每条命令具体做什么。

具体做法：

1. 新建一个命令接口 `CommandAction`，里面只有一个方法 `boolean execute(Command command)`，返回值表示是否要结束游戏。
2. 为每条命令建一个实现类：`HelpCommand`、`GoCommand`、`QuitCommand`，把原来 `printHelp()`、`goRoom()`、`quit()` 的逻辑分别搬进去。
3. 在 `Game` 里用一个 `Map<String, CommandAction>` 保存“命令词 → 命令对象”的映射，在构造时注册所有命令。
4. `processCommand()` 改成：根据命令词从 Map 里取出命令对象，调用它的 `execute()`。

重构后的 `processCommand()`：

```java
private boolean processCommand(Command command)
{
    if(command.isUnknown()) {
        System.out.println("I don't know what you mean...");
        return false;
    }

    CommandAction action = commands.get(command.getCommandWord());
    if(action == null) {
        System.out.println("I don't know what you mean...");
        return false;
    }

    return action.execute(command);
}
```

### 2.3 改进效果

- `processCommand()` 不再随命令增多而膨胀，加新命令时**不用改这个方法**。
- 每条命令的逻辑独立在自己的类里，`Game` 不再堆砌各种命令的具体实现，职责更清晰。
- 以后新增命令只需两步：新建一个实现 `CommandAction` 的类，在 `Game.initCommands()` 里 `put` 一行（同时把命令词加到 `CommandWords.validCommands` 里供解析器识别）。

> 说明：目前命令词还需要同时在 `CommandWords.validCommands` 里登记，因为解析器 `Parser` 要靠它判断输入是否为合法命令。这是一处可以继续优化的点——后续可以让命令列表和命令对象的注册统一由一个地方维护，进一步减少重复。

### 2.4 验证

重构后对游戏进行了冒烟测试，输入 `go east`、`help`、`quit`，行为与重构前完全一致：能正常移动、打印帮助、退出游戏，说明重构没有破坏原有功能。

## 三、功能扩充（待补充）

> 此部分将在后续阶段完成。

## 四、单元测试（待补充）

> 此部分将在后续阶段完成。
