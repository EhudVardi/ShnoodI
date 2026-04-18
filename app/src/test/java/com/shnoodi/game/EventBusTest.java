package com.shnoodi.game;

import com.shnoodi.game.common.events.EventBus;
import org.junit.Test;
import java.util.EventListener;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;

public class EventBusTest {

    interface StringListener extends EventListener {
        void onString(String s);
    }

    @Test
    public void publish_callsAllSubscribers() {
        EventBus<StringListener, String> bus = new EventBus<>();
        List<String> received = new ArrayList<>();

        StringListener l1 = received::add;
        StringListener l2 = s -> received.add("B:" + s);
        bus.subscribe(l1);
        bus.subscribe(l2);

        bus.publish("hello", StringListener::onString);

        assertEquals(2, received.size());
        assertEquals("hello", received.get(0));
        assertEquals("B:hello", received.get(1));
    }

    @Test
    public void unsubscribe_removesListener() {
        EventBus<StringListener, String> bus = new EventBus<>();
        List<String> received = new ArrayList<>();

        StringListener l = received::add;
        bus.subscribe(l);
        bus.unsubscribe(l);

        bus.publish("hello", StringListener::onString);

        assertTrue(received.isEmpty());
    }
}
