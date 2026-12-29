package robotgiggle.hierophantics.mishaps

import at.petrak.hexcasting.api.casting.ParticleSpray
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.Mishap
import at.petrak.hexcasting.api.pigment.FrozenPigment
import at.petrak.hexcasting.api.utils.TreeList
import net.minecraft.network.chat.Component
import net.minecraft.world.item.DyeColor
import net.minecraft.world.entity.player.Player

class MindsCappedMishap(val subject: Player) : Mishap() {
	override fun accentColor(env: CastingEnvironment, errorCtx: Context): FrozenPigment = dyeColor(DyeColor.PURPLE)
	override fun particleSpray(env: CastingEnvironment): ParticleSpray {
        return ParticleSpray.burst(subject.eyePosition, 1.0)
    }
	override fun errorMessage(env: CastingEnvironment, errorCtx: Context): Component = error("hierophantics:minds_capped", subject.getName())
	override fun execute(env: CastingEnvironment, errorCtx: Context, stack: TreeList<Iota>) = stack
}