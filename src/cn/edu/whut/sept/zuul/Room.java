package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;

/**
 * 迷宫中的一个房间。
 *
 * 每个房间保存两样数据：一段文字描述，以及一张“出口表”——方向词（如 "east"）
 * 到相邻房间对象的映射。房间之间通过出口表互相引用，整体构成一张有向图；
 * 出口不要求对称，连通关系完全由 {@code Game.createRooms()} 中的连线决定。
 *
 * 本类只负责房间自身的数据与出口查询：不保存玩家位置，不处理命令，也不知道
 * 自己在迷宫中的坐标。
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
     *         调用方（{@code Game.goRoom()}）据此给出“没有门”的提示
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }
}
