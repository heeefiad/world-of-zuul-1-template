package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * {@link BackCommand} 的测试：起点边界、单层回退、多层回退。
 */
class BackCommandTest
{
    private static final String LS = System.lineSeparator();

    private ByteArrayOutputStream buffer;
    private GameContext context;
    private Room outside;
    private Room theater;
    private Room lab;

    @BeforeEach
    void setUp()
    {
        buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);

        outside = new Room("outside");
        theater = new Room("theater");
        lab = new Room("lab");
        outside.setExit("east", theater);
        theater.setExit("west", outside);
        theater.setExit("east", lab);
        lab.setExit("west", theater);

        context = new GameContext(outside, out, new CommandWords());
    }

    private String output()
    {
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void backAtStartPrintsBeginningAndKeepsRoom()
    {
        new BackCommand(null).execute(context);

        assertEquals("You are at the beginning." + LS, output());
        assertSame(outside, context.getCurrentRoom());
    }

    @Test
    void backReturnsToPreviousRoomAndPrintsDescription()
    {
        new GoCommand("east").execute(context);
        buffer.reset();

        new BackCommand(null).execute(context);

        assertSame(outside, context.getCurrentRoom());
        assertEquals(outside.getLongDescription() + LS, output());
    }

    @Test
    void backToRoomWithItemsPrintsItemLine()
    {
        outside.addItem(new Item("cookie", "a cookie", 1));
        new GoCommand("east").execute(context);
        buffer.reset();

        new BackCommand(null).execute(context);

        assertSame(outside, context.getCurrentRoom());
        assertEquals(outside.getLongDescription() + LS
                + "Items here: cookie (1)" + LS, output());
    }

    @Test
    void backWalksBackMultipleRoomsUntilStart()
    {
        new GoCommand("east").execute(context);
        new GoCommand("east").execute(context);

        buffer.reset();
        new BackCommand(null).execute(context);
        assertSame(theater, context.getCurrentRoom());
        assertEquals(theater.getLongDescription() + LS, output());

        buffer.reset();
        new BackCommand(null).execute(context);
        assertSame(outside, context.getCurrentRoom());
        assertEquals(outside.getLongDescription() + LS, output());

        buffer.reset();
        new BackCommand(null).execute(context);
        assertEquals("You are at the beginning." + LS, output());
        assertSame(outside, context.getCurrentRoom());
    }
}
