package cn.edu.whut.sept.zuul;

/**
 * go 命令：按第二词给出的方向移动到相邻房间。
 *
 * 三种结局：
 * <ul>
 *   <li>没有第二词（如只输入 go）：打印 "Go where?"，房间不变；</li>
 *   <li>有第二词但该方向没有出口：打印 "There is no door!"，房间不变；</li>
 *   <li>找到出口：把上下文中的当前房间指向相邻房间（并记录历史），打印新房间的
 *       长描述，房间有物品时再追加一行物品清单（教材练习 7-20）。</li>
 * </ul>
 *
 * 方向词直接取自用户输入，未经大小写转换，因此必须与
 * {@link Room#setExit(String, Room)} 时使用的小写方向词完全一致。
 *
 * @author heeefiad
 * @version 1.0
 */
public final class GoCommand extends Command
{
    /**
     * 创建 go 命令。
     *
     * @param secondWord 方向词，如 "east"；用户未输入时为 null
     */
    public GoCommand(String secondWord)
    {
        super(secondWord);
    }

    /**
     * 按方向移动；移动成功时更新上下文中的当前房间并打印其长描述。
     *
     * @param context 游戏上下文，不能为 null
     */
    @Override
    public void execute(GameContext context)
    {
        if (!hasSecondWord()) {
            context.println("Go where?");
            return;
        }

        String direction = getSecondWord();

        // 先按方向查出口；查不到说明该方向没有门。
        Room nextRoom = context.getCurrentRoom().getExit(direction);

        if (nextRoom == null) {
            context.println("There is no door!");
        }
        else {
            // moveTo 而非 setCurrentRoom：这次移动要进入历史，back 才能回退。
            context.moveTo(nextRoom);
            // 打印新房间描述，并在有物品时显示物品行（空房间不追加）。
            context.printCurrentRoom();
        }
    }
}
