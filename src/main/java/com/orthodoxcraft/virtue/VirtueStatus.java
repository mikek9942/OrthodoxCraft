package com.orthodoxcraft.virtue;

/** What a display shows: the score and title, plus today's gain against the cap. */
public record VirtueStatus(VirtueSnapshot virtue, int gainedToday, int dailyCap) {}
