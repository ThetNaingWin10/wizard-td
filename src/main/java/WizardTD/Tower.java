package WizardTD;

import processing.core.PImage;
import processing.core.PVector;

import java.util.*;

public class Tower {

    private int x;
    private int y;
    private PImage sprite;
    private PImage orangesprite;
    private PImage redsprite;
    private String originalsprite = "original";

    // for the fireball
    PVector fireballPosition;
    boolean firing = false;

    private long lastShotTime;
    private int firingDelay;
    private PVector position;
    private int fireballDamage;
    private float speed;
    private int range;

    private int rangeLevel = 0;
    private int speedLevel = 0;
    private int damageLevel = 0;

    public Tower(PImage sprite, PImage orangesprite, PImage redsprite, int x, int y, int range, int damage,
            float speed) {
        this.sprite = sprite;
        this.orangesprite = orangesprite;
        this.redsprite = redsprite;
        this.x = x;
        this.y = y;
        this.firing = false;
        this.lastShotTime = 0;
        this.position = new PVector(this.x, this.y);
        this.speed = speed;
        this.range = range;
        this.fireballDamage = damage;
        this.firingDelay = delayFromSpeed(speed);
    }

    /**
     * Converts a "shots per second" speed value (config's initial_tower_firing_speed, or the
     * upgraded speed after increasespeed()) into a millisecond cooldown between shots. Previously
     * firingDelay was hardcoded to 1000ms regardless of this value, so towers always fired once a
     * second no matter what config said or how many times Speed was upgraded.
     */
    private static int delayFromSpeed(float speed) {
        if (speed <= 0) {
            return 1000;
        }
        return Math.max(50, Math.round(1000 / speed));
    }

    public void checksprite() {
        if (rangeLevel == 1 && damageLevel >= rangeLevel && speedLevel >= rangeLevel) {
            originalsprite = "orange";
        }

        else if (rangeLevel == 2 && damageLevel == 2 && speedLevel == 2) {
            originalsprite = "red";
        }
    }

    public boolean checkrange(Monster monster) {
        double dx = this.x - monster.getX();
        double dy = this.y - monster.getY();
        double distance = Math.hypot(dx, dy);
        return distance <= this.range;
    }

    public void setImage(PImage sprite) {
        this.sprite = sprite;
    }

    public String getoriginalsprite() {
        return originalsprite;
    }

    /** @return true if a fireball was actually fired this call, false otherwise. */
    public boolean shoot(Monster monster, ArrayList<FireBall> fireballs, int damage, long currentTime) {
        if (monster.isDying) {
            return false;
        }
        if (!firing || (currentTime - lastShotTime >= firingDelay)) {
            PVector towerPosition = this.getTowerPosition();
            PVector monsterCenter = monster.getPosition(); // current position of monster

            // Calculate the distance between the tower and the monster.
            // float distanceToMonster = PVector.dist(towerPosition, monsterCenter);
            // Shoot the fireball directly at the monster's current position.
            fireballs.add(new FireBall(towerPosition, monsterCenter, fireballDamage, this.speed));

            lastShotTime = currentTime;
            firing = true;
            return true;
        }
        return false;
    }

    public void increaseRangeLevel() {
        rangeLevel++;
        increaserange();
        checksprite();
    }

    public void increaseSpeedLevel() {
        speedLevel++;
        increasespeed();
        checksprite();
    }

    public void increaseDamageLevel() {
        damageLevel++;
        increaseDamage();
        checksprite();
    }

    public int getRangeLevel() {
        return rangeLevel;
    }

    public int getSpeedLevel() {
        return speedLevel;
    }

    public int getDamageLevel() {
        return damageLevel;
    }

    public int getFireballDamage() {
        return fireballDamage;
    }

    public void setfireballDamage(int damage) {
        fireballDamage = damage;
    }

    public void setSpeed(float speed) {
        this.speed = speed;
    }

    public void resetFiring() {
        firing = false;
    }

    public long getLastTimeShot() {
        return lastShotTime;
    }

    public int getFiringDelay() {
        return firingDelay;
    }

    public PVector getTowerPosition() {
        return position.copy();
    }

    public boolean getfiring() {
        return firing;
    }

    public void switchfiring() {
        firing = !firing;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public float getspeed() {
        return speed;
    }

    public void increasespeed() {
        this.speed += 0.5f;
        this.firingDelay = delayFromSpeed(this.speed);
    }

    public void increaserange() {
        this.range += 32;
    }

    public void increaseDamage() {
        fireballDamage += (fireballDamage / 2);
    }

    public int getRange() {
        return range;
    }

    public void draw(Object app) {
        // Initial sprite choice based on attribute levels
        // Drawing is skipped in unit tests where Processing isn't available.
        if (app instanceof processing.core.PApplet) {
            processing.core.PApplet p = (processing.core.PApplet) app;
            if (originalsprite == "orange") {
                p.image(this.orangesprite, this.x, this.y);
            } else if (originalsprite == "red") {
                p.image(this.redsprite, this.x, this.y);
            } else {
                p.image(this.sprite, this.x, this.y);
            }
            int diameter = 4;
            int spacing = 1;
            for (int i = 0; i < rangeLevel; i++) {
                p.stroke(128, 0, 128);
                p.noFill();
                p.ellipse(this.x + i * (diameter + spacing) + 3, this.y + 3, diameter, diameter);
            }
            for (int i = 0; i < damageLevel; i++) {
                p.stroke(128, 0, 128);
                p.noFill();
                p.ellipse(this.x + i * (diameter + spacing) + 3, this.y + 28, diameter, diameter);
            }
            if (speedLevel > 0) {
                p.stroke(128, 0, 128);
                p.noFill();
                p.strokeWeight(speedLevel);
                p.rect(this.x + 5, this.y + 6, 20, 20);
                p.strokeWeight(1);
            }
        }
    }
}
