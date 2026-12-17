package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 迷宫中的一个房间。
 *
 * 每个房间保存三类数据：一段文字描述、一张“出口表”（方向词（如 "east"）到
 * 相邻房间对象的映射），以及一份物品列表。房间之间通过出口表互相引用，整体
 * 构成一张有向图；出口不要求对称，连通关系完全由 {@code Game.createRooms()}
 * 中的连线决定。物品按加入顺序保存在 {@link ArrayList} 中，便于输出可预测、
 * 测试稳定。
 *
 * 本类只负责房间自身的数据与物品行的格式化：不保存玩家位置，不处理命令，也不
 * 知道自己在迷宫中的坐标。物品描述行由本类生成（{@link #getItemString()} 与
 * {@link #formatItems(List)}），由各命令决定何时打印（对应教材 7-21 的职责划分）。
 *
 * @author Michael Kölling and David J. Barnes
 * @author heeefiad（Javadoc 标注；原始实现见上）
 * @version 1.0
 */
public class Room
{
    /** 房间描述，不含 "You are" 前缀，例如 "in a lecture theater"。 */
    private String description;

    /** 出口表：方向词 → 相邻房间；表中没有的方向即“没有门”。 */
    private HashMap<String, Room> exits;

    /** 房间内的物品，按加入顺序保存；look 命令遍历它。 */
    private final List<Item> items = new ArrayList<>();

    /**
     * 创建一个没有出口的房间。
     *
     * @param description 房间描述，用于 {@link #getLongDescription()} 中
     *                    "You are ..." 的部分
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
    }

    /**
     * 为房间添加或覆盖一个方向的出口。
     *
     * 只登记单向出口：若要让两个房间可以互相往返，调用方需要对两个房间
     * 分别调用一次（样例代码在 {@code Game.createRooms()} 中即成对设置）。
     * 对同一方向重复调用时，后写入的房间会覆盖先前的值。
     *
     * @param direction 方向词，如 "east"；须与用户输入完全一致（区分大小写）
     * @param neighbor 该方向通向的房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 取房间的短描述。
     *
     * @return 房间描述本身，不含出口信息
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 取房间的长描述，用于进入房间时向玩家展示。
     *
     * 格式为两行：第一行 {@code You are {描述}.}，第二行 {@code Exits: 方向1 方向2 ...}。
     *
     * @return 包含房间描述与全部出口方向的文本
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 把出口表拼成一行可显示的文本。
     *
     * 遍历 {@code exits} 的键集合（{@link HashMap} 不保证迭代顺序），
     * 因此同一房间多次打印时，出口的排列顺序可能不同，但集合内容一致。
     *
     * @return 以 "Exits:" 开头、方向词以空格分隔的字符串
     */
    private String getExitString()
    {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

    /**
     * 查询某个方向上的相邻房间。
     *
     * @param direction 方向词，如 "east"
     * @return 该方向通向的房间；没有这个出口时返回 null，
     *         调用方（{@link GoCommand}）据此给出“没有门”的提示
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }

    /**
     * 向房间添加一件物品。
     *
     * 只追加、不查重：同一件物品可以被重复放入（当前游戏没有这个场景，但保持
     * 行为简单）。物品列表的插入顺序就是 look 的展示顺序。
     *
     * @param item 待添加的物品；为 null 时抛出 NullPointerException
     */
    public void addItem(Item item)
    {
        items.add(Objects.requireNonNull(item, "item 不能为 null"));
    }

    /**
     * 取房间内的全部物品，按加入顺序返回。
     *
     * @return 只读的物品列表；对返回值的修改尝试会抛出
     *         UnsupportedOperationException
     */
    public List<Item> getItems()
    {
        return Collections.unmodifiableList(items);
    }

    /**
     * 按名称查找房间内的物品（不取出）。
     *
     * 只返回第一件同名物品。
     *
     * @param name 物品名，不能为 null
     * @return 找到的物品；房间中没有时返回 null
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
     * 从房间移除一件物品。
     *
     * @param item 待移除的物品，不能为 null
     * @return 移除成功返回 true；房间中不存在该物品时返回 false
     */
    public boolean removeItem(Item item)
    {
        return items.remove(Objects.requireNonNull(item, "item 不能为 null"));
    }

    /**
     * 取房间物品的单行描述。
     *
     * 空房间返回 "There is nothing here."；否则返回
     * "Items here: name (weight), ..."（按物品插入顺序）。
     *
     * @return 物品描述行
     */
    public String getItemString()
    {
        if (items.isEmpty()) {
            return "There is nothing here.";
        }
        return "Items here: " + formatItems(items);
    }

    /**
     * 把物品列表拼成 "name (weight), name (weight)" 形式；空列表返回 "none"。
     *
     * 供 {@link #getItemString()} 与 items 命令（描述玩家背包）复用，避免两处
     * 各写一遍格式。
     *
     * @param items 待描述的物品列表，不能为 null
     * @return 单行描述
     */
    public static String formatItems(List<Item> items)
    {
        Objects.requireNonNull(items, "items 不能为 null");
        if (items.isEmpty()) {
            return "none";
        }

        StringBuilder text = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                text.append(", ");
            }
            Item item = items.get(i);
            text.append(item.getName()).append(" (").append(item.getWeight()).append(")");
        }
        return text.toString();
    }
}
