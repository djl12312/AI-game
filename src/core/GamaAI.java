package core;

import model.Building;
import model.GameState;

public abstract class GameAI {
    protected GameState gameState;
    protected String aiName;
    protected String aiType;

    public GameAI(String aiName, String aiType, GameState gameState) {
        this.aiName = aiName;
        this.aiType = aiType;
        this.gameState = gameState;
    }

    public final void playTurn() {
        System.out.println("\n🤖 " + aiName + "(" + aiType + ")의 턴 시작");

        prepareTurn();

        analyzeGameState();

        manageResources();

        buildStructures();

        recruitUnits();

        executeMilitaryStrategy();

        if (needSpecialAction()) {
            executeSpecialAction();
        }

        finalizeTurn();

        System.out.println("✅ " + aiName + " 턴 완료");
        gameState.displayStatus();
    }

    private void prepareTurn() {
        System.out.println("🎯 턴 준비: 상태 점검");
    }

    protected void analyzeGameState() {
        System.out.println("📊 게임 상태 분석");
        System.out.println("   - 보유 자원: 금 " + gameState.getResource("금") +
                ", 나무 " + gameState.getResource("나무") +
                ", 식량 " + gameState.getResource("식량"));
        System.out.println("   - 보유 유닛: " + gameState.getUnits().size() + "개");
        System.out.println("   - 적 유닛: " + gameState.getEnemies().size() + "개");
    }

    protected void manageResources() {
        System.out.println("💰 자원 관리");

        // 건물로부터 자원 생산
        for (Building building : gameState.getBuildings()) {
            gameState.addResource(building.getResourceType(), building.getProduction());
            System.out.println("   - " + building + "에서 자원 생산");
        }
    }

    private void finalizeTurn() {
        gameState.nextTurn();
        System.out.println("🏁 턴 마무리 완료");
    }

    protected boolean needsSpecialAction() {
        return false; // 기본적으로 특별 행동 없음
    }

    protected void executeSpecialAction() {
        // 기본 구현 없음 - 하위 클래스에서 필요시 구현
    }

    protected boolean shouldScout() {
        return gameState.getTurn() % 3 == 0; // 3턴마다 정찰
    }

    protected boolean isUnderAttack() {
        return !gameState.getEnemies().isEmpty();
    }

    protected boolean hasEnoughDefenses() {
        int defensiveUnits = (int) gameState.getUnits().stream()
                .filter(unit -> unit.getDefense() > unit.getAttack())
                .count();
        return defensiveUnits >= gameState.getEnemies().size();
    }

    protected abstract void buildStructures();
    protected abstract void recruitUnits();
    protected abstract void executeMilitaryStrategy();

    protected abstract int calculateBuildingPriority(String buildingType);
    protected abstract int calculateUnitPriority(String unitType);

    public String getAiName() { return aiName; }
    public String getAiType() { return aiType; }
}