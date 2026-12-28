package WizardTD;

import processing.core.PApplet;
import processing.core.PFont;
import processing.core.PGraphics;
import processing.core.PImage;
import processing.data.JSONArray;
import processing.data.JSONObject;
import processing.event.MouseEvent;

import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

import java.io.*;
import java.util.*;

// F/P/T/U1/U2/U3/M can also be toggled/triggered from the keyboard (keys f,p,t,1,2,3) as an
// alternative to clicking their sidebar buttons.

public class App extends PApplet {

    public static final int CELLSIZE = 32;
    public static final int SIDEBAR = 120;
    public static final int TOPBAR = 40;
    public static final int BOARD_WIDTH = 20;

    public static int WIDTH = CELLSIZE * BOARD_WIDTH + SIDEBAR;
    public static int HEIGHT = BOARD_WIDTH * CELLSIZE + TOPBAR;

    public static final int FPS = 60;

    public String configPath;

    public Random random = new Random();
    private Grass grass;
    private Shrub shrub;
    private Path path0;
    private Path path1;
    private Path path2;
    private Path path3;
    private Wizard wizard;
    private Monster monster;
    String[] bg;
    char[][] monsterpath;

    // monsters for the class

    int spawnDelay;
    int maxMonster; // quantity
    int monsterspawned = 0;
    long lastSpawnTime = 0;
    private List<MonsterAttributes> spawnQueue = new ArrayList<>();
    private Map<String, PImage> monsterSprites = new HashMap<>();

    ArrayList<Monster> monsters = new ArrayList<Monster>();
    ArrayList<Tower> towers = new ArrayList<Tower>();
    ArrayList<int[]> startingpositions = new ArrayList<>();
    ArrayList<Wave> waves = new ArrayList<Wave>();

    int currentWaveIndex = 0;

    private int startingx = 0;
    private int startingy = 0;

    private int startx;
    private int starty;
    // for the buttons

    private boolean Tkeypressed = false;
    private boolean Fkeypressed = false;
    private boolean PkeyPressed = false;
    private boolean RKeyPressed = false;
    private boolean u1_clicked = false;
    private boolean u2_clicked = false;
    private boolean u3_clicked = false;

    // for the mana
    int initialmana;
    int initial_mana;
    int initial_mana_cap;
    int initial_mana_gained_per_second;
    int manaBarWidth;
    long ManaUpdate;
    int tower_cost;
    int tower_range;
    float tower_speed;
    int tower_damage;
    int manaPoolSpellCost;
    int manaPoolSpellCostIncrease;
    float manaPoolSpellCapMultiplier;
    float manaPoolSpellManaGainedMultiplier;
    // base values read from config, used to reset state the ManaPool spell mutates on restart
    int baseManaCap;
    int baseManaGainedPerSecond;
    int baseManaPoolSpellCost;
    // selecting towers and waveg
    int currentwaveIndex = 0;
    Tower selectedTower = null;

    ArrayList<FireBall> fireballs = new ArrayList<>();
    PImage fireballImage;
    PImage[] deathanimation;
    boolean Victory = false;
    boolean gameRunning = true;

    // for the waves
    long currentWaveDuration;

    // virtual game clock: frozen while paused, runs 2x real time while fast-forwarding.
    // All in-game timers (tower cooldowns, mana regen, spawn delay, death animation) read
    // this instead of millis()/System.currentTimeMillis() so pause/fast-forward affect them uniformly.
    private long virtualMillis = 0;
    private long lastRealMillisForClock = 0;

    public App() {
        this.configPath = "config.json";
    }

    /**
     * Initialise the setting of the window size.
     */
    @Override
    public void settings() {
        size(WIDTH, HEIGHT);
    }

