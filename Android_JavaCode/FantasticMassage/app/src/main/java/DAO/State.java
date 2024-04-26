package DAO;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Mien on 12/31/2017.
 */

public class State implements Comparable<State> {
    @SerializedName("stateID")
    private int stateID;
    @SerializedName("stateName")
    private String stateName;
    @SerializedName("countryID")
    private int countryID;
    public State(){
    }
    public State(int stateID, String stateName, int countryID) {
        this.stateID = stateID;
        this.stateName = stateName;
        this.countryID = countryID;
    }
    public int getStateID() {
        return stateID;
    }
    public void setStateID(int stateID) {
        this.stateID = stateID;
    }
    public String getStateName() {
        return stateName;
    }
    public void setStateName(String stateName) {
        this.stateName = stateName;
    }
    public int getCountryID() {
        return countryID;
    }
    public void setCountryID(int countryID) {
        this.countryID = countryID;
    }
    @Override
    public String toString() {
        return stateName;
    }
    @Override
    public int compareTo(State another) {
        return this.getStateID() - another.getStateID();//ascending order
//            return another.getStateID()-this.getStateID();//descending order
    }
    public State getStateFromList(ArrayList<State> stateList, String stateName){
        if (stateList!=null && !stateName.equals(null)) {
            for (State s : stateList) {
                if (s.getStateName().equals(stateName)) {
                    return s;
                }
            }
        }
        return null;
    }
    public static List<State> fromJsonToJava_State(String stateList) throws Exception {
        List<State> lst;
        try{
            JsonParser parser = new JsonParser();
            JsonArray array = parser.parse(stateList).getAsJsonArray();
            lst =  new ArrayList<State>();
            for(final JsonElement json: array){
                State entity = new Gson().fromJson(json, State.class);
                lst.add(entity);
            }
        }catch(Exception e){
            throw new Exception("Convert jason to java error [fromJasonToJava()]", e);
        }
        return lst;
    }
}
