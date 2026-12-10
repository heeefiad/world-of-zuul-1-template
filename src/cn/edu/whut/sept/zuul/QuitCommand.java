package cn.edu.whut.sept.zuul;

/**
 * quit 命令：结束游戏，或在带参数时询问用户。
 *
 * 只有不带第二词的 quit 才真正结束游戏：调用 {@link GameContext#finish()}，
 * 主循环在下一轮条件判断时退出。带第二词（如 "quit now"）时只打印
 * "Quit what?"，游戏继续；这一行为与重构前一致。
 *
 * @author heeefiad
 * @version 1.0
 */
public final class QuitCommand extends Command
{
    /**
     * 创建 quit 命令。
     *
     * @param secondWord 第二词；存在时说明用户多输入了参数
     */
    public QuitCommand(String secondWord)
    {
        super(secondWord);
    }

    /**
     * 无参数时结束游戏；带参数时提示并继续。
     *
     * @param context 游戏上下文，不能为 null
     */
    @Override
    public void execute(GameContext context)
    {
        if (hasSecondWord()) {
            context.println("Quit what?");
        }
        else {
            context.finish();
        }
    }
}
