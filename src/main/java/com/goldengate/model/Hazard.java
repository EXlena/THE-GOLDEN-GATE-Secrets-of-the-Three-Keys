package com.goldengate.model;

/**
 * Area serangan Hydra dengan peringatan (telegraf) sebelum meledak.
 * CONE = serangan fisik, BEAM = Napas Api Biru, RING = Gelombang Hentakan Tanah.
 */
public class Hazard {

    public enum Shape { CONE, BEAM, RING }

    public static final double CONE_RANGE = 2.8;
    public static final double CONE_ARC = Math.toRadians(100);
    public static final double BEAM_LENGTH = 6.0;
    public static final double BEAM_HALF_WIDTH = 0.7;
    public static final double RING_RADIUS = 5.0;
    private static final double RING_BAND = 0.7;

    private final Shape shape;
    private final double ox;
    private final double oy;
    private final double angle;
    private final double windup;
    private final double active;
    private final int damage;
    private double age;
    private boolean fired;
    private boolean hitDone;

    public Hazard(Shape shape, double ox, double oy, double angle, double windup, double active, int damage) {
        this.shape = shape;
        this.ox = ox;
        this.oy = oy;
        this.angle = angle;
        this.windup = windup;
        this.active = active;
        this.damage = damage;
    }

    public void update(double dt, World world) {
        age += dt;
        Player p = world.getPlayer();
        if (!fired && age >= windup) {
            fired = true;
            world.playSound(shape == Shape.BEAM ? "fire" : shape == Shape.RING ? "stomp" : "hit");
            if (shape != Shape.RING) {
                tryHit(p, world);
            }
        }
        if (shape == Shape.RING && fired && !hitDone) {
            double dist = Math.hypot(p.getX() - ox, p.getY() - oy);
            if (Math.abs(dist - getRingRadius()) <= RING_BAND) {
                tryHit(p, world);
            }
        }
    }

    private void tryHit(Player p, World world) {
        if (hitDone || !contains(p.getX(), p.getY())) {
            return;
        }
        hitDone = true;
        HitResult r = p.receiveHit(damage);
        if (r == HitResult.BLOCKED) {
            world.playSound("parry");
            world.addEffect(new Effect(Effect.Kind.TEXT, p.getX(), p.getY() - 0.7, 0.8, "TANGKIS!", 0x88CCFF));
            world.addEffect(new Effect(Effect.Kind.SPARK, p.getX(), p.getY(), 0.3, "", 0xFFFFFF));
        } else if (r == HitResult.HIT) {
            world.playSound("hurt");
            world.addEffect(new Effect(Effect.Kind.TEXT, p.getX(), p.getY() - 0.7, 0.9, "-" + damage, 0xFF4444));
        }
    }

    /** Apakah titik (px, py) berada di dalam area serangan (untuk CONE dan BEAM). */
    public boolean contains(double px, double py) {
        double dx = px - ox;
        double dy = py - oy;
        switch (shape) {
            case CONE: {
                if (Math.hypot(dx, dy) > CONE_RANGE) {
                    return false;
                }
                double diff = Math.atan2(Math.sin(Math.atan2(dy, dx) - angle), Math.cos(Math.atan2(dy, dx) - angle));
                return Math.abs(diff) <= CONE_ARC / 2;
            }
            case BEAM: {
                double along = dx * Math.cos(angle) + dy * Math.sin(angle);
                double side = -dx * Math.sin(angle) + dy * Math.cos(angle);
                return along >= 0 && along <= BEAM_LENGTH && Math.abs(side) <= BEAM_HALF_WIDTH + 0.3;
            }
            default:
                return Math.hypot(dx, dy) <= RING_RADIUS + RING_BAND;
        }
    }

    public boolean isDone() {
        return age >= windup + active;
    }

    public double getRingRadius() {
        if (!fired) {
            return 0;
        }
        return RING_RADIUS * Math.min(1.0, (age - windup) / active);
    }

    /** Kemajuan peringatan 0..1 (1 bila sudah meledak). */
    public double getTelegraphProgress() {
        return Math.min(1.0, age / windup);
    }

    public boolean isFired() {
        return fired;
    }

    public Shape getShape() {
        return shape;
    }

    public double getOx() {
        return ox;
    }

    public double getOy() {
        return oy;
    }

    public double getAngle() {
        return angle;
    }

    public double getAge() {
        return age;
    }

    public String getLabel() {
        return switch (shape) {
            case CONE -> "SERANGAN FISIK";
            case BEAM -> "NAPAS API BIRU";
            case RING -> "HENTAKAN TANAH";
        };
    }
}
