package cn.edu.whut.sept.zuul;

import org.junit.Test;
import java.io.ByteArrayInputStream;
import static org.junit.Assert.*;

/**
 * Parser 类的单元测试，通过重定向标准输入来验证命令解析。
 */
public class ParserTest
{
    private Parser parserWith(String input)
    {
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        return new Parser();
    }

    @Test
    public void testParseValidCommand()
    {
        Command c = parserWith("go east\n").getCommand();
        assertEquals("go", c.getCommandWord());
        assertEquals("east", c.getSecondWord());
        assertFalse(c.isUnknown());
    }

    @Test
    public void testParseUnknownCommand()
    {
        Command c = parserWith("fly high\n").getCommand();
        assertTrue(c.isUnknown());
        assertNull(c.getCommandWord());
    }

    @Test
    public void testParseCommandWithoutSecondWord()
    {
        Command c = parserWith("look\n").getCommand();
        assertEquals("look", c.getCommandWord());
        assertFalse(c.hasSecondWord());
    }
}