    /**
     * Load all resources such as images. Initialise the elements such as the
     * player, enemies and map elements.
     */
    @Override
    public void setup() {

        frameRate(FPS);
        this.deathanimation = new PImage[] {
                loadImage("src/main/resources/WizardTD/gremlin1.png"),
                loadImage("src/main/resources/WizardTD/gremlin2.png"),
                loadImage("src/main/resources/WizardTD/gremlin3.png"),
                loadImage("src/main/resources/WizardTD/gremlin4.png"),
                loadImage("src/main/resources/WizardTD/gremlin5.png")
        };
        this.fireballImage = loadImage("src/main/resources/WizardTD/fireball.png");
        this.monsterSprites.put("gremlin", loadImage("src/main/resources/WizardTD/gremlin.png"));
        this.monsterSprites.put("beetle", loadImage("src/main/resources/WizardTD/beetle.png"));
        this.monsterSprites.put("worm", loadImage("src/main/resources/WizardTD/worm.png"));
        this.grass = new Grass(this.loadImage("src/main/resources/WizardTD/grass.png"));
        this.shrub = new Shrub(this.loadImage("src/main/resources/WizardTD/shrub.png"));
        this.path0 = new Path(this.loadImage("src/main/resources/WizardTD/path0.png"));
        this.path1 = new Path(this.loadImage("src/main/resources/WizardTD/path1.png"));
        this.path2 = new Path(this.loadImage("src/main/resources/WizardTD/path2.png"));
        this.path3 = new Path(this.loadImage("src/main/resources/WizardTD/path3.png"));
        this.wizard = new Wizard(this.loadImage("src/main/resources/WizardTD/wizard_house.png"));
        String file_path = "config.json";
        JSONObject CONFIG = loadJSONObject(file_path);
        bg = MapGenerator.generate(System.nanoTime());

        // mana configurations
        initialmana = CONFIG.getInt("initial_mana");
        initial_mana = CONFIG.getInt("initial_mana");
        initial_mana_cap = CONFIG.getInt("initial_mana_cap");
        initial_mana_gained_per_second = CONFIG.getInt("initial_mana_gained_per_second");
        tower_cost = CONFIG.getInt("tower_cost");
        tower_range = CONFIG.getInt("initial_tower_range");
        tower_speed = CONFIG.getInt("initial_tower_firing_speed");
        tower_damage = CONFIG.getInt("initial_tower_damage");
        manaPoolSpellCost = CONFIG.getInt("mana_pool_spell_initial_cost");
        manaPoolSpellCostIncrease = CONFIG.getInt("mana_pool_spell_cost_increase_per_use");
        manaPoolSpellCapMultiplier = CONFIG.getFloat("mana_pool_spell_cap_multiplier");
        manaPoolSpellManaGainedMultiplier = CONFIG.getFloat("mana_pool_spell_mana_gained_multiplier");
        baseManaCap = initial_mana_cap;
        baseManaGainedPerSecond = initial_mana_gained_per_second;
        baseManaPoolSpellCost = manaPoolSpellCost;

        ManaUpdate = virtualMillis;
        manaBarWidth = Math.round((float) initial_mana / initial_mana_cap * 385);
        JSONArray wavesArray = CONFIG.getJSONArray("waves");
        for (int i = 0; i < wavesArray.size(); i++) {
            waves.add(new Wave(wavesArray.getJSONObject(i)));
        }
        currentwaveIndex = 0;
        initializeWave(currentWaveIndex);
    }

    /**
     * Receive key pressed signal from the keyboard.
     */
    @Override
    public void keyPressed() {
        if (!gameRunning && key == 'R' || key == 'r') {
            RKeyPressed = !RKeyPressed;
        }
        if (key == 'T' || key == 't') {
            selectBuildMode(Mode.BUILD);
        }
        if (key == '1') {
            selectBuildMode(Mode.UPGRADE_RANGE);
        }
        if (key == '2') {
            selectBuildMode(Mode.UPGRADE_SPEED);
        }
        if (key == '3') {
            selectBuildMode(Mode.UPGRADE_DAMAGE);
        }
        if (key == 'F' || key == 'f') {
            Fkeypressed = !Fkeypressed;
        }
        if (key == 'P' || key == 'p') {
            PkeyPressed = !PkeyPressed;
        }
        if (key == 'M' || key == 'm') {
            castManaPoolSpell();
        }
    }

    /**
     * Receive key released signal from the keyboard.
     */
    @Override
    public void keyReleased() {

    }

    @Override
    public void mousePressed(MouseEvent e) {
        int tileX = (mouseX / CELLSIZE);
        int tileY = (mouseY - TOPBAR) / CELLSIZE;

        if (mouseX >= WIDTH - 110 && mouseX <= WIDTH - 60) {
            if (mouseY >= HEIGHT - 620 && mouseY <= HEIGHT - 570) {
                Fkeypressed = !Fkeypressed;
            } else if (mouseY >= HEIGHT - 550 && mouseY <= HEIGHT - 500) {
                PkeyPressed = !PkeyPressed;
            } else if (mouseY >= HEIGHT - 480 && mouseY <= HEIGHT - 430) {
                selectBuildMode(Mode.BUILD);
            } else if (mouseY >= HEIGHT - 410 && mouseY <= HEIGHT - 360) {
                selectBuildMode(Mode.UPGRADE_RANGE);
            } else if (mouseY >= HEIGHT - 340 && mouseY <= HEIGHT - 290) {
                selectBuildMode(Mode.UPGRADE_SPEED);
            } else if (mouseY >= HEIGHT - 270 && mouseY <= HEIGHT - 220) {
                selectBuildMode(Mode.UPGRADE_DAMAGE);
            } else if (mouseY >= HEIGHT - 200 && mouseY <= HEIGHT - 150) {
                castManaPoolSpell();
            }

        }

        // Only treat the click as a board/tile click if it actually landed on the board;
        // otherwise (sidebar buttons, topbar) tileX/tileY fall outside bg's bounds and
        // bg[tileY].charAt(tileX) throws.
        if (tileX >= 0 && tileX < BOARD_WIDTH && tileY >= 0 && tileY < bg.length
                && bg[tileY].charAt(tileX) == ' ') {
            int pixelX = tileX * CELLSIZE;
            int pixelY = tileY * CELLSIZE + TOPBAR;
            boolean towerexists = false;

            for (Tower tower : towers) {
                if (pixelX == tower.getX() && pixelY == tower.getY()) {
                    System.out.println("Tower already exists");
                    if (u1_clicked) {
                        if (initial_mana > getUpgrade_manacost(tower.getRangeLevel())) {
                            initial_mana -= getUpgrade_manacost(tower.getRangeLevel());
                            tower.increaseRangeLevel();
                        }
                        // System.out.println(rangeupgradecost);
                    }
                    if (u2_clicked) {
                        if (initial_mana > getUpgrade_manacost(tower.getSpeedLevel())) {
                            initial_mana -= getUpgrade_manacost(tower.getSpeedLevel());
                            tower.increaseSpeedLevel();
                        }
                        // System.out.println("Speed"+tower.getSpeedLevel());
                    }
                    if (u3_clicked) {
                        if (initial_mana > getUpgrade_manacost(tower.getDamageLevel())) {
                            initial_mana -= getUpgrade_manacost(tower.getDamageLevel());
                            tower.increaseDamageLevel();
                        }
                        // System.out.println("Damage"+tower.getDamageLevel());
                    }
                    if (selectedTower == tower) {
                        selectedTower = null; // Deselect the tower
                    } else {
                        selectedTower = tower; // Select the tower
                    }
                    towerexists = true;
                    break;
                }
            }
            if (!towerexists && Tkeypressed) {
                if (tower_cost < initial_mana) {
                    Tower newTower = new Tower(loadImage("src/main/resources/WizardTD/tower0.png"),
                            loadImage("src/main/resources/WizardTD/tower1.png"),
                            loadImage("src/main/resources/WizardTD/tower2.png"), pixelX, pixelY, tower_range, 40,
                            tower_speed);
                    // newTower.setRange(200); //setting the range works and the displaying the
                    // range also works
                    towers.add(newTower);
                    initial_mana = initial_mana - tower_cost;
                    SoundManager.play("place");
                } else {
                    System.out.println("Not Enough Mana");
                    SoundManager.play("error");
                }
                // will add new tower only if there isn't an existing one, and only while the
                // "Build Towers" (T) mode is switched on
            }

        }

    }

