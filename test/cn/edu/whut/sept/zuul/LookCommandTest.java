package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * {@link LookCommand} 的输出测试：空房间、有物品、顺序稳定。
 */
class LookCommandTest
{
    private static final String LS = System.lineSeparator();

    private ByteArrayOutputStream buffer;
    private GameContext context;
    private Room hall;

    @BeforeEach
    void setUp()
    {
        buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        hall = new Room("hall");
        context = new GameContext(hall, out, new CommandWords());
    }

    private String output()
    {
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void lookInEmptyRoomPrintsDescriptionAndNothingHere()
    {
        new LookCommand(null).execute(context);

        assertEquals(hall.getLongDescription() + LS
                + "There is nothing here." + LS, output());
    }

    @Test
    void lookPrintsItemNamesAndWeights()
    {
        hall.addItem(new Item("cookie", "a cookie", 1));
        hall.addItem(new Item("book", "a book", 3));

        new LookCommand(null).execute(context);

        assertEquals(hall.getLongDescription() + LS
                + "Items here: cookie (1), book (3)" + LS, output());
    }

    @Test
    void lookKeepsItemOrderStable()
    {
        hall.addItem(new Item("book", "a book", 2));
        hall.addItem(new Item("cookie", "a cookie", 1));

        new LookCommand(null).execute(context);
        String first = output();

        buffer.reset();
        new LookCommand(null).execute(context);

        assertEquals(first, output());
        assertTrue(output().contains("Items here: book (2), cookie (1)"));
    }
}
