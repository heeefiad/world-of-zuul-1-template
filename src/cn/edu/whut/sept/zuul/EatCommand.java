package cn.edu.whut.sept.zuul;

/**
 * eat 命令：吃掉背包里的可食用物品（如魔法饼干），提升负重上限（教材练习 7-34）。
 *
 * 行为：
 * <ul>
 *   <li>缺参数：打印 "Eat what?"；</li>
 *   <li>背包里没有该物品：打印 "You don't have &lt;name&gt;."；</li>
 *   <li>物品不可食用（{@link Item#getCapacityBonus()} 为 0）：打印 "You can't eat that."；</li>
 *   <li>成功：物品从背包移除，负重上限增加物品的 capacityBonus，并打印
 *       "You eat the &lt;name&gt;. Your carrying capacity is now &lt;上限&gt;."。</li>
 * </ul>
 *
 * 必须先 take 进背包才能 eat；负重上限的提升由 {@link Player#increaseMaxWeight(int)}
 * 完成，物品本身的重量不变。
 *
 * @author heeefiad
 * @version 1.0
 */
public final class EatCommand extends Command
{
    /**
     * 创建 eat 命令。
     *
     * @param secondWord 物品名，如 "cookie"；用户未输入时为 null
     */
    public EatCommand(String secondWord)
    {
        super(secondWord);
    }

    /**
     * 尝试吃掉第二词指定的背包物品。
     *
     * @param context 游戏上下文，不能为 null
     */
    @Override
    public void execute(GameContext context)
    {
        if (!hasSecondWord()) {
            context.println("Eat what?");
            return;
        }

        String name = getSecondWord();
        Player player = context.getPlayer();
        Item item = player.findItem(name);

        if (item == null) {
            context.println("You don't have " + name + ".");
            return;
        }

        if (item.getCapacityBonus() <= 0) {
            context.println("You can't eat that.");
            return;
        }

        player.drop(name);
        player.increaseMaxWeight(item.getCapacityBonus());
        context.println("You eat the " + name + ". Your carrying capacity is now "
                + player.getMaxWeight() + ".");
    }
}
