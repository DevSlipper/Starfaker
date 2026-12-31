package fakestar.mixin;

import fakestar.FakeStar;
import net.minecraft.unmapped.C_85740840;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=C_85740840.class,remap=false)
abstract class ScreenMixin {
    @Inject(method="m_74071746(Ljava/lang/String;Z)V",at=@At("HEAD"),cancellable=true)
    private void fakestar$chat(String line, boolean history, CallbackInfo ci) {
        if (FakeStar.command(line,history)) ci.cancel();
    }
}
