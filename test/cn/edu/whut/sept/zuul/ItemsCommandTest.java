package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * {@link ItemsCommand} 的测试：空状态与带物品时的总览格式。
 */
class ItemsCommandTest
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
    void itemsReportsEmptyRoomAndInventory()
    {
        new ItemsCommand(null).execute(new GameContext(hall, out, new CommandWords()));

        assertEquals("Items here: none; total 0" + LS
                + "You carry: none; total 0 / 10" + LS, output());
    }

    @Test
    void itemsReportsItemsAndTotals()
    {
        hall.addItem(new Item("cookie", "a cookie", 1));
        hall.addItem(new Item("book", "a book", 3));

        GameContext context = new GameContext(hall, out, new CommandWords());
        context.getPlayer().take(new Item("pen", "a pen", 1));

        new ItemsCommand(null).execute(context);

        assertEquals("Items here: cookie (1), book (3); total 4" + LS
                + "You carry: pen (1); total 1 / 10" + LS, output());
    }

    @Test
    void itemsShowsCustomWeightLimit()
    {
        Player player = new Player("tester", hall, 5);
        player.take(new Item("pen", "a pen", 2));
        GameContext context = new GameContext(player, out, new CommandWords());

        new ItemsCommand(null).execute(context);

        assertEquals("Items here: none; total 0" + LS
                + "You carry: pen (2); total 2 / 5" + LS, output());
    }
}
