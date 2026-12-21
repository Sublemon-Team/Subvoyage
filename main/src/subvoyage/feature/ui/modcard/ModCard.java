package subvoyage.feature.ui.modcard;

import arc.Core;
import arc.Events;
import arc.scene.Element;
import arc.scene.Group;
import arc.scene.ui.Button;
import arc.scene.ui.Label;
import arc.scene.ui.layout.Cell;
import arc.scene.ui.layout.Table;
import arc.util.Nullable;
import arc.util.Strings;
import lombok.RequiredArgsConstructor;
import mindustry.Vars;
import mindustry.game.EventType;
import mindustry.game.EventType.ClientLoadEvent;
import mindustry.gen.Icon;
import mindustry.mod.Mods;
import mindustry.ui.Bar;
import mindustry.ui.BorderImage;
import mindustry.ui.Styles;
import subvoyage.core.SvPal;
import subvoyage.feature.Feature;

@RequiredArgsConstructor
public class ModCard implements Feature {
    private final String mod;

    @Nullable
    private Table patchedCard;

    @Override
    public void init() {
        Events.on(ClientLoadEvent.class, e -> {
            Vars.ui.mods.shown(() -> {
                patchedCard = null;
                Core.app.post(this::tryPatch);
            });
            Vars.ui.mods.hidden(() -> patchedCard = null);

            Events.run(EventType.Trigger.update, () -> {
                if (!Vars.ui.mods.isShown()) return;
                if (patchedCard != null && patchedCard.getScene() != null) return;
                tryPatch();
            });
        });
    }

    private void tryPatch() {
        Mods.LoadedMod self = Vars.mods.getMod(mod);
        if (self == null) return;

        String title = Strings.stripColors(self.meta.displayName);
        Table card = findModCard(Vars.ui.mods.cont, title);
        if (card == null || card == patchedCard) return;

        ModCardParts parts = extractParts(card);
        if (parts == null) return;

        patchRightButtons(parts.rightTable);
        patchTitle(parts.textTable, self);
        patchIcon(parts.icon);

        patchedCard = card;
    }

    private void patchRightButtons(@Nullable Table rightTable) {
        if (rightTable == null) return;
        rightTable.button(Icon.settings, Styles.clearNonei, () ->
                Vars.ui.showConfirm("@settings", "@settings", () -> {})
        ).size(50f).tooltip("@settings");
    }

    private void patchTitle(@Nullable Table textTable, Mods.LoadedMod self) {
        if (textTable == null || textTable.getChildren().isEmpty()) return;

        Cell<?> firstCell = textTable.getCells().first();
        if (firstCell == null || !(firstCell.get() instanceof Label label)) return;

        var title = Core.bundle.get(mod);
        if(!self.shouldBeEnabled()) {
            title += " [red](" + Core.bundle.get("mod.disabled") + ")";
        }
        label.setText(title);

        Table wrap = new Table();
        wrap.top().left();
        wrap.add(label).ellipsis(true).growX().top().left();
        wrap.row();
        wrap.add("@"+mod+".description").padLeft(2f).padTop(4f).wrap().growX().top().left();
        wrap.row();
        wrap.add(new Bar("Achievements (10/30)", SvPal.accent, () -> 0.3f)).height(18).pad(4f).padTop(6f).growX().top().left();

        firstCell.setElement(wrap).growX().top().left();
    }

    private void patchIcon(BorderImage icon) {
        if(icon == null) return;

        icon.border(SvPal.accent);
    }

    @Nullable
    private ModCardParts extractParts(Table card) {
        if (!(card instanceof Button b)) return null;
        var children = b.getChildren();
        if (children.isEmpty()) return null;

        Table left = children.get(0) instanceof Table t ? t : null;
        Table right = children.size > 1 && children.get(1) instanceof Table t ? t : null;

        BorderImage icon = null;
        Table text = null;
        if (left != null) {
            for (Element e : left.getChildren()) {
                if (e instanceof BorderImage bi && icon == null) icon = bi;
                else if (e instanceof Table t && text == null) text = t;
            }
        }
        return new ModCardParts(b, icon, text, right);
    }

    @Nullable
    private Table findModCard(Group root, String title) {
        for (Element e : root.getChildren()) {
            if (e instanceof Label l && Strings.stripColors(l.getText().toString()).contains(title)) {
                Element p = e.parent;
                while (p != null && !(p instanceof Button)) p = p.parent;
                if (p instanceof Table t) return t;
            }
            if (e instanceof Group g) {
                Table res = findModCard(g, title);
                if (res != null) return res;
            }
        }
        return null;
    }

    private record ModCardParts(Button button, @Nullable BorderImage icon, @Nullable Table textTable, @Nullable Table rightTable) {}
}