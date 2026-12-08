package cn.edu.whut.sept.zuul;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Player 类的单元测试，覆盖背包、负重限制和吃饼干。
 */
public class PlayerTest
{
    @Test
    public void testInitialState()
    {
        Room start = new Room("start room");
        Player p = new Player("Hero", start);

        assertEquals("Hero", p.getName());
        assertSame(start, p.getCurrentRoom());
        assertTrue(p.getInventory().isEmpty());
        assertEquals(0, p.getCarriedWeight());
        assertEquals(10, p.getMaxCarryWeight());
        assertEquals(10, p.getFreeWeight());
    }

    @Test
    public void testTakeAndDrop()
    {
        Room r = new Room("room");
        Player p = new Player("Hero", r);
        Item map = new Item("map", "a map", 1);

        assertTrue(p.canTake(map));
        p.take(map);

        assertEquals(1, p.getInventory().size());
        assertTrue(p.hasItem("map"));
        assertEquals(1, p.getCarriedWeight());
        assertEquals(9, p.getFreeWeight());

        Item dropped = p.drop("map");
        assertSame(map, dropped);
        assertFalse(p.hasItem("map"));
        assertEquals(0, p.getCarriedWeight());

        // 再次丢弃同一件（已经不在背包里），应返回 null
        assertNull(p.drop("map"));
    }

    @Test
    public void testWeightLimitBlocksOverweightItem()
    {
        Player p = new Player("Hero", new Room("r"));
        Item computer = new Item("computer", "a heavy computer", 12);

        // 12kg 超过默认 10kg 上限，拿不动
        assertFalse(p.canTake(computer));
    }

    @Test
    public void testWeightLimitAccumulates()
    {
        Player p = new Player("Hero", new Room("r"));
        p.take(new Item("a", "item a", 9));
        assertEquals(9, p.getCarriedWeight());

        // 9 + 2 = 11 > 10，拿不动
        assertFalse(p.canTake(new Item("b", "item b", 2)));
        // 9 + 1 = 10，刚好拿得动
        assertTrue(p.canTake(new Item("c", "item c", 1)));
    }

    @Test
    public void testEatCookieIncreasesCapacity()
    {
        Player p = new Player("Hero", new Room("r"));

        // 没饼干时吃不到
        assertFalse(p.eatCookie());
        assertEquals(10, p.getMaxCarryWeight());

        p.take(new Item("cookie", "a magic cookie", 1));
        assertTrue(p.hasItem("cookie"));

        assertTrue(p.eatCookie());
        assertEquals(15, p.getMaxCarryWeight());
        assertFalse(p.hasItem("cookie"));   // 饼干被吃掉了
        assertEquals(0, p.getCarriedWeight());

        // 已经没有饼干了
        assertFalse(p.eatCookie());
    }

    @Test
    public void testEatCookieEnablesHeavyItem()
    {
        Player p = new Player("Hero", new Room("r"));
        Item computer = new Item("computer", "a heavy computer", 12);

        assertFalse(p.canTake(computer));       // 上限 10，拿不动
        p.take(new Item("cookie", "a magic cookie", 1));
        p.eatCookie();                          // 上限变 15
        assertTrue(p.canTake(computer));        // 现在拿得动了
    }

    @Test
    public void testSetCurrentRoom()
    {
        Room a = new Room("a");
        Room b = new Room("b");
        Player p = new Player("Hero", a);
        p.setCurrentRoom(b);
        assertSame(b, p.getCurrentRoom());
    }
}
