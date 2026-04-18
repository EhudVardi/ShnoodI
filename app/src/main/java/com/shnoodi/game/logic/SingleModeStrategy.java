package com.shnoodi.game.logic;

import com.shnoodi.game.common.gameobjects.Player;

public class SingleModeStrategy implements IGameModeStrategy {

    @Override
    public boolean isGameEnded(ShnoodIGame game) {
        int ownedBallsCount = 0;
        for (Player player : game.turnQueue.getPlayersAsArray()) {
            ownedBallsCount += player.OwnedBalls.size();
        }
        return ownedBallsCount == 0;
    }

    @Override
    public void doGameLogic(ShnoodIGame game) {
        game.handleHealthChange();
        game.handleCollisionColorChange();
        game.handleBallHitWithPot();
        game.handleDeadBalls();
    }
}
