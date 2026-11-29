package content.global.skill.farming

enum class TreeState(val treeOffset: Int, val fruitTreeOffset: Int) {
    CHECK_HEALTH(0, 14),
    CHOPPABLE(1, 0),
    STUMP(2, 19);

    fun offsetForType(patchType: PatchType): Int? {
        return when (patchType) {
            PatchType.TREE_PATCH -> treeOffset
            PatchType.FRUIT_TREE_PATCH -> fruitTreeOffset
            else -> null
        }
    }

    companion object {
        /** Whether the patch is actually governed by the rules in this file. */
        fun isTreePatch(patch: Patch): Boolean {
            val valid = setOf(PatchType.TREE_PATCH, PatchType.FRUIT_TREE_PATCH)
            return patch.patch.type in valid
        }

        /** Maps the patch state to the tree state enum. */
        fun getTreeState(patch: Patch, plantable: Plantable?): TreeState? {
            val p = plantable ?: return null
            val offset = patch.getCurrentState() - (p.value + p.stages)
            if (patch.patch.type == PatchType.FRUIT_TREE_PATCH && offset in 0..6) {
                return CHOPPABLE // trees with 0..6 fruits are all choppable
            }
            return values().firstOrNull { it.offsetForType(patch.patch.type) == offset }
        }

        /** Mutates the patch state. */
        fun changeTreeState(patch: Patch, plantable: Plantable?, from: TreeState?, to: TreeState) {
            val p = plantable ?: return
            if (from != null && getTreeState(patch, p) != from) return
            val offset = to.offsetForType(patch.patch.type) ?: return
            patch.setCurrentState(p.value + p.stages + offset)
        }
    }
}