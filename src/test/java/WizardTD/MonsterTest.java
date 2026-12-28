package WizardTD;

import processing.core.PImage;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MonsterTest {
    @Test
    public void testMonsterTypeInitialization() {
        Monster monster = new Monster("Goblin", 100, 1.0, 0.0, 0.0);
        assertEquals("Goblin", monster.getType(), "getting the type");
    }
    @Test
    public void testMonsterHealthInitialization() {
        Monster monster = new Monster("Goblin", 100, 1.0, 0.0, 0.0);
        assertEquals(100, monster.getHealth(), "getting the health");
        
        monster.setHealth(90);
        assertEquals(90, monster.getHealth(), "setting the health");
    }
    @Test
    public void testMonsterTakingDamage() {
        Monster monster = new Monster("Goblin", 100, 1.0, 50.0, 0.0);
        monster.takedamage(40);  // This should subtract from armour first
        assertEquals(100, monster.getHealth(), "health after damage with armour");
        assertEquals(10, monster.getArmour(), "armour value test");

        monster.takedamage(20);  // 10 should be subtracted from armor and 10 from health
        assertEquals(90, monster.getHealth(), "health when taken damage again with remaining armour");
        assertEquals(0, monster.getArmour(), "getting armour after");
    }
    @Test
    public void testMonsterDeath() {
        Monster monster = new Monster("Goblin", 100, 1.0, 0.0, 0.0);
        assertTrue(monster.isAlive(), "Expected monster to be alive initially");
        
        monster.takedamage(100);
        assertFalse(monster.isAlive(), "Expected monster to be dead after taking 100 damage");
    }
    @Test
    public void testingsetnameformonster() {
        Monster monster = new Monster("Goblin", 100, 1.0, 0.0, 0.0);
        monster.setType("dragon");
        assertEquals("dragon",monster.getType(),"testing the setter and getter for type");
    }
    @Test
    public void testingarmoursetandget() {
        Monster monster = new Monster("Goblin", 100, 1.0, 50.0, 0.0);
        monster.setArmour(123.0);
        assertEquals(123.0,monster.getArmour(),"testing the setter and getter for armour");
    }
    @Test
    public void testingmanagainedonkill() {
        Monster monster = new Monster("Goblin", 100, 1.0, 50.0, 0.0);
        monster.setManaGainedOnKill(10);
        assertEquals(10,monster.getManaGainedOnKill(),"testing the setter and getter for mana gained on kill");
    }
    @Test
    public void testingisAlive() {
        Monster monster = new Monster("Goblin", 100, 1.0, 50.0, 0.0);
        assertTrue(monster.isAlive());
        monster.setAlive(false);
        assertFalse(monster.isAlive());
        assertEquals(false,monster.getAlive());
    }
    @Test
    public void testingsetandgetforspeed() {
        Monster monster = new Monster("Goblin", 100, 1.0, 50.0, 0.0);
        assertEquals(1.0,monster.getSpeed());
        monster.setSpeed(100);
        assertEquals(100,monster.getSpeed());
        assertTrue(monster.hasSpeedSet());
       
    }
    @Test
    public void getstartingx() {
        PImage mockSprite =  null;
        char[][] mockMap = {
            {'0', '1'},
            {'1', '0'}
        };
        PImage[] mockDeathanimation = new PImage[3];
        for (int i = 0; i < mockDeathanimation.length; i++) {
            mockDeathanimation[i] = null;
        }
        Monster monster = new Monster(mockSprite, mockMap, 1, 100, mockDeathanimation, 0);
        monster.setStartingPosition(20, 40);
        assertEquals(20, monster.getstartingx(), "Checking monster's starting x-coordinate");
        assertEquals(40, monster.getstartingy(), "Checking monster's starting x-coordinate");
    }
    @Test
    public void getLastCoordinateTest() {
        PImage mockSprite = null;
        char[][] mockMap = {
            {'0', '1'},
            {'1', '0'}
        };
        PImage[] mockDeathanimation = new PImage[3];
        for (int i = 0; i < mockDeathanimation.length; i++) {
            mockDeathanimation[i] = null;
        }
        Monster monster = new Monster(mockSprite, mockMap, 1, 100, mockDeathanimation, 0);
        
        int[] expected = {1, 0};
        assertArrayEquals(expected, monster.getlastcoordiantes());
    }






}
