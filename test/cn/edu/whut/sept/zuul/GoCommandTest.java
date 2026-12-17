package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * {@link GoCommand} 的行为测试：缺参数、无出口、成功移动三种结局。
 */
class GoCommandTest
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
    void goWithoutDirectionReportsWhereAndKeepsRoom()
    {
        Room hall = context.getCurrentRoom();

        new GoCommand(null).execute(context);

        assertEquals("Go where?" + LS, output());
        assertSame(hall, context.getCurrentRoom());
    }

    @Test
    void goToMissingExitReportsNoDoorAndKeepsRoom()
    {
        Room hall = context.getCurrentRoom();

        new GoCommand("east").execute(context);

        assertEquals("There is no door!" + LS, output());
        assertSame(hall, context.getCurrentRoom());
    }

    @Test
    void goToExistingExitMovesAndPrintsNewRoom()
    {
        Room hall = context.getCurrentRoom();
        Room garden = new Room("garden");
        hall.setExit("east", garden);

        new GoCommand("east").execute(context);

        assertSame(garden, context.getCurrentRoom());
        assertEquals(garden.getLongDescription() + LS, output());
    }

    @Test
    void goToRoomWithItemsPrintsItemLine()
    {
        Room hall = context.getCurrentRoom();
        Room garden = new Room("garden");
        garden.addItem(new Item("cookie", "a cookie", 1));
        hall.setExit("east", garden);

        new GoCommand("east").execute(context);

        assertSame(garden, context.getCurrentRoom());
        assertEquals(garden.getLongDescription() + LS
                + "Items here: cookie (1)" + LS, output());
    }
}
