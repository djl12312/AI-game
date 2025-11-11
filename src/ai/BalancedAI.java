package ai;

import core.GameAI;
import model.Building;
import model.GameState;
import model.Unit;

public class BalancedAI extends GameAI {

    public BalancedAI(String aiName, GameState gameState) {
        super(aiName, "균형형", gameState);
    }

    @Override
    protected void buildStructures() {
        System.out.println("🏗️ 균형형 건물 건설");

        // 현재 상황에 따른 적응적 건설
        int currentTurn = gameState.getTurn();

        if (currentTurn <= 3) {
            // 초기: 경제 기반 구축
            buildEconomicStructures();
        } else if (gameState.getEnemies().size() > 1) {
            // 위협 상황: 방어 건물 우선
            buildDefensiveStructures();
        } else if (gameState.getResource("금") > 150) {
            // 자원 여유: 공격 준비
            buildMilitaryStructures();
        } else {
            // 기본: 경제와 방어 균형
            buildBalancedStructures();
        }
    }

    private void buildEconomicStructures() {
        if (gameState.getResource("나무") >= 60) {
            gameState.spendResource("나무", 60);
            gameState.addBuilding(new Building("금광", 60, "금", 15));
            System.out.println("   💰 초기 경제 기반: 금광 건설");
        }
    }

    private void buildDefensiveStructures() {
        if (gameState.getResource("나무") >= 80) {
            gameState.spendResource("나무", 80);
            gameState.addBuilding(new Building("방어탑", 80, "방어", 0));
            System.out.println("   🗼 위기 대응: 방어탑 건설");
        }
    }

    private void buildMilitaryStructures() {
        if (gameState.getResource("나무") >= 70) {
            gameState.spendResource("나무", 70);
            gameState.addBuilding(new Building("훈련소", 70, "식량", 8));
            System.out.println("   ⚔️ 공세 준비: 훈련소 건설");
        }
    }

    private void buildBalancedStructures() {
        // 현재 부족한 자원을 생산하는 건물 우선
        if (gameState.getResource("식량") < 30 && gameState.getResource("나무") >= 50) {
            gameState.spendResource("나무", 50);
            gameState.addBuilding(new Building("농장", 50, "식량", 12));
            System.out.println("   🌾 균형 조정: 농장 건설");
        }
    }

    @Override
    protected void recruitUnits() {
        System.out.println("⚖️ 균형형 유닛 모집");

        // 현재 상황에 따른 유닛 조합
        analyzeUnitNeeds();

        int workers = (int) gameState.getUnits().stream()
                .filter(u -> u.getType().contains("일꾼"))
                .count();
        int soldiers = (int) gameState.getUnits().stream()
                .filter(u -> u.getAttack() > u.getDefense())
                .count();
        int defenders = (int) gameState.getUnits().stream()
                .filter(u -> u.getDefense() > u.getAttack())
                .count();

        // 적응적 유닛 생산
        if (workers < 2) {
            recruitWorker();
        } else if (isUnderAttack() && defenders < soldiers) {
            recruitDefender();
        } else if (!isUnderAttack() && soldiers < 3) {
            recruitAttacker();
        } else {
            recruitSupportUnit();
        }
    }

    private void analyzeUnitNeeds() {
        System.out.println("   📊 유닛 구성 분석");
        long totalUnits = gameState.getUnits().size();
        long attackers = gameState.getUnits().stream()
                .filter(u -> u.getAttack() > u.getDefense())
                .count();
        long defenders = gameState.getUnits().stream()
                .filter(u -> u.getDefense() >= u.getAttack())
                .count();

        System.out.printf("     총 유닛: %d, 공격형: %d, 방어형: %d%n",
                totalUnits, attackers, defenders);
    }

    private void recruitWorker() {
        if (gameState.getResource("금") >= 35 && gameState.getResource("식량") >= 15) {
            gameState.spendResource("금", 35);
            gameState.spendResource("식량", 15);
            gameState.addUnit(new Unit("숙련일꾼", 8, 15, 35));
            System.out.println("   👷 숙련일꾼 모집 (경제 강화)");
        }
    }

    private void recruitDefender() {
        if (gameState.getResource("금") >= 55 && gameState.getResource("식량") >= 20) {
            gameState.spendResource("금", 55);
            gameState.spendResource("식량", 20);
            gameState.addUnit(new Unit("중장보병", 18, 28, 55));
            System.out.println("   🛡️ 중장보병 모집 (방어 강화)");
        }
    }

    private void recruitAttacker() {
        if (gameState.getResource("금") >= 50 && gameState.getResource("식량") >= 18) {
            gameState.spendResource("금", 50);
            gameState.spendResource("식량", 18);
            gameState.addUnit(new Unit("정예병", 22, 16, 50));
            System.out.println("   ⚔️ 정예병 모집 (공격 강화)");
        }
    }

