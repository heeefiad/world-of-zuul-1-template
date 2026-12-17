package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * {@link HelpCommand} 的输出测试：命令词之间及末尾都必须保留两个空格。
 */
class HelpCommandTest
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
    void helpListsCommandsWithTwoTrailingSpaces()
    {
        new HelpCommand(null).execute(context);

        String expected = "You are lost. You are alone. You wander" + LS
                + "around at the university." + LS
                + LS
                + "Your command words are:" + LS
                + "go  quit  help  look  back  take  drop  items  eat  " + LS;

        assertEquals(expected, output());
        assertTrue(output().endsWith("eat  " + LS), "最后一个命令词后应有两个空格再换行");
    }
}
