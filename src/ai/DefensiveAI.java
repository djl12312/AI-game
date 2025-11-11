package ai;

import core.GameAI;
import model.Building;
import model.GameState;
import model.Unit;

public class DefensiveAI extends GameAI {

    public DefensiveAI(String aiName, GameState gameState) {
        super(aiName, "방어형", gameState);
    }

    @Override
    protected void buildStructures() {
        System.out.println("🏗️ 방어형 건물 건설");

        // 성벽 우선 건설
        if (gameState.getResource("나무") >= 100 &&
                gameState.getBuildings().stream().noneMatch(b -> b.getType().equals("성벽"))) {

            if (gameState.spendResource("나무", 100)) {
                gameState.addBuilding(new Building("성벽", 100, "방어력", 0));
                System.out.println("   🏰 성벽 건설 완료 (방어력 증가)");
            }
        }

        // 농장 건설 (안정적 식량 공급)
        if (gameState.getResource("나무") >= 50) {
            if (gameState.spendResource("나무", 50)) {
                gameState.addBuilding(new Building("농장", 50, "식량", 12));
                System.out.println("   🌾 농장 건설 완료 (식량 안정화)");
            }
        }

        // 감시탑 건설
        if (gameState.getResource("나무") >= 40 && gameState.getEnemies().size() > 0) {
            if (gameState.spendResource("나무", 40)) {
                gameState.addBuilding(new Building("감시탑", 40, "정보", 0));
                System.out.println("   🗼 감시탑 건설 완료 (조기 경보)");
            }
        }
    }

    @Override
    protected void recruitUnits() {
        System.out.println("🛡️ 방어형 유닛 모집");

        // 방어 유닛 우선 생산
        while (gameState.getResource("금") >= 60 && gameState.getResource("식량") >= 25) {
            if (gameState.spendResource("금", 60) && gameState.spendResource("식량", 25)) {
                gameState.addUnit(new Unit("방패병", 15, 30, 60));
                System.out.println("   🛡️ 방패병 모집 완료");
            } else {
                break;
            }
        }

        // 치료사 생산 (지원 유닛)
        if (gameState.getResource("금") >= 70 && gameState.getUnits().size() >= 2) {
            if (gameState.spendResource("금", 70)) {
                gameState.addUnit(new Unit("치료사", 5, 20, 70));
                System.out.println("   ⚕️ 치료사 모집 완료");
            }
        }
    }

    @Override
    protected void executeMilitaryStrategy() {
        System.out.println("🛡️ 방어적 군사 전략 실행");

        int defensePower = gameState.getUnits().stream()
                .mapToInt(Unit::getDefense)
                .sum();

        System.out.println("   🏰 방어 진지 구축 (총 방어력: " + defensePower + ")");

        if (isUnderAttack()) {
            System.out.println("   🚨 방어 태세 강화!");
            if (!hasEnoughDefenses()) {
                System.out.println("   ⚠️ 방어력 부족, 긴급 증원 필요");
            } else {
                System.out.println("   ✅ 방어 준비 완료");
            }
        } else {
            System.out.println("   😌 평시 경계 태세 유지");

            if (shouldScout()) {
                System.out.println("   👁️ 주변 정찰 (방어 목적)");
            }
        }
    }

    @Override
    protected int calculateBuildingPriority(String buildingType) {
        return switch (buildingType) {
            case "성벽" -> 100;
            case "농장" -> 90;
            case "감시탑" -> 80;
            default -> 40;
        };
    }

    @Override
    protected int calculateUnitPriority(String unitType) {
        return switch (unitType) {
            case "방패병" -> 100;
            case "치료사" -> 90;
            case "궁수" -> 70;
            default -> 30;
        };
    }

    @Override
    protected boolean hasEnoughDefenses() {
        int totalDefense = gameState.getUnits().stream()
                .mapToInt(Unit::getDefense)
                .sum();
        return totalDefense >= gameState.getEnemies().size() * 20;
    }

    @Override
    protected boolean needsSpecialAction() {
        // 심각한 위협이 있거나 방어 준비가 완료되었을 때
        return gameState.getEnemies().size() > 3 ||
                (gameState.getUnits().size() >= 5 && !isUnderAttack());
    }

    @Override
    protected void executeSpecialAction() {
        if (isUnderAttack()) {
            System.out.println("⛑️ 특별 행동: 비상 방어");
            System.out.println("   - 모든 유닛 방어 진지로 집결");
            System.out.println("   - 긴급 방어 시설 구축");
        } else {
            System.out.println("🔧 특별 행동: 요새화");
            System.out.println("   - 방어 시설 강화");
            System.out.println("   - 자원 비축");

            // 추가 자원 생산
            gameState.addResource("금", 50);
            gameState.addResource("나무", 30);
            System.out.println("   📦 비상 자원 확보 완료");
        }
    }
}