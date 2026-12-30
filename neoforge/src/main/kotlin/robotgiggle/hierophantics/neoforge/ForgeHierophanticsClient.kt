package robotgiggle.hierophantics.neoforge

import net.neoforged.fml.ModContainer
import robotgiggle.hierophantics.HierophanticsClient
import net.neoforged.neoforge.client.gui.IConfigScreenFactory

class ForgeHierophanticsClient(container: ModContainer) {
    init {
        HierophanticsClient.init()
        container.registerExtensionPoint(IConfigScreenFactory::class.java,
            IConfigScreenFactory { _, parent -> HierophanticsClient.getConfigScreen(parent) })
    }
//    fun init(event: FMLClientSetupEvent) {

//        LOADING_CONTEXT.registerExtensionPoint(ConfigScreenFactory::class.java) {
//            ConfigScreenFactory { _, parent -> HierophanticsClient.getConfigScreen(parent) }
//        }
//    }
}
