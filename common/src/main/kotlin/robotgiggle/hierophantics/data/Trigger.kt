package robotgiggle.hierophantics.data

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec

@JvmRecord
data class Trigger(val type: String, val threshold: Double, val dmgType: String, val inverted: Boolean) {
//    fun serialize(): CompoundTag {
//        val compound = CompoundTag()
//        compound.putString("trigger", type)
//        compound.putDouble("threshold", threshold)
//        compound.putString("dmgType", dmgType)
//        compound.putBoolean("inverted", inverted)
//        return compound
//    }
    fun passedThreshold(currVal: Double, prevVal: Double): Boolean {
        val upward = if (type == "velocity" || type == "fall") !inverted else inverted
        if (upward) return currVal > threshold && prevVal <= threshold && prevVal != -1.0
        return currVal < threshold && prevVal >= threshold
    }
    companion object {
        val CODEC: Codec<Trigger> = RecordCodecBuilder.create { instance -> instance.group(
            Codec.STRING.fieldOf("trigger").forGetter(Trigger::type),
            Codec.DOUBLE.fieldOf("threshold").forGetter(Trigger::threshold),
            Codec.STRING.fieldOf("dmgType").forGetter(Trigger::dmgType),
            Codec.BOOL.fieldOf("inverted").forGetter(Trigger::inverted)
        ).apply(instance, ::Trigger) }

        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, Trigger> = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, Trigger::type,
            ByteBufCodecs.DOUBLE, Trigger::threshold,
            ByteBufCodecs.STRING_UTF8, Trigger::dmgType,
            ByteBufCodecs.BOOL, Trigger::inverted,
            ::Trigger
        )

//        fun deserialize(nbt: Tag): Trigger {
//            val type = (nbt as CompoundTag).getString("trigger")
//            val threshold = nbt.getDouble("threshold")
//            val dmgType = nbt.getString("dmgType")
//            val inverted = nbt.getBoolean("inverted")
//            return Trigger(type, threshold, dmgType, inverted)
//        }
        fun none() = Trigger("none", -1.0, "", false)
    }
}