package cn.edu.whut.sept.zuul;

import java.io.PrintStream;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.Objects;

/**
 * 游戏上下文：命令与主循环共享的可变状态，以及统一的输出通道。
 *
 * 玩家（{@link Player}）持有当前房间与背包；本类把玩家、输出流、命令词表、
 * 结束标志与房间移动历史集中在一起，使 {@link Game} 只负责装配与主循环，
 * 命令对象只依赖本类即可执行与测试。
 *
 * 使用约定：
 * <ul>
 *   <li>移动用 {@link #moveTo(Room)}（会记录历史），回退用 {@link #stepBack()}；</li>
 *   <li>{@link #setCurrentRoom(Room)} 是包级方法，只负责“不记历史”的状态切换，
 *       供 {@code moveTo}/{@code stepBack} 及将来的传送类移动使用；</li>
 *   <li>玩家与背包通过 {@link #getPlayer()} 访问；</li>
 *   <li>所有面向玩家的输出都经 {@link #print(String)} / {@link #println(String)}，
 *       不得直接写 {@code System.out}；</li>
 *   <li>结束游戏用 {@link #finish()}，主循环通过 {@link #isFinished()} 判断；</li>
 *   <li>命令词表由 {@link #commandWords()} 暴露，供 help 命令展示。</li>
 * </ul>
 *
 * @author heeefiad
 * @version 1.1
 */
public final class GameContext
{
    /** 输出通道；生产环境为 {@code System.out}，测试时可替换为字节流。 */
    private final PrintStream out;

    /** 命令词表；与 {@link Parser} 共享同一份，保证 help 展示与实际识别一致。 */
    private final CommandWords commands;

    /** 玩家对象：持有当前房间与背包。 */
    private final Player player;

    /** 房间移动历史，栈顶是上一个房间；由 {@link #moveTo(Room)} 压栈、{@link #stepBack()} 弹栈。 */
    private final Deque<Room> history = new ArrayDeque<>();

    /** 是否结束游戏；由 quit 命令置位，主循环据此退出。 */
    private boolean finished;

    /**
     * 用起点房间创建上下文，并创建默认玩家（姓名 "player"、默认负重上限）。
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
        this(new Player("player", startRoom, Player.DEFAULT_MAX_WEIGHT), out, commands);
    }

    /**
     * 用现成玩家创建上下文（便于测试自定义负重上限的玩家）。
     *
     * @param player 玩家对象；为 null 时抛出 NullPointerException
     * @param out 面向玩家的输出通道；为 null 时抛出 NullPointerException
     * @param commands 命令词表；为 null 时抛出 NullPointerException
     */
    public GameContext(Player player, PrintStream out, CommandWords commands)
    {
        this.player = Objects.requireNonNull(player, "player 不能为 null");
        this.out = Objects.requireNonNull(out, "out 不能为 null");
        this.commands = Objects.requireNonNull(commands, "commands 不能为 null");
    }

    /**
     * 取玩家对象（含背包与负重上限）。
     *
     * @return 玩家，永不为 null
     */
    public Player getPlayer()
    {
        return player;
    }

    /**
     * 取玩家当前所在的房间。
     *
     * @return 当前房间，永不为 null
     */
    public Room getCurrentRoom()
    {
        return player.getCurrentRoom();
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
        player.setCurrentRoom(room);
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
        history.push(player.getCurrentRoom());
        player.setCurrentRoom(next);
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
        player.setCurrentRoom(history.pop());
        return true;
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
     * 打印当前房间的进入信息：先打印长描述；若房间内有物品，再追加一行物品清单。
     *
     * 空房间不追加 "There is nothing here."，保持移动输出简洁（look 命令仍会打印
     * 完整的两段）。go 与 back 成功后都调用本方法，保证“进入房间即显示物品”
     * 对两种移动方式一致（教材练习 7-20）。
     */
    public void printCurrentRoom()
    {
        Room room = getCurrentRoom();
        println(room.getLongDescription());
        if (!room.getItems().isEmpty()) {
            println(room.getItemString());
        }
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
