package ch.zhaw.abyss.domain;

import java.util.HashSet;
import java.util.Set;

/**
 * Sprung- und Ausweichgedächtnis der Figur: Koyotezeit, Sprungpuffer, verbrauchte Luftsprünge, das
 * Luftausweichen und die Gegner, die der Klingenrumpf im laufenden Ausweichen schon getroffen hat.
 *
 * <p>Muster: Information Expert (Zustandsobjekt der Figur), Mitspieler {@link Player}, {@link
 * PlayerMotor}.
 */
final class MoveState {
    private double coyoteTime, jumpBuffer;
    private int airJumps;
    private boolean airDashUsed;
    private final Set<Long> dashHits = new HashSet<>();

    void updateGroundContact(boolean grounded, double dt) {
        if (grounded) {
            coyoteTime = .1;
            airJumps = 0;
            airDashUsed = false;
        } else coyoteTime = Math.max(0, coyoteTime - dt);
    }

    void updateJumpBuffer(boolean pressed, double dt) {
        jumpBuffer = pressed ? .13 : Math.max(0, jumpBuffer - dt);
    }

    boolean jumpBuffered() {
        return jumpBuffer > 0;
    }

    boolean withinCoyoteTime() {
        return coyoteTime > 0;
    }

    boolean airJumpLeft(int extraJumps) {
        return airJumps < extraJumps;
    }

    void clearJumpBuffer() {
        jumpBuffer = 0;
    }

    void consumeGroundJump() {
        coyoteTime = 0;
        jumpBuffer = 0;
    }

    void consumeAirJump() {
        airJumps++;
        jumpBuffer = 0;
    }

    boolean airDashUsed() {
        return airDashUsed;
    }

    void useAirDash() {
        airDashUsed = true;
    }

    void clearDashHits() {
        dashHits.clear();
    }

    boolean hitByDash(long enemyId) {
        return dashHits.contains(enemyId);
    }

    void rememberDashHit(long enemyId) {
        dashHits.add(enemyId);
    }
}
