package robotgiggle.hierophantics.data

import at.petrak.hexcasting.api.casting.eval.vm.CastingVM
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.iota.ListIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.utils.TreeList
import at.petrak.hexcasting.api.utils.putCompound
import at.petrak.hexcasting.common.lib.HexSounds
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import robotgiggle.hierophantics.HieroMindCastEnv
import robotgiggle.hierophantics.inits.HierophanticsSounds
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.sounds.SoundSource
import java.util.Optional

class HieroMind(
	var hex: Optional<TreeList<Iota>> = Optional.empty(),
	var trigger: Trigger = Trigger.none(),
	var muted: Boolean = false
) {

//	fun serialize(): CompoundTag {
//		val compound = CompoundTag()
//		compound.putCompound("hex", hex)
//		compound.putCompound("trigger", trigger.serialize())
//		compound.putBoolean("muted", muted)
//		return compound
//	}

	fun cast(player: ServerPlayer, initialStack: List<Iota> = listOf()) {
		if (!hex.isPresent) return
		val hand = if (!player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty
					&& player.getItemInHand(InteractionHand.OFF_HAND).isEmpty)
					InteractionHand.OFF_HAND else InteractionHand.MAIN_HAND
		val harness = CastingVM(CastingImage().copy(stack = TreeList.from(initialStack)), HieroMindCastEnv(player, hand, muted))
		val ecv = harness.queueExecuteAndWrapIotas(hex.orElseThrow(), player.serverLevel())
		if (!muted) {
			val pos = player.position()
			val sound = if (ecv.resolutionType.success) HierophanticsSounds.HIEROMIND_CAST.value else HexSounds.CAST_FAILURE.value()
			player.level().playSound(null, pos.x, pos.y, pos.z, sound, SoundSource.PLAYERS, 1f, 1f)
		}
	}

	companion object {
		val CODEC: Codec<HieroMind> = RecordCodecBuilder.create { instance -> instance.group(
			TreeList.codecOf(IotaType.TYPED_CODEC).optionalFieldOf("hex").forGetter(HieroMind::hex),
			Trigger.CODEC.fieldOf("trigger").forGetter(HieroMind::trigger),
			Codec.BOOL.fieldOf("muted").forGetter(HieroMind::muted)
		).apply(instance, ::HieroMind) }

//		fun deserialize(compound: CompoundTag) = HieroMind(
//			compound.getCompound("hex"),
//			Trigger.deserialize(compound.getCompound("trigger")),
//			compound.getBoolean("muted")
//		)
	}
}