package io.github.hytalejams.cacarecos.accessories;

public interface Cacareco {
    String itemId();

    CacarecoInfo info();

    CacarecoVisual visual(CacarecoVisualContext context);

    default void onActivate(CacarecoContext context) {
    }

    default void onDeactivate(CacarecoContext context) {
    }

    default void onTick(CacarecoContext context) {
    }

    default void onDamaged(CacarecoDamageContext context) {
    }
}
