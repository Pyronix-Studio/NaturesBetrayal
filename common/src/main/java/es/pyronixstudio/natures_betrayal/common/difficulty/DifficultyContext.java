package es.pyronixstudio.natures_betrayal.common.difficulty;

public final class DifficultyContext {
    public final int level;
    public final int maxLevel;
    public final long timeMultiplier;

    public DifficultyContext(int level, int maxLevel, long timeMultiplier) {
        this.level = level;
        this.maxLevel = maxLevel;
        this.timeMultiplier = timeMultiplier;
    }


}
