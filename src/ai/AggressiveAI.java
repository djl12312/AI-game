package ai;

import core.GameAI;
import model.Building;
import model.GameState;
import model.Unit;

public class AggressiveAI extends GameAI {
    public AggressiveAI(String aiName, GameState gameState) {
        super(aiName, "공격형", gameState);
    }

    @Override
    protected void buildStructures() {
        System.out.println("🏗️ 공격형 건물 건설");

        if (gameState.getResource("나무") >= 80 &&
                gameState.getBuildings().stream().noneMatch(b -> b.getType().equals("병영"))
        ) {
            if (gameState.spendResource("나무", 80)) {
                gameState.addBuilding(new Building("병영", 80, "식량", 10));
                System.out.println("   ⚔️ 병영 건설 완료 (유닛 생산 가속화)");
            }
        }

        if (gameState.getResource("나무") >= 60 && gameState.getResource("금") < 50) {
            if (gameState.spendResource("나무", 60)) {
                gameState.addBuilding(new Building("금광", 60, "금", 15));
                System.out.println("   💰 금광 건설 완료 (자금 확보)");
            }
        }
    }

    @Override
    protected void recruitUnits() {
        System.out.println("🛡️ 공격형 유닛 모집");

        // 공격 유닛 우선 생산
        while (gameState.getResource("금") >= 50 && gameState.getResource("식량") >= 20) {
            if (gameState.spendResource("금", 50) && gameState.spendResource("식량", 20)) {
                gameState.addUnit(new Unit("전사", 25, 10, 50));
                System.out.println("   ⚔️ 전사 모집 완료");
            } else {
                break;
            }
        }

        // 궁수 생산 (원거리 공격)
        if (gameState.getResource("금") >= 40 && gameState.getResource("나무") >= 20) {
            if (gameState.spendResource("금", 40) && gameState.spendResource("나무", 20)) {
                gameState.addUnit(new Unit("궁수", 20, 5, 40));
                System.out.println("   🏹 궁수 모집 완료");
            }
        }
    }

    @Override
    protected void executeMilitaryStrategy() {
        System.out.println("⚡ 공격적 군사 전략 실행");

        int totalUnits = gameState.getUnits().size();
        int attackPower = gameState.getUnits().stream()
                .mapToInt(Unit::getAttack)
                .sum();

        if (totalUnits >= 3) {
            System.out.println("   🎯 공격 부대 편성 (총 공격력: " + attackPower + ")");

            if (isUnderAttack()) {
                System.out.println("   🚨 반격 개시! 전 유닛 공격 모드");
            } else {
                System.out.println("   🗡️ 선제 공격 준비");
            }

            // 적극적인 정찰
            if (shouldScout()) {
                System.out.println("   👀 공격 루트 정찰");
            }
        } else {
            System.out.println("   ⏳ 공격 부대 규모 부족, 유닛 증강 필요");
        }
    }

    @Override
    protected int calculateBuildingPriority(String buildingType) {
        return switch (buildingType) {
            case "병영" -> 100;
            case "금광" -> 80;
            case "농장" -> 60;
            default -> 30;
        };
    }

    @Override
    protected int calculateUnitPriority(String unitType) {
        return switch (unitType) {
            case "전사" -> 100;
            case "궁수" -> 80;
            case "기병" -> 70;
            default -> 20;
        };
    }

    @Override
    protected boolean needsSpecialAction() {
        // 적이 많거나 자원이 풍부할 때 특별 행동 실행
        return gameState.getEnemies().size() > 2 || gameState.getResource("금") > 200;
    }

    @Override
    protected void executeSpecialAction() {
        System.out.println("🔥 특별 행동: 전면 공세");
        System.out.println("   - 모든 유닛 공격 명령");
        System.out.println("   - 추가 전사 긴급 모집");

        // 긴급 유닛 생산
        if (gameState.getResource("금") >= 100) {
            gameState.spendResource("금", 100);
            gameState.addUnit(new Unit("엘리트전사", 35, 15, 100));
            System.out.println("   ⭐ 엘리트 전사 모집 완료");
        }
    }
}