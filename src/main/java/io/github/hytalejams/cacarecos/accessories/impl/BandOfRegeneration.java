package io.github.hytalejams.cacarecos.accessories.impl;

import com.hypixel.hytale.server.core.modules.entitystats.EntityStatMap;
import com.hypixel.hytale.server.core.modules.entitystats.asset.DefaultEntityStatTypes;
import io.github.hytalejams.cacarecos.accessories.Cacareco;
import io.github.hytalejams.cacarecos.accessories.CacarecoDamageContext;
import io.github.hytalejams.cacarecos.accessories.CacarecoContext;
import io.github.hytalejams.cacarecos.accessories.CacarecoInfo;
import io.github.hytalejams.cacarecos.accessories.CacarecoVisual;
import io.github.hytalejams.cacarecos.accessories.CacarecoVisualContext;
import io.github.hytalejams.cacarecos.util.CacarecoEffects;

public final class BandOfRegeneration implements Cacareco {
    public static final String ITEM_ID = "Cacareco_Regen";
    private static final String DAMAGE_COOLDOWN = ITEM_ID + ":damage_cooldown";
    private static final String REGEN_INTERVAL = ITEM_ID + ":regen_interval";
    private static final int DELAY_AFTER_DAMAGE_TICKS = 100;
    private static final int HEAL_INTERVAL_TICKS = 30;

    @Override
    public String itemId() {
        return ITEM_ID;
    }

    @Override
    public CacarecoInfo info() {
        return new CacarecoInfo(
            "Cacareco Regenerativo",
            "Regenera 1 de vida periodicamente apos 5 segundos sem receber dano.",
            "Encontrado entre raizes que cresceram ao redor de uma velha ferida no mundo."
        );
    }

    @Override
    public CacarecoVisual visual(CacarecoVisualContext context) {
        return new CacarecoVisual(
            "BandOfRegeneration",
            "Resources/Materials/Sinue.blockymodel",
            "Resources/Materials/Cindersinue_Texture.png",
            null,
            null,
            1.0
        );
    }

    @Override
    public void onDamaged(CacarecoDamageContext context) {
        context.component().setCooldown(DAMAGE_COOLDOWN, DELAY_AFTER_DAMAGE_TICKS);
        context.component().resetTimer(REGEN_INTERVAL);
    }

    @Override
    public void onTick(CacarecoContext context) {
        if (context.component().hasCooldown(DAMAGE_COOLDOWN)) {
            return;
        }

        if (!context.component().interval(REGEN_INTERVAL, HEAL_INTERVAL_TICKS)) {
            return;
        }

        EntityStatMap stats = context.store().getComponent(
            context.entityRef(),
            EntityStatMap.getComponentType()
        );
        if (stats == null) {
            return;
        }

        stats.addStatValue(DefaultEntityStatTypes.getHealth(), 1.0F);
        CacarecoEffects.playLocalSound(context.playerRef(), "SFX_Avatar_Powers_Enable_Local");
        CacarecoEffects.spawnParticleAtEntity(context, "Block_Break_Snow", 1.0, 0.8F);
    }
}
