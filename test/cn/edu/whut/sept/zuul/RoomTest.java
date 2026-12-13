package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * {@link Room} 物品列表的测试：增查、只读视图、插入顺序与 null 校验。
 */
class RoomTest
{
    @Test
    void addItemThenGetItemsContainsIt()
    {
        Room room = new Room("hall");
        Item cookie = new Item("cookie", "a chocolate chip cookie", 1);

        room.addItem(cookie);

        assertEquals(1, room.getItems().size());
        assertSame(cookie, room.getItems().get(0));
        assertEquals("cookie", room.getItems().get(0).getName());
    }

    @Test
    void getItemsIsReadOnly()
    {
        Room room = new Room("hall");
        room.addItem(new Item("book", "a dusty book", 2));

        List<Item> items = room.getItems();
        assertThrows(UnsupportedOperationException.class,
                () -> items.add(new Item("pen", "a pen", 1)));
    }

    @Test
    void getItemsKeepsInsertionOrder()
    {
        Room room = new Room("hall");
        room.addItem(new Item("cookie", "a cookie", 1));
        room.addItem(new Item("book", "a book", 2));
        room.addItem(new Item("pen", "a pen", 1));

        assertEquals(List.of("cookie", "book", "pen"),
                room.getItems().stream().map(Item::getName).toList());
    }

    @Test
    void addItemRejectsNull()
    {
        Room room = new Room("hall");

        assertThrows(NullPointerException.class, () -> room.addItem(null));
        assertTrue(room.getItems().isEmpty());
    }
}
