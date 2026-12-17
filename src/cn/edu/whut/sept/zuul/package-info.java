/**
 * World of Zuul 文本冒险游戏的核心包。
 *
 * 本包实现一个简单的文本冒险游戏：玩家在若干房间组成的迷宫中移动，
 * 用 help 查看可用命令，用 look 查看房间物品，用 back 逐层回退，
 * 用 take/drop 拾取或丢弃物品，用 items 清点总量，用 eat 吃掉魔法饼干，
 * 用 quit 退出。
 *
 * 本包各类的职责：
 * <ul>
 *   <li>{@link Main}：程序入口，只负责创建并启动游戏；</li>
 *   <li>{@link Game}：装配迷宫与命令体系、驱动主循环；</li>
 *   <li>{@link GameContext}：当前房间、输出通道、命令词表与结束标志；</li>
 *   <li>{@link Parser}：把一行输入转换成 {@link Command}；</li>
 *   <li>{@link Command}：可执行命令的抽象基类；</li>
 *   <li>{@link GoCommand}、{@link HelpCommand}、{@link QuitCommand}、
 *       {@link UnknownCommand}、{@link LookCommand}、{@link BackCommand}、
 *       {@link TakeCommand}、{@link DropCommand}、{@link ItemsCommand}、
 *       {@link EatCommand}：各命令的具体行为；</li>
 *   <li>{@link Player}：姓名、当前房间、背包与负重上限。</li>
 *   <li>{@link CommandWords}：命令词到命令对象的注册表；</li>
 *   <li>{@link Room}：房间的描述、出口表与物品列表；</li>
 *   <li>{@link Item}：房间中可被查看（将来可被拾取）的物品。</li>
 * </ul>
 *
 * 命令处理已由 {@link Command} 子类承担，命令词到命令对象的映射由
 * {@link CommandWords} 注册表维护；新增命令只需新增子类并在注册表登记，
 * 无需修改 {@link Game}。示例代码的结构分析与改进说明见项目根目录的 REPORT.md。
 *
 * @author heeefiad
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;
