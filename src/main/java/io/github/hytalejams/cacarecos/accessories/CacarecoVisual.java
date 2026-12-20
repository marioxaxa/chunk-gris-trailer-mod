package io.github.hytalejams.cacarecos.accessories;

import com.hypixel.hytale.server.core.asset.type.model.config.ModelAttachment;

public record CacarecoVisual(
    String slot,
    String model,
    String texture,
    String gradientSet,
    String gradientId,
    double scale
) {
    public ModelAttachment toAttachment() {
        return new ModelAttachment(model, texture, gradientSet, gradientId, scale);
    }
}
