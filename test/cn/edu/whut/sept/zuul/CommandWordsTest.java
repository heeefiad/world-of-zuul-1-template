package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * {@link CommandWords} 的查表与顺序测试。
 */
class CommandWordsTest
{
    private final CommandWords words = new CommandWords();

    @Test
    void registeredWordsCreateMatchingCommands()
    {
        assertInstanceOf(GoCommand.class, words.create("go", null));
        assertInstanceOf(HelpCommand.class, words.create("help", null));
        assertInstanceOf(QuitCommand.class, words.create("quit", null));
    }

    @Test
    void unregisteredWordCreatesUnknownCommand()
    {
        assertInstanceOf(UnknownCommand.class, words.create("dance", "now"));
    }

    @Test
    void nullWordCreatesUnknownCommand()
    {
        assertInstanceOf(UnknownCommand.class, words.create(null, null));
    }

    @Test
    void wordsReturnsRegisteredWordsInOrderAndIsReadOnly()
    {
        assertEquals(List.of("go", "quit", "help", "look", "back", "take", "drop", "items", "eat"),
                List.copyOf(words.words()));
        assertThrows(UnsupportedOperationException.class, () -> words.words().add("look"));
    }
}
