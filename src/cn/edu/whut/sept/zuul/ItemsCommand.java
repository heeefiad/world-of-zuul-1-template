package cn.edu.whut.sept.zuul;

import java.util.List;

/**
 * items 命令：汇总当前房间与玩家背包中的物品及各自总重量。
 *
 * 输出固定为两行：
 * <pre>
 * Items here: cookie (1), book (3); total 4
 * You carry: pen (1); total 1 / 10
 * </pre>
 *
 * 背包行在总重后附上负重上限（{@code total 已用 / 上限}）。某一侧为空时显示
 * {@code none} 与 {@code total 0}（背包仍显示 {@code / 上限}）。物品列表的格式
 * 复用 {@link Room#formatItems(java.util.List)}，与 look/进入房间的显示一致。
 * 与 look 的分工：look 是“看一眼房间”，items 是“清点房间与背包的总量”。
 *
 * @author heeefiad
 * @version 1.0
 */
public final class ItemsCommand extends Command
{
    /**
     * 创建 items 命令。
     *
     * @param secondWord 第二词（本命令忽略），可为 null
     */
    public ItemsCommand(String secondWord)
    {
        super(secondWord);
    }

    /**
     * 打印房间物品与背包物品的总览。
     *
     * @param context 游戏上下文，不能为 null
     */
    @Override
    public void execute(GameContext context)
    {
        List<Item> here = context.getCurrentRoom().getItems();
        List<Item> carried = context.getPlayer().getItems();

        context.println("Items here: " + Room.formatItems(here) + "; total " + totalWeight(here));
        context.println("You carry: " + Room.formatItems(carried) + "; total " + totalWeight(carried)
                + " / " + context.getPlayer().getMaxWeight());
    }

    /**
     * 计算物品列表的总重量。
     *
     * @param items 物品列表
     * @return 总重量；空列表返回 0
     */
    private int totalWeight(List<Item> items)
    {
        int total = 0;
        for (Item item : items) {
            total += item.getWeight();
        }
        return total;
    }
}
