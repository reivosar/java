package reivosar.common.async.event;

import org.junit.jupiter.api.Test;
import reivosar.common.util.cache.Cache;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LocalEventHandlerCacheTest {

    private static final List<String> HANDLED = Collections.synchronizedList(new ArrayList<>());

    @Test
    void shouldNotGrowWhenSameEventIsHandledRepeatedly() throws Exception {
        // when
        for (int i = 0; i < 3; i++) {
            LocalEventHandlerCache.getLocalEventHandlers(new RepeatedEvent());
        }
        // then
        assertEquals(1, cachedSizeOf(RepeatedEvent.class));
    }

    @Test
    void shouldCallHandlerEveryTimeEvenWhenCached() {
        // when
        for (int i = 0; i < 3; i++) {
            final HandledEvent event = new HandledEvent();
            LocalEventHandlerCache.getLocalEventHandlers(event).handle(event);
        }
        // then
        assertEquals(List.of("handled", "handled", "handled"), HANDLED);
    }

    @SuppressWarnings("unchecked")
    private int cachedSizeOf(final Class<? extends Event> eventClass) throws Exception {
        final Field field = LocalEventHandlerCache.class.getDeclaredField("CACHE");
        field.setAccessible(true);
        final Cache<String, ?> cache = (Cache<String, ?>) field.get(null);
        return cache.get(eventClass.getName()).size();
    }

    record RepeatedEvent() implements Event {
    }

    record HandledEvent() implements Event {
    }

    static class HandledEventHandler {
        void handle(final HandledEvent event) {
            HANDLED.add("handled");
        }
    }
}