package cn.edu.whut.sept.zuul;

/**
 * 合法命令词的白名单。
 *
 * 本类是“游戏认识哪些动词”的唯一登记处：{@link Parser} 用它校验每条输入的
 * 首词，help 命令通过 {@link Parser#showCommands()} 用它打印命令列表。
 *
 * 白名单只决定“词是否合法”，不决定“词做什么”。新增一条命令时，除了在
 * {@link #validCommands} 中登记命令词，还必须在 {@code Game.processCommand()}
 * 中补上对应分支；两处漏改会分别造成“无法识别”和“静默无反应”。这份“词表在
 * 这里、行为在那里”的双重约定，是本工程最主要的设计缺陷。
 *
 * @author Michael Kölling and David J. Barnes
 * @author heeefiad（Javadoc 标注；原始实现见上）
 * @version 1.0
 */
public class CommandWords
{
    /**
     * 合法命令词表。
     *
     * 顺序即 help 的展示顺序；数组为 {@code static final}，所有实例共享同一份
     * 词表。加词即“让解析器接受该命令”，但真正执行仍需 Game 中的分支。
     */
    private static final String[] validCommands = {
            "go", "quit", "help"
    };

    /**
     * 创建命令词表。
     *
     * 词表是静态常量，本对象不保存额外状态；保留构造函数是为了将来支持从
     * 配置文件或构造参数注入不同的词表。
     */
    public CommandWords()
    {
        // 当前无需初始化实例状态。
    }

    /**
     * 判断一个词是否为合法命令词。
     *
     * 逐项比较，区分大小写；比较时以数组元素为调用者，因此参数为 null 时
     * 返回 false 而不会抛出 NullPointerException。
     *
     * @param aString 待校验的词，取自用户输入的首词，可能为 null
     * @return 该词在白名单中时返回 true，否则返回 false
     */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    /**
     * 打印全部合法命令词，供 help 命令展示。
     *
     * 输出到标准输出，命令词之间以两个空格分隔，末尾换行。
     */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