    @Override
    public void mouseReleased(MouseEvent e) {

    }

    /*
     * @Override
     * public void mouseDragged(MouseEvent e) {
     * 
     * }
     */

    /**
     * Draw all elements in the game by current frame.
     */
    @Override
    public void draw() {
        // One real-time sample per frame: this keeps lastRealMillisForClock fresh every frame
        // (even on the victory/defeat/paused screens, so resuming never dumps a backlog of
        // elapsed real time into the virtual clock at once) and gives a single deltaReal used
        // below to advance the virtual clock.
        long nowReal = System.currentTimeMillis();
        if (lastRealMillisForClock == 0) {
            lastRealMillisForClock = nowReal;
        }
        long deltaReal = Math.max(0, nowReal - lastRealMillisForClock);
        lastRealMillisForClock = nowReal;

        if (!gameRunning) {
            if (Victory == true) {
                showVictoryMessage(); // display the victory message
                if (RKeyPressed) {
                    restartGame(); // restarting the game when the r key is pressed.
                    RKeyPressed = !RKeyPressed;
                }
            } else {
                showDefeatMessage(); // This will display the defeat message
                if (RKeyPressed) {
                    restartGame();
                    RKeyPressed = !RKeyPressed;
                }
            }
            return; // Exit the draw method early so no other game logic runs
        }
        background();

        boolean paused = PkeyPressed;
        int speedMultiplier = Fkeypressed ? 2 : 1;

        if (!paused) {
            virtualMillis += deltaReal * speedMultiplier;

            for (Tower tower : towers) {
                if (virtualMillis - tower.getLastTimeShot() > tower.getFiringDelay()) {
                    tower.resetFiring();
                }
            }
            for (Tower tower : towers) {
                if (!tower.getfiring()) {
                    for (Monster monster : monsters) {
                        if (tower.checkrange(monster)) { // setting the tower_range as the json file
                            if (tower.shoot(monster, fireballs, tower.getFireballDamage(), virtualMillis)) { // use the tower's own (possibly upgraded) damage
                                SoundManager.play("shoot");
                            }
                            break; // Tower has shot a monster, break the inner loop
                        }
                    }
                }
            }
            // Move fireballs; ticked an extra time under fast-forward since movement is a fixed
            // per-call step rather than time-based like the timers above.
            for (int step = 0; step < speedMultiplier; step++) {
                for (FireBall fireball : fireballs) {
                    fireball.tick();
                }
            }
            // Check for collisions, and drop fireballs that missed and left the board
            Iterator<FireBall> fireballIterator = fireballs.iterator();
            while (fireballIterator.hasNext()) {
                FireBall fireball = fireballIterator.next();
                boolean hasCollided = false;

                for (Monster monster : monsters) {
                    if (fireball.checkCollision(monster)) {
                        monster.takedamage(fireball.getdamage());
                        hasCollided = true;
                        break;
                    }
                }

                if (hasCollided || fireball.isOffScreen(WIDTH, HEIGHT)) {
                    fireballIterator.remove(); // Remove the fireball if it hit or has flown off the board
                }
            }
            // for mana
            if (virtualMillis - ManaUpdate >= 1000) {
                if (initial_mana < initial_mana_cap) {
                    initial_mana += initial_mana_gained_per_second;
                }
                initial_mana = min(initial_mana, initial_mana_cap);
                ManaUpdate = virtualMillis;
                manaBarWidth = Math.round((float) initial_mana / initial_mana_cap * 330); // Changed 385 to 330 to match the
                                                                                          // bounding rectangle width
            }

            for (int step = 0; step < speedMultiplier; step++) {
                for (Monster monster : monsters) {
                    monster.tick(); // Update the monster's position, state, etc.
                }
            }
            if (!Victory) {
                if (monsterspawned < this.maxMonster && virtualMillis - lastSpawnTime >= spawnDelay) {
                    if (!startingpositions.isEmpty()) {
                        int spotIndex = (int) random(startingpositions.size());
                        int[] startposition = startingpositions.get(spotIndex);
                        int startX = startposition[0];
                        int startY = startposition[1];
                        startx = startX;
                        starty = startY;
                        MonsterAttributes spec = spawnQueue.get(monsterspawned);
                        PImage sprite = monsterSprites.getOrDefault(spec.getType(), monsterSprites.get("gremlin"));
                        Monster newMonster = new Monster(sprite, monster(), startX, startY, deathanimation,
                                spec.gethp()); // Spawn a new monster
                        newMonster.setType(spec.getType());
                        newMonster.setArmour(spec.getArmour());
                        newMonster.setManaGainedOnKill(spec.getManaGainedOnKill());
                        newMonster.setSpeed(Math.max(1, Math.round((float) spec.getSpeed())));
                        monsters.add(newMonster);
                        monsterspawned++;
                        lastSpawnTime = virtualMillis; // Update the last spawn time
                    }

                }
            }
            if (monsterspawned >= this.maxMonster && monsters.isEmpty()) {
                currentWaveIndex++;
                monsterspawned = 0;
                // Check if there are more waves left
                if (currentWaveIndex < waves.size()) {
                    initializeWave(currentWaveIndex); // Set up for the next wave
                    SoundManager.play("wave");
                } else {
                    Victory = true;
                    gameRunning = false;
                    SoundManager.play("victory");
                }
            }

            Iterator<Monster> monsterIterator = monsters.iterator();
            while (monsterIterator.hasNext()) {
                Monster monster = monsterIterator.next();
                if (monster.getHealth() <= 0 && !monster.hasfinisheddying()) {
                    monster.startdying();
                    // System.out.println("startdying called for monster");
                }
                monster.animateDeath(virtualMillis);

                int[] lastCoordinates = monster.listofCoordinates.get(monster.listofCoordinates.size() - 1);
                int targetX = lastCoordinates[1] * Monster.CELLSIZE + 6 - 32;
                int targetY = lastCoordinates[0] * Monster.CELLSIZE + Monster.TOPBAR + 6 - 32;
                boolean hasReachedTarget = monster.getX() == targetX && monster.getY() == targetY; // reach the wizard house
                if (monster.hasfinisheddying()) {
                    monsterIterator.remove(); // Remove the monster once it has finished dying
                    if (initial_mana != initial_mana_cap) {
                        initial_mana += Math.round(monster.getManaGainedOnKill()); // gaining mana on kill
                    }
                    SoundManager.play("death");
                } else if (hasReachedTarget) {
                    monsterIterator.remove();
                    initial_mana -= monster.getHealth();
                    if (initial_mana < 0) {
                        initial_mana = 0;
                        gameRunning = false;
                        SoundManager.play("defeat");
                    }
                }
            }
        }

        // Drawing always happens, even while paused, so the frozen state stays visible.
        for (Tower tower : towers) {
            if (selectedTower == tower && (u1_clicked || u2_clicked || u3_clicked)) {
                rangecircle(tower.getX() + 16, tower.getY() + 16, tower); // drawing the range
            }
            tower.draw(this); // drawing the tower
        }
        for (FireBall fireball : fireballs) {
            fireball.draw(this, fireballImage);
        }
        for (Monster monster : monsters) {
            monster.draw(this); // Draw the monster on the screen
        }
        for (Monster monster : monsters) {
            monster.drawDeath(this);
        }

        noStroke();
        fill(136, 116, 76);
        rect(0, 0, WIDTH, 40);
        rect(WIDTH - 120, 0, 120, HEIGHT);
        buttons();
        manabar();
        wizard();
        wavedisplay();
    }

