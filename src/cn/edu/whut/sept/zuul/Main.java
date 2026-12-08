package cn.edu.whut.sept.zuul;

/**
 * 程序入口。
 *
 * 只做两件事：创建 {@link Game} 实例、调用 {@link Game#play()} 启动游戏。
 * 入口刻意保持极简，不包含任何游戏逻辑，使测试代码或其他启动方式
 * （例如将来的图形界面）可以直接复用 {@link Game}。
 *
 * 输出流在这里注入：{@code System.out} 只在入口出现一次，{@link Game} 内部
 * 不再直接引用标准输出。
 *
 * @author Michael Kölling and David J. Barnes
 * @author heeefiad（Javadoc 标注；原始实现见上）
 * @version 1.0
 */
public class Main
{
    /**
     * 私有构造器：入口类不应被实例化，全部逻辑由静态的 {@link #main(String[])} 完成。
     */
    private Main()
    {
    }

    /**
     * 启动 World of Zuul。
     *
     * @param args 命令行参数，本程序未使用
     */
    public static void main(String[] args)
    {
        Game game = new Game(System.out);
        game.play();
    }
}
