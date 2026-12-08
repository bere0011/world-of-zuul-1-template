package cn.edu.whut.sept.zuul;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Item 类的单元测试。
 */
public class ItemTest
{
    @Test
    public void testGetters()
    {
        Item item = new Item("map", "a campus map", 1);
        assertEquals("map", item.getName());
        assertEquals("a campus map", item.getDescription());
        assertEquals(1, item.getWeight());
    }

    @Test
    public void testToString()
    {
        Item item = new Item("beer", "a cold beer", 2);
        assertEquals("a cold beer (2kg)", item.toString());
    }
}
