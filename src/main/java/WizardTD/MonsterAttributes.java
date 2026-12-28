package WizardTD;

import processing.data.JSONObject;

public class MonsterAttributes {

    private String type;
    private int hp;
    private double speed;
    private double armour;
    private double mana_gained_on_kill;
    private int quantity;

    
    public MonsterAttributes(JSONObject monsterData) {
        this.type = monsterData.getString("type");
        this.hp = monsterData.getInt("hp");
        this.speed = monsterData.getFloat("speed"); 
        this.armour = monsterData.getFloat("armour");
        this.mana_gained_on_kill = monsterData.getFloat("mana_gained_on_kill");
        this.quantity = monsterData.getInt("quantity");
    }
    public void setType(String type) {
        this.type = type;
    }
    public void sethp(int hp){
        this.hp=hp;
    }
    public void setSpeed(double speed) {
        this.speed=speed;
    }
    public void setArmour(double armour) {
        this.armour=armour;
    }
    public void setManaGainedOnKill(double mana_gained_on_kill){
        this.mana_gained_on_kill=mana_gained_on_kill;
    }
    public void setQuantity(int quantity){
        this.quantity=quantity;
    }


    public String getType() {
        return type;
    }
    public int gethp(){
        return hp;
    }
    public double getSpeed() {
       return speed;
    }
    public double getArmour() {
       return armour;
    }
    public double getManaGainedOnKill(){
        return mana_gained_on_kill;
    }

    public int getQuantity(){
        return quantity;
    }   
}
