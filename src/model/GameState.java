package model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class GameState {
    private Map<String, Integer> resources;
    private List<Unit> units;
    private List<Building> buildings;
    private List<Unit> enemies;
    private int turn;

    public GameState() {
        this.resources = new HashMap<>();
        this.units = new ArrayList<>();
        this.buildings = new ArrayList<>();
        this.enemies = new ArrayList<>();
        this.turn = 1;

        // 초기 자원 설정
        resources.put("금", 100);
        resources.put("나무", 100);
        resources.put("식량", 50);
    }

    // 자원 관리
    public int getResource(String type) {
        return resources.getOrDefault(type, 0);
    }

    public void addResource(String type, int amount) {
        resources.put(type, getResource(type) + amount);
    }

    public boolean spendResource(String type, int amount) {
        if (getResource(type) >= amount) {
            resources.put(type, getResource(type) - amount);
            return true;
        }
        return false;
    }

    // Getters and Setters
    public List<Unit> getUnits() { return units; }
    public List<Building> getBuildings() { return buildings; }
    public List<Unit> getEnemies() { return enemies; }
    public int getTurn() { return turn; }
    public void nextTurn() { turn++; }

    public void addUnit(Unit unit) { units.add(unit); }
    public void addBuilding(Building building) { buildings.add(building); }
    public void addEnemy(Unit enemy) { enemies.add(enemy); }

    public void displayStatus() {
        System.out.printf("턴 %d | 금: %d, 나무: %d, 식량: %d | 유닛: %d개, 건물: %d개%n",
                turn, getResource("금"), getResource("나무"), getResource("식량"),
                units.size(), buildings.size());
    }
}