package WizardTD;

import processing.core.PApplet;

public class RealPlay {

    // RealPlay calls App's input callbacks directly from this thread instead of going through
    // Processing's own serialized event queue (which is what makes a real click or key press
    // always safe), so it can race the animation thread's draw() while it iterates towers/
    // monsters. Retrying past an occasional ConcurrentModificationException here is purely a
    // test-harness accommodation; it is not something a real click/keypress can ever trigger.
    private static void safeClick(App app) throws InterruptedException {
        for (int attempt = 0; attempt < 5; attempt++) {
            try {
                app.mousePressed(null);
                return;
            } catch (java.util.ConcurrentModificationException e) {
                Thread.sleep(20);
            }
        }
    }

    public static void main(String[] args) throws Exception {
        App app = new App();
        Thread sketchThread = new Thread(() -> {
            PApplet.runSketch(new String[] { "WizardTD.App" }, app);
        });
        sketchThread.setDaemon(true);
        sketchThread.start();

        // Wait for setup() to finish.
        long waitStart = System.currentTimeMillis();
        while (app.bg == null && System.currentTimeMillis() - waitStart < 15000) {
            Thread.sleep(100);
        }
        if (app.bg == null) {
            System.out.println("setup never completed, aborting");
            return;
        }
        System.out.println("setup complete, waves=" + app.waves.size());

        // Find empty tiles adjacent to the path as tower spots.
        java.util.List<int[]> spots = new java.util.ArrayList<>();
        for (int row = 0; row < app.bg.length; row++) {
            String line = app.bg[row];
            for (int col = 0; col < line.length(); col++) {
                if (line.charAt(col) != ' ') continue;
                boolean adjacentToPath =
                        (col > 0 && line.charAt(col - 1) == 'X') ||
                        (col + 1 < line.length() && line.charAt(col + 1) == 'X') ||
                        (row > 0 && col < app.bg[row - 1].length() && app.bg[row - 1].charAt(col) == 'X') ||
                        (row + 1 < app.bg.length && col < app.bg[row + 1].length() && app.bg[row + 1].charAt(col) == 'X');
                if (adjacentToPath) spots.add(new int[]{col, row});
            }
        }
        System.out.println("found " + spots.size() + " candidate tower spots");

        // Switch into build mode, then place towers spread across the found spots.
        app.mouseX = App.WIDTH - 90;
        app.mouseY = App.HEIGHT - 455; // T button
        safeClick(app);

        int step = Math.max(1, spots.size() / 10);
        for (int i = 0; i < spots.size() && i / step < 10; i += step) {
            int[] s = spots.get(i);
            app.mouseX = s[0] * 32 + 16;
            app.mouseY = s[1] * 32 + App.TOPBAR + 16;
            safeClick(app);
            Thread.sleep(30); // give the animation thread room between placements
        }
        System.out.println("towers placed: " + app.towers.size());

        int lastWave = -1;
        long start = System.currentTimeMillis();
        long maxRuntimeMs = 240_000; // 4 minutes wall clock safety cap
        while (System.currentTimeMillis() - start < maxRuntimeMs) {
            Thread.sleep(200);
            // Top up towers with spare mana periodically.
            for (int[] s : spots) {
                int px = s[0] * 32, py = s[1] * 32 + App.TOPBAR;
                boolean exists = false;
                for (Tower t : app.towers) if (t.getX() == px && t.getY() == py) { exists = true; break; }
                if (!exists && app.initial_mana > app.tower_cost) {
                    app.mouseX = px + 16;
                    app.mouseY = py + 16;
                    safeClick(app);
                }
            }
            if (app.currentWaveIndex != lastWave) {
                System.out.println("t+" + (System.currentTimeMillis() - start) + "ms wave=" + app.currentWaveIndex
                        + " mana=" + app.initial_mana + " towers=" + app.towers.size() + " monsters=" + app.monsters.size());
                lastWave = app.currentWaveIndex;
            }
            if (!app.gameRunning) {
                System.out.println("GAME OVER at t+" + (System.currentTimeMillis() - start) + "ms Victory=" + app.Victory
                        + " mana=" + app.initial_mana);
                System.exit(0);
            }
        }
        System.out.println("Timed out. wave=" + app.currentWaveIndex + " mana=" + app.initial_mana
                + " monsters=" + app.monsters.size() + " towers=" + app.towers.size());
        System.exit(0);
    }
}
