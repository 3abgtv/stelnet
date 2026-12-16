package routebuttons;

import java.awt.Color;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.ui.Alignment;
import com.fs.starfarer.api.ui.ButtonAPI;
import com.fs.starfarer.api.ui.CutStyle;
import com.fs.starfarer.api.ui.Fonts;
import com.fs.starfarer.api.ui.IntelUIAPI;
import com.fs.starfarer.api.ui.PositionAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.ui.UIComponentAPI;
import java.util.List;
import java.util.Objects;
import stelnet.board.commodity.table.ProfitTableContent;
import stelnet.board.commodity.table.ProfitTableRow;
import stelnet.util.ColorHelper;
import stelnet.util.CommonL10n;
import stelnet.util.L10n;
import uilib.EventHandler;
import uilib.Table;
import uilib.TableContent;
import uilib.UiConstants;

final class RouteProfitTable extends Table {
    private static final float COLUMN_GAP = 3f;
    private static final float MIN_DATA_WIDTH = 420f;
    private static final int BUY_COLUMN = 3;
    private static final int SELL_COLUMN = 6;

    private final String title;
    private final float width;
    private final ViewRows content;

    RouteProfitTable(String title, float width, ProfitTableContent content) {
        this(title, width, new ViewRows(content));
    }

    private RouteProfitTable(String title, float width, ViewRows content) {
        super(title, width, 0, content);
        this.title = title;
        this.width = width;
        this.content = content;
    }

    @Override
    public void render(TooltipMakerAPI tooltip) {
        float tableWidth = width - 24;
        String label = Global.getSettings().getModManager().isModEnabled("stelnet-translation")
            ? "导航" : L10n.get(CommonL10n.GO);
        float buttonWidth = Global.getSettings().computeStringWidth(label, Fonts.DEFAULT_SMALL) + 20;
        float extraPerColumn = buttonWidth + 6 + COLUMN_GAP;
        List<ProfitTableRow> rows = content.getRows();
        float minDataWidth = Math.min(MIN_DATA_WIDTH, tableWidth * 0.72f);
        if (rows.isEmpty() || tableWidth - 2 * extraPerColumn < minDataWidth) {
            super.render(tooltip);
            return;
        }

        Object[] baseHeaders = content.getHeaders(tableWidth - 2 * extraPerColumn);
        Object[] headers = insertButtonColumns(baseHeaders, 2, buttonWidth + 6);
        tooltip.beginTable(Global.getSector().getPlayerFaction(), UiConstants.TABLE_ROW_HEIGHT, headers);
        for (ProfitTableRow row : rows) {
            tooltip.addRow(insertButtonColumns(row.buildObjectArray(), 3, ""));
        }
        tooltip.addTable(title, 0, 1);
        UIComponentAPI table = tooltip.getPrev();
        if (table == null) return;
        float tableHeight = tooltip.getHeightSoFar();
        float buyX = offset(headers, BUY_COLUMN);
        float sellX = offset(headers, SELL_COLUMN);
        Color textColor = ColorHelper.basePlayerColor();
        Color backgroundColor = ColorHelper.darkPlayerColor();
        try {
            for (int index = 0; index < rows.size(); index++) {
                ProfitTableRow row = rows.get(index);
                float fromBottom = (rows.size() - index - 1) * UiConstants.TABLE_ROW_HEIGHT + 1;
                MarketAPI buy = row.getBuyMarket();
                MarketAPI sell = row.getSellMarket();
                addButton(tooltip, table, buy, label, buttonWidth, fromBottom, buyX, textColor, backgroundColor);
                if (buy != sell && (buy == null || sell == null || !Objects.equals(buy.getId(), sell.getId()))) {
                    addButton(tooltip, table, sell, label, buttonWidth, fromBottom, sellX, textColor, backgroundColor);
                }
            }
        } finally {
            tooltip.setHeightSoFar(tableHeight);
        }
    }

    private static Object[] insertButtonColumns(Object[] source, int stride, Object cellValue) {
        Object[] result = new Object[source.length + 2 * stride];
        int target = 0;
        for (int column = 0; column < source.length / stride; column++) {
            System.arraycopy(source, column * stride, result, target, stride);
            target += stride;
            if (column == 2 || column == 4) {
                if (stride == 2) {
                    result[target] = "";
                    result[target + 1] = cellValue;
                } else {
                    System.arraycopy(source, column * stride, result, target, stride);
                    result[target + 2] = cellValue;
                }
                target += stride;
            }
        }
        return result;
    }

    private static float offset(Object[] headers, int column) {
        float result = 0;
        for (int i = 0; i < column; i++) {
            result += ((Number) headers[2 * i + 1]).floatValue() + COLUMN_GAP;
        }
        return result;
    }

    private static void addButton(TooltipMakerAPI tooltip, UIComponentAPI table, MarketAPI market,
                                  String label, float width, float fromBottom, float x,
                                  Color textColor, Color backgroundColor) {
        if (market == null || market.getPrimaryEntity() == null) return;
        EventHandler route = new EventHandler() {
            @Override
            public void onConfirm(IntelUIAPI ui) {
                SectorEntityToken target = market.getPrimaryEntity();
                if (target != null) Global.getSector().layInCourseFor(target);
            }
        };
        ButtonAPI button = tooltip.addButton(label, route, textColor, backgroundColor,
            Alignment.MID, CutStyle.C2_MENU, width, UiConstants.DEFAULT_ROW_HEIGHT, 0);
        PositionAPI position = button.getPosition();
        position.belowLeft(table, -position.getHeight() - fromBottom).setXAlignOffset(x);
    }

    // The table is rebuilt when the intel view refreshes. Only layout and rendering share these rows.
    static final class ViewRows implements TableContent {
        private final ProfitTableContent source;
        private List<ProfitTableRow> rows;

        ViewRows(ProfitTableContent source) {
            this.source = source;
        }

        @Override
        public Object[] getHeaders(float width) {
            return source.getHeaders(width);
        }

        @Override
        public List<ProfitTableRow> getRows() {
            if (rows == null) rows = List.copyOf(source.getRows());
            return rows;
        }
    }
}