    private enum Mode { BUILD, UPGRADE_RANGE, UPGRADE_SPEED, UPGRADE_DAMAGE }

    /**
     * Toggles one of the mutually-exclusive sidebar mode buttons (T, U1, U2, U3): selecting one
     * deselects the others, and clicking the already-selected one turns it off with nothing else
     * becoming active.
     */
    private void selectBuildMode(Mode mode) {
        boolean turningOn;
        switch (mode) {
            case BUILD: turningOn = !Tkeypressed; break;
            case UPGRADE_RANGE: turningOn = !u1_clicked; break;
            case UPGRADE_SPEED: turningOn = !u2_clicked; break;
            default: turningOn = !u3_clicked; break;
        }
        Tkeypressed = turningOn && mode == Mode.BUILD;
        u1_clicked = turningOn && mode == Mode.UPGRADE_RANGE;
        u2_clicked = turningOn && mode == Mode.UPGRADE_SPEED;
        u3_clicked = turningOn && mode == Mode.UPGRADE_DAMAGE;
    }

    public int getUpgrade_manacost(int currentLevel) {
        return 20 + (currentLevel * 10);
    }

    /**
     * Casts the "ManaPool" (M) spell: spends manaPoolSpellCost to permanently raise the mana
     * cap and the passive mana regen rate, then raises the cost for the next cast.
     */
    public void castManaPoolSpell() {
        if (initial_mana < manaPoolSpellCost) {
            System.out.println("Not Enough Mana");
            SoundManager.play("error");
            return;
        }
        initial_mana -= manaPoolSpellCost;
        initial_mana_cap = Math.round(initial_mana_cap * manaPoolSpellCapMultiplier);
        initial_mana_gained_per_second = Math.round(initial_mana_gained_per_second * manaPoolSpellManaGainedMultiplier);
        manaPoolSpellCost += manaPoolSpellCostIncrease;
        SoundManager.play("place");
    }

