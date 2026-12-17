package cn.edu.whut.sept.zuul;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * 合法命令词与命令对象的注册表（工厂）。
 *
 * 取代原来的 {@code static String[]} 白名单：键是用户输入的命令词，值是
 * “用第二词构造命令对象”的工厂。{@link Parser} 不再判断合法性，只负责查表；
 * 查不到时返回 {@link UnknownCommand}，由它输出“无法识别”。
 *
 * 注册顺序即 help 的展示顺序（go、quit、help、look、back、take、drop、items、eat），
 * 因此这里必须使用 {@link LinkedHashMap}，不能换成 {@link java.util.HashMap}。
 *
 * 扩展点：当前工厂类型为 {@code Function<String, Command>}，只支持一个参数词。
 * 将来实现 take/drop/eat 这类多词命令时，应把类型改为
 * {@code Function<List<String>, Command>}，并让 {@link Parser#getCommand()}
 * 收集全部词；届时只需改动本类与 Parser，各命令的
 * {@link Command#execute(GameContext)} 签名保持不变。
 *
 * @author Michael Kölling and David J. Barnes
 * @author heeefiad（由白名单重构为命令工厂注册表）
 * @version 1.0
 */
public class CommandWords
{
    /** 命令词 → 命令工厂；插入顺序决定 help 的展示顺序。 */
    private final Map<String, Function<String, Command>> registry = new LinkedHashMap<>();

    /**
     * 创建注册表并登记全部合法命令。
     *
     * 新增命令时只需在此登记一行：命令词与对应命令类的构造器引用。
     */
    public CommandWords()
    {
        registry.put("go", GoCommand::new);
        registry.put("quit", QuitCommand::new);
        registry.put("help", HelpCommand::new);
        registry.put("look", LookCommand::new);
        registry.put("back", BackCommand::new);
        registry.put("take", TakeCommand::new);
        registry.put("drop", DropCommand::new);
        registry.put("items", ItemsCommand::new);
        registry.put("eat", EatCommand::new);
    }

    /**
     * 按命令词查表构造命令。
     *
     * 首词为 null（空行）或未注册时返回 {@link UnknownCommand}，因此调用方
     * 无需再判断合法性，也不会拿到 null。
     *
     * @param word 命令词（用户输入的首词），可能为 null
     * @param secondWord 第二词（参数），可能为 null
     * @return 对应的命令对象，永不为 null；无法识别时为 {@link UnknownCommand}
     */
    public Command create(String word, String secondWord)
    {
        Function<String, Command> factory = registry.get(word);
        if (factory == null) {
            return new UnknownCommand(secondWord);
        }
        return factory.apply(secondWord);
    }

    /**
     * 取全部合法命令词，按注册顺序返回。
     *
     * @return 只读的命令词集合，供 help 展示
     */
    public Collection<String> words()
    {
        return Collections.unmodifiableCollection(registry.keySet());
    }
}
