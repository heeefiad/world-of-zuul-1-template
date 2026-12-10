package cn.edu.whut.sept.zuul;

/**
 * 未知命令：用户输入的首词不在注册表中时，由
 * {@link CommandWords#create(String, String)} 返回。
 *
 * 旧实现用 {@code commandWord == null} 表示“无法识别”，并在 Game 中特判；
 * 现在“未知”是一种命令类型，对应行为由本类承担，Parser 与 Game 都不再判断
 * 命令合法性。
 *
 * @author heeefiad
 * @version 1.0
 */
public final class UnknownCommand extends Command
{
    /**
     * 创建未知命令。
     *
     * @param secondWord 第二词（本命令忽略），可为 null
     */
    public UnknownCommand(String secondWord)
    {
        super(secondWord);
    }

    /**
     * 提示用户无法识别该输入。
     *
     * @param context 游戏上下文，不能为 null
     */
    @Override
    public void execute(GameContext context)
    {
        context.println("I don't know what you mean...");
    }
}
