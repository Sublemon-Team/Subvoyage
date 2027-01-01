package subvoyage.content.common.type.block.component;

import arc.graphics.g2d.TextureRegion;
import lombok.RequiredArgsConstructor;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.world.Block;
import subvoyage.feature.ext.block.BlockComponent;

@RequiredArgsConstructor
public class ReplaceTeamIconc<T extends Block, B extends Building> implements BlockComponent<T, B> {
    private final Team team;

    @Override
    public TextureRegion[] icons(T block) {
        return new TextureRegion[]{block.region, block.teamRegions[team.id]};
    }
}