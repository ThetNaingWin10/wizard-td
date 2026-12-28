package WizardTD;

import processing.core.PApplet;
import processing.core.PImage;
import processing.core.PVector;

public class FireBall{

    PVector position;
    PVector velocity;
    float speed;
    private int damage;

    
    public FireBall(PVector start, PVector target,int damage,float speed) {
        this.position = start.copy();
        PVector direction=target.sub(start);
        direction.normalize();
        velocity=direction.mult(speed);
        this.damage=damage;
        this.speed=speed;
    }

    public boolean checkCollision(Monster monster) {
        if (monster == null) {
            throw new IllegalArgumentException("Monster object cannot be null!");
        }
    
        PImage sprite = monster.getSprite();
        if (sprite == null) {
            throw new IllegalStateException("Monster sprite cannot be null!");
        }
        // Get monster's position and dimensions
        int monsterX = monster.getX();
        int monsterY = monster.getY();
        int monsterWidth = monster.getSprite().width; // Assuming sprite's width and height represent the monster's size
        int monsterHeight = monster.getSprite().height;
    
        // Get fireball's position and dimensions
        int fireballX = (int) this.position.x;
        int fireballY = (int) this.position.y;
        int fireballSize = 7;
    
        // Check for overlap
        return fireballX < monsterX + monsterWidth && fireballX + fireballSize > monsterX &&
               fireballY < monsterY + monsterHeight && fireballY + fireballSize > monsterY;
    }
    public int getdamage() {
        return damage;
    }
    void tick() {
        position.add(velocity);
    }
    
    void draw(PApplet app, PImage sprite) {
        // Draw the fireball at its current position
        app.image(sprite, position.x+16, position.y+16, 7, 7); // Customize as needed
    }

    boolean isOffScreen(int width, int height) {
        return position.x < -32 || position.y < -32 || position.x > width + 32 || position.y > height + 32;
    }
}

