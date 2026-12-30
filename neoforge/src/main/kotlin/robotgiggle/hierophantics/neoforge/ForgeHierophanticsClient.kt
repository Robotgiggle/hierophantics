package robotgiggle.hierophantics.neoforge

import net.neoforged.api.distmarker.Dist
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.Mod
import robotgiggle.hierophantics.HierophanticsClient
import net.neoforged.neoforge.client.gui.IConfigScreenFactory
import robotgiggle.hierophantics.Hierophantics

@Mod(value = Hierophantics.MOD_ID, dist = [Dist.CLIENT])
class ForgeHierophanticsClient(container: ModContainer) {
    init {
        HierophanticsClient.init()
        container.registerExtensionPoint(IConfigScreenFactory::class.java,
            IConfigScreenFactory { _, parent -> HierophanticsClient.getConfigScreen(parent) })
    }
}
