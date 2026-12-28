package WizardTD;


import processing.core.PApplet;
import processing.core.PImage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


public class TowerTest {
    PApplet app;
    PImage sprite, orangesprite, redsprite;
    Tower tower;
    Monster fakeMonster;
    @BeforeEach
    public void setUp() {
        app = new PApplet(); // Direct instantiation
        sprite = new PImage();
        orangesprite = new PImage();
        redsprite = new PImage();
        tower = new Tower(sprite, orangesprite, redsprite, 0, 0, 100, 10, 5.0f);

        fakeMonster = new Monster(null, null, 0, 0, null, 0) {
            @Override
            public int getX() {
                return 50;
            }
            @Override
            public int getY() {
                return 50;
            }
        };
    }
    @Test
    public void testInstantiation() {
        assertNotNull(tower);
        assertEquals(0, tower.getX());
        assertEquals(0, tower.getY());
        assertEquals(5.0f, tower.getspeed());
    }
    @Test
    public void testCheckRangeInBounds() {
        assertTrue(tower.checkrange(fakeMonster));
    }
    @Test
    public void testCheckRangeOutOfBounds() {
        fakeMonster = new Monster(null, null, 200, 200, null, 0) {
            @Override
            public int getX() {
                return 200;
            }

            @Override
            public int getY() {
                return 200;
            }
        };
        assertFalse(tower.checkrange(fakeMonster));
    }
    @Test
    public void orangetestupgrade() {
        PImage dummy=new PImage();
        Tower tower = new Tower(dummy, dummy, dummy, 0, 0, 0, 0, 0.0f);
        tower.increaseRangeLevel();
        tower.increaseSpeedLevel();
        tower.increaseDamageLevel();
        assertEquals("orange", tower.getoriginalsprite());
    }
   
}
