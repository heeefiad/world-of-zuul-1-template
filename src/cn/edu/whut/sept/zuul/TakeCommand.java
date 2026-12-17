package cn.edu.whut.sept.zuul;

/**
 * take 命令：把当前房间里的物品放进玩家背包。
 *
 * 行为：
 * <ul>
 *   <li>缺参数：打印 "Take what?"；</li>
 *   <li>房间里没有该物品：打印 "There is no &lt;name&gt; here."；</li>
 *   <li>物品不可拾取（{@link Item#isPickable()} 为 false）：打印
 *       "You cannot pick that up."；</li>
 *   <li>放入后超过负重上限：打印 "You cannot carry that much."，物品留在原处；</li>
 *   <li>成功：物品从房间移到背包，打印 "You take the &lt;name&gt;."。</li>
 * </ul>
 *
 * 是否超重由 {@link Player#take(Item)} 一次判定：成功才从房间移除，失败时
 * 物品留在原处、顺序不变。
 *
 * @author heeefiad
 * @version 1.0
 */
public final class TakeCommand extends Command
{
    /**
     * 创建 take 命令。
     *
     * @param secondWord 物品名，如 "cookie"；用户未输入时为 null
     */
    public TakeCommand(String secondWord)
    {
        super(secondWord);
    }

    /**
     * 尝试拾取第二词指定的物品。
     *
     * @param context 游戏上下文，不能为 null
     */
    @Override
    public void execute(GameContext context)
    {
        if (!hasSecondWord()) {
            context.println("Take what?");
            return;
        }

        String name = getSecondWord();
        Room room = context.getCurrentRoom();
        Item item = room.findItem(name);

        if (item == null) {
            context.println("There is no " + name + " here.");
            return;
        }

        if (!item.isPickable()) {
            context.println("You cannot pick that up.");
            return;
        }

        // 单一判断源：能否入包只由 Player.take 决定，成功后才从房间移除。
        if (!context.getPlayer().take(item)) {
            context.println("You cannot carry that much.");
            return;
        }

        room.removeItem(item);
        context.println("You take the " + name + ".");
    }
}
