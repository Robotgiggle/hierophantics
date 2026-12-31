package robotgiggle.hierophantics.registry

import com.mojang.serialization.Codec
import robotgiggle.hierophantics.Hierophantics
import net.minecraft.advancements.critereon.SimpleCriterionTrigger
import net.minecraft.advancements.CriterionTrigger
import net.minecraft.server.level.ServerPlayer
import net.minecraft.advancements.critereon.ContextAwarePredicate
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceLocation
import java.util.Optional

//object HierophanticsEffects : HierophanticsRegistrar<MobEffect>(Registries.MOB_EFFECT, { BuiltInRegistries.MOB_EFFECT })

object HierophanticsAdvancements : HierophanticsRegistrar<CriterionTrigger<*>>(Registries.TRIGGER_TYPE, { BuiltInRegistries.TRIGGER_TYPES }) {
	@JvmField
	val EMBED_MIND = register("embed_mind", ::EmbedMindCriterionTrigger)
	@JvmField
	val WASTE_MIND = register("waste_mind", ::WasteMindCriterionTrigger)
	@JvmField
	val ALL_TRIGGERS = register("all_triggers", ::AllTriggersCriterionTrigger)
	@JvmField
	val FUSE_VILLAGERS = register("fuse_villagers", ::FuseVillagersCriterionTrigger)
	@JvmField
	val FUSE_TO_SELF = register("fuse_to_self", ::FuseToSelfCriterionTrigger)
}

// this base class skips over all the usual check-for-conditions parts of the criterion trigger system
// since all of these criteria are just manually triggered via the trigger() method
abstract class BaseCriterionTrigger<T : BaseCriterionTrigger.BaseTriggerInstance> : SimpleCriterionTrigger<T>() {
	fun trigger(player: ServerPlayer) = trigger(player) { true }

	open class BaseTriggerInstance(val id: ResourceLocation) : SimpleInstance {
		override fun player(): Optional<ContextAwarePredicate> = Optional.empty()
	}
}

class EmbedMindCriterionTrigger : BaseCriterionTrigger<EmbedMindCriterionTrigger.Instance>() {
	override fun codec() = Codec.unit(::Instance)
	class Instance : BaseTriggerInstance(Hierophantics.id("embed_mind"))
}

class WasteMindCriterionTrigger : BaseCriterionTrigger<WasteMindCriterionTrigger.Instance>() {
	override fun codec() = Codec.unit(::Instance)
	class Instance : BaseTriggerInstance(Hierophantics.id("waste_mind"))
}

class AllTriggersCriterionTrigger : BaseCriterionTrigger<AllTriggersCriterionTrigger.Instance>() {
	override fun codec() = Codec.unit(::Instance)
	class Instance : BaseTriggerInstance(Hierophantics.id("all_triggers"))
}

class FuseVillagersCriterionTrigger : BaseCriterionTrigger<FuseVillagersCriterionTrigger.Instance>() {
	override fun codec() = Codec.unit(::Instance)
	class Instance : BaseTriggerInstance(Hierophantics.id("fuse_villagers"))
}

class FuseToSelfCriterionTrigger : BaseCriterionTrigger<FuseToSelfCriterionTrigger.Instance>() {
	override fun codec() = Codec.unit(::Instance)
	class Instance : BaseTriggerInstance(Hierophantics.id("fuse_to_self"))
}

//abstract class BaseCriterion<T : BaseCriterion.BaseCondition>(private val id: ResourceLocation) : SimpleCriterionTrigger<T>() {
//	override fun createInstance(obj: JsonObject, playerPredicate: ContextAwarePredicate, predicateDeserializer: DeserializationContext): T = createCondition()
//	protected abstract fun createCondition(): T
//
//	fun trigger(player: ServerPlayer) = trigger(player) { true }
//	override fun getId(): ResourceLocation = id
//
//	abstract class BaseCondition(id: ResourceLocation) : AbstractCriterionTriggerInstance(id, ContextAwarePredicate.ANY)
//}
//
//class EmbedMindCriterion : BaseCriterion<EmbedMindCriterion.Condition>(Hierophantics.id("embed_mind")) {
//	override fun createCondition() = Condition()
//	class Condition : BaseCondition(Hierophantics.id("embed_mind"))
//}
//
//class WasteMindCriterion : BaseCriterion<WasteMindCriterion.Condition>(Hierophantics.id("waste_mind")) {
//    override fun createCondition() = Condition()
//	class Condition : BaseCondition(Hierophantics.id("waste_mind"))
//}
//
//class AllTriggersCriterion : BaseCriterion<AllTriggersCriterion.Condition>(Hierophantics.id("all_triggers")) {
//	override fun createCondition() = Condition()
//	class Condition : BaseCondition(Hierophantics.id("all_triggers"))
//}
//
//class FuseVillagersCriterion : BaseCriterion<FuseVillagersCriterion.Condition>(Hierophantics.id("fuse_villagers")) {
//	override fun createCondition() = Condition()
//	class Condition : BaseCondition(Hierophantics.id("fuse_villagers"))
//}
//
//class FuseToSelfCriterion : BaseCriterion<FuseToSelfCriterion.Condition>(Hierophantics.id("fuse_to_self")) {
//	override fun createCondition() = Condition()
//	class Condition : BaseCondition(Hierophantics.id("fuse_to_self"))
//}