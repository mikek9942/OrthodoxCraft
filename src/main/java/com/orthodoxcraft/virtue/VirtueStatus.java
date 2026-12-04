package com.orthodoxcraft.virtue;

/**
 * What a display shows: the score and title, today's gain against the cap, and {@code progress} (0 to 1) toward the
 * next title.
 */
public record VirtueStatus(VirtueSnapshot virtue, int gainedToday, int dailyCap, double progress) {}
