package WizardTD;

import processing.core.PApplet;
import processing.core.PImage;

public class Path {

    private PImage sprite;

    public Path(PImage sprite){
        this.sprite=sprite;
    }
    public void draw(int x,int y,PApplet app) {
        app.image(this.sprite,x,y);
    }

    public PImage getPImage() {
        return sprite;
    }
    public void setrotation(PImage sprite){
        this.sprite=sprite;
    }

    
}
