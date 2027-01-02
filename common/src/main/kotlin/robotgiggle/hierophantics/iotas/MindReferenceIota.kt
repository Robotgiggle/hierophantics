package robotgiggle.hierophantics.iotas

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.server.level.ServerLevel
import net.minecraft.network.chat.Component
import net.minecraft.ChatFormatting
import net.minecraft.core.UUIDUtil
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.entity.player.Player
import robotgiggle.hierophantics.data.HieroServerState
import robotgiggle.hierophantics.registry.HierophanticsIotaTypes
import java.util.UUID

class MindReferenceIota(val name: String, val hostUUID: UUID) : Iota(HierophanticsIotaTypes.MIND_REFERENCE::value) {
	override fun isTruthy(env: CastingEnvironment?): Boolean {
		if (env == null) return true
		val host = getHost(env.world) ?: return false
		return HieroServerState.getPlayerState(host).hasMind(name)
	}

	override fun toleratesOther(that: Iota): Boolean {
		return typesMatch(this, that) && this.name == (that as MindReferenceIota).name && this.hostUUID == that.hostUUID
	}

	fun getHost(level: ServerLevel): Player? {
		val host = level.getEntity(hostUUID)
		if (host == null || host !is Player) return null
		return host
	}

	// names are globally unique so the host doesn't matter
	override fun hashCode() = name.hashCode()

	override fun display(): Component {
		return Component.translatable("hierophantics.tooltip.mind_reference", name).withStyle(ChatFormatting.AQUA)
	}

	companion object {
		@JvmField
		val TYPE: IotaType<MindReferenceIota> = object : IotaType<MindReferenceIota>() {
			val CODEC: MapCodec<MindReferenceIota> = RecordCodecBuilder.mapCodec{ instance -> instance.group(
				Codec.STRING.fieldOf("name").forGetter(MindReferenceIota::name),
				UUIDUtil.STRING_CODEC.fieldOf("hostUUID").forGetter(MindReferenceIota::hostUUID)
			).apply(instance, ::MindReferenceIota) }
			val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, MindReferenceIota> = StreamCodec.composite(
				ByteBufCodecs.STRING_UTF8, MindReferenceIota::name,
				UUIDUtil.STREAM_CODEC, MindReferenceIota::hostUUID,
				::MindReferenceIota
			)

			override fun codec() = CODEC
			override fun streamCodec() = STREAM_CODEC
			override fun color() = 0xff_55ffff.toInt()
		}
	}
}

fun List<Iota>.getMindReference(idx: Int, argc: Int): MindReferenceIota {
	val x = this.getOrElse(idx) { throw MishapNotEnoughArgs(idx + 1, this.size) }
	if (x is MindReferenceIota)
		return x
	throw MishapInvalidIota.ofType(x, if (argc == 0) idx else argc - (idx + 1), "mind_reference")
}