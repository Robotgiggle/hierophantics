package robotgiggle.hierophantics.patterns

import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.NullIota
import at.petrak.hexcasting.api.casting.iota.ListIota
import robotgiggle.hierophantics.data.HieroServerState
import robotgiggle.hierophantics.iotas.getMindReference
import robotgiggle.hierophantics.mishaps.*

object OpGetMindHex : ConstMediaAction {
    override val argc = 1
	override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
		val mindRef = args.getMindReference(0, argc)
		val mindHost = mindRef.getHost(env.world) ?: throw HostNotFoundMishap()

		val state = HieroServerState.getPlayerState(mindHost)
		if (state.disabled) throw MindsDisabledMishap("read", mindHost == env.castingEntity)
		val mind = state.getMind(mindRef.name)

		val result = mind.hex.map<Iota>(::ListIota).orElse(NullIota())
		return listOf(result!!)
	}
}