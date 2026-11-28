package soup587.jigcompats.mixin.figura.lua.playeranimator;

import net.minecraft.nbt.ListTag;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.lua.FiguraLuaRuntime;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import soup587.jigcompats.playeranimator.PlayerAnimatorCompat;
import soup587.jigcompats.playeranimator.ducks.RendererAPIAccessor;

@Mixin(value = FiguraLuaRuntime.class, remap = false)
public class FiguraLuaRuntimeMixin {

    @Final @Shadow public Avatar owner;

    @Inject(
            method = "error",
            at = @At("HEAD")
    )
    public void jigplanimator$cleanup(Throwable e, CallbackInfo ci) {
        for (PlayerAnimatorCompat.CancelModifier mod : ((RendererAPIAccessor) owner.luaRuntime.renderer).jigplanimator$getAnimCancels().values()) {
            mod.setCancelled(false);
        }
    }
}
