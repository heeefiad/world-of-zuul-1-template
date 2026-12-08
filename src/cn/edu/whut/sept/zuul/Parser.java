package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 输入解析器：把玩家键入的一行文本转换成一条 {@link Command}。
 *
 * 处理顺序固定为：打印提示符 → 从标准输入读一整行 → 切出前两个词 →
 * 委托 {@link CommandWords} 校验首词是否合法 → 构造并返回命令。本类只做
 * “文本到命令”的转换，不执行命令，也不保存游戏状态。
 *
 * 解析规则：
 * <ul>
 *   <li>空行或全空白输入：返回命令词为 null 的命令，游戏会回复“无法识别”；</li>
 *   <li>首词不在白名单中：同样返回命令词为 null 的命令，但第二词仍被保留；</li>
 *   <li>第三个词及以后：直接丢弃，只保留前两个词；</li>
 *   <li>不做大小写转换，命令词按原样比较（"Go" 不算合法命令）。</li>
 * </ul>
 *
 * 解析器的输入源在构造时固定为 {@link System#in}，这使本类难以在单元测试中
 * 脱离标准输入使用；把“输入通道”与“命令词表”分开，正是为后续替换输入方式
 * （图形界面、网络、脚本）留出的切口。
 *
 * @author Michael Kölling and David J. Barnes
 * @author heeefiad（Javadoc 标注；原始实现见上）
 * @version 1.0
 */
public class Parser
{
    /** 合法命令词白名单，用于校验首词，也用于 help 打印命令列表。 */
    private CommandWords commands;

    /** 标准输入的扫描器，整个游戏共用一个，避免反复创建。 */
    private Scanner reader;

    /**
     * 创建解析器：初始化命令词表，并绑定标准输入。
     *
     * 构造完成后即持有 {@link System#in}，因此一个 Parser 实例对应一个输入流，
     * 生命周期与 {@code Game} 相同。
     */
    public Parser()
    {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 读取并解析一条命令。
     *
     * 先打印提示符 {@code "> "}，再读取整行；输入被切分为至多两个词，多余的词
     * 被忽略。首词经 {@link CommandWords#isCommand(String)} 校验：合法则原样
     * 构造命令，不合法则构造命令词为 null 的命令（{@link Command#isUnknown()}
     * 为 true），由 {@code Game.processCommand()} 负责回复“无法识别”。
     *
     * 本方法不会阻塞在“输入是否合法”上：无论输入内容如何，都返回一个
     * 非 null 的命令对象，合法性通过命令词是否为 null 表达。
     *
     * @return 一条命令对象，永不为 null；无法识别时其命令词为 null
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        System.out.print("> ");

        inputLine = reader.nextLine();

        // 用新的 Scanner 只切这一行；若复用 reader，会打乱后续整行读取。
        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        if(commands.isCommand(word1)) {
            // 首词合法：保留原词，交给 Game 分派。
            return new Command(word1, word2);
        }
        else {
            // 首词不合法：命令词置 null，标记为“无法识别”。
            return new Command(null, word2);
        }
    }

    /**
     * 打印全部合法命令词，供 help 命令使用。
     *
     * 具体输出格式由 {@link CommandWords#showAll()} 决定。
     */
    public void showCommands()
    {
        commands.showAll();
    }
}
