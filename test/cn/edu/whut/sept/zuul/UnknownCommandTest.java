package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * {@link UnknownCommand} 的输出测试：提示文案必须与旧实现一致。
 */
class UnknownCommandTest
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

    @Test
    void unknownCommandPrintsHint()
    {
        new UnknownCommand("dance").execute(context);

        assertEquals("I don't know what you mean..." + LS,
                buffer.toString(StandardCharsets.UTF_8));
    }
}
