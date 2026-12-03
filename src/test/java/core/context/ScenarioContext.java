package core.context;

import java.util.EnumMap;
import java.util.Map;

/**
 * Data Shared between the step classes of ONE scenario (e.g. a price read on the product page
 * and checked on the cart page). PicoContainer creates a fresh instance for every scenario and
 * injects the same one into every step class that asks for it in its constructor.
 */
public final class ScenarioContext {

    private final Map<ContextKey, Object> values = new EnumMap<>(ContextKey.class);

    public void set(ContextKey key, Object value) {
        values.put(key, value);
    }

    public <T> T get(ContextKey key, Class<T> type) {
        Object value = values.get(key);
        if (value == null) {
            throw new IllegalStateException("No value stored for " + key + " in this scenario");
        }
        return type.cast(value);
    }

}