    private void restartGame() {
        initial_mana = initialmana;
        initial_mana_cap = baseManaCap;
        initial_mana_gained_per_second = baseManaGainedPerSecond;
        manaPoolSpellCost = baseManaPoolSpellCost;
        monsters.clear();
        towers.clear();
        fireballs.clear();
        ManaUpdate = virtualMillis;
        lastSpawnTime = virtualMillis;
        monsterspawned = 0;
        currentWaveIndex = 0;
        bg = MapGenerator.generate(System.nanoTime()); // fresh random map each new game
        initializeWave(currentWaveIndex);
        Victory = false;
        gameRunning = true;
        PkeyPressed = false;
        Fkeypressed = false;
    }

    private void showDefeatMessage() {
        textSize(48);
        fill(255, 0, 0);
        text("Defeat!", WIDTH / 2 - 130, HEIGHT / 2);

        textSize(32);
        fill(255, 255, 255); // White color, change as needed
        text("Press R to start again", WIDTH / 2 - 200, HEIGHT / 2 + 60);
    }

    private void showVictoryMessage() {
        textSize(48);
        fill(255, 215, 0);
        text("Victory!", WIDTH / 2 - 130, HEIGHT / 2);

        textSize(32);
        fill(255, 255, 255); // White color, change as needed
        text("Press R to start again", WIDTH / 2 - 200, HEIGHT / 2 + 60);
    }

    public void initializeWave(int waveIndex) {
        // Flatten every monster type's quantity into one spawn queue, then shuffle so
        // different types are interleaved through the wave instead of spawning in blocks.
        Wave wave = waves.get(waveIndex);
        spawnQueue = new ArrayList<>();
        for (MonsterAttributes spec : wave.getMonsters()) {
            for (int i = 0; i < spec.getQuantity(); i++) {
                spawnQueue.add(spec);
            }
        }
        Collections.shuffle(spawnQueue, random);

        this.maxMonster = spawnQueue.size();
        spawnDelay = wave.getDuration() * 1000 / Math.max(1, this.maxMonster);

        // Clear and find new starting positions
        startingpositions.clear();
        findstartingposition(monster());
    }

    public void wavedisplay() {
        textSize(30);
        fill(0);
        if (currentWaveIndex < waves.size()) {
            text("Wave:", WIDTH - 750, HEIGHT - 650);
            text(currentWaveIndex + 1, WIDTH - 660, HEIGHT - 649);
        }
    }

    public void rangecircle(int x, int y, Tower tower) { // drawing the range circle around the tower
        noStroke();
        fill(255, 255, 0, 50);
        ellipse(x, y, 2 * tower.getRange(), 2 * tower.getRange());
    }

    public void buttons() {
        stroke(30);
        strokeWeight(4);
        if (Fkeypressed) {
            fill(255, 255, 150);

        } else {
            noFill();
        }
        rect(WIDTH - 110, HEIGHT - 620, 50, 50); // The First button;
        textSize(30);
        fill(0);
        text("FF", WIDTH - 100, HEIGHT - 585); // word FF
        textSize(12);
        fill(0);
        text("2x speed", WIDTH - 56, HEIGHT - 600);

        if (PkeyPressed) {
            fill(255, 255, 150);

        } else {
            noFill();
        }
        rect(WIDTH - 110, HEIGHT - 550, 50, 50);
        fill(0);
        text("PAUSE", WIDTH - 56, HEIGHT - 530);
        textSize(30);
        text("P", WIDTH - 100, HEIGHT - 515); // Pause

        if (Tkeypressed) {
            fill(255, 255, 150);

        } else {
            noFill();
        }
        rect(WIDTH - 110, HEIGHT - 480, 50, 50);
        fill(0);
        textSize(12);
        text("Build", WIDTH - 56, HEIGHT - 460);
        text("Towers", WIDTH - 56, HEIGHT - 440);
        textSize(30);
        fill(0);
        text("T", WIDTH - 100, HEIGHT - 445); // build towers

        if (u1_clicked) {
            fill(255, 255, 150);

        } else {
            noFill();
        }
        rect(WIDTH - 110, HEIGHT - 410, 50, 50);
        fill(0);
        textSize(12);
        text("Upgrade", WIDTH - 56, HEIGHT - 390);
        text("Range", WIDTH - 56, HEIGHT - 370);
        textSize(30);
        text("U1", WIDTH - 105, HEIGHT - 375); // U1

        if (u2_clicked) {
            fill(255, 255, 150);

        } else {
            noFill();
        }
        rect(WIDTH - 110, HEIGHT - 340, 50, 50);
        fill(0);
        textSize(12);
        text("Upgrade", WIDTH - 56, HEIGHT - 320);
        text("Speed", WIDTH - 56, HEIGHT - 300);
        textSize(30);
        text("U2", WIDTH - 105, HEIGHT - 305); // U2

        if (u3_clicked) {
            fill(255, 255, 150);

        } else {
            noFill();
        }
        rect(WIDTH - 110, HEIGHT - 270, 50, 50);
        noFill();
        textSize(12);
        fill(0);
        text("Upgrade", WIDTH - 56, HEIGHT - 250);
        text("Damage", WIDTH - 56, HEIGHT - 230);
        textSize(30);
        fill(0);
        text("U3", WIDTH - 105, HEIGHT - 235); // U3

        noFill();
        rect(WIDTH - 110, HEIGHT - 200, 50, 50);
        noFill();
        textSize(12);
        fill(0);
        text("ManaPool", WIDTH - 56, HEIGHT - 180);
        text("Cost:" + manaPoolSpellCost, WIDTH - 56, HEIGHT - 160);
        textSize(30);
        text("M", WIDTH - 100, HEIGHT - 165); // Mana Pool

    }

