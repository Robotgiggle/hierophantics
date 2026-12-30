package robotgiggle.hierophantics.networking.msg

import dev.architectury.networking.NetworkManager
import dev.architectury.networking.NetworkManager.PacketContext
import dev.architectury.platform.Platform
import robotgiggle.hierophantics.Hierophantics
import robotgiggle.hierophantics.networking.handler.applyOnClient
import robotgiggle.hierophantics.networking.handler.applyOnServer
import net.fabricmc.api.EnvType
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.server.level.ServerPlayer

sealed interface HierophanticsMessage : CustomPacketPayload

sealed interface HierophanticsMessageC2S : HierophanticsMessage {
    fun sendToServer() {
        NetworkManager.sendToServer(this)
    }
}

sealed interface HierophanticsMessageS2C : HierophanticsMessage {
    fun sendToPlayer(player: ServerPlayer) {
        NetworkManager.sendToPlayer(player, this)
    }

    fun sendToPlayers(players: Iterable<ServerPlayer>) {
        NetworkManager.sendToPlayers(players, this)
    }
}

sealed interface HierophanticsMessageCompanion<T : HierophanticsMessage> {
    val SIDE: NetworkManager.Side
    val TYPE: CustomPacketPayload.Type<T>
    val STREAM_CODEC: StreamCodec<in RegistryFriendlyByteBuf, T>

//    fun decode(buf: FriendlyByteBuf): T
//
//    fun T.encode(buf: FriendlyByteBuf)

    fun apply(msg: T, ctx: PacketContext) {
        when (ctx.env) {
            EnvType.SERVER, null -> {
                Hierophantics.LOGGER.debug("Server received packet from {}: {}", ctx.player.name.string, this)
                when (msg) {
                    is HierophanticsMessageC2S -> msg.applyOnServer(ctx)
                    else -> Hierophantics.LOGGER.warn("Message not handled on server: {}", msg::class)
                }
            }
            EnvType.CLIENT -> {
                Hierophantics.LOGGER.debug("Client received packet: {}", this)
                when (msg) {
                    is HierophanticsMessageS2C -> msg.applyOnClient(ctx)
                    else -> Hierophantics.LOGGER.warn("Message not handled on client: {}", msg::class)
                }
            }
        }
    }

    fun register() {
        if (Platform.getEnv() == EnvType.CLIENT && Platform.isFabric()) return
        when (SIDE) {
            NetworkManager.Side.C2S -> NetworkManager.registerReceiver(SIDE, TYPE, STREAM_CODEC, ::apply)
            NetworkManager.Side.S2C -> NetworkManager.registerS2CPayloadType(TYPE, STREAM_CODEC)
        }
    }

    fun registerClient() {
        if (SIDE == NetworkManager.Side.C2S)
            throw IllegalStateException("Tried to register C2S packet on client")
        NetworkManager.registerReceiver(SIDE, TYPE, STREAM_CODEC, ::apply)
    }
}
