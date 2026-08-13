package com.bauerelizabeth07139.mcaiplayer.ai.goals;

public interface AIGoal {
    boolean canRun();
    void tick();
    void reset();
}
