package cn.edu.whut.sept.zuul;

import java.util.List;

/**
 * look 命令：查看当前房间的描述、出口与物品。
 *
 * 输出分两段：
 * <ol>
 *   <li>房间长描述（{@link Room#getLongDescription()}，含描述与出口）；</li>
 *   <li>物品列表：为空时打印 "There is nothing here."，否则打印一行
 *       "Items here: 名称 (重量), 名称 (重量) ..."，顺序与
 *       {@link Room#getItems()} 的插入顺序一致。</li>
 * </ol>
 *
 * 第二词被忽略：look 不接受参数，这与旧实现里所有命令最多一个参数词的约定一致。
 * 输出格式已被 {@code LookCommandTest} 逐字节锁定，修改时需同步测试。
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

        List<Item> items = room.getItems();
        if (items.isEmpty()) {
            context.println("There is nothing here.");
            return;
        }

        StringBuilder line = new StringBuilder("Items here: ");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                line.append(", ");
            }
            Item item = items.get(i);
            line.append(item.getName()).append(" (").append(item.getWeight()).append(")");
        }
        context.println(line.toString());
    }
}
