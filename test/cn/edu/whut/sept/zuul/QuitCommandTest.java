package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * {@link QuitCommand} 的行为测试：无参数结束游戏，带参数只提示。
 */
class QuitCommandTest
{
    private static final String LS = System.lineSeparator();

    private ByteArrayOutputStream buffer;
    private GameContext context;

    @BeforeEach
    void setUp()
    {
        buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        context = new GameContext(new Room("hall"), out, new CommandWords());
    }

    private String output()
    {
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void quitWithoutArgumentFinishesGame()
    {
        new QuitCommand(null).execute(context);

        assertEquals("", output());
        assertTrue(context.isFinished());
    }

    @Test
    void quitWithArgumentKeepsGameRunning()
    {
        new QuitCommand("now").execute(context);

        assertEquals("Quit what?" + LS, output());
        assertFalse(context.isFinished());
    }
}
