package cn.edu.whut.sept.zuul;

/**
 * help 命令：打印游戏帮助与全部合法命令词。
 *
 * 命令词列表来自 {@link GameContext#commandWords()}，顺序与
 * {@link CommandWords} 的注册顺序一致。输出格式必须与重构前保持逐字节一致：
 * 每个词后跟两个空格（包括最后一个词），随后换行；因此这里不能用
 * {@code String.join(" ", ...)}。
 *
 * 第二词被忽略：与旧实现一致，help 不论带不带参数都打印同样的帮助。
 *
 * @author heeefiad
 * @version 1.0
 */
public final class HelpCommand extends Command
{
    /**
     * 创建 help 命令。
     *
     * @param secondWord 第二词（本命令忽略），可为 null
     */
    public HelpCommand(String secondWord)
    {
        super(secondWord);
    }

    /**
     * 打印帮助文本与命令词表。
     *
     * @param context 游戏上下文，不能为 null
     */
    @Override
    public void execute(GameContext context)
    {
        context.println("You are lost. You are alone. You wander");
        context.println("around at the university.");
        context.println("");
        context.println("Your command words are:");
        for (String word : context.commandWords()) {
            context.print(word + "  ");
        }
        context.println("");
    }
}
