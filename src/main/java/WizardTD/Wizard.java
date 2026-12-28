package WizardTD;

import processing.core.PApplet;
import processing.core.PImage;

public class Wizard {
    private PImage sprite;

    public Wizard(PImage sprite) {
        this.sprite=sprite;
    }
    public void draw(int x,int y,PApplet app) {
        app.image(this.sprite,x,y);
    }

    public PImage getPImage() {
        return sprite;
    }
    public void setrotation(PImage sprite) {
        this.sprite=sprite;
    }
}
