package com.goldengate.model;

import java.util.List;
import java.util.Random;

/**
 * Pandangan dunia game yang boleh diketahui oleh benda-benda di dalamnya.
 * Dengan antarmuka ini kelas model tidak bergantung pada kelas logic.
 */
public interface World {

    TileMap getMap();

    Player getPlayer();

    InputState getInput();

    Random rng();

    Difficulty getDifficulty();

    List<Enemy> getEnemies();

    /** Menggeser objek dengan tabrakan tile; mengembalikan true bila bergerak sedikitpun. */
    boolean moveEntity(GameObject obj, double dx, double dy);

    void addHazard(Hazard hazard);

    void addEffect(Effect effect);

    void playSound(String name);

    void toast(String message);

    /** Serangan pemain berbentuk busur; dipanggil oleh Player saat serangan mengenai. */
    void resolvePlayerAttack(double angle, double range, double arcDeg, int damage, boolean heavy);

    void requestMinigame(KeyType key);

    void openGate();

    void onHydraHeadCut(int headsLeft);
}
