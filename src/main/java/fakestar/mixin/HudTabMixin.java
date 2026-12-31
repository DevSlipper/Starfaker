package fakestar.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import fakestar.FakeStar;
import net.minecraft.unmapped.C_97147141;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets="org.polyfrost.vanillahud.hud.TabListHud",remap=false)
abstract class HudTabMixin {
    @ModifyReturnValue(method="displayName(Lnet/minecraft/unmapped/C_97147141;)Ljava/lang/String;",at=@At("RETURN"),require=0)
    private String fakestar$hudTab(String value, C_97147141 info) {
        return FakeStar.tab(value,info);
    }
}
