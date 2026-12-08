/**
 * 游戏中的物品类。
 * 每个物品有一个简短名称（用于命令匹配，如 "map"）、一段描述和一个重量。
 * 房间和玩家的背包里都可以存放物品。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;

public class Item
{
    // 物品的简短名称，命令里用它来指代物品，例如 "map"
    private String name;
    // 物品的描述文字，例如 "a campus map"
    private String description;
    // 物品的重量
    private int weight;

    /**
     * 构造一个物品。
     * @param name        物品名称
     * @param description 物品描述
     * @param weight      物品重量
     */
    public Item(String name, String description, int weight)
    {
        this.name = name;
        this.description = description;
        this.weight = weight;
    }

    /**
     * 获取物品名称。
     * @return 物品名称
     */
    public String getName()
    {
        return name;
    }

    /**
     * 获取物品描述。
     * @return 物品描述
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * 获取物品重量。
     * @return 物品重量
     */
    public int getWeight()
    {
        return weight;
    }

    /**
     * 返回物品的展示文字，例如 "a campus map (1kg)"。
     * @return 物品的展示文字
     */
    public String toString()
    {
        return description + " (" + weight + "kg)";
    }
}
