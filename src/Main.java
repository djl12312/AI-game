import ai.AggressiveAI;
import model.GameState;
import model.Unit;

public class Main {
    public static void main(String[] args) {
        System.out.println("🎮 게임 AI Template Method 패턴 실습\n");

        demonstrateBasicAIBehavior();

        System.out.println("🎮 게임 AI 시스템 실습 완료!");
    }

    private static void demonstrateBasicAIBehavior() {
        System.out.println("=== 1. 기본 AI 동작 패턴 데모 ===");

        GameState gameState = new GameState();
        gameState.addEnemy(new Unit("적병", 20, 15, 0)); // 적 추가

        AggressiveAI aggressiveAI = new AggressiveAI("레드드래곤", gameState);

        System.out.println("🔥 공격형 AI의 기본 행동 패턴:");
        aggressiveAI.playTurn();

        System.out.println("\n" + "=".repeat(60) + "\n");
    }
}