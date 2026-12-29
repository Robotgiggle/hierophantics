package robotgiggle.hierophantics.networking.msg

import dev.architectury.networking.NetworkManager
import robotgiggle.hierophantics.inits.HierophanticsConfig
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import robotgiggle.hierophantics.Hierophantics

data class MsgSyncConfigS2C(val serverConfig: HierophanticsConfig.ServerConfig) : HierophanticsMessageS2C {
    override fun type() = TYPE

    companion object : HierophanticsMessageCompanion<MsgSyncConfigS2C> {
        override val SIDE = NetworkManager.Side.S2C
        override val TYPE = CustomPacketPayload.Type<MsgSyncConfigS2C>(Hierophantics.id("sync_config"))
        override val STREAM_CODEC = HierophanticsConfig.ServerConfig.STREAM_CODEC
                                    .map(::MsgSyncConfigS2C, MsgSyncConfigS2C::serverConfig)

//        override fun decode(buf: FriendlyByteBuf) = MsgSyncConfigS2C(
//            serverConfig = HierophanticsConfig.ServerConfig.decode(buf),
//        )
//
//        override fun MsgSyncConfigS2C.encode(buf: FriendlyByteBuf) {
//            serverConfig.encode(buf)
//        }
    }
}
