package cn.edu.whut.sept.zuul;

/**
 * back 命令：沿房间移动历史逐层回退。
 *
 * 行为：
 * <ul>
 *   <li>历史非空：回退到上一个房间，并打印该房间的长描述（与 go 一致）；</li>
 *   <li>历史为空（已经在起点）：打印 "You are at the beginning."，房间不变。</li>
 * </ul>
 *
 * 与 look 的分工：back 只打印房间描述与出口，不打印物品；物品信息始终由
 * look 负责，保持每个命令职责单一。
 *
 * 第二词被忽略（与 help/look 一致），back 不接受参数。
 *
 * @author heeefiad
 * @version 1.0
 */
public final class BackCommand extends Command
{
    /**
     * 创建 back 命令。
     *
     * @param secondWord 第二词（本命令忽略），可为 null
     */
    public BackCommand(String secondWord)
    {
        super(secondWord);
    }

    /**
     * 回退一层；栈空时给出提示并保持房间不变。
     *
     * @param context 游戏上下文，不能为 null
     */
    @Override
    public void execute(GameContext context)
    {
        if (context.stepBack()) {
            context.println(context.getCurrentRoom().getLongDescription());
        }
        else {
            context.println("You are at the beginning.");
        }
    }
}
