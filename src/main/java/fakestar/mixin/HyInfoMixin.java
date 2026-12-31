package fakestar.mixin;

import fakestar.FakeStar;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets="tomeko.hyinfo.stats.HypixelStatsFetcher",remap=false)
abstract class HyInfoMixin {
    @Inject(method="getCachedStats(Ljava/lang/String;)Ltomeko/hyinfo/stats/HypixelStatsFetcher$CachedStats;",
            at=@At("RETURN"),cancellable=true,require=0)
    private void fakestar$stats(String uuid, CallbackInfoReturnable<Object> result) {
        Object original=result.getReturnValue();
        Object copy=FakeStar.stats(uuid,original);
        if (copy!=original) result.setReturnValue(copy);
    }
}
