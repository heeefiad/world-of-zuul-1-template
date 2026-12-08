package cn.edu.whut.sept.zuul;

/**
 * 一条游戏命令的值对象。
 *
 * 本类只承载命令的“数据形态”：首词（命令词）与可选的第二词（参数）。
 * 它不判断命令是否合法，也不执行任何游戏逻辑——合法性由
 * {@link CommandWords} 负责，具体行为由 {@code Game.processCommand(Command)}
 * 分派。
 *
 * 约定：
 * <ul>
 *   <li>{@code commandWord == null} 表示“无法识别的命令”，由 {@link Parser#getCommand()}
 *       在首词校验失败时构造；</li>
 *   <li>{@code secondWord == null} 表示用户没有输入第二个词。</li>
 * </ul>
 *
 * 实例不可变：两个字段只在构造时赋值，之后没有任何修改方法，因此可以安全地
 * 在游戏主循环中“用完即弃”。
 *
 * @author Michael Kölling and David J. Barnes
 * @author heeefiad（Javadoc 标注；原始实现见上）
 * @version 1.0
 */
public class Command
{
    /** 命令词（首词），如 "go"、"help"；无法识别时为 null。 */
    private String commandWord;

    /** 第二词（参数），如 go east 中的 "east"；用户未输入第二词时为 null。 */
    private String secondWord;

    /**
     * 创建一条命令。
     *
     * @param firstWord 命令词（首词）；传 null 表示这是一条无法识别的命令
     * @param secondWord 第二词（参数）；没有参数时传 null
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 取命令词。
     *
     * @return 命令词；命令无法识别时返回 null
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 取第二词（参数）。
     *
     * @return 第二词；用户未输入第二个词时返回 null
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断命令是否无法识别。
     *
     * 只以命令词是否为 null 为依据，第二词是否存在不影响判断——因此
     * {@code new Command(null, "east")} 同样被视为无法识别。
     *
     * @return 命令词为 null 时返回 true，否则返回 false
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断命令是否带第二词。
     *
     * 用于区分 {@code go} 与 {@code go east}、{@code quit} 与 {@code quit now}
     * 这类“命令词相同、参数不同”的输入。
     *
     * @return 第二词不为 null 时返回 true，否则返回 false
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}
