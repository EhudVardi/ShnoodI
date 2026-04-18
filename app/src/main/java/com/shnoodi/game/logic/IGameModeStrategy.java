package com.shnoodi.game.logic;

public interface IGameModeStrategy {
    /** True when the win/loss condition for this mode has been reached. */
    boolean isGameEnded(ShnoodIGame game);

    /** Apply mode-specific per-frame game logic (health, color changes, pot handling). */
    void doGameLogic(ShnoodIGame game);
}
