package fakestar.mixin;

import fakestar.FakeStar;
import net.minecraft.unmapped.C_23014920;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(value=C_23014920.class,remap=false)
abstract class TextMixin {
    @ModifyVariable(method={"m_11445413(Ljava/lang/String;FFIZ)I","m_09235706(Ljava/lang/String;)I"},
                    at=@At("HEAD"),argsOnly=true,ordinal=0,require=2)
    private String fakestar$display(String text) { return FakeStar.render(text); }
}
