package com.goldengate.model;

/** Fase 3: Weak Hydra, fase lemah sang Hydra; satu kepala terakhir. */
public class WeakHydraState implements HydraPhase {
    @Override public String name() { return "Weak Hydra"; }
    @Override public int baseHealth() { return 500; }
    @Override public int physical() { return 25; }
    @Override public int breath() { return 15; }
    @Override public int stomp() { return 15; }
    @Override public HydraPhase next() { return null; }
    @Override public int number() { return 3; }
}
