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

## 三、功能扩充

在原来“只能在房间之间移动”的基础上，又扩充了三项功能：物品系统、可多层回退的 `back` 命令、以及带背包和负重的玩家系统。所有新命令都复用了第二章重构好的命令模式（实现 `CommandAction` 接口，再在 `Game.initCommands()` 里注册），所以没有再往 `processCommand()` 里加 `if-else`。

### 3.1 物品系统 + look 命令

- **新增类 `Item`**：每个物品有名称（用于命令匹配，如 `map`）、描述（如 `a campus map`）和重量。
- **修改类 `Room`**：增加一个 `List<Item>` 字段存放房间里的物品，并提供 `addItem`、`removeItem`、`getItems`、`getItemsDescription` 等方法。
- **新增命令 `look`（`LookCommand`）**：查看当前房间的描述、出口，以及房间里的所有物品。

在 `createRooms()` 里给几个房间放了示例物品：outside 有地图，pub 有啤酒，lab 有笔记本和一台很重的电脑。

**验证**：输入 `look` 能正确列出房间内物品；移动到别的房间再 `look`，显示的物品随之变化。

### 3.2 back 命令（多层回退）

**思路**：在 `Game` 里维护一个 `Stack<Room>` 房间历史栈。玩家每次用 `go` 成功移动时，把移动前的房间压入栈；执行 `back` 时从栈里弹出上一个房间并回去。这样可以重复 `back`，一直退回到起点；栈空时（已在起点）给出提示，不再回退。

- 只有成功移动才记录历史（撞墙的 `There is no door!` 不计入）。
- `back` 本身不往历史里压栈，避免来回 `go`/`back` 把栈搞乱。

**验证**：`go east` → `back` 回到 outside → 再 `back` 提示“已在起点”；走远路（outside→lab→office）后连续 `back` 能逐层退回 outside。

### 3.3 玩家系统：Player 类 + 背包 + 负重 + 魔法饼干

- **新增类 `Player`**：保存玩家姓名、当前所在房间、背包（`List<Item>`）和负重上限（默认 10kg）。提供拿取判断 `canTake`、已携带重量 `getCarriedWeight`、剩余负重 `getFreeWeight` 等方法。
- `Game` 原来直接持有 `currentRoom`，现在改为持有一个 `player` 对象，`getCurrentRoom()` / `setCurrentRoom()` 都委托给 `player`，这样 `GoCommand`、`LookCommand`、`BackCommand` 不用改。

**新增命令**：

| 命令 | 作用 |
| --- | --- |
| `take <物品>` | 从当前房间捡起物品。拿之前检查是否超过负重上限，超重则拒绝并提示还能拿多少 |
| `drop <物品>` | 把背包里的物品丢到当前房间 |
| `items` | 查看背包内容和当前负重，例如 `Carrying 12/15kg.` |
| `eat cookie` | 吃掉魔法饼干，负重上限 +5kg |

**魔法饼干**：游戏开始时用 `Random` 把一块魔法饼干随机放到某个房间里。玩家要先找到它（`look` 查看、`take cookie` 捡起），再 `eat cookie` 才能提升负重。

![查看房间物品并捡起魔法饼干](images/截图1_查看房间与魔法饼干.png)

为了演示负重限制，lab 里放了一台 12kg 的电脑，超过默认 10kg 上限——没吃饼干时 `take computer` 会被拒绝；找到并吃掉饼干后（上限变成 15kg）就能拿起。

![实验室里的笔记本和 12kg 的电脑](images/截图2_实验室里的重型电脑.png)

**验证**：完整跑通了“遍历房间找到饼干 → 吃掉 → 负重上限 10→15 → 拿起 12kg 电脑 → `items` 显示 12/15kg”的流程；也验证了未吃饼干时拿电脑会被正确拒绝。

![吃饼干前后负重对比](images/截图3_吃饼干前后负重对比.png)

### 3.4 扩充后的类与命令一览

- 新增类：`Item`、`Player`、`LookCommand`、`BackCommand`、`TakeCommand`、`DropCommand`、`ItemsCommand`、`EatCommand`（加上第二章的 `CommandAction` 接口及 `HelpCommand`/`GoCommand`/`QuitCommand`）。
- 当前可用命令：`go`、`look`、`back`、`take`、`drop`、`items`、`eat`、`help`、`quit`。

## 四、单元测试

针对前面改进和扩充的功能，我为项目搭建了单元测试，覆盖核心逻辑类，确保改动没有破坏原有功能、新功能行为正确。

### 4.1 测试框架与项目结构

