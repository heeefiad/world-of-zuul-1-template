package cn.edu.whut.sept.zuul;

/**
 * back 命令：沿房间移动历史逐层回退。
 *
 * 行为：
 * <ul>
 *   <li>历史非空：回退到上一个房间，打印该房间的长描述；房间有物品时再追加一行
 *       物品清单（与 go 一致）；</li>
 *   <li>历史为空（已经在起点）：打印 "You are at the beginning."，房间不变。</li>
 * </ul>
 *
 * 与 look 的分工：back 只打印房间描述、出口与物品清单，不打印背包；背包汇总
 * 归 items 管，保持每个命令职责单一。物品行文本由 {@link Room#getItemString()}
 * 生成，与 look 使用同一份格式。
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
            context.printCurrentRoom();
        }
        else {
            context.println("You are at the beginning.");
        }
    }
}