    public void manabar() {
        stroke(0);
        strokeWeight(2);
        fill(255);
        rect(WIDTH - 375, HEIGHT - 670, 330, 20);

        fill(173, 216, 230); // light blue
        float barWidth = Math.min(330, Math.round((float) initial_mana / initial_mana_cap * 330));
        rect(WIDTH - 375, HEIGHT - 670, barWidth, 20); // Calculate the mana bar in relation to the rect

        fill(0);
        textSize(20);
        text("MANA:", WIDTH - 450, HEIGHT - 652);

        fill(0);
        textSize(20);
        text(initial_mana + "/" + initial_mana_cap, WIDTH - 270, HEIGHT - 652); // mana display inside the mana bar
    }

    public void findstartingposition(char[][] map) {
        for (int i = 0; i < map.length; i++) { // finding the left starting coordinates
            if (map[i][1] == 'X') {
                startingy = i;
                startingx = 0; // since we want to start from 0 and then moved to X
                int[] coordinates = { startingx, startingy };
                startingpositions.add(coordinates);
            }
        }
        for (int i = 0; i < map.length; i++) { // finding the top starting coordinates
            if (map[1][i] == 'X') {
                // coordinates are {x (column), y (row)}, matching the left/right loops above;
                // the column is i here (the X was found by scanning across row 1), and y=0
                // places the entry one row above it, just off the top edge.
                int[] coordinates = { i, 0 };
                startingpositions.add(coordinates);
            }
        }
        for (int i = 0; i < map.length; i++) { // finding the right starting coordinates
            if (map[i][20] == 'X') {
                startingy = i;
                startingx = 20 + 1; // since we want to start from 0 and then moved to X
                // System.out.println(startingy);
                int[] coordinates = { startingx, startingy };
                startingpositions.add(coordinates);

            }
        }
        for (int i = 0; i < map.length; i++) { // finding the bottom starting coordinates
            if (map[20][i] == 'X') {
                // same fix as the top loop above: column is i, y=21 places the entry one row
                // below the last real row (20), just off the bottom edge.
                int[] coordinates = { i, 20 + 1 };
                startingpositions.add(coordinates);

            }
        }
    }

    public char[][] monster() {
        monsterpath = new char[20][20];
        for (int y = 0; y < bg.length; y++) {
            for (int x = 0; x < bg[y].length(); x++) {
                char currenttile = bg[y].charAt(x);
                if (currenttile == 'X') {
                    monsterpath[y][x] = currenttile;
                } else if (currenttile == 'W') {
                    monsterpath[y][x] = currenttile;
                }
            }
        }
        for (int i = 0; i < monsterpath.length; i++) {
            for (int y = 0; y < monsterpath[i].length; y++) {
                if (monsterpath[i][y] == 'X') {
                    continue;
                } else if (monsterpath[i][y] == 'W') {
                    continue;
                } else {
                    monsterpath[i][y] = 'P';
                }
            }
        }
        char[][] scaled_monsterpath = addLayer(monsterpath);

        return scaled_monsterpath;
    }

