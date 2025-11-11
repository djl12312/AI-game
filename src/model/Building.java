package model;

public class Building {
    private String type;
    private int cost;
    private String resourceType;
    private int production;

    public Building(String type, int cost, String resourceType, int production) {
        this.type = type;
        this.cost = cost;
        this.resourceType = resourceType;
        this.production = production;
    }

    public String getType() { return type; }
    public int getCost() { return cost; }
    public String getResourceType() { return resourceType; }
    public int getProduction() { return production; }

    @Override
    public String toString() {
        return String.format("%s(%s +%d/턴)", type, resourceType, production);
    }
}