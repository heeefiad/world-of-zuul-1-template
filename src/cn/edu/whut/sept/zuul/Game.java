package cn.edu.whut.sept.zuul;

import java.io.PrintStream;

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
 * 本类承担四项职责：
 * <ul>
 *   <li>装配：在构造函数中创建 5 个房间、连接出口，并创建上下文与解析器；</li>
 *   <li>驱动：{@code play()} 中“读命令 → 处理命令”的主循环；</li>
 *   <li>分派：{@code processCommand()} 按命令词选择具体处理逻辑；</li>
 *   <li>状态：经 {@link GameContext} 保存当前房间、输出通道与结束标志。</li>
 * </ul>
 *
 * 已知设计缺陷：命令分派是一串 if-else，每新增一条命令都必须修改本类；同时
 * “哪些词合法”（{@link CommandWords}）与“每个词做什么”（{@code processCommand} 的
 * 分支）是两份需要人工同步的知识。改进方向是让命令对象自带执行行为，并以
 * “命令词 → 命令对象”的注册表替代这条分支链，详见 REPORT.md。
 *
 * @author  Michael Kölling and David J. Barnes
 * @author  heeefiad（Javadoc 标注；原始实现见上）
 * @version 1.0
 */
public class Game
{
    /** 输入解析器，负责把用户键入的文本转换成 {@link Command}；在构造函数中创建。 */
    private Parser parser;

    /** 游戏上下文：当前房间、输出通道与结束标志都集中在这里。 */
    private GameContext context;

    /**
     * 创建游戏并初始化内部数据、上下文和解析器.
     *
     * 构造顺序：先建迷宫（{@code createRooms} 返回起点房间），再用起点房间与入口
     * 传入的输出流创建 {@link GameContext}，最后创建解析器（{@link Parser}）。
     * 解析器构造时会同时创建命令词表并绑定标准输入。
     *
     * @param out 面向玩家的输出通道；入口传入标准输出，测试可传基于
     *            {@link java.io.ByteArrayOutputStream} 的流以捕获输出
     */
    public Game(PrintStream out)
    {
        Room startRoom = createRooms();
        context = new GameContext(startRoom, out);
        parser = new Parser();
    }

    /**
     * 创建所有房间对象并连接其出口用以构建迷宫.
     *
     * 样例地图共 5 个房间：outside 居中，东接 theater、南接 lab、西接 pub；
     * lab 东接 office。所有出口都成对设置，保证玩家可以原路返回。
     *
     * @return 游戏起点房间（outside），由调用方放入 {@link GameContext}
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

        return outside;  // start game outside
    }

    /**
     * 游戏主控循环，直到用户输入退出命令后结束整个程序.
     *
     * 循环语义：只要 {@link GameContext#isFinished()} 为 false，就继续读取并处理命令；
     * quit 命令通过 {@link GameContext#finish()} 置位结束标志，循环结束后打印告别语。
     * 主循环本身不解析输入、不判断命令合法性，这些都交给 {@link Parser} 与
     * {@link CommandWords}。
     */
    public void play()
    {
        printWelcome();

        while (!context.isFinished()) {
            Command command = parser.getCommand();
            processCommand(command);
        }
        context.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户输出欢迎信息.
     *
     * 通过 {@link GameContext} 输出三行欢迎语与空行，再打印起点房间的长描述
     * （描述 + 出口列表），让玩家一进入游戏就知道自己在哪、能往哪走。
     */
    private void printWelcome()
    {
        context.println("");
        context.println("Welcome to the World of Zuul!");
        context.println("World of Zuul is a new, incredibly boring adventure game.");
        context.println("Type 'help' if you need help.");
        context.println("");
        context.println(context.getCurrentRoom().getLongDescription());
    }

    /**
     * 执行用户输入的游戏指令.
     *
     * 分派语义（命令词精确匹配、区分大小写）：
     * <ul>
     *   <li>未知命令（{@link Command#isUnknown()} 为 true）：打印“无法识别”；</li>
     *   <li>"help"：打印帮助与命令词表；</li>
     *   <li>"go"：转给 {@code goRoom(Command)} 处理；</li>
     *   <li>"quit"：转给 {@code quit(Command)}，由它决定是否置位结束标志；</li>
     *   <li>其它：理论不可达（Parser 只放行白名单词），但若词表与分支不同步就会出现，
     *       此时不打印任何提示、直接返回，命令被静默忽略。</li>
     * </ul>
     *
     * 本方法不再返回 boolean：“是否结束游戏”改由 {@link GameContext#isFinished()} 表达，
     * quit 命令通过 {@link GameContext#finish()} 置位。
     *
     * @param command 待处理的游戏指令，由解析器从用户输入内容生成，不应为 null
     */
    private void processCommand(Command command)
    {
        if(command.isUnknown()) {
            context.println("I don't know what you mean...");
            return;
        }

        String commandWord = command.getCommandWord();
        if (commandWord.equals("help")) {
            printHelp();
        }
        else if (commandWord.equals("go")) {
            goRoom(command);
        }
        else if (commandWord.equals("quit")) {
            quit(command);
        }
        // else command not recognised.
    }

    // implementations of user commands:

    /**
     * 执行help指令，在终端打印游戏帮助信息.
     *
     * 此处会输出游戏中用户可以输入的命令列表；列表由 {@link CommandWords}
     * 提供（经由 {@link Parser#showCommands()} 委托），新增命令词时无需在此
     * 硬编码。
     */
    private void printHelp()
    {
        context.println("You are lost. You are alone. You wander");
        context.println("around at the university.");
        context.println("");
        context.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 执行go指令，向房间的指定方向出口移动，如果该出口连接了另一个房间，则会进入该房间，
     * 否则打印输出错误提示信息.
     *
     * 三种结局：
     * <ul>
     *   <li>没有第二词（如只输入 go）：打印 "Go where?"，房间不变；</li>
     *   <li>有第二词但该方向没有出口：打印 "There is no door!"，房间不变；</li>
     *   <li>找到出口：把上下文中的当前房间指向相邻房间，并打印新房间的长描述。</li>
     * </ul>
     *
     * 方向词直接取自用户输入，未经大小写转换，因此必须与 {@code setExit} 时使用的
     * 小写方向词完全一致。
     *
     * @param command 形如 "go east" 的命令，第二词是方向词
     */
    private void goRoom(Command command)
    {
        if(!command.hasSecondWord()) {
            // if there is no second word, we don't know where to go...
            context.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();

        // Try to leave current room.
        Room nextRoom = context.getCurrentRoom().getExit(direction);

        if (nextRoom == null) {
            context.println("There is no door!");
        }
        else {
            context.setCurrentRoom(nextRoom);
            context.println(context.getCurrentRoom().getLongDescription());
        }
    }

    /**
     * 执行Quit指令，用户退出游戏。如果用户在命令中输入了其他参数，则进一步询问用户是否真的退出.
     *
     * 只有不带第二词的 quit 才真正结束游戏：它调用 {@link GameContext#finish()}，
     * 使主循环在下一轮条件判断时退出；带第二词（如 "quit now"）时只打印提示，
     * 游戏继续。
     *
     * @param command 待检查的 quit 命令
     */
    private void quit(Command command)
    {
        if(command.hasSecondWord()) {
            context.println("Quit what?");
        }
        else {
            context.finish();  // signal that we want to quit
        }
    }
}
