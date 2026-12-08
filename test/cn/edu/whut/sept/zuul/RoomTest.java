package cn.edu.whut.sept.zuul;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Room 类的单元测试，覆盖出口、描述和物品管理。
 */
public class RoomTest
{
    @Test
    public void testSetAndGetExit()
    {
        Room a = new Room("room A");
        Room b = new Room("room B");
        a.setExit("east", b);
        assertSame(b, a.getExit("east"));
        assertNull(a.getExit("west"));
    }

    @Test
    public void testDescriptions()
    {
        Room r = new Room("a nice room");
        assertEquals("a nice room", r.getShortDescription());
        assertTrue(r.getLongDescription().contains("a nice room"));
        assertTrue(r.getLongDescription().contains("Exits:"));
    }

    @Test
    public void testAddAndRemoveItem()
    {
        Room r = new Room("room");
        assertTrue(r.getItems().isEmpty());

        Item map = new Item("map", "a map", 1);
        r.addItem(map);
        assertEquals(1, r.getItems().size());
        assertTrue(r.getItemsDescription().contains("a map"));

        Item removed = r.removeItem("map");
        assertSame(map, removed);
        assertTrue(r.getItems().isEmpty());

        // 移除一个不存在的物品，应返回 null
        assertNull(r.removeItem("nonexistent"));
    }

    @Test
    public void testEmptyRoomItemsDescription()
    {
        Room r = new Room("empty room");
        assertTrue(r.getItemsDescription().contains("no items"));
    }
}
