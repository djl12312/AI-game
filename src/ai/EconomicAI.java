package ai;

import core.GameAI;
import model.Building;
import model.GameState;
import model.Unit;

public class EconomicAI extends GameAI {

    public EconomicAI(String aiName, GameState gameState) {
        super(aiName, "경제형", gameState);
    }

    @Override
    protected void buildStructures() {
        System.out.println("🏗️ 경제형 건물 건설");

        // 금광 우선 건설
        if (gameState.getResource("나무") >= 60) {
            if (gameState.spendResource("나무", 60)) {
                gameState.addBuilding(new Building("금광", 60, "금", 20));
                System.out.println("   💰 금광 건설 완료 (금 생산 증대)");
            }
        }

        // 제재소 건설
        if (gameState.getResource("금") >= 70) {
            if (gameState.spendResource("금", 70)) {
                gameState.addBuilding(new Building("제재소", 70, "나무", 18));
                System.out.println("   🪵 제재소 건설 완료 (나무 생산 증대)");
            }
        }

        // 시장 건설 (자원 교환)
        if (gameState.getResource("나무") >= 80 && gameState.getResource("금") >= 50) {
            if (gameState.spendResource("나무", 80) && gameState.spendResource("금", 50)) {
                gameState.addBuilding(new Building("시장", 130, "교역", 0));
                System.out.println("   🏪 시장 건설 완료 (자원 교환 가능)");
            }
        }
    }

    @Override
    protected void recruitUnits() {
        System.out.println("👷 경제형 유닛 모집");

        // 일꾼 우선 생산
        while (gameState.getResource("식량") >= 15 && gameState.getResource("금") >= 30) {
            if (gameState.spendResource("식량", 15) && gameState.spendResource("금", 30)) {
                gameState.addUnit(new Unit("일꾼", 5, 10, 30));
                System.out.println("   👷 일꾼 모집 완료");
            } else {
                break;
            }
        }

        // 상인 생산 (경제 특화 유닛)
        if (gameState.getResource("금") >= 80 &&
                gameState.getBuildings().stream().anyMatch(b -> b.getType().equals("시장"))) {
            if (gameState.spendResource("금", 80)) {
                gameState.addUnit(new Unit("상인", 8, 12, 80));
                System.out.println("   🤝 상인 모집 완료 (자원 생산 증대)");
            }
        }

        // 최소한의 방어 유닛
        if (gameState.getUnits().size() >= 4 &&
                gameState.getUnits().stream().noneMatch(u -> u.getType().equals("경비병"))) {
            if (gameState.getResource("금") >= 45 && gameState.getResource("식량") >= 20) {
                if (gameState.spendResource("금", 45) && gameState.spendResource("식량", 20)) {
                    gameState.addUnit(new Unit("경비병", 18, 22, 45));
                    System.out.println("   🛡️ 경비병 모집 완료 (최소 방어)");
                }
            }
        }
    }

    @Override
    protected void executeMilitaryStrategy() {
        System.out.println("💼 경제 중심 군사 전략");

        if (isUnderAttack()) {
            System.out.println("   🚨 경제 시설 보호 모드");
            System.out.println("   - 중요 건물 주변 방어 집중");
            System.out.println("   - 일꾼 대피");
        } else {
            System.out.println("   😊 평화로운 발전 모드");
            System.out.println("   - 최소한의 경비 유지");
            System.out.println("   - 경제 활동 지속");

            // 자원 효율성 분석
            analyzeResourceEfficiency();
        }

        if (shouldScout()) {
            System.out.println("   🔍 교역 루트 탐사");
        }
    }

    private void analyzeResourceEfficiency() {
        System.out.println("   📊 자원 효율성 분석");
        int totalProduction = gameState.getBuildings().stream()
                .mapToInt(Building::getProduction)
                .sum();
        System.out.println("     총 생산량: " + totalProduction + "/턴");
    }

    @Override
    protected int calculateBuildingPriority(String buildingType) {
        return switch (buildingType) {
            case "금광" -> 100;
            case "제재소" -> 95;
            case "농장" -> 90;
            case "시장" -> 85;
            default -> 20;
        };
    }

    @Override
    protected int calculateUnitPriority(String unitType) {
        return switch (unitType) {
            case "일꾼" -> 100;
            case "상인" -> 90;
            case "경비병" -> 60;
            default -> 10;
        };
    }

    @Override
    protected boolean needsSpecialAction() {
        // 자원이 매우 풍부하거나 경제 목표 달성 시
        return gameState.getResource("금") > 300 ||
                gameState.getBuildings().size() >= 4;
    }

    @Override
    protected void executeSpecialAction() {
        System.out.println("💎 특별 행동: 경제 번영");

        // 자원 교환 (시장이 있는 경우)
        boolean hasMarket = gameState.getBuildings().stream()
                .anyMatch(b -> b.getType().equals("시장"));

        if (hasMarket) {
            System.out.println("   🔄 자원 최적화 교환");
            // 자원 밸런싱
            balanceResources();
        }

        // 고급 건물 건설
        if (gameState.getResource("금") >= 150 && gameState.getResource("나무") >= 100) {
            gameState.spendResource("금", 150);
            gameState.spendResource("나무", 100);
            gameState.addBuilding(new Building("은행", 250, "금", 35));
            System.out.println("   🏛️ 은행 건설 완료 (대폭 수입 증가)");
        }
    }

    private void balanceResources() {
        // 자원 균형 조정
        int gold = gameState.getResource("금");
        int wood = gameState.getResource("나무");
        int food = gameState.getResource("식량");

        if (gold > wood * 2) {
            // 금이 너무 많으면 나무로 교환
            gameState.spendResource("금", 40);
            gameState.addResource("나무", 30);
            System.out.println("     금 → 나무 교환");
        }

        if (wood > food * 3) {
            // 나무가 너무 많으면 식량으로 교환
            gameState.spendResource("나무", 30);
            gameState.addResource("식량", 25);
            System.out.println("     나무 → 식량 교환");
        }
    }
}