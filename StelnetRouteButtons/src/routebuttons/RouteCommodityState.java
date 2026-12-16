package routebuttons;

import com.fs.starfarer.api.campaign.econ.MarketAPI;
import java.util.ArrayList;
import java.util.List;
import lunalib.lunaSettings.LunaSettings;
import org.lwjgl.input.Keyboard;
import stelnet.board.commodity.CommodityAction;
import stelnet.board.commodity.CommodityState;
import stelnet.board.commodity.IntelTracker;
import stelnet.board.commodity.table.BuyTableContent;
import stelnet.board.commodity.table.ProfitTableContent;
import stelnet.board.commodity.table.SellTableContent;
import stelnet.board.commodity.view.board.CommodityViewFactory;
import stelnet.board.commodity.view.board.DeleteViewFactory;
import stelnet.board.commodity.view.board.IntelViewFactory;
import stelnet.board.commodity.view.board.TabViewButton;
import uilib.Renderable;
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
        CommodityAction profit = CommodityAction.PROFIT;
        if (getActiveTab() != profit || Boolean.FALSE.equals(
            LunaSettings.getBoolean(RouteButtonsMod.ID, RouteButtonsMod.SETTING))) {
            return original.toRenderableList(size);
        }

        String commodityId = getCommodityId();
        float width = size.getWidth() - 210;
        List<MarketAPI> buy = profit.getBuyMarkets(commodityId);
        List<MarketAPI> sell = profit.getSellMarkets(commodityId);
        TabViewContainer tabs = new TabViewContainer();
        tabs.setSize(new Size(width, size.getHeight()));
        tabs.addTab(new TabViewButton(CommodityAction.BUY, profit, Keyboard.KEY_B),
            new Table(commodityId, width, 0, new BuyTableContent(commodityId, buy)), false);
        tabs.addTab(new TabViewButton(CommodityAction.SELL, profit, Keyboard.KEY_S),
            new Table(commodityId, width, 0, new SellTableContent(commodityId, sell)), false);
        ProfitTableContent content = new ProfitTableContent(sell, buy, commodityId);
        tabs.addTab(new TabViewButton(profit, profit, Keyboard.KEY_P),
            new RouteProfitTable(commodityId, width, content), true);

        IntelTracker tracker = getIntelTracker();
        List<Renderable> views = new ArrayList<>();
        views.add(tabs);
        views.addAll(new IntelViewFactory(commodityId, profit, tracker).create(size));
        views.addAll(new CommodityViewFactory(commodityId).create(size));
        views.addAll(new DeleteViewFactory(commodityId, tracker).create(size));
        return views;
    }
}
