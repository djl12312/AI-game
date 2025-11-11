package model;

public class Unit {
    private String type;
    private int attack;
    private int defense;
    private int cost;

    public Unit(String type, int attack, int defense, int cost) {
        this.type = type;
        this.attack = attack;
        this.defense = defense;
        this.cost = cost;
    }

    public String getType() { return type; }
    public int getAttack() { return attack; }
    public int getDefense() { return defense; }
    public int getCost() { return cost; }

    @Override
    public String toString() {
        return String.format("%s(공격:%d, 방어:%d)", type, attack, defense);
    }
}