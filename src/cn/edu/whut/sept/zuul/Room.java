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
import java.util.ArrayList;
import java.util.List;

public class Room
{
    // 房间的文字描述，例如 "outside the main entrance of the university"
    private String description;
    // 存放该房间的所有出口：键是方向，值是该方向通向的房间
    private HashMap<String, Room> exits;
    // 存放在这个房间里的所有物品
    private List<Item> items;

    /**
     * 构造一个房间，初始化它的描述并创建一个空的出口集合。
     * @param description 房间的文字描述
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
        items = new ArrayList<>();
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

    /**
     * 往这个房间里放一个物品。
     * @param item 要放入的物品
     */
    public void addItem(Item item)
    {
        items.add(item);
    }

    /**
     * 获取这个房间里的所有物品。
     * @return 物品列表
     */
    public List<Item> getItems()
    {
        return items;
    }

    /**
     * 根据物品名称，从房间里拿走一个物品并返回。
     * 如果房间里没有这个名称的物品，则返回 null。
     * @param name 物品名称
     * @return 被拿走的物品；不存在则返回 null
     */
    public Item removeItem(String name)
    {
        for (Item item : items) {
            if (item.getName().equals(name)) {
                items.remove(item);
                return item;
            }
        }
        return null;
    }

    /**
     * 生成房间内所有物品的展示文字。
     * 房间为空时返回提示语。
     * @return 物品的展示文字
     */
    public String getItemsDescription()
    {
        if (items.isEmpty()) {
            return "This room contains no items.";
        }
        StringBuilder sb = new StringBuilder("Items in this room:");
        for (Item item : items) {
            sb.append("\n  ").append(item.toString());
        }
        return sb.toString();
    }
}
