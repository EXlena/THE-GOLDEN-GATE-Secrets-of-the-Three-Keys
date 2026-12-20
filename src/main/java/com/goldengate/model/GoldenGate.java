package com.goldengate.model;

/** Pintu emas besar bergembok tiga. Digambar lewat tile peta; kelas ini hanya mengurus interaksi. */
public class GoldenGate extends GameObject implements Interactable {

    public GoldenGate(double x, double y) {
        super(x, y, 3, 1);
    }

    @Override
    public boolean canInteract(Player p) {
        return true;
    }

    @Override
    public String getPrompt() {
        return "THE GOLDEN GATE";
    }

    @Override
    public double getInteractRange() {
        return 2.3;
    }

    @Override
    public void interact(Player p, World world) {
        int n = p.getKeys().size();
        if (n < 3) {
            world.playSound("error");
            world.toast("Pintu terkunci. Kunci terkumpul: " + n + "/3 (Socrates, Plato, Pythagoras).");
            return;
        }
        world.openGate();
    }

    @Override
    public void update(double dt, World world) {
        // statis
    }

    @Override
    public String getSpriteKey() {
        return null;
    }
}
