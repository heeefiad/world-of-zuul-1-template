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
 * 本类承担三项职责：
 * <ul>
 *   <li>装配：创建房间迷宫、命令注册表、上下文与解析器；</li>
 *   <li>驱动：{@code play()} 中“读命令 → 执行命令”的主循环；</li>
 *   <li>状态：经 {@link GameContext} 保存当前房间、输出通道与结束标志。</li>
 * </ul>
 *
 * 命令的行为由 {@link Command} 的各子类承担，命令词到命令对象的映射由
 * {@link CommandWords} 注册表维护。本类不再包含 if-else 分派链：新增命令只需
 * 新增命令类并在注册表登记，无需修改本类。
 *
 * @author  Michael Kölling and David J. Barnes
 * @author  heeefiad（Javadoc 标注；命令对象化重构）
 * @version 1.0
 */
public class Game
{
    /** 输入解析器，负责把用户键入的文本转换成可执行的 {@link Command}；在构造函数中创建。 */
    private final Parser parser;

    /** 游戏上下文：当前房间、输出通道、命令词表与结束标志都集中在这里。 */
    private final GameContext context;

    /**
     * 创建游戏并初始化内部数据、上下文和解析器.
     *
     * 构造顺序固定为：命令注册表 → 迷宫（{@code createRooms} 返回起点房间）→
     * 上下文 → 解析器。命令注册表同时交给解析器与上下文，保证“识别的词”与
     * “help 展示的词”来自同一份数据。
     *
     * @param out 面向玩家的输出通道；入口传入标准输出，测试可传基于
     *            {@link java.io.ByteArrayOutputStream} 的流以捕获输出
     */
    public Game(PrintStream out)
    {
        CommandWords commands = new CommandWords();
        Room startRoom = createRooms();
        context = new GameContext(startRoom, out, commands);
        parser = new Parser(commands);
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

        // put some items in the rooms
        // cookie 吃掉后增加 5 点负重上限；plant 是固定陈设，不可拾取
        lab.addItem(new Item("cookie", "a magic cookie", 1, true, 5));
        office.addItem(new Item("book", "a heavy dusty book", 10));
        office.addItem(new Item("plant", "a potted plant", 5, false));

        return outside;  // start game outside
    }

    /**
     * 游戏主控循环，直到用户输入退出命令后结束整个程序.
     *
     * 循环语义：只要 {@link GameContext#isFinished()} 为 false，就读取一条命令并
     * 立即执行；quit 命令通过 {@link GameContext#finish()} 置位结束标志，循环
     * 结束后打印告别语。主循环本身不解析输入、不判断合法性，也不区分命令种类。
     */
    public void play()
    {
        printWelcome();

        while (!context.isFinished()) {
            parser.getCommand().execute(context);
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
}
