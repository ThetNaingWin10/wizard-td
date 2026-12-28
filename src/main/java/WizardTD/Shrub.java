package WizardTD;

import processing.core.PApplet;
import processing.core.PImage;

public class Shrub {

    private PImage sprite;

    public Shrub(PImage sprite) {
        this.sprite=sprite;
    }
    public void draw(int x,int y,PApplet app) {
        app.image(this.sprite,x,y);
    }
    

}