    private void recruitSupportUnit() {
        if (gameState.getResource("금") >= 65) {
            gameState.spendResource("금", 65);
            gameState.addUnit(new Unit("지원병", 12, 20, 65));
            System.out.println("   🏥 지원병 모집 (종합 지원)");
        }
    }

    @Override
    protected void executeMilitaryStrategy() {
        System.out.println("⚖️ 균형잡힌 군사 전략");

        // 상황에 따른 전략 선택
        if (isUnderAttack()) {
            executeDefensiveStrategy();
        } else if (gameState.getUnits().size() >= 5) {
            executeOffensiveStrategy();
        } else {
            executeDevelopmentStrategy();
        }
    }

    private void executeDefensiveStrategy() {
        System.out.println("   🛡️ 방어 우선 전략");
        System.out.println("   - 핵심 시설 보호");
        System.out.println("   - 유닛 집중 배치");

        if (!hasEnoughDefenses()) {
            System.out.println("   ⚠️ 긴급 방어 증강 필요");
        }
    }

    private void executeOffensiveStrategy() {
        System.out.println("   ⚔️ 공세적 전략");
        System.out.println("   - 선제 공격 준비");
        System.out.println("   - 적 약점 공략");

        if (shouldScout()) {
            System.out.println("   👀 공격 경로 정찰");
        }
    }

    private void executeDevelopmentStrategy() {
        System.out.println("   📈 발전 중심 전략");
        System.out.println("   - 안정적 성장 추구");
        System.out.println("   - 기회 포착 대기");
    }

    @Override
    protected int calculateBuildingPriority(String buildingType) {
        // 현재 상황에 따른 동적 우선순위 계산
        if (isUnderAttack()) {
            return switch (buildingType) {
                case "방어탑", "성벽" -> 100;
                case "병영" -> 80;
                default -> 30;
            };
        } else {
            return switch (buildingType) {
                case "금광" -> 90;
                case "농장" -> 85;
                case "훈련소" -> 70;
                default -> 50;
            };
        }
    }

    @Override
    protected int calculateUnitPriority(String unitType) {
        // 현재 유닛 구성에 따른 우선순위
        long currentAttackers = gameState.getUnits().stream()
                .filter(u -> u.getAttack() > u.getDefense())
                .count();
        long currentDefenders = gameState.getUnits().stream()
                .filter(u -> u.getDefense() > u.getAttack())
                .count();

        if (currentAttackers > currentDefenders + 2) {
            // 공격 유닛이 너무 많음 - 방어 유닛 우선
            return switch (unitType) {
                case "중장보병", "방패병" -> 90;
                case "지원병" -> 70;
                default -> 40;
            };
        } else {
            // 균형있는 구성
            return 60;
        }
    }

    @Override
    protected boolean needsSpecialAction() {
        // 복합적인 조건으로 특별 행동 결정
        return (gameState.getTurn() % 5 == 0) || // 5턴마다
                (gameState.getResource("금") > 200) || // 자원 풍부
                (gameState.getEnemies().size() > 3) || // 심각한 위협
                (gameState.getUnits().size() >= 6); // 충분한 병력
    }

    @Override
    protected void executeSpecialAction() {
        System.out.println("🌟 특별 행동: 상황 적응");

        // 현재 상황 종합 분석
        analyzeOverallSituation();

        if (gameState.getResource("금") > 200) {
            System.out.println("   💰 풍부한 자원 활용");
            // 고급 유닛이나 건물에 투자
            investInAdvancedAssets();
        }

        if (gameState.getUnits().size() >= 6) {
            System.out.println("   🎖️ 강력한 병력 운용");
            // 적극적인 작전 수행
            executeAdvancedTactics();
        }
    }

    private void analyzeOverallSituation() {
        System.out.println("   📊 종합 상황 분석");
        int economicScore = calculateEconomicStrength();
        int militaryScore = calculateMilitaryStrength();

        System.out.printf("     경제력: %d, 군사력: %d%n", economicScore, militaryScore);

        if (economicScore > militaryScore) {
            System.out.println("     → 경제 우위, 군사력 강화 권장");
        } else if (militaryScore > economicScore) {
            System.out.println("     → 군사 우위, 경제 발전 권장");
        } else {
            System.out.println("     → 균형 상태, 현재 전략 유지");
        }
    }

    private int calculateEconomicStrength() {
        return gameState.getResource("금") / 10 +
                gameState.getBuildings().size() * 20;
    }

    private int calculateMilitaryStrength() {
        return gameState.getUnits().stream()
                .mapToInt(u -> u.getAttack() + u.getDefense())
                .sum();
    }

    private void investInAdvancedAssets() {
        if (gameState.getResource("금") >= 120) {
            gameState.spendResource("금", 120);
            gameState.addUnit(new Unit("영웅", 30, 25, 120));
            System.out.println("     🌟 영웅 유닛 모집");
        }
    }

    private void executeAdvancedTactics() {
        System.out.println("     🎯 고급 전술 실행");
        System.out.println("       - 다방면 작전 계획");
        System.out.println("       - 유닛 조합 최적화");
    }
}