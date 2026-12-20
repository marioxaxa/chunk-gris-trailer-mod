package io.github.hytalejams.cacarecos.systems;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.tick.EntityTickingSystem;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.asset.type.model.config.Model;
import com.hypixel.hytale.server.core.asset.type.model.config.ModelAttachment;
import com.hypixel.hytale.server.core.cosmetics.CosmeticRegistry;
import com.hypixel.hytale.server.core.cosmetics.CosmeticType;
import com.hypixel.hytale.server.core.cosmetics.CosmeticsModule;
import com.hypixel.hytale.server.core.cosmetics.PlayerSkinPart;
import com.hypixel.hytale.server.core.cosmetics.PlayerSkinPartTexture;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.modules.entity.component.ModelComponent;
import com.hypixel.hytale.server.core.modules.entity.player.PlayerSkinComponent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import io.github.hytalejams.cacarecos.accessories.CacarecoRegistry;
import io.github.hytalejams.cacarecos.accessories.CacarecoVisual;
import io.github.hytalejams.cacarecos.accessories.CacarecoVisualContext;
import io.github.hytalejams.cacarecos.components.PlayerCacarecosComponent;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class CacarecoVisualSystem extends EntityTickingSystem<EntityStore> {
    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();
    private static final boolean DEBUG_VISUALS = true;

    private final CacarecoRegistry registry;

    public CacarecoVisualSystem(CacarecoRegistry registry) {
        this.registry = registry;
    }

    @Override
    public void tick(
        float delta,
        int index,
        @Nonnull ArchetypeChunk<EntityStore> chunk,
        @Nonnull Store<EntityStore> store,
        @Nonnull CommandBuffer<EntityStore> commandBuffer
    ) {
        PlayerCacarecosComponent component = chunk.getComponent(index, PlayerCacarecosComponent.getComponentType());
        if (component == null || !component.consumeVisualsDirty()) {
            return;
        }

        ModelComponent modelComponent = chunk.getComponent(index, ModelComponent.getComponentType());
        if (modelComponent == null) {
            return;
        }

        Model currentModel = modelComponent.getModel();
        if (currentModel == null) {
            return;
        }

        Ref<EntityStore> entityRef = chunk.getReferenceTo(index);
        Player player = chunk.getComponent(index, Player.getComponentType());
        PlayerRef playerRef = chunk.getComponent(index, PlayerRef.getComponentType());
        PlayerSkinComponent skinComponent = chunk.getComponent(index, PlayerSkinComponent.getComponentType());
        if (player == null || playerRef == null) {
            return;
        }

        CacarecoVisualContext context = new CacarecoVisualContext(
            entityRef,
            store,
            player,
            playerRef,
            component
        );

        ModelAttachment[] currentAttachments = currentModel.getAttachments();
        com.hypixel.hytale.server.core.cosmetics.PlayerSkin skin = createSkin(skinComponent.getPlayerSkin());
        BodyModel bodyModel = createBodyModel(skin, currentModel);
        List<ModelAttachment> attachments = buildSkinAttachments(skin);

        Map<String, ModelAttachment> cacarecoAttachments = new LinkedHashMap<>();
        for (String itemId : component.getActiveCacarecos()) {
            registry.get(itemId).ifPresent(cacareco -> {
                CacarecoVisual visual = cacareco.visual(context);
                if (visual != null) {
                    cacarecoAttachments.put(visual.slot(), visual.toAttachment());
                }
            });
        }
        attachments.addAll(cacarecoAttachments.values());

        if (DEBUG_VISUALS) {
            LOGGER.atInfo().log(
                "Cacareco visual rebuild player=%s active=%s currentModel=%s currentTexture=%s currentAttachments=%d preservedAttachments=%d cacarecoAttachments=%d skin=%s attachmentsBefore=%s attachmentsAfter=%s",
                playerRef.getUuid(),
                component.getActiveCacarecos(),
                currentModel.getModelAssetId(),
                currentModel.getTexture(),
                currentAttachments == null ? 0 : currentAttachments.length,
                attachments.size() - cacarecoAttachments.size(),
                cacarecoAttachments.size(),
                skinComponent == null ? "<missing>" : skinComponent.getPlayerSkin(),
                describeAttachments(currentAttachments),
                describeAttachments(attachments.toArray(ModelAttachment[]::new))
            );
        }

        Model model = new Model(
            "Cacarecos_" + playerRef.getUuid() + "_" + currentModel.getModelAssetId(),
            currentModel.getScale(),
            currentModel.getRandomAttachmentIds(),
            attachments.toArray(ModelAttachment[]::new),
            currentModel.getBoundingBox(),
            bodyModel.model(),
            bodyModel.texture(),
            bodyModel.gradientSet(),
            bodyModel.gradientId(),
            currentModel.getEyeHeight(),
            currentModel.getCrouchOffset(),
            currentModel.getSittingOffset(),
            currentModel.getSleepingOffset(),
            currentModel.getAnimationSetMap(),
            currentModel.getCamera(),
            currentModel.getLight(),
            currentModel.getParticles(),
            currentModel.getTrails(),
            currentModel.getPhysicsValues(),
            currentModel.getDetailBoxes(),
            currentModel.getPhobia(),
            currentModel.getPhobiaModelAssetId()
        );

        chunk.setComponent(index, ModelComponent.getComponentType(), new ModelComponent(model));
    }

    private com.hypixel.hytale.server.core.cosmetics.PlayerSkin createSkin(com.hypixel.hytale.protocol.PlayerSkin protocolSkin) {
        return new com.hypixel.hytale.server.core.cosmetics.PlayerSkin(
            protocolSkin.bodyCharacteristic,
            protocolSkin.underwear,
            protocolSkin.face,
            protocolSkin.ears,
            protocolSkin.mouth,
            protocolSkin.eyes,
            protocolSkin.facialHair,
            protocolSkin.haircut,
            protocolSkin.eyebrows,
            protocolSkin.pants,
            protocolSkin.overpants,
            protocolSkin.undertop,
            protocolSkin.overtop,
            protocolSkin.shoes,
            protocolSkin.headAccessory,
            protocolSkin.faceAccessory,
            protocolSkin.earAccessory,
            protocolSkin.skinFeature,
            protocolSkin.gloves,
            protocolSkin.cape
        );
    }

    private BodyModel createBodyModel(com.hypixel.hytale.server.core.cosmetics.PlayerSkin skin, Model fallback) {
        com.hypixel.hytale.server.core.cosmetics.PlayerSkin.PlayerSkinPartId partId = skin.getBodyCharacteristic();
        if (partId == null) {
            return new BodyModel(
                fallback.getModel(),
                fallback.getTexture(),
                fallback.getGradientSet(),
                fallback.getGradientId()
            );
        }

        PlayerSkinPart part = (PlayerSkinPart) CosmeticsModule.get().getRegistry()
            .getByType(CosmeticType.BODY_CHARACTERISTICS)
            .get(partId.assetId);
        if (part == null) {
            return new BodyModel(
                fallback.getModel(),
                fallback.getTexture(),
                fallback.getGradientSet(),
                fallback.getGradientId()
            );
        }

        return new BodyModel(
            part.getModel(),
            part.getGreyscaleTexture(),
            part.getGradientSet(),
            partId.textureId
        );
    }

    private List<ModelAttachment> buildSkinAttachments(com.hypixel.hytale.server.core.cosmetics.PlayerSkin skin) {
        List<ModelAttachment> attachments = new ArrayList<>();
        addSkinAttachment(attachments, CosmeticType.UNDERWEAR, skin);
        addSkinAttachment(attachments, CosmeticType.EYEBROWS, skin);
        addSkinAttachment(attachments, CosmeticType.EYES, skin);
        addSkinAttachment(attachments, CosmeticType.FACIAL_HAIR, skin);
        addSkinAttachment(attachments, CosmeticType.PANTS, skin);
        addSkinAttachment(attachments, CosmeticType.OVERPANTS, skin);
        addSkinAttachment(attachments, CosmeticType.UNDERTOPS, skin);
        addSkinAttachment(attachments, CosmeticType.OVERTOPS, skin);
        addSkinAttachment(attachments, CosmeticType.HAIRCUTS, skin);
        addSkinAttachment(attachments, CosmeticType.SHOES, skin);
        addSkinAttachment(attachments, CosmeticType.HEAD_ACCESSORY, skin);
        addSkinAttachment(attachments, CosmeticType.FACE_ACCESSORY, skin);
        addSkinAttachment(attachments, CosmeticType.EAR_ACCESSORY, skin);
        addSkinAttachment(attachments, CosmeticType.GLOVES, skin);
        addSkinAttachment(attachments, CosmeticType.CAPES, skin);
        addSkinAttachment(attachments, CosmeticType.SKIN_FEATURES, skin);
        addSkinAttachment(attachments, CosmeticType.EARS, skin);
        addSkinAttachment(attachments, CosmeticType.FACE, skin);
        addSkinAttachment(attachments, CosmeticType.MOUTHS, skin);
        return attachments;
    }

    private void addSkinAttachment(
        List<ModelAttachment> attachments,
        CosmeticType type,
        com.hypixel.hytale.server.core.cosmetics.PlayerSkin skin
    ) {
        ModelAttachment attachment = createSkinAttachment(type, skin);
        if (attachment != null) {
            attachments.add(attachment);
        }
    }

    private ModelAttachment createSkinAttachment(
        CosmeticType type,
        com.hypixel.hytale.server.core.cosmetics.PlayerSkin skin
    ) {
        com.hypixel.hytale.server.core.cosmetics.PlayerSkin.PlayerSkinPartId partId = getSkinPartForType(type, skin);
        if (partId == null) {
            return null;
        }

        CosmeticRegistry registry = CosmeticsModule.get().getRegistry();
        PlayerSkinPart part = (PlayerSkinPart) registry.getByType(type).get(partId.assetId);
        if (part == null) {
            return null;
        }

        String model;
        String texture;
        String gradientSet = null;
        String gradientId = null;

        if (part.getVariants() != null && !part.getVariants().isEmpty()) {
            String optionId = partId.variantId != null ? partId.variantId : part.getVariants().keySet().iterator().next();
            PlayerSkinPart.Variant variant = part.getVariants().get(optionId);
            if (variant == null) {
                return null;
            }

            model = variant.getModel();

            if (variant.getTextures() != null && !variant.getTextures().isEmpty()) {
                String textureId = partId.textureId != null ? partId.textureId : variant.getTextures().keySet().iterator().next();
                PlayerSkinPartTexture partTexture = variant.getTextures().get(textureId);
                if (partTexture == null) {
                    return null;
                }

                texture = partTexture.getTexture();
            } else {
                texture = variant.getGreyscaleTexture();
                gradientSet = part.getGradientSet();
                gradientId = partId.textureId;
            }
        } else {
            model = part.getModel();

            if (part.getTextures() != null && !part.getTextures().isEmpty()) {
                String textureId = partId.textureId != null ? partId.textureId : part.getTextures().keySet().iterator().next();
                PlayerSkinPartTexture partTexture = part.getTextures().get(textureId);
                if (partTexture == null) {
                    return null;
                }

                texture = partTexture.getTexture();
            } else {
                texture = part.getGreyscaleTexture();
                gradientSet = part.getGradientSet();
                gradientId = partId.textureId;
            }
        }

        if (model == null || texture == null) {
            return null;
        }

        return new ModelAttachment(model, texture, gradientSet, gradientId, 1.0);
    }

    private com.hypixel.hytale.server.core.cosmetics.PlayerSkin.PlayerSkinPartId getSkinPartForType(
        CosmeticType type,
        com.hypixel.hytale.server.core.cosmetics.PlayerSkin skin
    ) {
        return switch (type) {
            case BODY_CHARACTERISTICS -> skin.getBodyCharacteristic();
            case UNDERWEAR -> skin.getUnderwear();
            case EYEBROWS -> skin.getEyebrows();
            case EYES -> skin.getEyes();
            case FACIAL_HAIR -> skin.getFacialHair();
            case PANTS -> skin.getPants();
            case OVERPANTS -> skin.getOverpants();
            case UNDERTOPS -> skin.getUndertop();
            case OVERTOPS -> skin.getOvertop();
            case HAIRCUTS -> skin.getHaircut();
            case SHOES -> skin.getShoes();
            case HEAD_ACCESSORY -> skin.getHeadAccessory();
            case FACE_ACCESSORY -> skin.getFaceAccessory();
            case EAR_ACCESSORY -> skin.getEarAccessory();
            case GLOVES -> skin.getGloves();
            case CAPES -> skin.getCape();
            case SKIN_FEATURES -> skin.getSkinFeature();
            case EARS -> new com.hypixel.hytale.server.core.cosmetics.PlayerSkin.PlayerSkinPartId(
                skin.getEars(),
                skin.getBodyCharacteristic().textureId,
                null
            );
            case FACE -> new com.hypixel.hytale.server.core.cosmetics.PlayerSkin.PlayerSkinPartId(
                skin.getFace(),
                skin.getBodyCharacteristic().textureId,
                null
            );
            case MOUTHS -> new com.hypixel.hytale.server.core.cosmetics.PlayerSkin.PlayerSkinPartId(
                skin.getMouth(),
                skin.getBodyCharacteristic().textureId,
                null
            );
            default -> null;
        };
    }

    private String describeAttachments(ModelAttachment[] attachments) {
        if (attachments == null || attachments.length == 0) {
            return "[]";
        }

        List<String> descriptions = new ArrayList<>();
        for (ModelAttachment attachment : attachments) {
            descriptions.add(attachment.getModel() + "|" + attachment.getTexture());
        }

        return descriptions.toString();
    }

    private record BodyModel(String model, String texture, String gradientSet, String gradientId) {
    }

    @NullableDecl
    @Override
    public Query<EntityStore> getQuery() {
        return Query.and(new Query[]{
            Player.getComponentType(),
            PlayerRef.getComponentType(),
            ModelComponent.getComponentType(),
            PlayerSkinComponent.getComponentType(),
            PlayerCacarecosComponent.getComponentType()
        });
    }
}
