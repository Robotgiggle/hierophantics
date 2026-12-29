package robotgiggle.hierophantics.networking.msg

import dev.architectury.networking.NetworkManager
import robotgiggle.hierophantics.inits.HierophanticsConfig // gradle build fails without this, idk why
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import robotgiggle.hierophantics.Hierophantics

data class MsgHallucinationTriggerS2C(val strength: Double) : HierophanticsMessageS2C {
    override fun type() = TYPE

    companion object : HierophanticsMessageCompanion<MsgHallucinationTriggerS2C> {
        override val SIDE = NetworkManager.Side.S2C
        override val TYPE = CustomPacketPayload.Type<MsgHallucinationTriggerS2C>(Hierophantics.id("hallucinate"))
        override val STREAM_CODEC = ByteBufCodecs.DOUBLE.map(::MsgHallucinationTriggerS2C, MsgHallucinationTriggerS2C::strength)
    }
}
