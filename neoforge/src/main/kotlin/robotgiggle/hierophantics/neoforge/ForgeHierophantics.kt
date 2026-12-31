package robotgiggle.hierophantics.neoforge

import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.event.RegisterCommandsEvent
import robotgiggle.hierophantics.Hierophantics
import robotgiggle.hierophantics.registry.HierophanticsCommands
import thedarkcolour.kotlinforforge.neoforge.forge.FORGE_BUS

@Mod(Hierophantics.MOD_ID)
class HierophanticsForge(modBus: IEventBus) {
    init {
        modBus.addListener(ForgeHierophanticsVillagers::init)
        Hierophantics.init()
        FORGE_BUS.addListener{evt: RegisterCommandsEvent -> HierophanticsCommands.register(evt.getDispatcher())}
    }
}
