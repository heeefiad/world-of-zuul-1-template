package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * {@link Player} 的背包与负重测试。
 */
class PlayerTest
{
    @Test
    void newPlayerStartsInRoomWithEmptyInventory()
    {
        Room hall = new Room("hall");
        Player player = new Player("tester", hall, 5);

        assertEquals("tester", player.getName());
        assertSame(hall, player.getCurrentRoom());
        assertTrue(player.getItems().isEmpty());
        assertEquals(0, player.getTotalWeight());
        assertEquals(5, player.getMaxWeight());
    }

    @Test
    void takeAddsItemAndUpdatesTotalWeight()
    {
        Player player = new Player("tester", new Room("hall"), 5);

        assertTrue(player.take(new Item("cookie", "a cookie", 1)));
        assertTrue(player.take(new Item("book", "a book", 3)));

        assertEquals(2, player.getItems().size());
        assertEquals(4, player.getTotalWeight());
    }

    @Test
    void takeRejectsItemOverLimit()
    {
        Player player = new Player("tester", new Room("hall"), 2);
        Item book = new Item("book", "a book", 3);

        assertFalse(player.canCarry(book));
        assertFalse(player.take(book));
        assertTrue(player.getItems().isEmpty());
        assertEquals(0, player.getTotalWeight());
    }

    @Test
    void dropRemovesAndReturnsItem()
    {
        Player player = new Player("tester", new Room("hall"), 5);
        Item cookie = new Item("cookie", "a cookie", 1);
        player.take(cookie);

        assertSame(cookie, player.drop("cookie"));
        assertTrue(player.getItems().isEmpty());
        assertEquals(0, player.getTotalWeight());
    }

    @Test
    void dropMissingReturnsNull()
    {
        Player player = new Player("tester", new Room("hall"), 5);

        assertNull(player.drop("cookie"));
    }

    @Test
    void increaseMaxWeightRaisesLimit()
    {
        Player player = new Player("tester", new Room("hall"), 10);

        player.increaseMaxWeight(5);

        assertEquals(15, player.getMaxWeight());
    }
}
