package com.shnoodi.game.logic;

import com.shnoodi.game.common.constants.Values;

public class ShnoodIModeStrategy implements IGameModeStrategy {

    @Override
    public boolean isGameEnded(ShnoodIGame game) {
        int[] colorCounter = new int[Values.Colors.length];
        for (int i = 0; i < game.table.balls.size(); i++) {
            for (int j = 0; j < Values.Colors.length; j++) {
                if (game.table.balls.get(i).Color == Values.Colors[j]) {
                    colorCounter[j]++;
                    break;
                }
            }
        }
        for (int count : colorCounter) {
            if (count > 1) return false;
        }
        return true;
    }

    @Override
    public void doGameLogic(ShnoodIGame game) {
        game.handleHealthChange();
        game.handleCollisionColorChange3();
        game.handleBallHitWithPot();
        game.handleDeadBalls();
    }
}
