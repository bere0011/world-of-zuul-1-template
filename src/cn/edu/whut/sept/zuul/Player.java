/**
 * 玩家类。
 * 一个玩家对象保存玩家的姓名、当前所在的房间、随身携带的物品（背包），
 * 以及能携带的最大重量（负重上限）。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.List;

public class Player
{
    // 玩家姓名
    private String name;
    // 玩家当前所在的房间
    private Room currentRoom;
    // 玩家背包里的物品
    private List<Item> inventory;
    // 玩家能携带的最大重量（负重上限）
    private int maxCarryWeight;

    /**
     * 构造一个玩家，设置姓名、起始房间和默认负重上限。
     * @param name      玩家姓名
     * @param startRoom 起始房间
     */
    public Player(String name, Room startRoom)
    {
        this.name = name;
        this.currentRoom = startRoom;
        this.inventory = new ArrayList<>();
        this.maxCarryWeight = 10;  // 默认最多带 10kg
    }

    /**
     * 获取玩家姓名。
     * @return 玩家姓名
     */
    public String getName()
    {
        return name;
    }

    /**
     * 获取玩家当前所在的房间。
     * @return 当前房间
     */
    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    /**
     * 设置玩家当前所在的房间。
     * @param room 要设置的房间
     */
    public void setCurrentRoom(Room room)
    {
        currentRoom = room;
    }

    /**
     * 获取玩家背包里的所有物品。
     * @return 背包物品列表
     */
    public List<Item> getInventory()
    {
        return inventory;
    }

    /**
     * 获取玩家当前已携带的总重量。
     * @return 已携带的总重量
     */
    public int getCarriedWeight()
    {
        int total = 0;
        for (Item item : inventory) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 获取玩家的负重上限。
     * @return 负重上限
     */
    public int getMaxCarryWeight()
    {
        return maxCarryWeight;
    }

    /**
     * 玩家还能再携带多少重量。
     * @return 剩余可携带重量
     */
    public int getFreeWeight()
    {
        return maxCarryWeight - getCarriedWeight();
    }

    /**
     * 判断玩家是否拿得起这件物品（不超过负重上限）。
     * @param item 要拿的物品
     * @return 拿得起返回 true
     */
    public boolean canTake(Item item)
    {
        return getCarriedWeight() + item.getWeight() <= maxCarryWeight;
    }

    /**
     * 把一件物品放进背包（调用前应先用 canTake 判断）。
     * @param item 要拿的物品
     */
    public void take(Item item)
    {
        inventory.add(item);
    }

    /**
     * 从背包里取出指定名称的物品并返回。
     * @param name 物品名称
     * @return 被取出的物品；背包里没有则返回 null
     */
    public Item drop(String name)
    {
        for (Item item : inventory) {
            if (item.getName().equals(name)) {
                inventory.remove(item);
                return item;
            }
        }
        return null;
    }

    /**
     * 判断背包里是否有指定名称的物品。
     * @param name 物品名称
     * @return 有则返回 true
     */
    public boolean hasItem(String name)
    {
        for (Item item : inventory) {
            if (item.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 吃掉魔法饼干：如果背包里有饼干就吃掉，并让负重上限 +5kg。
     * @return 吃到了返回 true，没有饼干返回 false
     */
    public boolean eatCookie()
    {
        if (!hasItem("cookie")) {
            return false;
        }
        drop("cookie");
        maxCarryWeight += 5;
        return true;
    }
}
