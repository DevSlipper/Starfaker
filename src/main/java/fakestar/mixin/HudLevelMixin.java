package fakestar.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import fakestar.FakeStar;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets="org.polyfrost.vanillahud.hud.ExperienceLevelHud",remap=false)
abstract class HudLevelMixin {
    @ModifyExpressionValue(method="hasLiveData",require=0,at=@At(value="FIELD",
        target="Lnet/minecraft/unmapped/C_57778754;f_48390255:I"))
    private int fakestar$hudVisible(int real) { return FakeStar.hotbar(real,true); }
}
