package robotgiggle.hierophantics.data

import net.minecraft.core.HolderLookup
import robotgiggle.hierophantics.Hierophantics
import net.minecraft.world.entity.player.Player
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.server.MinecraftServer
import net.minecraft.util.datafix.DataFixTypes
import net.minecraft.world.level.Level
import net.minecraft.world.level.saveddata.SavedData
import java.util.*

class HieroServerState : SavedData() {
	private val players: HashMap<UUID, HieroPlayerState> = HashMap()

	override fun save(nbt: CompoundTag, registries: HolderLookup.Provider): CompoundTag {
		players.forEach { (uuid: UUID, playerState: HieroPlayerState) -> nbt.put(
			uuid.toString(),
			HieroPlayerState.CODEC.encodeStart(NbtOps.INSTANCE, playerState).orThrow
		) }
		return nbt
	}

	fun nameUsed(name: String): Boolean {
		var used = false
		players.forEach { (_, state) -> if (state.hieroMinds.containsKey(name)) used = true }
		return used
	}

	companion object {
		private fun load(nbt: CompoundTag, registries: HolderLookup.Provider): HieroServerState {
			val state = HieroServerState()
			nbt.allKeys.forEach { uuid ->
				state.players[UUID.fromString(uuid)] = HieroPlayerState.CODEC.parse(NbtOps.INSTANCE, nbt.getCompound(uuid)).orThrow
			}
			return state
		}

		fun getServerState(server: MinecraftServer): HieroServerState {
			val state = server.getLevel(Level.OVERWORLD)!!.dataStorage.computeIfAbsent(
				Factory(::HieroServerState, ::load, DataFixTypes.PLAYER), Hierophantics.MOD_ID
			)
			state.setDirty()
			return state
		}

		@JvmStatic
		fun getPlayerState(player: Player): HieroPlayerState {
			return getServerState(player.server!!).players.computeIfAbsent(player.uuid) { HieroPlayerState() }
		}
	}
}