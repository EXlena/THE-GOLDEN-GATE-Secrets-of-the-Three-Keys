package com.goldengate.model;

/**
 * Tingkat kesulitan. Hanya membedakan peluang spawn monster serta
 * Health &amp; Damage musuh (dan Hydra) sebesar &plusmn;25% dari nilai dasar.
 */
public enum Difficulty {
    ROOKIE("Rookie", "Easy", 0.75, 0.60, new int[]{60, 30, 10}, 0.75,
            "Monster lebih sedikit dan lebih lemah (-25%)."),
    ADVENTURER("Adventurer", "Normal", 1.00, 0.80, new int[]{45, 35, 20}, 1.0,
            "Keseimbangan standar."),
    VETERAN("Veteran", "Hard", 1.25, 1.00, new int[]{30, 35, 35}, 1.5,
            "Monster lebih banyak, lebih kuat (+25%), banyak Lurker.");

    private final String title;
    private final String alias;
    private final double statFactor;
    private final double spawnChance;
    private final int[] weights;
    private final double scoreMultiplier;
    private final String description;

    Difficulty(String title, String alias, double statFactor, double spawnChance, int[] weights,
               double scoreMultiplier, String description) {
        this.title = title;
        this.alias = alias;
        this.statFactor = statFactor;
        this.spawnChance = spawnChance;
        this.weights = weights;
        this.scoreMultiplier = scoreMultiplier;
        this.description = description;
    }

    /** Skala nilai dasar (HP/damage) dengan pembulatan matematis. */
    public int scale(int base) {
        return (int) Math.round(base * statFactor);
    }

    public String getTitle() {
        return title;
    }

    public String getAlias() {
        return alias;
    }

    public double getStatFactor() {
        return statFactor;
    }

    public double getSpawnChance() {
        return spawnChance;
    }

    /** Bobot pemilihan jenis monster: [Orc, Crank, Lurker]. */
    public int[] getWeights() {
        return weights.clone();
    }

    public double getScoreMultiplier() {
        return scoreMultiplier;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return title + " (" + alias + ")";
    }
}
