package soup587.jigcompats.playeranimator.ducks;

import net.minecraft.resources.ResourceLocation;
import soup587.jigcompats.playeranimator.PlayerAnimatorCompat;

import java.util.HashMap;

public interface RendererAPIAccessor {
    HashMap<ResourceLocation, PlayerAnimatorCompat.CancelModifier> jigplanimator$getAnimCancels();
    void jigplanimator$setAnimCancels(HashMap<ResourceLocation, PlayerAnimatorCompat.CancelModifier> map);
}
