package com.fms.dto;

import java.math.BigDecimal;
import java.util.Date;

public class Promotion {
    private int 	promotionCk;
    private Date promotionEffDt;
    private Date promotionTermDt;
    private BigDecimal promotionPercentage;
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
}
