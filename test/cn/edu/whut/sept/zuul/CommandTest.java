package cn.edu.whut.sept.zuul;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Command 类的单元测试。
 */
public class CommandTest
{
    @Test
    public void testKnownCommandWithSecondWord()
    {
        Command c = new Command("go", "east");
        assertEquals("go", c.getCommandWord());
        assertEquals("east", c.getSecondWord());
        assertFalse(c.isUnknown());
        assertTrue(c.hasSecondWord());
    }

    @Test
    public void testKnownCommandWithoutSecondWord()
    {
        Command c = new Command("help", null);
        assertEquals("help", c.getCommandWord());
        assertNull(c.getSecondWord());
        assertFalse(c.isUnknown());
        assertFalse(c.hasSecondWord());
    }

    @Test
    public void testUnknownCommand()
    {
        Command c = new Command(null, null);
        assertTrue(c.isUnknown());
        assertNull(c.getCommandWord());
        assertFalse(c.hasSecondWord());
    }
}