- 选用 **JUnit 4** 作为单元测试框架（`4.13.2`，兼容当前的 Java 8）。
- 用 **Maven** 管理依赖和运行测试（在项目根目录新增了 `pom.xml`）。为了不搬移已有源码，`pom.xml` 里把源码目录指向现有的 `src/`，测试源码放在新建的 `test/` 目录，包结构与源码一一对应（`test/cn/edu/whut/sept/zuul/`）。
- 考虑到国内访问 Maven Central 可能较慢，在 `pom.xml` 里加了阿里云仓库作为兜底，保证依赖能正常下载。

### 4.2 如何运行测试

在项目根目录下执行：

```bash
mvn test
```

或者直接双击根目录下的 `run-tests.cmd`一键运行。测试结果会在控制台输出，例如：

```
Tests run: 25, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### 4.3 测试覆盖内容

共编写了 7 个测试类、25 个测试用例，覆盖以下类和功能点：

| 测试类 | 被测类 | 覆盖内容 |
| --- | --- | --- |
| `ItemTest` | `Item` | 名称/描述/重量的读取，`toString()` 格式 |
| `RoomTest` | `Room` | 出口的设置与获取、长短描述、物品的添加/移除/展示、空房间提示 |
| `CommandTest` | `Command` | 已知命令、缺第二词、未知命令三种情况的判断 |
| `CommandWordsTest` | `CommandWords` | 所有合法命令能被识别，非法/空/`null` 命令被拒绝 |
| `PlayerTest` | `Player` | 初始状态、拾取与丢弃、负重上限拦截、负重累计、吃饼干提升上限并解锁超重物品 |
| `GameTest` | `Game` | 初始房间为 outside、`go east` 移动到 theater、撞墙不移动且不记录历史、无历史时 `back` 不动 |
| `ParserTest` | `Parser` | 通过重定向标准输入，验证合法命令、未知命令、缺第二词的解析结果 |

这些测试重点覆盖了**容易出错的逻辑分支**：比如负重刚好等于上限、超重被拒、吃饼干前后能否拿起重物品、无效移动不污染回退历史等。

### 4.4 测试结果

本地执行 `mvn test`，全部 25 个用例通过：

```
Tests run: 25, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### 4.5 遇到的问题与解决

项目路径中包含中文（`软件工程实践`），首次运行时 `maven-compiler-plugin` 在写入增量编译的状态文件（`target/maven-status/.../inputFiles.lst`）时失败。解决办法是在 `pom.xml` 的编译插件配置里关闭增量编译（`<useIncrementalCompilation>false</useIncrementalCompilation>`），项目规模小，全量编译几乎不影响速度，但避开了这个路径编码问题，之后 `mvn test` 可稳定运行。

## 五、总结

### 5.1 完成情况

这次实训的几项任务都做完了，简单过一遍：

- 样例工程分析：第一章写了每个类负责什么、类之间是什么关系，画了 Mermaid 类图。
- 代码标注：src 下所有类都按 Javadoc 格式补了注释，另外加了 package-info.java 说明包。
- 设计改进：第二章，把 Game.processCommand() 里的一串 if-else 改成了命令模式。
- 功能扩充：做了三项，物品系统加 look 命令、可以逐层回退的 back 命令、Player 类加背包负重和魔法饼干。
- 单元测试：用 Maven 和 JUnit 4 写了 25 个用例，mvn test 跑下来全部通过。

### 5.2 踩到的坑

- Mermaid 类图一开始显示不出来。后来发现 exits 字段写成 HashMap<String, Room>，泛型里的逗号 Mermaid 解析不了，改成只写 HashMap 就正常了。
- 项目路径里带中文，mvn 编译时写 target 下的状态文件失败，在 pom.xml 里关掉增量编译就好了。
- git push 经常卡在连不上 github.com，开代理之后才推上去，本地提交没受影响。
- Windows 上 git add 会提示 LF 转 CRLF，第一次看到以为出错了，其实不影响文件内容。
- 在 IDEA 里改完文件有时弹“文件缓存冲突”，要选“加载文件系统更改”，选另一个会把磁盘上改好的代码覆盖回旧版本。

### 5.3 一些感受

命令模式这块印象最深。原来 processCommand 就是一串 if-else，看着能跑，但每加一个命令都得回去改它。换掉之后，新增命令只要写一个类，再在 Game.initCommands() 里注册一行，processCommand 不用动。这点比课本上讲的开闭原则直观多了。

写单元测试也让我改了不少代码。有些边界情况自己写的时候没当回事，比如负重正好等于上限算不算超重、撞墙的移动要不要记进 back 的历史，写测试的时候一条条跑才确认下来。后面每次改完跑一遍 mvn test，心里比较有底。

还有就是提交习惯。以前写作业都是最后打个压缩包交上去，这次按阶段分开提交，回头查某一步改了什么方便很多。Javadoc 注释写起来有点繁琐，但过几天再看自己的代码，确实好懂不少。
