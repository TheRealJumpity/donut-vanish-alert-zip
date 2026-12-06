package dev.jumpity.donutvanishalert.mixin;

import dev.jumpity.donutvanishalert.VanishAlertConfig;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeProbe;
import net.minecraft.world.attribute.EnvironmentAttributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnvironmentAttributeProbe.class)
public abstract class EnvironmentAttributeProbeMixin {
    @SuppressWarnings("unchecked")
    @Inject(method = "getValue", at = @At("RETURN"), cancellable = true)
    private <Value> void donutvanishalert$tintSkyAndFog(
            EnvironmentAttribute<Value> attribute,
            float partialTick,
            CallbackInfoReturnable<Value> cir
    ) {
        if (!VanishAlertConfig.enabled || !(cir.getReturnValue() instanceof Integer originalColor)) {
            return;
        }

        if ((Object) attribute == EnvironmentAttributes.SKY_COLOR && VanishAlertConfig.purpleSkyEnabled) {
            cir.setReturnValue((Value) Integer.valueOf(
                    VanishAlertConfig.applyColorTint(originalColor, VanishAlertConfig.purpleSkyColor)
            ));
            return;
        }

        if (((Object) attribute == EnvironmentAttributes.FOG_COLOR
                || (Object) attribute == EnvironmentAttributes.WATER_FOG_COLOR)
                && VanishAlertConfig.purpleFogEnabled) {
            cir.setReturnValue((Value) Integer.valueOf(
                    VanishAlertConfig.applyColorTint(originalColor, VanishAlertConfig.purpleFogColor)
            ));
        }
    }
}
