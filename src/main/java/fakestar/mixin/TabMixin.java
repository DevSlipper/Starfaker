package fakestar.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fakestar.FakeStar;
import net.minecraft.unmapped.C_16311865;
import net.minecraft.unmapped.C_97147141;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value=C_16311865.class,remap=false)
abstract class TabMixin {
    // Wrap the final result, including stats appended by RETURN injections.
    @WrapMethod(method="m_63541474")
    private String fakestar$tab(C_97147141 info, Operation<String> original) {
        return FakeStar.tab(original.call(info), info);
    }
}
