package com.bauerelizabeth07139.mcaiplayer.ai.tasks;

public interface AITask {
    void tick();
    boolean isComplete();
    void reset();
}
