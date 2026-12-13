package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * {@link GameContext} 的状态与空值契约测试。
 */
class GameContextTest
{
    private PrintStream out;
    private CommandWords commands;
    private Room room;

    @BeforeEach
    void setUp()
    {
        out = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        commands = new CommandWords();
        room = new Room("hall");
    }

    @Test
    void finishSetsFinishedFlag()
    {
        GameContext context = new GameContext(room, out, commands);

        assertFalse(context.isFinished());
        context.finish();
        assertTrue(context.isFinished());
    }

    @Test
    void setCurrentRoomReplacesRoom()
    {
        GameContext context = new GameContext(room, out, commands);
        Room garden = new Room("garden");

        assertSame(room, context.getCurrentRoom());
        context.setCurrentRoom(garden);
        assertSame(garden, context.getCurrentRoom());
        assertEquals("garden", context.getCurrentRoom().getShortDescription());
    }

    @Test
    void constructorAndSetterRejectNulls()
    {
        assertThrows(NullPointerException.class, () -> new GameContext((Room) null, out, commands));
        assertThrows(NullPointerException.class, () -> new GameContext(room, null, commands));
        assertThrows(NullPointerException.class, () -> new GameContext(room, out, null));

        GameContext context = new GameContext(room, out, commands);
        assertThrows(NullPointerException.class, () -> context.setCurrentRoom(null));
        assertThrows(NullPointerException.class, () -> context.moveTo(null));
        assertFalse(context.stepBack(), "失败的 moveTo 不应压入历史");
    }

    @Test
    void moveToRecordsHistoryAndStepBackRestores()
    {
        GameContext context = new GameContext(room, out, commands);
        Room garden = new Room("garden");

        context.moveTo(garden);
        assertSame(garden, context.getCurrentRoom());

        assertTrue(context.stepBack());
        assertSame(room, context.getCurrentRoom());
    }

    @Test
    void stepBackWithoutHistoryReturnsFalse()
    {
        GameContext context = new GameContext(room, out, commands);

        assertFalse(context.stepBack());
        assertSame(room, context.getCurrentRoom());
    }
}
