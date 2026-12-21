package core.api.regionspec.contracts

import core.game.world.map.RegionChunk
import core.game.world.map.build.DynamicRegion

class EmptyRegionContract : RegionSpecContract {
    override fun instantiateRegion(): DynamicRegion {
        val borders = DynamicRegion.reserveArea(RegionChunk.SIZE, RegionChunk.SIZE)
        val dyn = DynamicRegion(borders)
        return dyn
    }
}
