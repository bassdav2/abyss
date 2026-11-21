package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;
import ch.zhaw.abyss.ui.render.Effects.Kind;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Partikel der Effekte: erzeugen mit Budget und Höchstzahl, Physik je Art, Zeichnen und Leuchten.
 * Zieht aus dem gemeinsamen Zufallsstrom der Darstellung, den {@link Effects} hält.
 *
 * <p>Muster: Pure Fabrication (aus {@link Effects} gelöst), Mitspieler {@link Particle}.
 */
final class ParticleSystem {
    private final List<Particle> particles = new ArrayList<>();
    private final Random random;
    private final Effects fx;
    private double budget = 1;

    ParticleSystem(Random random, Effects fx) {
        this.random = random;
        this.fx = fx;
    }

    void budget(double factor) {
        budget = factor;
    }

    void clear() {
        particles.clear();
    }

    void burst(ParticleSpec spec, double x, double y) {
        int n = (int) Math.ceil(spec.count() * budget);
        for (int i = 0; i < n && particles.size() < 900; i++) {
            var p = new Particle();
            p.kind = spec.kind();
            p.x = x + (random.nextDouble() - .5) * 2;
            p.y = y + (random.nextDouble() - .5) * 2;
            double a = spec.angle() + (random.nextDouble() - .5) * spec.spread();
            double s = spec.speed() * (.35 + random.nextDouble() * .9);
            p.vx = Math.cos(a) * s;
            p.vy = Math.sin(a) * s;
            p.color = spec.color();
            p.size = 1;
            Kind kind = spec.kind();
            p.life = kind.minLife + random.nextDouble() * kind.lifeSpread;
            p.gravity = kind.gravity;
            p.glow = kind.glow;
            switch (kind) {
                case SMOKE, STEAM -> p.size = 2 + random.nextInt(3);
                case DUST, DEBRIS, GOO, FLAME -> p.size = 1 + random.nextInt(2);
                case BUBBLE -> p.size = random.nextInt(3) == 0 ? 2 : 1;
                default -> {}
            }
            p.max = p.life;
            particles.add(p);
        }
    }

    void update(double dt) {
        for (var p : particles) {
            p.life -= dt;
            p.vy += p.gravity * dt;
            if (p.kind == Kind.SMOKE || p.kind == Kind.STEAM || p.kind == Kind.BUBBLE) {
                p.vx *= Math.exp(-2 * dt);
                if (p.kind == Kind.BUBBLE) p.vx += Math.sin(p.life * 9) * 6 * dt;
            }
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            if ((p.kind == Kind.DEBRIS || p.kind == Kind.GOO || p.kind == Kind.SPARK)
                    && p.y > RoomArt.FLOOR) {
                p.y = RoomArt.FLOOR;
                if (p.kind == Kind.GOO) {
                    fx.decal(p.x, RoomArt.FLOOR, 3 + p.size, p.color);
                    p.life = 0;
                } else {
                    p.vy = -Math.abs(p.vy) * .35;
                    p.vx *= .6;
                }
            }
            if (p.kind == Kind.BUBBLE && p.y < 30) p.life = 0;
        }
        particles.removeIf(p -> p.life <= 0);
    }

    void draw(Frame frame, Frame emissive, int camX, int camY) {
        var painters = new ParticlePainters(frame, emissive, camX, camY);
        for (var p : particles) painters.draw(p);
    }

    void light(LightMap lights, int camX) {
        int budget = 0;
        for (var p : particles)
            if (p.glow && (p.kind == Kind.EMBER || p.kind == Kind.FLAME) && budget++ < 30)
                lights.point(p.x - camX, p.y, 14, p.color, .25 * p.life / p.max);
    }
}
