package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * 玩家：姓名、当前房间、随身物品与负重上限。
 *
 * 当前房间由玩家持有；{@link GameContext} 通过委托暴露
 * {@code getCurrentRoom()}/{@code setCurrentRoom(Room)}，移动历史仍由
 * {@code GameContext} 维护，因此传送类移动可以不进入历史。
 *
 * 负重约束：背包总重量不得超过 {@link #getMaxWeight()}。入包由
 * {@link #take(Item)} 统一判定，超限时物品留在原处；上限可通过
 * {@link #increaseMaxWeight(int)} 提升（例如吃掉魔法饼干），物品重量本身不变。
 *
 * 本类只负责数据与约束，不打印任何内容；提示文案由命令类负责。
 *
 * @author heeefiad
 * @version 1.1
 */
public final class Player
{
    /** 默认负重上限，单位与 {@link Item#getWeight()} 一致。 */
    public static final int DEFAULT_MAX_WEIGHT = 10;

    /** 玩家姓名。 */
    private final String name;

    /** 负重上限，正整数；可由 {@link #increaseMaxWeight(int)} 提升。 */
    private int maxWeight;

    /** 随身物品，按拾取顺序保存。 */
    private final List<Item> items = new ArrayList<>();

    /** 玩家当前所在的房间。 */
    private Room currentRoom;

    /**
     * 创建玩家。
     *
     * @param name 玩家姓名，不能为 null
     * @param startRoom 起点房间，不能为 null
     * @param maxWeight 负重上限，必须为正整数
     * @throws NullPointerException name 或 startRoom 为 null 时
     * @throws IllegalArgumentException maxWeight 非正时
     */
    public Player(String name, Room startRoom, int maxWeight)
    {
        this.name = Objects.requireNonNull(name, "name 不能为 null");
        this.currentRoom = Objects.requireNonNull(startRoom, "startRoom 不能为 null");

        if (maxWeight <= 0) {
            throw new IllegalArgumentException("maxWeight 必须为正整数: " + maxWeight);
        }
        this.maxWeight = maxWeight;
    }

    /**
     * 取玩家姓名。
     *
     * @return 姓名
     */
    public String getName()
    {
        return name;
    }

    /**
     * 取玩家当前所在的房间。
     *
     * @return 当前房间，永不为 null
     */
    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    /**
     * 直接切换当前房间，不记录历史。
     *
     * 包级可见：只允许 {@link GameContext} 在 moveTo/stepBack 中调用；普通移动
     * 应走 {@link GameContext#moveTo(Room)}，以便 back 能回退。
     *
     * @param room 目标房间；为 null 时抛出 NullPointerException
     */
    void setCurrentRoom(Room room)
    {
        this.currentRoom = Objects.requireNonNull(room, "room 不能为 null");
    }

    /**
     * 取负重上限。
     *
     * @return 正整数上限
     */
    public int getMaxWeight()
    {
        return maxWeight;
    }

    /**
     * 提升负重上限（吃掉魔法饼干等效果）。
     *
     * @param delta 增加的重量，必须为正整数
     * @throws IllegalArgumentException delta 非正时
     */
    public void increaseMaxWeight(int delta)
    {
        if (delta <= 0) {
            throw new IllegalArgumentException("delta 必须为正整数: " + delta);
        }
        maxWeight += delta;
    }

    /**
     * 取背包中物品的总重量。
     *
     * @return 总重量；背包为空时为 0
     */
    public int getTotalWeight()
    {
        int total = 0;
        for (Item item : items) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 取随身物品，按拾取顺序返回。
     *
     * @return 只读的物品列表
     */
    public List<Item> getItems()
    {
        return Collections.unmodifiableList(items);
    }

    /**
     * 判断玩家能否再携带一件物品（不实际放入背包）。
     *
     * @param item 待判断的物品，不能为 null
     * @return 放入后总重量不超过上限时返回 true
     */
    public boolean canCarry(Item item)
    {
        Objects.requireNonNull(item, "item 不能为 null");
        return getTotalWeight() + item.getWeight() <= maxWeight;
    }

    /**
     * 把物品放入背包；超出负重上限时不放入。
     *
     * @param item 待放入的物品，不能为 null
     * @return 放入成功返回 true；超出上限返回 false（背包不变）
     */
    public boolean take(Item item)
    {
        Objects.requireNonNull(item, "item 不能为 null");
        if (!canCarry(item)) {
            return false;
        }
        items.add(item);
        return true;
    }

    /**
     * 按名称查找背包中的物品（不取出）。
     *
     * 只返回第一件同名物品。
     *
     * @param name 物品名，不能为 null
     * @return 找到的物品；背包中没有时返回 null
     */
    public Item findItem(String name)
    {
        Objects.requireNonNull(name, "name 不能为 null");
        for (Item item : items) {
            if (item.getName().equals(name)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 按名称从背包中取出一件物品。
     *
     * 只取第一件同名物品；找不到时返回 null，背包不变。
     *
     * @param name 物品名，不能为 null
     * @return 取出的物品；背包中没有时返回 null
     */
    public Item drop(String name)
    {
        Objects.requireNonNull(name, "name 不能为 null");

        Iterator<Item> iterator = items.iterator();
        while (iterator.hasNext()) {
            Item item = iterator.next();
            if (item.getName().equals(name)) {
                iterator.remove();
                return item;
            }
        }
        return null;
    }
}
