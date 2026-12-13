package cn.edu.whut.sept.zuul;

import java.util.Objects;

/**
 * 房间中的一件物品：名称、描述与重量。
 *
 * 名称必须是单个小写单词（不含空白字符），例如 "cookie"、"book"。这一限制是
 * 为了让 take/drop 等命令继续沿用当前“命令词 + 第二词”的语法：若名称含空格，
 * "take magic cookie" 这类输入就无法用单个 secondWord 表达。将来若确实需要多词
 * 名称，必须先把命令参数模型改成列表（见 {@link CommandWords} 的扩展点说明）。
 *
 * 重量为正整数，单位由调用方约定；{@code items} 命令将来会用它统计总重。
 *
 * 本类不可变：三个字段都是 final，且没有 setter。物品在房间之间移动时，移动的是
 * 引用，而不是修改物品本身。
 *
 * @author heeefiad
 * @version 1.0
 */
public final class Item
{
    /** 物品名：单个小写单词，如 "cookie"、"book"。 */
    private final String name;

    /** 一句话描述，如 "a chocolate chip cookie"。 */
    private final String description;

    /** 重量，正整数；单位由调用方约定。 */
    private final int weight;

    /**
     * 创建一件物品。
     *
     * @param name 物品名，必须是非空、不含空白字符的单词（如 "cookie"）
     * @param description 一句话描述
     * @param weight 重量，必须为正整数
     * @throws NullPointerException name 或 description 为 null 时
     * @throws IllegalArgumentException name 为空或含空白字符、weight 非正时
     */
    public Item(String name, String description, int weight)
    {
        this.name = Objects.requireNonNull(name, "name 不能为 null");
        this.description = Objects.requireNonNull(description, "description 不能为 null");

        if (name.isEmpty() || name.chars().anyMatch(Character::isWhitespace)) {
            throw new IllegalArgumentException("name 必须是非空单词: " + name);
        }
        if (weight <= 0) {
            throw new IllegalArgumentException("weight 必须为正整数: " + weight);
        }

        this.weight = weight;
    }

    /**
     * 取物品名。
     *
     * @return 单词形式的物品名
     */
    public String getName()
    {
        return name;
    }

    /**
     * 取物品描述。
     *
     * @return 一句话描述
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * 取物品重量。
     *
     * @return 正整数重量
     */
    public int getWeight()
    {
        return weight;
    }
}
