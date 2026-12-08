/**
 * "World of Zuul" 中的房间类。
 * 一个房间对象代表迷宫里的一个地点，它保存着房间的文字描述，
 * 以及通往其它房间的出口。出口以“方向 -> 相邻房间”的形式存放在一个 HashMap 中。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;

public class Room
{
    // 房间的文字描述，例如 "outside the main entrance of the university"
    private String description;
    // 存放该房间的所有出口：键是方向，值是该方向通向的房间
    private HashMap<String, Room> exits;

    /**
     * 构造一个房间，初始化它的描述并创建一个空的出口集合。
     * @param description 房间的文字描述
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
    }

    /**
     * 设置该房间在某个方向上的出口。
     * @param direction 出口的方向，例如 "east"
     * @param neighbor  该方向通向的相邻房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 获取房间的简短描述（只有描述文字，不含出口信息）。
     * @return 房间的简短描述
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 获取房间的完整描述，包含房间描述和所有出口方向。
     * @return 房间的完整描述
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 把所有出口方向拼成一个字符串，例如 "Exits: east south west"。
     * @return 由出口方向组成的字符串
     */
    private String getExitString()
    {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

    /**
     * 获取指定方向的出口房间。
     * @param direction 要查询的方向
     * @return 该方向通向的房间；如果该方向没有出口则返回 null
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }
}
