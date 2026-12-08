package cn.edu.whut.sept.zuul;

import java.io.PrintStream;

/**
 * 游戏上下文：命令与主循环共享的可变状态，以及统一的输出通道。
 *
 * 把“当前房间、输出流、是否结束”集中到本类，使 {@link Game} 只负责装配与
 * 主循环；后续的命令对象只需依赖本类，而不必依赖 {@link Game} 的具体实现，
 * 因此可以脱离游戏主循环单独构造与测试（例如传入基于
 * {@link java.io.ByteArrayOutputStream} 的 {@link PrintStream} 来捕获输出）。
 *
 * 使用约定：
 * <ul>
 *   <li>读写当前房间用 {@link #getCurrentRoom()} / {@link #setCurrentRoom(Room)}；</li>
 *   <li>所有面向玩家的输出都经 {@link #print(String)} / {@link #println(String)}，
 *       不得直接写 {@code System.out}；</li>
 *   <li>结束游戏用 {@link #finish()}，主循环通过 {@link #isFinished()} 判断。</li>
 * </ul>
 *
 * @author heeefiad
 * @version 1.0
 */
public final class GameContext
{
    /** 输出通道；生产环境为 {@code System.out}，测试时可替换为字节流。 */
    private final PrintStream out;

    /** 玩家当前所在的房间。 */
    private Room currentRoom;

    /** 是否结束游戏；由 quit 命令置位，主循环据此退出。 */
    private boolean finished;

    /**
     * 创建游戏上下文。
     *
     * @param startRoom 游戏起点房间，不能为 null
     * @param out 面向玩家的输出通道，不能为 null
     */
    public GameContext(Room startRoom, PrintStream out)
    {
        this.currentRoom = startRoom;
        this.out = out;
    }

    /**
     * 取玩家当前所在的房间。
     *
     * @return 当前房间，永不为 null
     */
    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    /**
     * 更新玩家当前所在的房间。
     *
     * @param room 玩家进入的房间，不能为 null
     */
    public void setCurrentRoom(Room room)
    {
        this.currentRoom = room;
    }

    /**
     * 输出一段文本，不换行。
     *
     * @param text 待输出的文本
     */
    public void print(String text)
    {
        out.print(text);
    }

    /**
     * 输出一行文本，并换行。
     *
     * @param line 待输出的文本
     */
    public void println(String line)
    {
        out.println(line);
    }

    /**
     * 判断游戏是否已经结束。
     *
     * @return 结束标志为 true 时返回 true
     */
    public boolean isFinished()
    {
        return finished;
    }

    /**
     * 标记游戏结束；主循环在下一轮条件判断时退出。
     */
    public void finish()
    {
        finished = true;
    }
}
