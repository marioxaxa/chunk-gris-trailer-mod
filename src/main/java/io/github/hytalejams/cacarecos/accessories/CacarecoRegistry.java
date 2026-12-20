package io.github.hytalejams.cacarecos.accessories;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class CacarecoRegistry {
    private final Map<String, Cacareco> byItemId = new HashMap<>();

    public void register(Cacareco cacareco) {
        byItemId.put(cacareco.itemId(), cacareco);
    }

    public void registerAlias(String itemId, Cacareco cacareco) {
        byItemId.put(itemId, cacareco);
    }

    public boolean contains(String itemId) {
        return byItemId.containsKey(itemId);
    }

    public Optional<Cacareco> get(String itemId) {
        return Optional.ofNullable(byItemId.get(itemId));
    }

    public Collection<Cacareco> all() {
        return byItemId.values();
    }
}
