package fakestar.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import fakestar.FakeStar;
import net.minecraft.unmapped.C_97866173;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value=C_97866173.class,remap=false)
abstract class HotbarMixin {
    // Separate the vanilla positive-level visibility test from the printed number.
    @ModifyExpressionValue(method="m_33306183", at=@At(value="FIELD", ordinal=0,
        target="Lnet/minecraft/unmapped/C_57778754;f_48390255:I"))
    private int fakestar$visible(int real) { return FakeStar.hotbar(real,true); }

    @ModifyExpressionValue(method="m_33306183", at=@At(value="FIELD", ordinal=1,
        target="Lnet/minecraft/unmapped/C_57778754;f_48390255:I"))
    private int fakestar$number(int real) { return FakeStar.hotbar(real,false); }
}
