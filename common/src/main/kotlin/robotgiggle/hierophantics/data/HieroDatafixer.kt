package robotgiggle.hierophantics.data

import at.petrak.hexcasting.api.casting.iota.GarbageIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.iota.ListIota
import at.petrak.hexcasting.api.casting.iota.NullIota
import at.petrak.hexcasting.api.casting.iota.PatternIota
import at.petrak.hexcasting.api.casting.math.HexAngle
import at.petrak.hexcasting.api.casting.math.HexDir
import at.petrak.hexcasting.api.casting.math.HexPattern
import at.petrak.hexcasting.api.casting.math.HexSignature
import at.petrak.hexcasting.api.utils.TreeList
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import java.util.Optional

object HieroDatafixer {
    /**
     * In 1.20, minds stored their hex as a raw `CompoundTag` representing a serialized `ListIota`, rather than
     * the `Optional<TreeList<Iota>>` which is used now. This codec exists to handle data in that old format
     * when updating your world.
     */
    val OLD_MIND_CODEC: Codec<HieroMind> = RecordCodecBuilder.create { instance -> instance.group(
        CompoundTag.CODEC.fieldOf("hex").forGetter{ throw NotImplementedError("Datafixer codec should never be used to encode") },
        Trigger.CODEC.fieldOf("trigger").forGetter{ throw NotImplementedError("Datafixer codec should never be used to encode") },
        Codec.BOOL.fieldOf("muted").forGetter{ throw NotImplementedError("Datafixer codec should never be used to encode") }
    ).apply(instance, { a, b, c -> HieroMind(Optional.of(parseOldListIota(a)), b, c) }) }

    /**
     * Takes a `CompoundTag` representing a 1.20-style serialized `ListIota` and parses it into a `TreeList<Iota>`.
     * Patterns and nested lists get properly converted; everything else just becomes garbage since I don't really
     * think it's worth the effort of manually writing a datafixer for every single iota type.
     */
    fun parseOldListIota(oldListIota: CompoundTag): TreeList<Iota> {
        val iotas = oldListIota.getList("hexcasting:data", Tag.TAG_COMPOUND.toInt())
        val result = mutableListOf<Iota>()
        for (iotaTag in iotas) {
            if (iotaTag !is CompoundTag) {
                result.add(GarbageIota())
            } else if (iotaTag.getString("hexcasting:type") == "hexcasting:pattern") {
                // if it's a pattern, manually parse into the 1.21 pattern format
                val patTag = iotaTag.getCompound("hexcasting:data")
                val startDir = HexDir.entries.getOrNull(patTag.getByte("start_dir").toInt())
                val angles = patTag.getByteArray("angles").map{ byte -> HexAngle.entries.getOrNull(byte.toInt()) }
                val builder = HexSignature.Builder()
                angles.forEach{ angle -> builder.addAngle(angle) }
                result.add(PatternIota(HexPattern(startDir, builder.build())))
            } else if (iotaTag.getString("hexcasting:type") == "hexcasting:list") {
                // if it's a nested list, we can recurse this function to parse it
                result.add(ListIota(parseOldListIota(iotaTag)))
            } else {
                // for anything else, don't bother parsing; just add a garbage iota
                result.add(GarbageIota())
            }
        }
        return TreeList.from(result)
    }
}