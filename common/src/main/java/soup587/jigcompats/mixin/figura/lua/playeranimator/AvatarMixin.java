package soup587.jigcompats.mixin.figura.lua.playeranimator;

import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.lua.FiguraLuaRuntime;
import org.figuramc.figura.utils.EntityUtils;
import org.luaj.vm2.LuaError;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import soup587.jigcompats.playeranimator.PlayerAnimatorCompat;
import soup587.jigcompats.playeranimator.ducks.RendererAPIAccessor;

import java.util.Map;
import java.util.UUID;

@Mixin(value = Avatar.class, remap = false)
public class AvatarMixin {

    @Final @Shadow public UUID owner;
    @Shadow public FiguraLuaRuntime luaRuntime;

    @Inject(
            method = "clean",
            at = @At("HEAD"),
            remap = false
    )
    public void jigplanimator$cleanup(CallbackInfo ci) {
        Entity ent = EntityUtils.getEntityByUUID(owner);
        if (ent instanceof Player player) {
            if (luaRuntime != null) {
                for (PlayerAnimatorCompat.CancelModifier mod : ((RendererAPIAccessor) luaRuntime.renderer).jigplanimator$getAnimCancels().values()) {
                    mod.setCancelled(false);
                }
            }
        }
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/figuramc/figura/avatar/Avatar;run(Ljava/lang/Object;Lorg/figuramc/figura/avatar/Avatar$Instructions;[Ljava/lang/Object;)Lorg/luaj/vm2/Varargs;"
            )
    )
    public void jigplanimator$refreshCancels(CallbackInfo ci) {
        Entity ent = EntityUtils.getEntityByUUID(owner);
        for (Map.Entry<ResourceLocation, PlayerAnimatorCompat.CancelModifier> entry :  ((RendererAPIAccessor) luaRuntime.renderer).jigplanimator$getAnimCancels().entrySet()) {
            IAnimation anim = PlayerAnimationAccess.getPlayerAssociatedData((AbstractClientPlayer) ent).get(entry.getKey());
            if (anim instanceof ModifierLayer<?> layer) {
                layer.addModifierLast(entry.getValue());
            }
        }
    }
}
