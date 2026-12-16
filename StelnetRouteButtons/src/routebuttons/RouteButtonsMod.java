package routebuttons;

import com.fs.starfarer.api.BaseModPlugin;
import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.SectorAPI;
import com.fs.starfarer.api.campaign.comm.IntelInfoPlugin;
import com.fs.starfarer.api.campaign.comm.IntelManagerAPI;
import stelnet.board.commodity.CommodityBoard;
import stelnet.board.commodity.CommodityState;

public final class RouteButtonsMod extends BaseModPlugin {
    static final String ID = "stelnet_route_buttons";
    static final String SETTING = "routeButtonsEnabled";
    private BoardHook hook;

    @Override
    public void onGameLoad(boolean newGame) {
        hook = null;
        SectorAPI sector = Global.getSector();
        sector.removeTransientScriptsOfClass(BoardHook.class);
        String version = Global.getSettings().getModManager().getModSpec("stelnet").getVersion();
        if (!"3.3.0".equals(version)) {
            Global.getLogger(getClass()).warn("Route buttons support Stellar Networks 3.3.0. Found " + version);
            return;
        }
        hook = new BoardHook(sector.getIntelManager());
        hook.advance(0);
        sector.addTransientScript(hook);
    }

    @Override
    public void beforeGameSave() {
        if (hook != null) {
            hook.suspended = true;
            hook.detach();
        }
    }

    @Override
    public void afterGameSave() {
        resume();
    }

    @Override
    public void onGameSaveFailed() {
        resume();
    }

    private void resume() {
        if (hook != null) {
            hook.suspended = false;
            hook.advance(0);
        }
    }

    private static final class RouteBoard extends CommodityBoard {
        private final RouteCommodityState state;

        private RouteBoard(CommodityBoard original) {
            state = new RouteCommodityState(original.getRenderableState());
            setImportant(original.isImportant());
        }

        @Override
        public CommodityState getRenderableState() {
            return state;
        }

        @Override
        public void restore() {
            state.getIntelTracker().restore();
        }
    }

    private static final class BoardHook implements EveryFrameScript {
        private final IntelManagerAPI intel;
        private CommodityBoard original;
        private RouteBoard installed;
        private boolean suspended;
        private boolean disabled;

        private BoardHook(IntelManagerAPI intel) {
            this.intel = intel;
        }

        @Override
        public void advance(float amount) {
            if (suspended || disabled) return;
            IntelInfoPlugin current = intel.getFirstIntel(CommodityBoard.class);
            if (current == null || current == installed || current.getClass() != CommodityBoard.class) return;

            CommodityBoard board = (CommodityBoard) current;
            try {
                if (board != original) {
                    original = board;
                    installed = new RouteBoard(board);
                }
                installed.setImportant(board.isImportant());
                exchange(board, installed);
                if (intel.getFirstIntel(CommodityBoard.class) != installed) {
                    throw new IllegalStateException("The replacement was not indexed as a commodity board");
                }
                Global.getLogger(RouteButtonsMod.class).info("Route buttons attached to the Stellar Networks commodity board");
            } catch (RuntimeException | LinkageError e) {
                disabled = true;
                if (installed != null && intel.hasIntel(installed)) intel.removeIntel(installed);
                if (!intel.hasIntel(board)) addPreservingTimestamp(board, board.getPlayerVisibleTimestamp());
                Global.getLogger(RouteButtonsMod.class).warn("Could not attach route buttons", e);
            }
        }

        private void detach() {
            if (installed == null || !intel.hasIntel(installed)) return;
            original.setImportant(installed.isImportant());
            exchange(installed, original);
            if (intel.hasIntel(installed) || !intel.hasIntel(original)) {
                throw new IllegalStateException("Could not restore the original Stellar Networks board before saving");
            }
        }

        private void exchange(CommodityBoard from, CommodityBoard to) {
            Long timestamp = from.getPlayerVisibleTimestamp();
            intel.removeIntel(from);
            addPreservingTimestamp(to, timestamp);
        }

        private void addPreservingTimestamp(CommodityBoard board, Long timestamp) {
            intel.addIntel(board, true);
            board.setPlayerVisibleTimestamp(timestamp);
        }

        @Override
        public boolean isDone() {
            return disabled;
        }

        @Override
        public boolean runWhilePaused() {
            return true;
        }
    }
}
