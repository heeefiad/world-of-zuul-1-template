package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * {@link DropCommand} 的测试：缺参数、未携带、成功放回。
 */
class DropCommandTest
{
    private static final String LS = System.lineSeparator();

    private ByteArrayOutputStream buffer;
    private PrintStream out;
    private Room hall;

    @BeforeEach
    void setUp()
    {
        buffer = new ByteArrayOutputStream();
        out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        hall = new Room("hall");
    }

    private String output()
    {
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void dropWithoutArgumentAsksWhat()
    {
        new DropCommand(null).execute(new GameContext(hall, out, new CommandWords()));

        assertEquals("Drop what?" + LS, output());
    }

    @Test
    void dropMissingItemReportsName()
    {
        new DropCommand("cookie").execute(new GameContext(hall, out, new CommandWords()));

        assertEquals("You don't have cookie." + LS, output());
    }

    @Test
    void dropMovesItemFromPlayerToRoom()
    {
        GameContext context = new GameContext(hall, out, new CommandWords());
        Item cookie = new Item("cookie", "a cookie", 1);
        context.getPlayer().take(cookie);

        new DropCommand("cookie").execute(context);

        assertEquals("You drop the cookie." + LS, output());
        assertTrue(context.getPlayer().getItems().isEmpty());
        assertEquals(1, hall.getItems().size());
        assertSame(cookie, hall.getItems().get(0));
    }
}
