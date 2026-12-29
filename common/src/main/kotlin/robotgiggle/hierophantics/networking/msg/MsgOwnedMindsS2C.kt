package robotgiggle.hierophantics.networking.msg

import dev.architectury.networking.NetworkManager
import robotgiggle.hierophantics.inits.HierophanticsConfig // gradle build fails without this, idk why
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import robotgiggle.hierophantics.Hierophantics

data class MsgOwnedMindsS2C(val ownedMinds: Int) : HierophanticsMessageS2C {
    override fun type() = TYPE

    companion object : HierophanticsMessageCompanion<MsgOwnedMindsS2C> {
        override val SIDE = NetworkManager.Side.S2C
        override val TYPE = CustomPacketPayload.Type<MsgOwnedMindsS2C>(Hierophantics.id("owned_minds"))
        override val STREAM_CODEC = ByteBufCodecs.INT.map(::MsgOwnedMindsS2C, MsgOwnedMindsS2C::ownedMinds)
    }
}
