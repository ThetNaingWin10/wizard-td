package WizardTD;

import processing.core.PApplet;
import processing.core.PImage;


public class Grass {

    private PImage sprite;

    public Grass(PImage sprite) {
        this.sprite=sprite;
    }
    public void draw(int x,int y,PApplet app) {
        app.image(this.sprite,x,y);
    }

}


