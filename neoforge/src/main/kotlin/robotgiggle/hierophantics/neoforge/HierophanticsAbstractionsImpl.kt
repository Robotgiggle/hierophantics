@file:JvmName("HierophanticsAbstractionsImpl")

package robotgiggle.hierophantics.neoforge

import robotgiggle.hierophantics.registry.HierophanticsRegistrar
import net.neoforged.neoforge.registries.RegisterEvent
import thedarkcolour.kotlinforforge.neoforge.forge.MOD_BUS

fun <T : Any> initRegistry(registrar: HierophanticsRegistrar<T>) {
    MOD_BUS.addListener { event: RegisterEvent ->
        event.register(registrar.registryKey) { helper ->
            registrar.init(helper::register)
        }
    }
}