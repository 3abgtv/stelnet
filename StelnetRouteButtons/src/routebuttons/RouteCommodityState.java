package routebuttons;

import java.util.List;
import java.util.Map;
import lunalib.lunaSettings.LunaSettings;
import org.lwjgl.input.Keyboard;
import stelnet.board.commodity.CommodityAction;
import stelnet.board.commodity.CommodityState;
import stelnet.board.commodity.IntelTracker;
import stelnet.board.commodity.table.ProfitTableContent;
import stelnet.board.commodity.view.board.TabViewButton;
import uilib.Renderable;
import uilib.TabButton;
import uilib.TabViewContainer;
import uilib.Table;
import uilib.property.Size;

final class RouteCommodityState extends CommodityState {
    private final CommodityState original;

    RouteCommodityState(CommodityState original) {
        this.original = original;
    }

    @Override public String getCommodityId() { return original.getCommodityId(); }
    @Override public void setCommodityId(String id) { original.setCommodityId(id); }
    @Override public CommodityAction getActiveTab() { return original.getActiveTab(); }
    @Override public void setActiveTab(CommodityAction tab) { original.setActiveTab(tab); }
    @Override public IntelTracker getIntelTracker() { return original.getIntelTracker(); }
    @Override public void setIntelTracker(IntelTracker tracker) { original.setIntelTracker(tracker); }

    @Override
    public List<Renderable> toRenderableList(Size size) {
        List<Renderable> views = original.toRenderableList(size);
        CommodityAction profit = CommodityAction.PROFIT;
        if (getActiveTab() != profit || Boolean.FALSE.equals(
            LunaSettings.getBoolean(RouteButtonsMod.ID, RouteButtonsMod.SETTING))) {
            return views;
        }

        for (Renderable view : views) {
            if (!(view instanceof TabViewContainer)) continue;
            TabViewContainer tabs = (TabViewContainer) view;
            for (Map.Entry<TabButton, Renderable> tab : tabs.getTabs().entrySet()) {
                if (!(tab.getKey() instanceof TabViewButton) || tab.getKey().getShortcut() != Keyboard.KEY_P
                    || tab.getValue().getClass() != Table.class) continue;

                String commodityId = getCommodityId();
                float width = tabs.getSize().getWidth();
                ProfitTableContent content = new ProfitTableContent(
                    profit.getSellMarkets(commodityId), profit.getBuyMarkets(commodityId), commodityId);
                tab.setValue(new RouteProfitTable(commodityId, width, content));
                return views;
            }
        }
        return views;
    }
}