    public char[][] addLayer(char[][] a) {
        int rows = a.length;
        int cols = a[0].length;

        int largerRows = rows + 2;
        int largerCols = cols + 2;
        char[][] largerMatrix = new char[largerRows][largerCols];
        for (int i = 0; i < largerRows; i++) {
            for (int j = 0; j < largerCols; j++) {
                largerMatrix[i][j] = '0';
            }
        } // inserting values from the original matrix to the center
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                largerMatrix[i + 1][j + 1] = a[i][j];
            }
        }
        return largerMatrix;

    }

    public void wizard() {
        for (int y = 0; y < bg.length; y++) {
            for (int x = 0; x < bg[y].length(); x++) {
                char nextemp = 'a';
                char previoustemp = 'b';
                char abovetile = 'c';
                char belowtile = 'd';

                if (x + 1 < bg[y].length()) {
                    char temp1 = bg[y].charAt(x + 1);
                    nextemp = temp1;
                }
                if (x > 0) {
                    char temp2 = bg[y].charAt(x - 1);
                    previoustemp = temp2;
                }
                if (y + 1 < bg.length) {
                    if (x < bg[y + 1].length() && x >= 0) {
                        char temp4 = bg[y + 1].charAt(x);
                        belowtile = temp4;
                    }
                }
                if (y > 0 && y - 1 < bg.length) {
                    if (x >= 0 && x < bg[y - 1].length()) {
                        char temp3 = bg[y - 1].charAt(x);
                        abovetile = temp3;
                    }
                }

                char temp = bg[y].charAt(x);
                int positionx = x * CELLSIZE;
                int positiony = y * CELLSIZE + TOPBAR;

                if (temp != 'W') {
                    continue;
                }
                // The static levels only ever had the path approach the house from the right or
                // above, so those were the only two cases handled here; a procedurally generated
                // map's path can approach from any side, so all four are covered (the background
                // grass under the house is now always drawn by background() regardless of this).
                if (nextemp == 'X') {
                    this.wizard.draw(positionx, positiony - 10, this);
                } else if (abovetile == 'X') {
                    wizard.setrotation(rotateImageByDegrees(this.wizard.getPImage(), -90));
                    this.wizard.draw(positionx - 7, positiony - 10, this);
                    wizard.setrotation(rotateImageByDegrees(this.wizard.getPImage(), 90));
                } else if (previoustemp == 'X') {
                    wizard.setrotation(rotateImageByDegrees(this.wizard.getPImage(), 180));
                    this.wizard.draw(positionx, positiony - 10, this);
                    wizard.setrotation(rotateImageByDegrees(this.wizard.getPImage(), -180));
                } else if (belowtile == 'X') {
                    wizard.setrotation(rotateImageByDegrees(this.wizard.getPImage(), 90));
                    this.wizard.draw(positionx - 7, positiony - 10, this);
                    wizard.setrotation(rotateImageByDegrees(this.wizard.getPImage(), -90));
                } else {
                    // No adjacent path tile detected; draw unrotated so the house is never hidden.
                    this.wizard.draw(positionx, positiony - 10, this);
                }
            }
        }
    }

    public void background() {
        for (int y = 0; y < bg.length; y++) {
            int maxlength = 20;
            if (bg[y].length() < maxlength) {
                int z = maxlength - bg[y].length();
                int tempSize = bg[y].length() + z;
                char[] tempArray = new char[tempSize];
                for (int i = 0; i < bg[y].length(); i++) {
                    tempArray[i] = bg[y].charAt(i);
                }
                for (int i = bg[y].length(); i < tempSize; i++) {
                    tempArray[i] = ' ';
                }
                bg[y] = new String(tempArray);
            } // considering if there are rows where the size is not 20;

            for (int x = 0; x < bg[y].length(); x++) {
                char nextemp = 'a';
                char previoustemp = 'b';
                char abovetile = 'c';
                char belowtile = 'd';

                if (x + 1 < bg[y].length()) {
                    char temp1 = bg[y].charAt(x + 1);
                    nextemp = temp1;
                }
                if (x > 0) {
                    char temp2 = bg[y].charAt(x - 1);
                    previoustemp = temp2;
                }
                if (y + 1 < bg.length) {
                    if (x < bg[y + 1].length() && x >= 0) {
                        char temp4 = bg[y + 1].charAt(x);
                        belowtile = temp4;
                    }
                }
                if (y > 0 && y - 1 < bg.length) {
                    if (x >= 0 && x < bg[y - 1].length()) {
                        char temp3 = bg[y - 1].charAt(x);
                        abovetile = temp3;
                    }
                }

                char temp = bg[y].charAt(x);
                int positionx = x * CELLSIZE;
                int positiony = y * CELLSIZE + TOPBAR;
                if (temp == ' ') {
                    this.grass.draw(positionx, positiony, this);
                }

                else if (temp == 'S') {
                    this.shrub.draw(positionx, positiony, this);
                }

                else if (temp == 'W') {
                    // Grass backdrop under the wizard house; the house sprite itself is drawn on
                    // top afterwards by wizard(), regardless of which side the path approaches from.
                    this.grass.draw(positionx, positiony, this);
                }

                else if (temp == 'X' && nextemp == 'X' && (abovetile == ' ' || abovetile == 'S')
                        && (belowtile == ' ' || belowtile == 'S')) {
                    this.path0.draw(positionx, positiony, this);
                }

                else if (temp == 'X' && (nextemp == ' ' || nextemp == 'S')
                        && (previoustemp == ' ' || previoustemp == 'S')) {
                    path0.setrotation(rotateImageByDegrees(path0.getPImage(), 90.0));
                    this.path0.draw(positionx, positiony, this);
                    path0.setrotation(rotateImageByDegrees(path0.getPImage(), -90.0));
                } // edges considered

                else if (temp == 'X' && (nextemp == ' ' || nextemp == 'S')
                        && (previoustemp == ' ' || previoustemp == 'S') && (abovetile == 'X' || abovetile == 'S')
                        && (belowtile == 'X' || belowtile == 'S')) {
                    path0.setrotation(rotateImageByDegrees(path0.getPImage(), 90.0));
                    this.path0.draw(positionx, positiony, this);
                    path0.setrotation(rotateImageByDegrees(path0.getPImage(), -90));
                }

                // changes mades to this path to allow path to be drawn no matter is there is a
                // space or S above and below
                else if (temp == 'X' && (abovetile == ' ' || abovetile == 'S')
                        && (belowtile == ' ' || belowtile == 'S' && previoustemp == 'X')) {
                    this.path0.draw(positionx, positiony, this);
                } // the paths near the edges

                else if (temp == 'X' && nextemp == 'X' && previoustemp == 'X' && abovetile == 'X' && belowtile == 'X') {
                    this.path3.draw(positionx, positiony, this);
                }

                else if (temp == 'X' && (nextemp == ' ' || nextemp == 'S') && previoustemp == 'X'
                        && (abovetile == ' ' || abovetile == 'S' || abovetile == ' ') && belowtile == 'X') {
                    this.path1.draw(positionx, positiony, this);
                } // right turn changed so that no matter if there is a space or S on the right
                  // and top.

                else if (temp == 'X' && nextemp == ' ' && previoustemp == 'X' && abovetile == 'X' && belowtile == ' ') {
                    path1.setrotation(rotateImageByDegrees(path1.getPImage(), 90.0));
                    this.path1.draw(positionx, positiony, this);
                    path1.setrotation(rotateImageByDegrees(path1.getPImage(), -90.0));
                } else if (temp == 'X' && nextemp == 'X' && previoustemp == ' '
                        && (abovetile == ' ' || abovetile == 'S') && belowtile == 'X') {
                    path1.setrotation(rotateImageByDegrees(path1.getPImage(), -90.0));
                    this.path1.draw(positionx, positiony, this);
                    path1.setrotation(rotateImageByDegrees(path1.getPImage(), 90));
                } else if (temp == 'X' && nextemp == 'X' && previoustemp == ' '
                        && (abovetile == 'X' || abovetile == 'S') && (belowtile == ' ') || belowtile == 'S') {
                    path1.setrotation(rotateImageByDegrees(path1.getPImage(), 180.0));
                    this.path1.draw(positionx, positiony, this);
                    path1.setrotation(rotateImageByDegrees(path1.getPImage(), -180.0));
                }

                else if (temp == 'X' && nextemp == 'X' && previoustemp == 'X' && (abovetile == 'S' || abovetile == ' ')
                        && belowtile == 'X') {
                    this.path2.draw(positionx, positiony, this);
                } // intersection without rotation
                else if (temp == 'X' && (nextemp == 'X') && previoustemp == 'X' && abovetile == 'X'
                        && belowtile == ' ') {
                    path2.setrotation(rotateImageByDegrees(path2.getPImage(), 180.0));
                    this.path2.draw(positionx, positiony, this);
                    path2.setrotation(rotateImageByDegrees(path2.getPImage(), -180.0));
                } //
                else if (temp == 'X' && (nextemp == ' ' || nextemp == 'S') && previoustemp == 'X' && abovetile == 'X'
                        && belowtile == 'X') {
                    path2.setrotation(rotateImageByDegrees(path2.getPImage(), 90.0));
                    this.path2.draw(positionx, positiony, this);
                    path2.setrotation(rotateImageByDegrees(path2.getPImage(), -90.0));
                } //
                  // implementation of the wizard house is still needed.
                  // potential error for wizard not appearing in lvl1 is, a grass is covering
                  // above it

                // Safety net: this adjacency chain only covers the specific junction shapes that
                // existed in the static level*.txt files. A procedurally generated map can create
                // orthogonal path/junction shapes none of those patterns match, which otherwise
                // left the tile completely undrawn (a blank hole in the path). Any 'X' tile that
                // fell through every case above still gets a plain path texture.
                else if (temp == 'X') {
                    this.path0.draw(positionx, positiony, this);
                }

            }
        }

    }

    public static void main(String[] args) {
        try {
            // Try launching directly with runSketch which avoids some main-time reflection on macOS.
            // runSketch requires the sketch's class name as args[0] even though an instance is
            // also passed; an empty array makes it fall through to printing its usage message.
            PApplet.runSketch(new String[] { "WizardTD.App" }, new App());
        } catch (Throwable t) {
            // Fallback to the standard entry if runSketch fails for any reason
            System.err.println("runSketch failed, falling back to PApplet.main: " + t);
            PApplet.main("WizardTD.App");
        }

    }

    /**
     * Source:
     * https://stackoverflow.com/questions/37758061/rotate-a-buffered-image-in-java
     * 
     * @param pimg  The image to be rotated
     * @param angle between 0 and 360 degrees
     * @return the new rotated image
     */
    public PImage rotateImageByDegrees(PImage pimg, double angle) {
        BufferedImage img = (BufferedImage) pimg.getNative();
        double rads = Math.toRadians(angle);
        double sin = Math.abs(Math.sin(rads)), cos = Math.abs(Math.cos(rads));
        int w = img.getWidth();
        int h = img.getHeight();
        int newWidth = (int) Math.floor(w * cos + h * sin);
        int newHeight = (int) Math.floor(h * cos + w * sin);

        PImage result = this.createImage(newWidth, newHeight, ARGB);
        // BufferedImage rotated = new BufferedImage(newWidth, newHeight,
        // BufferedImage.TYPE_INT_ARGB);
        BufferedImage rotated = (BufferedImage) result.getNative();
        Graphics2D g2d = rotated.createGraphics();
        AffineTransform at = new AffineTransform();
        at.translate((newWidth - w) / 2, (newHeight - h) / 2);

        int x = w / 2;
        int y = h / 2;

        at.rotate(rads, x, y);
        g2d.setTransform(at);
        g2d.drawImage(img, 0, 0, null);
        g2d.dispose();
        for (int i = 0; i < newWidth; i++) {
            for (int j = 0; j < newHeight; j++) {
                result.set(i, j, rotated.getRGB(i, j));
            }
        }

        return result;
    }
}
