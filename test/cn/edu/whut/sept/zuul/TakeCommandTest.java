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
 * {@link TakeCommand} 的测试：缺参数、物品不存在、成功、超重。
 */
class TakeCommandTest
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

    private GameContext context()
    {
        return new GameContext(hall, out, new CommandWords());
    }

    @Test
    void takeWithoutArgumentAsksWhat()
    {
        new TakeCommand(null).execute(context());

        assertEquals("Take what?" + LS, output());
    }

    @Test
    void takeMissingItemReportsName()
    {
        new TakeCommand("cookie").execute(context());

        assertEquals("There is no cookie here." + LS, output());
    }

    @Test
    void takeMovesItemFromRoomToPlayer()
    {
        Item cookie = new Item("cookie", "a cookie", 1);
        hall.addItem(cookie);
        GameContext context = context();

        new TakeCommand("cookie").execute(context);

        assertEquals("You take the cookie." + LS, output());
        assertTrue(hall.getItems().isEmpty());
        assertEquals(1, context.getPlayer().getItems().size());
        assertSame(cookie, context.getPlayer().getItems().get(0));
    }

    @Test
    void takeTooHeavyKeepsItemInRoom()
    {
        Item book = new Item("book", "a book", 3);
        hall.addItem(book);
        GameContext context = new GameContext(new Player("tester", hall, 2), out, new CommandWords());

        new TakeCommand("book").execute(context);

        assertEquals("You cannot carry that much." + LS, output());
        assertEquals(1, hall.getItems().size());
        assertSame(book, hall.getItems().get(0));
        assertTrue(context.getPlayer().getItems().isEmpty());
    }

    @Test
    void takeUnpickableItemKeepsItInRoom()
    {
        Item plant = new Item("plant", "a potted plant", 5, false);
        hall.addItem(plant);
        GameContext context = context();

        new TakeCommand("plant").execute(context);

        assertEquals("You cannot pick that up." + LS, output());
        assertEquals(1, hall.getItems().size());
        assertSame(plant, hall.getItems().get(0));
        assertTrue(context.getPlayer().getItems().isEmpty());
    }
}
