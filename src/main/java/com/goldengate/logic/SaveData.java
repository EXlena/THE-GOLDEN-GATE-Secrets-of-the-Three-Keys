package com.goldengate.logic;

import com.goldengate.model.Difficulty;
import com.goldengate.model.ItemType;
import com.goldengate.model.KeyType;

import java.util.EnumSet;
import java.util.Set;
import java.util.TreeSet;

/** Isi satu berkas simpanan (data biasa, tanpa logika). */
public class SaveData {
    public String nickname;
    public Difficulty difficulty = Difficulty.ADVENTURER;
    public long seed;
    public double playSeconds;
    public int score;
    public int lives = 3;
    public int[] levels = {1, 1, 1};
    public int xp;
    public int[] materials = new int[com.goldengate.model.Material.values().length];
    public int health = 100;
    public double stamina = 100;
    public ItemType[] slotType = new ItemType[9];
    public int[] slotCount = new int[9];
    public ItemType[] hotbar = new ItemType[2];
    public Set<KeyType> keys = EnumSet.noneOf(KeyType.class);
    public boolean gateOpen;
    public double px;
    public double py;
    public Set<Integer> killed = new TreeSet<>();
    public Set<Integer> chestsOpened = new TreeSet<>();
    public int hydraHeads = 3;
    public int hydraHp;
    public String savedAt = "";
}
