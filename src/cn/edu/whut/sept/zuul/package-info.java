/**
 * World of Zuul 文本冒险游戏的核心包。
 *
 * 本包实现一个简单的文本冒险游戏：玩家在若干房间组成的迷宫中移动，
 * 用 help 查看可用命令，用 quit 退出。
 *
 * 本包各类的职责：
 * <ul>
 *   <li>{@link Main}：程序入口，只负责创建并启动游戏；</li>
 *   <li>{@link Game}：装配迷宫、驱动主循环、分派命令并保存当前房间；</li>
 *   <li>{@link Parser}：把一行输入转换成 {@link Command}；</li>
 *   <li>{@link Command}：命令值对象，只装命令词与第二词；</li>
 *   <li>{@link CommandWords}：合法命令词白名单；</li>
 *   <li>{@link Room}：房间的描述与出口表。</li>
 * </ul>
 *
 * 已知设计缺陷：命令分派由 {@code Game.processCommand()} 中的 if-else 链完成，
 * 新增命令必须修改 Game；命令词表与分派分支需要人工同步。改进方向见项目根目录
 * 的 REPORT.md。
 *
 * @author Michael Kölling and David J. Barnes
 * @author heeefiad（Javadoc 标注；原始实现见上）
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;
