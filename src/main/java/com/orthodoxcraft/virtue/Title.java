package com.orthodoxcraft.virtue;

/**
 * A title held by any score of at least {@code min}, and what it does to the player: extra (or fewer) hearts and
 * luck.
 */
public record Title(int min, String name, int hearts, int luck) {

    public Title(int min, String name) {
        this(min, name, 0, 0);
    }

    public boolean hasEffects() {
        return hearts != 0 || luck != 0;
    }
}
