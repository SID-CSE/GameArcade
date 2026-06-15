package com.example.gamearcade.taxitycoon;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Handler;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

import com.example.gamearcade.R;

import java.util.ArrayList;
import java.util.Random;
import java.util.Locale;

/**
 * GridMapView - updated with:
 * - fuelLimit passed in setup
 * - fuel running out -> game over
 * - grid hidden until Start (gridVisible)
 * - track player's passenger order (Option B)
 * - auto-submit when all picked and back to start
 * - final report includes player's passenger order + optimal path
 */
public class GridMapView extends View {

    public interface GridListener {
        void onInfoUpdate(String info);
        void onStatusUpdate(int fuel, int score, int timeLeft);
    }

    private GridListener listener;

    // Grid & paint
    private int gridSize = 6;
    private Cell[][] cells;
    private int cellSizePx;
    private final int padding = 20;
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint obstaclePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint passengerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    // Taxi
    private int taxiRow = 0, taxiCol = 0;
    private Bitmap taxiBitmap = null;

    // Passengers & snapshot
    private final ArrayList<Passenger> passengers = new ArrayList<>();
    private final ArrayList<Passenger> initialSnapshot = new ArrayList<>();
    private int initialPassengerCount = 0;

    // Player passenger order (IDs, 1-based labels for readability in final)
    private final ArrayList<Integer> playerPassengerOrder = new ArrayList<>();

    // Game state
    private boolean running = false;
    private boolean moving = false;
    private boolean disabledBeforeStart = true;
    private boolean gridVisible = false;
    private int fuel = 100;
    private int fuelLimit = 100;
    private int score = 0;
    private int timeLimit = 90;
    private int timeLeft = 90;
    private int basePickupPoints = 100;
    private int totalDistanceTravelled = 0;

    // Handlers
    private final Handler timerHandler = new Handler();
    private final Handler moveHandler = new Handler();

    // RNG
    private final Random rnd = new Random();

    public GridMapView(Context context) { super(context); init(context); }
    public GridMapView(Context context, @Nullable AttributeSet attrs) { super(context, attrs); init(context); }

