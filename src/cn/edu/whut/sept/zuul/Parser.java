package cn.edu.whut.sept.zuul;

import java.util.Objects;
import java.util.Scanner;

/**
 * 输入解析器：把玩家键入的一行文本转换成一条 {@link Command}。
 *
 * 处理顺序固定为：打印提示符 → 从标准输入读一整行 → 切出前两个词 → 交给
 * {@link CommandWords#create(String, String)} 查表构造命令。本类只做
 * “文本到命令”的转换，不执行命令，也不判断合法性：首词未注册时由注册表
 * 返回 {@link UnknownCommand}。
 *
 * 解析规则：
 * <ul>
 *   <li>空行或全空白输入：首词为 null，查表返回 {@link UnknownCommand}，
 *       游戏回复“无法识别”；</li>
 *   <li>首词未注册：返回 {@link UnknownCommand}，第二词仍被保留；</li>
 *   <li>第三个词及以后：直接丢弃，只保留前两个词；</li>
 *   <li>不做大小写转换，命令词按原样查表（"Go" 不算合法命令）。</li>
 * </ul>
 *
 * 解析器的输入源在构造时固定为 {@link System#in}，提示符直接写标准输出，
 * 因此本类仍难以在单元测试中脱离标准流使用；这是后续可改进点。
 *
 * 扩展点：当前一次只保留两个词。将来支持 take/drop/eat 这类多词命令时，
 * 需要在此收集全部词，并把 {@link CommandWords} 的工厂类型换成
 * {@code Function<List<String>, Command>}，详见 CommandWords 的类注释。
 *
 * @author Michael Kölling and David J. Barnes
 * @author heeefiad（Javadoc 标注；配合命令对象化重构）
 * @version 1.0
 */
public class Parser
{
    /** 命令注册表：把首词映射为命令对象；与 {@link GameContext} 共享同一份。 */
    private final CommandWords commands;

    /** 标准输入的扫描器，整个游戏共用一个，避免反复创建。 */
    private final Scanner reader;

    /**
     * 创建解析器：保存命令注册表，并绑定标准输入。
     *
     * 构造完成后即持有 {@link System#in}，因此一个 Parser 实例对应一个输入流，
     * 生命周期与 {@link Game} 相同。构造器会立即校验注册表，为 null 时抛出
     * {@link NullPointerException}。
     *
     * @param commands 命令注册表，应与 {@link GameContext} 使用同一份；
     *                 为 null 时抛出 NullPointerException
     */
    public Parser(CommandWords commands)
    {
        this.commands = Objects.requireNonNull(commands, "commands 不能为 null");
        reader = new Scanner(System.in);
    }

    /**
     * 读取并解析一条命令。
     *
     * 先打印提示符 {@code "> "}，再读取整行；输入被切分为至多两个词，多余的词
     * 被忽略。首词交给注册表查表：命中则构造对应命令，未命中则返回
     * {@link UnknownCommand}，由它负责输出“无法识别”。
     *
     * @return 一条命令对象，永不为 null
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

        // 查表构造命令；首词未注册时由 CommandWords 返回 UnknownCommand。
        return commands.create(word1, word2);
    }
}
