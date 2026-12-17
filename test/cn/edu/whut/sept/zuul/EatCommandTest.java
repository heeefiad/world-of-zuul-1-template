package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * {@link EatCommand} 的测试：缺参数、未携带、不可食用、吃掉魔法饼干提升上限。
 */
class EatCommandTest
{
    private static final String LS = System.lineSeparator();

    private ByteArrayOutputStream buffer;
    private PrintStream out;
    private GameContext context;

    @BeforeEach
    void setUp()
    {
        buffer = new ByteArrayOutputStream();
        out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        context = new GameContext(new Room("hall"), out, new CommandWords());
    }

    private String output()
    {
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void eatWithoutArgumentAsksWhat()
    {
        new EatCommand(null).execute(context);

        assertEquals("Eat what?" + LS, output());
    }

    @Test
    void eatItemNotCarriedReportsName()
    {
        new EatCommand("cookie").execute(context);

        assertEquals("You don't have cookie." + LS, output());
    }

    @Test
    void eatNonEdibleItemKeepsIt()
    {
        context.getPlayer().take(new Item("book", "a book", 3));

        new EatCommand("book").execute(context);

        assertEquals("You can't eat that." + LS, output());
        assertEquals(1, context.getPlayer().getItems().size());
        assertEquals(10, context.getPlayer().getMaxWeight());
    }

    @Test
    void eatMagicCookieRemovesItAndRaisesLimit()
    {
        context.getPlayer().take(new Item("cookie", "a magic cookie", 1, true, 5));

        new EatCommand("cookie").execute(context);

        assertEquals("You eat the cookie. Your carrying capacity is now 15." + LS, output());
        assertTrue(context.getPlayer().getItems().isEmpty());
        assertEquals(15, context.getPlayer().getMaxWeight());
    }
}
