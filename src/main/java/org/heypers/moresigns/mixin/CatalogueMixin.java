package org.heypers.moresigns.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.heypers.moresigns.CatalogueAddon;

@Mixin(targets="de.mrjulsen.trafficcraft.client.screen.TrafficSignPatternSelectionScreen", remap=false)
public abstract class CatalogueMixin {
    @Unique private CatalogueAddon moresigns$catalogue;

    @Inject(method="<init>", at=@At("RETURN"), remap=false)
    private void moresigns$appendCategories(CallbackInfo ci) {
        moresigns$catalogue = CatalogueAddon.attach(this);
    }

    @Inject(method="loadTextures", at=@At("HEAD"), remap=false)
    private void moresigns$clearCategorySelection(CallbackInfo ci) {
        if (moresigns$catalogue != null) moresigns$catalogue.reset();
    }
}
