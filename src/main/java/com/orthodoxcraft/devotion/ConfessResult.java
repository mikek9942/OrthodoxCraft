package com.orthodoxcraft.devotion;

/** What {@link DevotionService#confess} did. Each view (command, dialog, NPC) decides how to show it. */
public sealed interface ConfessResult {

    record Disabled() implements ConfessResult {}

    /** Neither a lectern nor a priest nearby. */
    record NoLectern() implements ConfessResult {}

    record NothingToConfess() implements ConfessResult {}

    record Wait(long seconds) implements ConfessResult {}

    record Confessed(int before, int after) implements ConfessResult {

        public int recovered() {
            return after - before;
        }
    }
}
