package cn.edu.whut.sept.zuul;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Game 类的单元测试，验证初始房间和通过命令执行的移动逻辑。
 */
public class GameTest
{
    @Test
    public void testInitialRoomIsOutside()
    {
        Game game = new Game();
        Room room = game.getCurrentRoom();
        assertNotNull(room);
        assertTrue(room.getShortDescription().contains("outside"));
    }

    @Test
    public void testGoEastMovesToTheater()
    {
        Game game = new Game();
        Command goEast = new Command("go", "east");
        new GoCommand(game).execute(goEast);

        Room room = game.getCurrentRoom();
        assertTrue(room.getShortDescription().contains("lecture theater"));
    }

    @Test
    public void testGoToInvalidDirectionDoesNotMove()
    {
        Game game = new Game();
        Room before = game.getCurrentRoom();

        Command goNorth = new Command("go", "north");
        new GoCommand(game).execute(goNorth);

        // 撞墙，房间不变，也不应该记录历史
        assertSame(before, game.getCurrentRoom());
        assertFalse(game.hasRoomHistory());
    }

    @Test
    public void testBackWithoutHistoryStays()
    {
        Game game = new Game();
        Room before = game.getCurrentRoom();
        new BackCommand(game).execute(new Command("back", null));
        assertSame(before, game.getCurrentRoom());
    }
}
