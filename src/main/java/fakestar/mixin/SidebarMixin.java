package fakestar.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import fakestar.FakeStar;
import net.minecraft.unmapped.C_97866173;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_43718703;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value=C_97866173.class,remap=false)
abstract class SidebarMixin {
    // Both the width pass and the draw pass join the team prefix, entry and suffix here.
    @ModifyExpressionValue(method="m_68540463", require=2, at=@At(value="INVOKE",
        target="Lnet/minecraft/unmapped/C_97595263;m_12027240(Lnet/minecraft/unmapped/C_72624737;Ljava/lang/String;)Ljava/lang/String;"))
    private String fakestar$row(String row, C_30593188 objective, C_43718703 window) {
        return FakeStar.row(row, objective.m_42112106());
    }
}
