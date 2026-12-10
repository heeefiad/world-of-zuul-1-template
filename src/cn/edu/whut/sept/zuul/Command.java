package cn.edu.whut.sept.zuul;

/**
 * 一条可执行的游戏命令的抽象基类。
 *
 * 每个具体命令对应一个子类：{@link GoCommand}、{@link HelpCommand}、
 * {@link QuitCommand}、{@link UnknownCommand}。子类在
 * {@link #execute(GameContext)} 中完成该命令的行为；命令词由子类身份与
 * {@link CommandWords} 中的注册键表达，不再作为字段保存。
 *
 * 命令对象只携带本次输入的参数（第二词），不直接访问 {@link Game}：需要的
 * 状态与输出都在 {@link GameContext} 中，因此每个命令都可以脱离主循环单独
 * 构造与执行。
 *
 * “未知命令”由 {@link UnknownCommand} 类型表达，而不是 {@code null} 哨兵；
 * 因此调用方无需再判断命令是否合法。
 *
 * @author Michael Kölling and David J. Barnes
 * @author heeefiad（命令对象化重构与 Javadoc）
 * @version 1.0
 */
public abstract class Command
{
    /** 第二词（参数），如 go east 中的 "east"；用户未输入第二词时为 null。 */
    private final String secondWord;

    /**
     * 创建一条命令。
     *
     * @param secondWord 第二词（参数）；没有参数时传 null
     */
    protected Command(String secondWord)
    {
        this.secondWord = secondWord;
    }

    /**
     * 取第二词（参数）。
     *
     * @return 第二词；用户未输入第二个词时返回 null
     */
    protected final String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断命令是否带第二词。
     *
     * @return 第二词不为 null 时返回 true，否则返回 false
     */
    protected final boolean hasSecondWord()
    {
        return (secondWord != null);
    }

    /**
     * 执行本命令。
     *
     * 子类通过 {@link GameContext} 读取当前房间、写出面向玩家的文本，并在需要
     * 结束游戏时调用 {@link GameContext#finish()}。本方法不返回值：游戏是否
     * 结束由上下文中的结束标志表达。
     *
     * @param context 游戏上下文，不能为 null
     */
    public abstract void execute(GameContext context);
}
