package cn.edu.whut.sept.zuul;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * CommandWords 类的单元测试，校验合法命令的识别。
 */
public class CommandWordsTest
{
    private CommandWords words = new CommandWords();

    @Test
    public void testAllValidCommands()
    {
        assertTrue(words.isCommand("go"));
        assertTrue(words.isCommand("quit"));
        assertTrue(words.isCommand("help"));
        assertTrue(words.isCommand("look"));
        assertTrue(words.isCommand("back"));
        assertTrue(words.isCommand("take"));
        assertTrue(words.isCommand("drop"));
        assertTrue(words.isCommand("items"));
        assertTrue(words.isCommand("eat"));
    }

    @Test
    public void testInvalidCommands()
    {
        assertFalse(words.isCommand("fly"));
        assertFalse(words.isCommand(""));
        assertFalse(words.isCommand(null));
    }
}
