package WizardTD;
import processing.data.JSONArray;
import processing.data.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class Wave {
    private int duration;
    private int preWavePause;
    private List<MonsterAttributes> monsters;

    public Wave(JSONObject waveData) {
        this.duration = waveData.getInt("duration");
        this.preWavePause = waveData.getInt("pre_wave_pause");
    
        this.monsters = new ArrayList<MonsterAttributes>();
        JSONArray monstersArray = waveData.getJSONArray("monsters");
        for (int i = 0; i < monstersArray.size(); i++) {
            this.monsters.add(new MonsterAttributes(monstersArray.getJSONObject(i)));
        }
    }

    public int getDuration() {
        return duration;
    }

    public int getPreWavePause() {
        return preWavePause;
    }

    public List<MonsterAttributes> getMonsters() {
        return monsters;
    }
}
