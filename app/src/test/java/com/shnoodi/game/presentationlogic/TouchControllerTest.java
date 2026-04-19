package com.shnoodi.game.presentationlogic;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;

import org.junit.Test;

public class TouchControllerTest {

    @Test
    public void iTouchController_canBeMocked() {
        ITouchController mock = mock(ITouchController.class);
        assertNotNull(mock);
    }
}
