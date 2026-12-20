package com.goldengate.model;

/** Fase 1: Prime Hydra, fase prima sang Hydra. */
public class PrimeHydraState implements HydraPhase {
    @Override public String name() { return "Prime Hydra"; }
    @Override public int baseHealth() { return 800; }
    @Override public int physical() { return 30; }
    @Override public int breath() { return 20; }
    @Override public int stomp() { return 20; }
    @Override public HydraPhase next() { return new RageHydraState(); }
    @Override public int number() { return 1; }
}
