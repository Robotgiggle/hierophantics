package robotgiggle.hierophantics.iotas

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import robotgiggle.hierophantics.data.Trigger
import robotgiggle.hierophantics.registry.HierophanticsIotaTypes

class TriggerIota(val trigger: Trigger) : Iota(HierophanticsIotaTypes.TRIGGER::value) {
	constructor(trigger: String, threshold: Double = -1.0, dmgType: String = "", inverted: Boolean = false) : this(Trigger(trigger, threshold, dmgType, inverted))
    
    override fun isTruthy(env: CastingEnvironment?) = true
	override fun toleratesOther(that: Iota): Boolean {
		return typesMatch(this, that) && this.trigger == (that as TriggerIota).trigger
	}

	val triggerType = trigger.type
	val threshold = trigger.threshold
	val dmgType = trigger.dmgType
	val inverted = trigger.inverted

	override fun hashCode() = trigger.hashCode()

	override fun display(): Component {
		var typeDisplay: Component
		if (dmgType != "") {
			typeDisplay = Component.translatable("hierophantics.tooltip.trigger_type.damage_typed", dmgType)
		} else if (threshold != -1.0) {
			val dir = if (inverted.xor(triggerType == "velocity" || triggerType == "fall"))
				Component.translatable("hierophantics.tooltip.threshold_upward")
			else
				Component.translatable("hierophantics.tooltip.threshold_downward")
			typeDisplay = Component.translatable("hierophantics.tooltip.trigger_type.$triggerType", dir, threshold)
		} else {
			typeDisplay = Component.translatable("hierophantics.tooltip.trigger_type.$triggerType")
		}
		return Component.translatable("hierophantics.tooltip.trigger", typeDisplay).withStyle(ChatFormatting.YELLOW)
	}

	companion object {
		@JvmField
		val TYPE: IotaType<TriggerIota> = object : IotaType<TriggerIota>() {
			val CODEC = Trigger.CODEC.xmap(::TriggerIota, TriggerIota::trigger).fieldOf("trigger")
			val STREAM_CODEC = Trigger.STREAM_CODEC.map(::TriggerIota, TriggerIota::trigger)

			override fun codec() = CODEC
			override fun streamCodec() = STREAM_CODEC
			override fun color() = 0xff_ffff55.toInt()
		}
	}
}

fun List<Iota>.getTrigger(idx: Int, argc: Int): TriggerIota {
	val x = this.getOrElse(idx) { throw MishapNotEnoughArgs(idx + 1, this.size) }
	if (x is TriggerIota)
		return x
	throw MishapInvalidIota.ofType(x, if (argc == 0) idx else argc - (idx + 1), "trigger")
}