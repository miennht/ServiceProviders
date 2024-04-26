package DAO;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.Serializable;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Promotion implements Serializable {
    @SerializedName("promotionCk")
    private int 	promotionCk;
    @SerializedName("promotionEffDt")
    private Date promotionEffDt;
    @SerializedName("promotionTermDt")
    private Date promotionTermDt;
    @SerializedName("promotionPercentage")
    private BigDecimal promotionPercentage;
    @SerializedName("promotionFlatAmt")
    private BigDecimal promotionFlatAmt;
    public Promotion(){

    }
    public Promotion(int promotionCk, Date promotionEffDt, Date promotionTermDt, BigDecimal promotionPercentage, BigDecimal promotionFlatAmt){
        this.promotionCk = promotionCk;
        this.promotionEffDt = promotionEffDt;
        this.promotionTermDt = promotionTermDt;
        this.promotionPercentage = promotionPercentage;
        this.promotionFlatAmt = promotionFlatAmt;
    }
    public int getPromotionCk(){
        return promotionCk;
    }
    public void setPromotionCk(int promotionCk){
        this.promotionCk = promotionCk;
    }
    public Date getPromotionEffDt(){
        return promotionEffDt;
    }
    public void setPromotionEffDt(Date promotionEffDt){
        this.promotionEffDt = promotionEffDt;
    }
    public Date getPromotionTermDt(){
        return promotionTermDt;
    }
    public void setPromotionTermDt(Date promotionTermDt){
        this.promotionTermDt = promotionTermDt;
    }
    public BigDecimal getPromotionPercentage(){
        return promotionPercentage;
    }
    public void setPromotionPercentage(BigDecimal promotionPercentage){
        this.promotionPercentage = promotionPercentage;
    }
    public BigDecimal getPromotionFlatAmt(){
        return promotionFlatAmt;
    }
    public void setPromotionFlatAmt(BigDecimal promotionFlatAmt){
        this.promotionFlatAmt = promotionFlatAmt;
    }
    public static List<Promotion> fromJsonToJava(String promotionList) throws Exception {
        List<Promotion> lst = new ArrayList<Promotion>();
        Gson gson = new Gson();
        String strDt = null;
        Date javaDt = null;
        SimpleDateFormat sdf1 = new SimpleDateFormat("MMM dd, yyyy");
        SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");
        try {
            JSONObject jsonObject = new JSONObject(String.valueOf(promotionList));
            strDt = (String) jsonObject.get("promotionEffDt");
            javaDt = sdf1.parse(strDt);
            jsonObject.put("promotionEffDt", sdf2.format(javaDt));

            strDt = (String) jsonObject.get("promotionTermDt");
            javaDt = sdf1.parse(strDt);
            jsonObject.put("promotionTermDt", sdf2.format(javaDt));

            Promotion entity = gson.fromJson(String.valueOf(jsonObject), Promotion.class);
            lst.add(entity);
        } catch(Exception e){
            throw new Exception("Convert json to java error [fromJasonToJava()]", e);
        }
        return lst;
    }
    public static List<Promotion> fromJsonToJava(JSONArray jsonArr) throws Exception {
        List<Promotion> lst = new ArrayList<Promotion>();
         String strDt = null;
        Date javaDt = null;
        SimpleDateFormat sdf1 = new SimpleDateFormat("MMM dd, yyyy");
        SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");
        for (int i = 0; i<jsonArr.length(); i++){
            JSONObject jsonObject = jsonArr.getJSONObject(i);
            strDt = (String) jsonObject.get("promotionEffDt");
            javaDt = sdf1.parse(strDt);
            jsonObject.put("promotionEffDt", sdf2.format(javaDt));

            strDt = (String) jsonObject.get("promotionTermDt");
            javaDt = sdf1.parse(strDt);
            jsonObject.put("promotionTermDt", sdf2.format(javaDt));
            Promotion entity = new Gson().fromJson(String.valueOf(jsonObject), Promotion.class);
            lst.add(entity);
        }
        return lst;
    }
}