    private void init(Context ctx) {
        gridPaint.setColor(0xFFCCCCCC); gridPaint.setStyle(Paint.Style.STROKE);
        obstaclePaint.setColor(0xFF888888);
        passengerPaint.setColor(0xFFE53935);
        textPaint.setColor(0xFFFFFFFF); textPaint.setTextAlign(Paint.Align.CENTER); textPaint.setTextSize(28f);

        try { taxiBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.taxi_pixel); } catch (Exception e) { taxiBitmap = null; }
    }

    public void setListener(GridListener l) { this.listener = l; }

    /**
     * Setup with fuel limit now
     */
    public void setup(int gridSize, int passengerCount, int obstaclePct, int timeLimitSec, int fuelLimit) {
        this.gridSize = Math.max(3, gridSize);
        this.timeLimit = Math.max(10, timeLimitSec);
        this.timeLeft = this.timeLimit;
        this.fuelLimit = Math.max(10, fuelLimit);
        this.fuel = this.fuelLimit;
        this.score = 0;
        this.totalDistanceTravelled = 0;
        this.disabledBeforeStart = true;
        this.running = false;
        this.moving = false;
        this.gridVisible = false;
        this.passengers.clear();
        this.initialSnapshot.clear();
        this.playerPassengerOrder.clear();
        this.taxiRow = 0; this.taxiCol = 0;
        this.initialPassengerCount = passengerCount;
        generateGrid(obstaclePct);
        placePassengers(passengerCount);
        // snapshot initial passenger positions for final optimal
        for (Passenger p : passengers) initialSnapshot.add(new Passenger(p.id, p.row, p.col));
        notifyStatus();
        invalidate();
    }

    private void generateGrid(int obstaclePct) {
        cells = new Cell[gridSize][gridSize];
        for (int r=0;r<gridSize;r++) for (int c=0;c<gridSize;c++) cells[r][c] = new Cell(r,c,false);
        int total = gridSize * gridSize;
        int obsCount = Math.max(0, (total * obstaclePct) / 100);
        int attempts = 0;
        while (obsCount > 0 && attempts < total * 10) {
            attempts++;
            int rr = rnd.nextInt(gridSize), cc = rnd.nextInt(gridSize);
            if ((rr==taxiRow && cc==taxiCol) || cells[rr][cc].hasPassenger || cells[rr][cc].isObstacle) continue;
            cells[rr][cc].isObstacle = true; obsCount--;
        }
    }

    private void placePassengers(int count) {
        passengers.clear();
        int placed = 0, tries = 0;
        while (placed < count && tries < 5000) {
            tries++;
            int r = rnd.nextInt(gridSize), c = rnd.nextInt(gridSize);
            if (cells[r][c].isObstacle) continue;
            if (r==taxiRow && c==taxiCol) continue;
            boolean taken=false; for (Passenger p: passengers) if (p.row==r && p.col==c) { taken=true; break; }
            if (taken) continue;
            Passenger p = new Passenger(placed, r, c);
            passengers.add(p); cells[r][c].hasPassenger = true; cells[r][c].passengerId = p.id; placed++;
        }
        initialPassengerCount = Math.max(initialPassengerCount, passengers.size());
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth() - padding*2, h = getHeight() - padding*2;
        cellSizePx = Math.max(1, Math.min(w,h) / gridSize);

        if (!gridVisible) {
            canvas.drawColor(0xFFFFFFFF);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setTextSize(32f); p.setColor(0xFF888888); p.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("Press Start to reveal the grid", getWidth()/2f, getHeight()/2f, p);
            return;
        }

        for (int r=0;r<gridSize;r++){
            for (int c=0;c<gridSize;c++){
                int left = padding + c*cellSizePx;
                int top = padding + r*cellSizePx;
                int right = left + cellSizePx;
                int bottom = top + cellSizePx;
                if (cells[r][c].isObstacle) canvas.drawRect(left, top, right, bottom, obstaclePaint);
                else canvas.drawRect(left, top, right, bottom, gridPaint);

                if (cells[r][c].hasPassenger) {
                    Passenger p = findPassengerAt(r,c);
                    if (p!=null) {
                        float cx = left + cellSizePx/2f, cy = top + cellSizePx/2f;
                        canvas.drawCircle(cx, cy, cellSizePx*0.28f, passengerPaint);
                        float textY = cy + (textPaint.getTextSize()/3f);
                        canvas.drawText(String.valueOf(p.id+1), cx, textY, textPaint);
                    }
                }
            }
        }

        // draw taxi
        float tx = padding + taxiCol*cellSizePx + cellSizePx/2f;
        float ty = padding + taxiRow*cellSizePx + cellSizePx/2f;
        if (taxiBitmap != null) {
            float scale = (cellSizePx*0.7f)/Math.max(taxiBitmap.getWidth(), taxiBitmap.getHeight());
            int bmpW = Math.max(1, (int)(taxiBitmap.getWidth()*scale));
            int bmpH = Math.max(1, (int)(taxiBitmap.getHeight()*scale));
            Bitmap scaled = Bitmap.createScaledBitmap(taxiBitmap, bmpW, bmpH, true);
            canvas.drawBitmap(scaled, tx - bmpW/2f, ty - bmpH/2f, null);
        } else {
            Paint taxiPaint = new Paint(Paint.ANTI_ALIAS_FLAG); taxiPaint.setColor(0xFFFFB300);
            canvas.drawCircle(tx, ty, cellSizePx*0.27f, taxiPaint);
        }
    }

    // Input
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction()!=MotionEvent.ACTION_DOWN) return false;
        if (disabledBeforeStart) { if (listener!=null) listener.onInfoUpdate("Press Start to begin."); return true; }
        if (moving) { if (listener!=null) listener.onInfoUpdate("Taxi is moving..."); return true; }

        float x = event.getX(), y = event.getY();
        int col = (int)((x - padding)/cellSizePx), row = (int)((y - padding)/cellSizePx);
        if (row<0||col<0||row>=gridSize||col>=gridSize) return false;
        if (cells[row][col].isObstacle) { if (listener!=null) listener.onInfoUpdate("Cell blocked."); return true; }

        if (cells[row][col].hasPassenger) {
            Passenger p = findPassengerAt(row,col);
            if (p!=null) moveTaxiToPassenger(p);
            return true;
        } else {
            moveTaxiToCell(row, col);
            return true;
        }
    }

    // Movement helpers
    private void moveTaxiToCellInternal(ArrayList<int[]> steps, final boolean pickAtEnd, final int pickR, final int pickC) {
        if (steps==null || steps.size()==0) { if (pickAtEnd) pickPassengerAt(pickR, pickC); checkAutoSubmit(); return; }
        moving = true;
        final int[] idx = {0};
        Runnable runner = new Runnable() {
            @Override public void run() {
                if (idx[0] >= steps.size()) {
                    moving = false; invalidate(); notifyStatus();
                    if (pickAtEnd) pickPassengerAt(pickR, pickC);
                    checkAutoSubmit();
                    return;
                }
                int[] s = steps.get(idx[0]);
                taxiRow = s[0]; taxiCol = s[1];
                totalDistanceTravelled += 1;
                fuel -= 2; if (fuel < 0) fuel = 0;
                // record if moved onto passenger cell? player passenger order is recorded when passenger picked
                idx[0]++; invalidate(); notifyStatus();
                // check fuel-out
                if (fuel <= 0) {
                    moving = false;
                    endGameWithReason("FuelOver");
                    return;
                }
                moveHandler.postDelayed(this, 160);
            }
        };
        moveHandler.post(runner);
    }

    public void moveTaxiToCell(int targetRow, int targetCol) {
        if (moving) return;
        ArrayList<int[]> steps = new ArrayList<>();
        int r = taxiRow, c = taxiCol;
        while (c != targetCol) { c += Integer.signum(targetCol - c); steps.add(new int[]{r,c}); }
        while (r != targetRow) { r += Integer.signum(targetRow - r); steps.add(new int[]{r,c}); }
        for (int[] s: steps) if (cells[s[0]][s[1]].isObstacle) { if (listener!=null) listener.onInfoUpdate("Path blocked."); return; }
        moveTaxiToCellInternal(steps, false, -1, -1);
    }

    public void moveTaxiToPassenger(final Passenger p) {
        if (p==null) return;
        if (moving) return;
        ArrayList<int[]> steps = new ArrayList<>();
        int r = taxiRow, c = taxiCol;
        while (c != p.col) { c += Integer.signum(p.col - c); steps.add(new int[]{r,c}); }
        while (r != p.row) { r += Integer.signum(p.row - r); steps.add(new int[]{r,c}); }
        for (int[] s: steps) if (cells[s[0]][s[1]].isObstacle) { if (listener!=null) listener.onInfoUpdate("Path blocked."); return; }
        moveTaxiToCellInternal(steps, true, p.row, p.col);
    }

    private void pickPassengerAt(int r, int c) {
        Passenger p = findPassengerAt(r,c);
        if (p==null) return;
        passengers.remove(p);
        cells[r][c].hasPassenger = false; cells[r][c].passengerId = -1;
        score += basePickupPoints;
        // record player's passenger order as 1-based label
        playerPassengerOrder.add(p.id + 1);
        if (listener!=null) listener.onInfoUpdate("Picked passenger " + (p.id+1) + " (+" + basePickupPoints + " pts)");
        notifyStatus();
    }

    private void checkAutoSubmit() {
        if (allPassengersPicked() && isTaxiAtStart()) {
            endGameWithReason("Submitted");
        }
    }

    // Timer & controls
    private final Runnable timerTick = new Runnable() {
        @Override public void run() {
            if (!running) return;
            timeLeft--;
            if (timeLeft <= 0) {
                running = false; timerHandler.removeCallbacks(this); endGameWithReason("TimeUp"); return;
            }
            notifyStatus();
            timerHandler.postDelayed(this, 1000);
        }
    };

    // toggle that also reveals grid
    public boolean toggleTimerAndRevealGrid() {
        if (!running) {
            running = true;
            disabledBeforeStart = false;
            gridVisible = true;
            timerHandler.postDelayed(timerTick, 1000);
            if (listener!=null) listener.onInfoUpdate("Timer started");
        } else {
            running = false;
            timerHandler.removeCallbacks(timerTick);
            if (listener!=null) listener.onInfoUpdate("Timer paused");
        }
        notifyStatus();
        invalidate();
        return running;
    }

    public void resetState() {
        timerHandler.removeCallbacks(timerTick); moveHandler.removeCallbacksAndMessages(null);
        running=false; moving=false; disabledBeforeStart=true; gridVisible=false;
        fuel = fuelLimit; score = 0; totalDistanceTravelled = 0; timeLeft = timeLimit;
        passengers.clear(); initialSnapshot.clear(); playerPassengerOrder.clear();
        generateGrid(12); placePassengers(initialPassengerCount);
        for (Passenger p : passengers) initialSnapshot.add(new Passenger(p.id, p.row, p.col));
        taxiRow = 0; taxiCol = 0; notifyStatus(); invalidate();
    }

    public void endGameWithReason(String reason) {
        running=false; moving=false; disabledBeforeStart=true; gridVisible=true;
        timerHandler.removeCallbacks(timerTick); moveHandler.removeCallbacksAndMessages(null);

        int timeBonus = Math.max(0, timeLeft);
        int fuelBonus = Math.max(0, fuel);

        // compute optimal path from initialSnapshot starting at (0,0)
        ArrayList<Integer> bestOrder = computeOptimalOrderFromSnapshot();
        double bestDist = computeDistanceForSnapshotOrder(bestOrder, 0, 0);

        double playerDist = totalDistanceTravelled;
        int distancePenalty = 0;
        if (bestDist > 0 && playerDist > bestDist) distancePenalty = (int)((playerDist - bestDist) * 2);

        int finalScore = score + timeBonus + fuelBonus - distancePenalty; if (finalScore < 0) finalScore = 0;

        // build optimal order string using initial snapshot labels (1-based)
        String optimalOrderStr = "N/A";
        if (bestOrder != null && bestOrder.size() > 0) {
            StringBuilder sb = new StringBuilder();
            for (int idx : bestOrder) {
                Passenger sp = initialSnapshot.get(idx);
                sb.append(sp.id + 1).append(" ");
            }
            optimalOrderStr = sb.toString().trim();
        }

        // build player's passenger order string (1-based labels)
        String playerOrderStr = "None";
        if (playerPassengerOrder.size() > 0) {
            StringBuilder ps = new StringBuilder();
            for (int id : playerPassengerOrder) ps.append(id).append(" ");
            playerOrderStr = ps.toString().trim();
        }

        String title = reason.equals("TimeUp") ? "Time's Up!" :
                reason.equals("FuelOver") ? "Fuel Over!" : "Level Completed!";
        String msg = String.format(Locale.US,
                "%s\nPassengers picked: %d / %d\nYour order: %s\nOptimal order (initial): %s\nYour distance: %d\nOptimal distance: %.0f\nTime left: %ds\nFuel left: %d\n\nFinal Score: %d",
                title,
                (initialPassengerCount - passengers.size()),
                initialPassengerCount,
                playerOrderStr,
                optimalOrderStr,
                (int)playerDist,
                bestDist,
                timeLeft,
                fuel,
                finalScore);

        if (listener != null) {
            listener.onInfoUpdate(msg);
            notifyStatus();
        }
    }

    // SOLUTION helpers (snapshot based)
    private ArrayList<Integer> computeOptimalOrderFromSnapshot() {
        int n = initialSnapshot.size();
        ArrayList<Integer> best = new ArrayList<>();
        if (n == 0) return best;
        if (n > 9) return snapshotNearestNeighborOrder();
        ArrayList<Integer> perm = new ArrayList<>();
        for (int i=0;i<n;i++) perm.add(i);
        double bestDist = Double.MAX_VALUE;
        PermutationUtils pu = new PermutationUtils(perm);
        do {
            double d = distanceForSnapshotOrderGivenStart(perm, 0, 0);
            if (d < bestDist) { bestDist = d; best = new ArrayList<>(perm); }
        } while (pu.nextPermutation());
        return best;
    }

    private ArrayList<Integer> snapshotNearestNeighborOrder() {
        ArrayList<Integer> order = new ArrayList<>();
        int n = initialSnapshot.size();
        if (n == 0) return order;
        boolean[] used = new boolean[n];
        int cur = -1; double bestD = Double.MAX_VALUE;
        for (int i=0;i<n;i++) {
            Passenger p = initialSnapshot.get(i);
            double d = Math.abs(p.row - 0) + Math.abs(p.col - 0);
            if (d < bestD) { bestD = d; cur = i; }
        }
        order.add(cur); used[cur]=true;
        for (int k=1;k<n;k++){
            int next=-1; double minD = Double.MAX_VALUE;
            for (int j=0;j<n;j++){
                if (used[j]) continue;
                Passenger a = initialSnapshot.get(cur), b = initialSnapshot.get(j);
                double dd = Math.abs(a.row - b.row) + Math.abs(a.col - b.col);
                if (dd < minD) { minD = dd; next = j; }
            }
            if (next == -1) break;
            order.add(next); used[next]=true; cur = next;
        }
        return order;
    }

    private double computeDistanceForSnapshotOrder(ArrayList<Integer> order, int sr, int sc) {
        return distanceForSnapshotOrderGivenStart(order, sr, sc);
    }

    private double distanceForSnapshotOrderGivenStart(ArrayList<Integer> order, int sr, int sc) {
        if (order == null || order.size()==0) return 0.0;
        double d = 0.0;
        Passenger first = initialSnapshot.get(order.get(0));
        d += Math.abs(first.row - sr) + Math.abs(first.col - sc);
        for (int i=0;i<order.size()-1;i++){
            Passenger a = initialSnapshot.get(order.get(i));
            Passenger b = initialSnapshot.get(order.get(i+1));
            d += Math.abs(a.row - b.row) + Math.abs(a.col - b.col);
        }
        Passenger last = initialSnapshot.get(order.get(order.size()-1));
        d += Math.abs(last.row - sr) + Math.abs(last.col - sc);
        return d;
    }

    // helpers for current remaining passengers
    public ArrayList<Integer> nearestNeighborOrder() {
        ArrayList<Integer> order = new ArrayList<>();
        int n = passengers.size(); if (n==0) return order;
        boolean[] used = new boolean[n]; int cur=-1; double bestD=Double.MAX_VALUE;
        for (int i=0;i<n;i++){ Passenger p=passengers.get(i); double d=Math.abs(p.row - taxiRow)+Math.abs(p.col - taxiCol); if (d<bestD){bestD=d;cur=i;} }
        order.add(cur); used[cur]=true;
        for (int k=1;k<n;k++){ int next=-1; double minD=Double.MAX_VALUE; for (int j=0;j<n;j++){ if (used[j]) continue; Passenger a=passengers.get(cur), b=passengers.get(j); double dd=Math.abs(a.row-b.row)+Math.abs(a.col-b.col); if (dd<minD){minD=dd;next=j;} } if (next==-1) break; order.add(next); used[next]=true; cur=next; }
        return order;
    }

    public ArrayList<Integer> exactBestOrder() {
        int n = passengers.size(); ArrayList<Integer> best = new ArrayList<>();
        if (n==0) return best;
        if (n>9) return nearestNeighborOrder();
        ArrayList<Integer> perm = new ArrayList<>(); for (int i=0;i<n;i++) perm.add(i);
        double bestDist = Double.MAX_VALUE; PermutationUtils pu = new PermutationUtils(perm);
        do { double d = distanceForOrderRelativeToTaxi(perm); if (d < bestDist) { bestDist = d; best = new ArrayList<>(perm); } } while (pu.nextPermutation());
        return best;
    }

    private double distanceForOrderRelativeToTaxi(ArrayList<Integer> order) {
        if (order==null||order.size()==0) return 0.0;
        double d=0.0; Passenger first=passengers.get(order.get(0)); d+=Math.abs(first.row - taxiRow)+Math.abs(first.col - taxiCol);
        for (int i=0;i<order.size()-1;i++){ Passenger a=passengers.get(order.get(i)), b=passengers.get(order.get(i+1)); d+=Math.abs(a.row-b.row)+Math.abs(a.col-b.col); }
        Passenger last=passengers.get(order.get(order.size()-1)); d+=Math.abs(last.row - taxiRow)+Math.abs(last.col - taxiCol); return d;
    }

    public double distanceForOrderPublic(ArrayList<Integer> order) { return distanceForOrderRelativeToTaxi(order); }

    public ArrayList<Integer> convertIndicesToPassengerIds(ArrayList<Integer> indices) {
        ArrayList<Integer> ids = new ArrayList<>();
        if (indices == null) return ids;
        for (int idx : indices) {
            if (idx >= 0 && idx < passengers.size()) ids.add(passengers.get(idx).id);
        }
        return ids;
    }

    public void moveAlongPassengerIds(final ArrayList<Integer> ids) {
        if (ids == null || ids.size() == 0) { if (listener!=null) listener.onInfoUpdate("No route to apply."); return; }
        final int[] pos = {0};
        Runnable runner = new Runnable() {
            @Override public void run() {
                if (pos[0] >= ids.size()) { if (listener!=null) listener.onInfoUpdate("Finished applying route."); return; }
                int targetId = ids.get(pos[0]);
                Passenger target = findPassengerById(targetId);
                pos[0]++;
                if (target == null) { moveHandler.post(this); return; }
                moveTaxiToPassenger(target);
                int estSteps = Math.abs(taxiRow - target.row) + Math.abs(taxiCol - target.col);
                int delay = Math.max(400, estSteps * 200 + 200);
                moveHandler.postDelayed(this, delay);
            }
        };
        moveHandler.post(runner);
    }

    private Passenger findPassengerById(int id) { for (Passenger p:passengers) if (p.id == id) return p; return null; }
    private Passenger findPassengerAt(int r, int c) { for (Passenger p:passengers) if (p.row==r && p.col==c) return p; return null; }

    public boolean allPassengersPicked() { return passengers.size() == 0; }
    public boolean isTaxiAtStart() { return taxiRow == 0 && taxiCol == 0; }
    public int getFuel() { return fuel; }
    public int getScore() { return score; }
    public int getTimeLeft() { return timeLeft; }

    private void notifyStatus() { if (listener != null) listener.onStatusUpdate(fuel, score, timeLeft); }

    // permutation helper
    private static class PermutationUtils {
        private final ArrayList<Integer> arr;
        private boolean first = true;
        PermutationUtils(ArrayList<Integer> arr) { this.arr = arr; java.util.Collections.sort(this.arr); }
        boolean nextPermutation() {
            if (first) { first = false; return true; }
            int i = arr.size()-2; while (i>=0 && arr.get(i) >= arr.get(i+1)) i--;
            if (i < 0) return false;
            int j = arr.size()-1; while (arr.get(j) <= arr.get(i)) j--;
            int tmp = arr.get(i); arr.set(i, arr.get(j)); arr.set(j, tmp);
            int a = i+1, b = arr.size()-1; while (a < b) { int t = arr.get(a); arr.set(a, arr.get(b)); arr.set(b, t); a++; b--; }
            return true;
        }
    }
}