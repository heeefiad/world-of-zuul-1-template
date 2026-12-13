package cn.edu.whut.sept.zuul;

/**
 * drop 命令：把背包中的物品放回当前房间。
 *
 * 行为：
 * <ul>
 *   <li>缺参数：打印 "Drop what?"；</li>
 *   <li>背包里没有该物品：打印 "You don't have &lt;name&gt;."；</li>
 *   <li>成功：物品从背包移到房间，打印 "You drop the &lt;name&gt;."。</li>
 * </ul>
 *
 * 只处理第一件同名物品；放回房间后追加在物品列表末尾。
 *
 * @author heeefiad
 * @version 1.0
 */
public final class DropCommand extends Command
{
    /**
     * 创建 drop 命令。
     *
     * @param secondWord 物品名，如 "cookie"；用户未输入时为 null
     */
    public DropCommand(String secondWord)
    {
        super(secondWord);
    }

    /**
     * 尝试丢弃第二词指定的物品。
     *
     * @param context 游戏上下文，不能为 null
     */
    @Override
    public void execute(GameContext context)
    {
        if (!hasSecondWord()) {
            context.println("Drop what?");
            return;
        }

        String name = getSecondWord();
        Item item = context.getPlayer().drop(name);

        if (item == null) {
            context.println("You don't have " + name + ".");
            return;
        }

        context.getCurrentRoom().addItem(item);
        context.println("You drop the " + name + ".");
    }
}
