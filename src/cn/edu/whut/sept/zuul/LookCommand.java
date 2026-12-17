package cn.edu.whut.sept.zuul;

/**
 * look 命令：查看当前房间的描述、出口与物品。
 *
 * 输出分两段：
 * <ol>
 *   <li>房间长描述（{@link Room#getLongDescription()}，含描述与出口）；</li>
 *   <li>物品行（{@link Room#getItemString()}）：为空时是 "There is nothing here."，
 *       否则是 "Items here: 名称 (重量), ..."，顺序与 {@link Room#getItems()}
 *       的插入顺序一致。</li>
 * </ol>
 *
 * 物品行的文本由 Room 生成、由本命令通过上下文打印（教材 7-21 的职责划分）。
 * 第二词被忽略：look 不接受参数。输出格式已被 {@code LookCommandTest} 逐字节
 * 锁定，修改时需同步测试。
 *
 * @author heeefiad
 * @version 1.0
 */
public final class LookCommand extends Command
{
    /**
     * 创建 look 命令。
     *
     * @param secondWord 第二词（本命令忽略），可为 null
     */
    public LookCommand(String secondWord)
    {
        super(secondWord);
    }

    /**
     * 打印当前房间的描述、出口与物品清单。
     *
     * @param context 游戏上下文，不能为 null
     */
    @Override
    public void execute(GameContext context)
    {
        Room room = context.getCurrentRoom();
        context.println(room.getLongDescription());
        context.println(room.getItemString());
    }
}
