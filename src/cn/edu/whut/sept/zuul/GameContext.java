package cn.edu.whut.sept.zuul;

import java.io.PrintStream;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.Objects;

/**
 * 游戏上下文：命令与主循环共享的可变状态，以及统一的输出通道。
 *
 * 把“当前房间、输出流、结束标志、命令词表”集中到本类，使 {@link Game} 只负责
 * 装配与主循环；命令对象只需依赖本类，而不必依赖 {@link Game} 的具体实现，
 * 因此可以脱离游戏主循环单独构造与测试（例如传入基于
 * {@link java.io.ByteArrayOutputStream} 的 {@link PrintStream} 来捕获输出）。
 *
 * 使用约定：
 * <ul>
 *   <li>移动用 {@link #moveTo(Room)}（会记录历史），回退用 {@link #stepBack()}；</li>
 *   <li>{@link #setCurrentRoom(Room)} 是包级方法，只负责“不记历史”的状态切换，
 *       供 {@code moveTo}/{@code stepBack} 及将来的传送类移动使用；</li>
 *   <li>所有面向玩家的输出都经 {@link #print(String)} / {@link #println(String)}，
 *       不得直接写 {@code System.out}；</li>
 *   <li>结束游戏用 {@link #finish()}，主循环通过 {@link #isFinished()} 判断；</li>
 *   <li>命令词表由 {@link #commandWords()} 暴露，供 help 命令展示。</li>
 * </ul>
 *
 * @author heeefiad
 * @version 1.0
 */
public final class GameContext
{
    /** 输出通道；生产环境为 {@code System.out}，测试时可替换为字节流。 */
    private final PrintStream out;

    /** 命令词表；与 {@link Parser} 共享同一份，保证 help 展示与实际识别一致。 */
    private final CommandWords commands;

    /** 玩家当前所在的房间。 */
    private Room currentRoom;

    /** 房间移动历史，栈顶是上一个房间；由 {@link #moveTo(Room)} 压栈、{@link #stepBack()} 弹栈。 */
    private final Deque<Room> history = new ArrayDeque<>();

    /** 是否结束游戏；由 quit 命令置位，主循环据此退出。 */
    private boolean finished;

    /**
     * 创建游戏上下文。
     *
     * 三个参数都会在构造时立即校验：任一为 null 都抛出
     * {@link NullPointerException}，避免构造出一个之后才在别处崩溃的上下文。
     *
     * @param startRoom 游戏起点房间；为 null 时抛出 NullPointerException
     * @param out 面向玩家的输出通道；为 null 时抛出 NullPointerException
     * @param commands 命令词表，应与 {@link Parser} 使用同一份；
     *                 为 null 时抛出 NullPointerException
     */
    public GameContext(Room startRoom, PrintStream out, CommandWords commands)
    {
        this.currentRoom = Objects.requireNonNull(startRoom, "startRoom 不能为 null");
        this.out = Objects.requireNonNull(out, "out 不能为 null");
        this.commands = Objects.requireNonNull(commands, "commands 不能为 null");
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
     * 移动到相邻房间：先把当前房间压入历史，再切换。
     *
     * 与 {@link #setCurrentRoom(Room)} 的区别：本方法记录历史，供 back 回退；
     * 传送类移动（语义上不应进入历史）直接调用 setCurrentRoom。
     *
     * @param room 目标房间；为 null 时抛出 NullPointerException，且历史不变
     */
    public void moveTo(Room room)
    {
        Room next = Objects.requireNonNull(room, "room 不能为 null");
        history.push(currentRoom);
        setCurrentRoom(next);
    }

    /**
     * 回退到上一个房间：弹出历史栈顶并切回。
     *
     * 不记录“前进”历史，也不打印任何信息；提示与输出由调用方负责。
     *
     * @return 历史为空时返回 false（房间不变）；否则返回 true
     */
    public boolean stepBack()
    {
        if (history.isEmpty()) {
            return false;
        }
        setCurrentRoom(history.pop());
        return true;
    }

    /**
     * 直接设置当前房间，不记录历史。
     *
     * 包级可见：仅供 {@link #moveTo(Room)}、{@link #stepBack()} 与本包内需要
     * “无历史移动”的场景使用；普通移动请调用 {@link #moveTo(Room)}。
     *
     * @param room 目标房间；为 null 时抛出 NullPointerException
     */
    void setCurrentRoom(Room room)
    {
        this.currentRoom = Objects.requireNonNull(room, "room 不能为 null");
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
     * 取全部合法命令词，按注册顺序返回。
     *
     * @return 只读的命令词集合，供 help 命令展示
     */
    public Collection<String> commandWords()
    {
        return commands.words();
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
