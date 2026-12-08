package cn.edu.whut.sept.zuul;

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
 *   <li>装配：在构造函数中创建 5 个房间、连接出口，并创建解析器；</li>
 *   <li>驱动：{@code play()} 中“读命令 → 处理命令”的主循环；</li>
 *   <li>分派：{@code processCommand()} 按命令词选择具体处理逻辑；</li>
 *   <li>状态：保存玩家当前所在房间 {@code currentRoom}，并在 go 命令成功后更新。</li>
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

    /** 玩家当前所在的房间；初始为 outside，随 go 命令成功执行而更新。 */
    private Room currentRoom;

    /**
     * 创建游戏并初始化内部数据和解析器.
     *
     * 构造顺序：先建迷宫（{@code createRooms}），再建解析器（{@link Parser}）。解析器构造时
     * 会同时创建命令词表并绑定标准输入。
     */
    public Game()
    {
        createRooms();
        parser = new Parser();
    }

    /**
     * 创建所有房间对象并连接其出口用以构建迷宫.
     *
     * 样例地图共 5 个房间：outside 居中，东接 theater、南接 lab、西接 pub；
     * lab 东接 office。所有出口都成对设置，保证玩家可以原路返回。
     * 方法结束时把起点设为 outside。
     */
    private void createRooms()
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

        currentRoom = outside;  // start game outside
    }

    /**
     * 游戏主控循环，直到用户输入退出命令后结束整个程序.
     *
     * 循环语义：每轮先由 {@link Parser#getCommand()} 读取并解析一条命令，再交给
     * {@code processCommand(Command)} 执行；只要它返回 false 就继续下一轮，
     * 返回 true（用户输入不带参数的 quit）时跳出循环并打印告别语。
     * 主循环本身不解析输入、不判断命令合法性，这些都交给 {@link Parser} 与
     * {@link CommandWords}。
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
     *
     * 先打印三行欢迎语，再打印起点房间的长描述（描述 + 出口列表），
     * 让玩家一进入游戏就知道自己在哪、能往哪走。
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 执行用户输入的游戏指令.
     *
     * 分派语义（命令词精确匹配、区分大小写）：
     * <ul>
     *   <li>未知命令（{@link Command#isUnknown()} 为 true）：打印“无法识别”，返回 false；</li>
     *   <li>"help"：打印帮助与命令词表，返回 false；</li>
     *   <li>"go"：转给 {@code goRoom(Command)} 处理，返回 false；</li>
     *   <li>"quit"：转给 {@code quit(Command)}，其返回值即“是否结束游戏”；</li>
     *   <li>其它：理论不可达（Parser 只放行白名单词），但若词表与分支不同步就会出现，
     *       此时不打印任何提示、直接返回 false，命令被静默忽略。</li>
     * </ul>
     *
     * 注意：本方法只负责“选择哪个处理方法”，具体行为在各自的方法里；
     * 返回值统一表示“游戏是否结束”，而不是“命令是否执行成功”。
     *
     * @param command 待处理的游戏指令，由解析器从用户输入内容生成，不应为 null
     * @return 如果执行的是游戏结束指令，则返回true，否则返回false
     */
    private boolean processCommand(Command command)
    {
        boolean wantToQuit = false;

        if(command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        String commandWord = command.getCommandWord();
        if (commandWord.equals("help")) {
            printHelp();
        }
        else if (commandWord.equals("go")) {
            goRoom(command);
        }
        else if (commandWord.equals("quit")) {
            wantToQuit = quit(command);
        }
        // else command not recognised.
        return wantToQuit;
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
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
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
     *   <li>找到出口：把 {@code currentRoom} 指向相邻房间，并打印新房间的长描述。</li>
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
            System.out.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();

        // Try to leave current room.
        Room nextRoom = currentRoom.getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        }
        else {
            currentRoom = nextRoom;
            System.out.println(currentRoom.getLongDescription());
        }
    }

    /**
     * 执行Quit指令，用户退出游戏。如果用户在命令中输入了其他参数，则进一步询问用户是否真的退出.
     *
     * 只有不带第二词的 quit 才真正结束游戏；带第二词（如 "quit now"）时打印
     * "Quit what?" 并让玩家留在游戏中。这一设计用于防止误触，但也意味着
     * 用户不会得到第二次确认机会。
     *
     * @param command 待检查的 quit 命令
     * @return 如果游戏需要退出则返回true，否则返回false
     */
    private boolean quit(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        else {
            return true;  // signal that we want to quit
        }
    }
}
