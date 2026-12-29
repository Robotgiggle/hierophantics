package robotgiggle.hierophantics.iotas

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs
import com.sun.jna.platform.unix.solaris.LibKstat
import net.minecraft.ChatFormatting
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import robotgiggle.hierophantics.data.Trigger
import robotgiggle.hierophantics.inits.HierophanticsIotaTypes

class TriggerIota(val trigger: Trigger) : Iota(HierophanticsIotaTypes.MIND_REFERENCE::value) {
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

//	override fun serialize(): Tag {
//		return trigger.serialize()
//	}

	companion object {
		@JvmField
		val TYPE: IotaType<TriggerIota> = object : IotaType<TriggerIota>() {
			val CODEC = Trigger.CODEC.xmap(::TriggerIota, TriggerIota::trigger).fieldOf("trigger")
			val STREAM_CODEC = Trigger.STREAM_CODEC.map(::TriggerIota, TriggerIota::trigger)

			override fun codec() = CODEC
			override fun streamCodec() = STREAM_CODEC
//			override fun deserialize(nbt: Tag, world: ServerLevel): TriggerIota? {
//				return TriggerIota(Trigger.deserialize(nbt))
//			}
//			override fun display(nbt: Tag): Component {
//				var typeDisplay: Component
//				val type = (nbt as CompoundTag).getString("trigger")
//				val dmgType = nbt.getString("dmgType")
//				val threshold = nbt.getDouble("threshold")
//				val inverted = nbt.getBoolean("inverted")
//				if (!dmgType.equals("")) {
//					typeDisplay = Component.translatable("hierophantics.tooltip.trigger_type.damage_typed", dmgType)
//				} else if (threshold != -1.0) {
//					val dir = if (inverted.xor(type == "velocity" || type == "fall"))
//						Component.translatable("hierophantics.tooltip.threshold_upward")
//					else
//						Component.translatable("hierophantics.tooltip.threshold_downward")
//					typeDisplay = Component.translatable("hierophantics.tooltip.trigger_type." + type, dir, threshold)
//				} else {
//					typeDisplay = Component.translatable("hierophantics.tooltip.trigger_type." + type)
//				}
//				return Component.translatable("hierophantics.tooltip.trigger", typeDisplay).withStyle(ChatFormatting.YELLOW)
//			}
			override fun color() = 0xffff55
		}
	}
}

fun List<Iota>.getTrigger(idx: Int, argc: Int): TriggerIota {
	val x = this.getOrElse(idx) { throw MishapNotEnoughArgs(idx + 1, this.size) }
	if (x is TriggerIota)
		return x
	throw MishapInvalidIota.ofType(x, if (argc == 0) idx else argc - (idx + 1), "trigger")
}