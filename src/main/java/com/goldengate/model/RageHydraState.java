package com.goldengate.model;

/** Fase 2: Rage Hydra, fase kemarahan sang Hydra (paling berbahaya). */
public class RageHydraState implements HydraPhase {
    @Override public String name() { return "Rage Hydra"; }
    @Override public int baseHealth() { return 700; }
    @Override public int physical() { return 40; }
    @Override public int breath() { return 30; }
    @Override public int stomp() { return 30; }
    @Override public HydraPhase next() { return new WeakHydraState(); }
    @Override public int number() { return 2; }
}
