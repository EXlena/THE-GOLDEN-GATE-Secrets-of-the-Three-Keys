package com.goldengate.model;

/** Altar minigame. Berinteraksi dengannya membuka puzzle yang memberi satu kunci. */
public class Altar extends GameObject implements Interactable {

    private final KeyType key;
    private boolean solved;

    public Altar(double x, double y, KeyType key) {
        super(x, y, 1, 1);
        this.key = key;
    }

    @Override
    public boolean canInteract(Player p) {
        return !p.hasKey(key);
    }

    @Override
    public String getPrompt() {
        return "Altar " + key.getLabel() + ": " + key.getPuzzle();
    }

    @Override
    public double getInteractRange() {
        return 1.6;
    }

    @Override
    public void interact(Player p, World world) {
        world.requestMinigame(key);
    }

    @Override
    public void update(double dt, World world) {
        solved = world.getPlayer().hasKey(key);
    }

    @Override
    public String getSpriteKey() {
        return key.getAltarKey() + (solved ? "_done" : "");
    }

    @Override
    public double getSpriteOffsetY() {
        return 0;
    }

    @Override
    public double getLightRadius() {
        return solved ? 0 : 1.6;
    }

    public KeyType getKey() {
        return key;
    }
}
