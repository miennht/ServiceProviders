package DAO;

import android.content.Context;
import android.content.Intent;
import android.graphics.BitmapFactory;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import fantasticmassage.com.LoadCustPhotoProfileAsync;
import fantasticmassage.com.LoadPhotoFileFromServerAsync;
import fantasticmassage.com.Utility;
import utility.Params;
import utility.Utils;

/**
 * Created by mien.nguyen on 4/5/2017.
 */

public class ProductItem implements Serializable{
    //Constants for product properties in an Intent
    public static final String CAT              = "category";
    public static final String TYPE             = "type";
    public static final String TYPE_SUP         = "type_sup";
    public static final String PHOTO_FILE_NAME  = "file_name";
    public static final String PHOTO_FILE_EXT   = "file_ext";
    public static final String PHOTO_FILE_SIZE  = "file_size";
    public static final String PHOTO            = "photo";
    public static final String DESC             = "description";
    public static final String PRICE            = "price";
    public static final String PROMOTION        = "promotion";
    public static final String PRICE_FINAL      = "price_final";
    public static final String PROMOTIONTERMDT  = "promotion_term_dt";
    //Product's properties
    @SerializedName("productCk")
    private int productCk;
    @SerializedName("productPhotoId")
    private int productPhotoId;
    @SerializedName("promotionCk")
    private int productPromotionCk;
    @SerializedName("productCat")
    private String productCat;
    @SerializedName("productType")
    private String productType;
    @SerializedName("productTypeSup")
    private String productTypeSup;
    @SerializedName("productDesc")
    private String productDesc;
    @SerializedName("productPrice")
    private BigDecimal productPrice;
    @SerializedName("productPriceFinal")
    private BigDecimal productPriceFinal;

    @SerializedName("productPhotoFile")
    private FileItem productPhotoFile;
    @SerializedName("productPhotoFileName")
    private String productPhotoFileName;
    @SerializedName("productPhotoFileExtension")
    private String productPhotoFileExtension;
    @SerializedName("productPhotoFileSize")
    private String productPhotoFileSize;
    @SerializedName("productPhoto")
    private byte[] productPhoto;
    @SerializedName("productPromotion")
    private Promotion productPromotion;
    @SerializedName("productPromotionPercentage")
    private BigDecimal productPromotionPercentage;
    @SerializedName("productPromotionTermDt")
    private Date productPromotionTermDt;

    public ProductItem(){}
    public ProductItem(int productCk, FileItem productPhotoFile, int productPhotoId, int productPromotionCk,
                       String productCat, String productType, String productTypeSup,
                       String productPhotoFileName, String productPhotoFileExtension, String productPhotoFileSize,
                       byte[] productPhoto, String productDesc, BigDecimal productPrice,
                       BigDecimal productPromotionPercentage, BigDecimal productPriceFinal, Date productPromotionTermDt){
        this.productCk          = productCk;
        this.productPhotoFile   = productPhotoFile;
        this.productPhotoId     = productPhotoId;
        this.productPromotionCk = productPromotionCk;
        this.productCat     = productCat;
        this.productType    = productType;
        this.productTypeSup = productTypeSup;
        this.productPhotoFileName       = productPhotoFileName;
        this.productPhotoFileExtension  = productPhotoFileExtension;
        this.productPhotoFileSize       = productPhotoFileSize;
        this.productPhoto   = productPhoto;
        this.productDesc    = productDesc;
        this.productPrice   = productPrice;
        this.productPriceFinal          = productPriceFinal;
        this.productPromotionPercentage = productPromotionPercentage;
        this.productPromotionTermDt     = productPromotionTermDt;
    }
    public ProductItem(int productCk, Promotion productPromotion){
        this.productCk          = productCk;
        this.productPromotion   = productPromotion;
    }
    public ProductItem(Intent intent, Context context){
        this.productCat     = intent.getStringExtra(ProductItem.CAT);
        this.productType    = intent.getStringExtra(ProductItem.TYPE);
        this.productTypeSup = intent.getStringExtra(ProductItem.TYPE_SUP);
        this.productPhotoFileName       = intent.getStringExtra(ProductItem.PHOTO_FILE_NAME);
        this.productPhotoFileExtension  = intent.getStringExtra(ProductItem.PHOTO_FILE_EXT);
        this.productPhotoFileSize       = intent.getStringExtra(ProductItem.PHOTO_FILE_SIZE);
        this.productPhoto               = intent.getByteArrayExtra(ProductItem.PHOTO);
        /*
        //Mien Note 08/17/2022: If productPhoto is null (possible, because the photo was too big to pack to the intent), load the photo from server.
        if (this.productPhoto==null && this.productPhotoFileName!=null) {
            ArrayList<String> params = new ArrayList();
            //params.add(0, String.valueOf(fileItem.getFileCk()));
            params.add(0, this.productPhotoFileName);
            params.add(1, this.productPhotoFileExtension);
            params.add(2, Params.IMAGE_DIR);
            LoadPhotoFileFromServerAsync loadPhotoFileFromServerAsync = new LoadPhotoFileFromServerAsync(context);
            try {
                this.productPhoto = loadPhotoFileFromServerAsync.execute(params).get();
            } catch (ExecutionException e) {
                e.printStackTrace();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        */

        this.productDesc    = intent.getStringExtra(ProductItem.DESC);
        // productPrice and productPriceFinal were packed as String in the intent so they need to be converted to BigDecimal
        String priceTemp    = intent.getStringExtra(ProductItem.PRICE);
        BigDecimal productPrice;
        if (Utility.isNotNull(priceTemp)) {
            productPrice = new BigDecimal(priceTemp, MathContext.DECIMAL64);
        } else productPrice = new BigDecimal(0, MathContext.DECIMAL64);
        this.productPrice = productPrice;

        String promotionPercentageTemp    = intent.getStringExtra(ProductItem.PROMOTION);
        BigDecimal promotionTemp, productPromotionPercentage, productPromotionFlatAmount;
        BigDecimal hundred = new BigDecimal(100, MathContext.DECIMAL64);
        if (Utility.isNotNull(promotionPercentageTemp)) {
            promotionTemp = new BigDecimal(promotionPercentageTemp, MathContext.DECIMAL64);
            productPromotionPercentage = promotionTemp.divide(hundred, 2, RoundingMode.CEILING);
            productPromotionFlatAmount = productPrice.multiply(productPromotionPercentage);
            this.productPriceFinal = this.productPrice.subtract(productPromotionFlatAmount);
        }
        else {
            promotionTemp = new BigDecimal(0, MathContext.DECIMAL64);
            this.productPriceFinal = this.productPrice;
        }
        this.productPromotionPercentage = promotionTemp;
        String productPromotionTermDtTemp = intent.getStringExtra(ProductItem.PROMOTIONTERMDT);

        if (Utility.isNotNull(productPromotionTermDtTemp)) {
            this.productPromotionTermDt = Utils.getSqlDateAsyyyyMMdd(productPromotionTermDtTemp);
        }
    }
    public static void packageIntent(Intent intent, String productCat, String productType,
                                     String productTypeSup, String productPhotoFileName, String productPhotoFileExtension,
                                     String productPhotoFileSize, byte[] productPhoto, String productDesc,
                                     BigDecimal productPrice, BigDecimal productPromotionPercentage, BigDecimal productPriceFinal,
                                     Date productPromotionTermDt){
        intent.putExtra(ProductItem.CAT,productCat);
        intent.putExtra(ProductItem.TYPE,productType);
        intent.putExtra(ProductItem.TYPE_SUP,productTypeSup);
        intent.putExtra(ProductItem.PHOTO_FILE_NAME,productPhotoFileName);
        intent.putExtra(ProductItem.PHOTO_FILE_EXT,productPhotoFileExtension);
        intent.putExtra(ProductItem.PHOTO_FILE_SIZE,productPhotoFileSize);
        intent.putExtra(ProductItem.PHOTO,productPhoto);
        intent.putExtra(ProductItem.DESC,productDesc);
        intent.putExtra(ProductItem.PRICE,productPrice.toString());//Note: Can't send a BigDecimal in an intent so an alternative way is
                                                                    // sending as a String and convert back to BigDecimal in other Activity
        intent.putExtra(ProductItem.PROMOTION,productPromotionPercentage.toString());//sending as a String
        intent.putExtra(ProductItem.PRICE_FINAL,productPriceFinal.toString());
        intent.putExtra(ProductItem.PROMOTIONTERMDT,productPromotionTermDt.toString());//sending as a String, need the .toString() there
    }
    public int getProductCk(){
        return productCk;
    }
    public void setProductCk(int ck){
        productCk = ck;
    }
    public int getProductPhotoId(){
        return productPhotoId;
    }
    public void setProductPhotoId(int photoId){
        productPhotoId = photoId;
    }
    //Note: The promotionCK is an int type so it'll be error out if user enter a not int value.
    //I'll figure out the way to work with promotion in the future.
    public int getProductPromotionCk(){
        return productPromotionCk;
    }
    public void setProductPromotionCk(int promotion){
        productPromotionCk = promotion;
    }
    public String getProductCat(){
        return productCat;
    }
    public void setProductCat(String cat){
        productCat = cat;
    }
    public String getProductType(){
        return productType;
    }
    public void setProductType(String type){
        productType = type;
    }
    public String getProductTypeSup(){
        return productTypeSup;
    }
    public void setProductTypeSup(String sup){
        productTypeSup = sup;
    }
    public FileItem getProductPhotoFile(){
        return productPhotoFile;
    }
    public void setProductPhotoFile(FileItem fileItem){
        productPhotoFile = fileItem;
    }
    public String getProductPhotoFileName(){
        return productPhotoFileName;
    }
    public void setProductPhotoFileName(String fileName){
        productPhotoFileName = fileName;
    }
    public String getProductPhotoFileExtension(){
        return productPhotoFileExtension;
    }
    public void setProductPhotoFileExtension(String fileExt){
        productPhotoFileExtension = fileExt;
    }
    public String getProductPhotoFileSize(){
        return productPhotoFileSize;
    }
    public void setProductFileSize(String fileSize){
        productPhotoFileSize = fileSize;
    }
    public byte[] getProductPhoto(){
        return this.productPhoto;
    }
    public void setProductPhoto(byte[] photo){
        this.productPhoto = photo;
    }
    public String getProductDesc(){
        return productDesc;
    }
    public void setProductDesc(String desc){
        productDesc = desc;
    }
    public BigDecimal getProductPrice(){
        return productPrice;
    }
    public void setProductPrice(BigDecimal price){
        productPrice = price;
    }
    public BigDecimal getProductPriceFinal(){
        return productPriceFinal;
    }
    public void setProductPriceFinal(BigDecimal pricefinal){
        productPriceFinal = pricefinal;
    }
    public Promotion getProductPromotion(){
        return productPromotion;
    }
    public void setProductPromotion(Promotion promotion){
        productPromotion = promotion;
    }
    public BigDecimal getProductPromotionPercentage(){
        return productPromotionPercentage;
    }
    public void setProductPromotionPercentage(BigDecimal productPromotionPercentage){
        this.productPromotionPercentage = productPromotionPercentage;
    }
    public Date getProductPromotionTermDt(){
        return productPromotionTermDt;
    }
    public void setProductPromotionTermDt(Date productPromotionTermDt){
        this.productPromotionTermDt = productPromotionTermDt;
    }
    public static List<ProductItem> fromJsonToJava(String productList) throws Exception {
        List<ProductItem> lst;
        try{
            JsonParser parser = new JsonParser();
            JsonArray array = parser.parse(productList).getAsJsonArray();
            lst =  new ArrayList<ProductItem>();
            for(final JsonElement json: array){
                ProductItem entity = new Gson().fromJson(json, ProductItem.class);
                lst.add(entity);
            }
        }catch(Exception e){
            throw new Exception("Convert json to java error [fromJasonToJava()]", e);
        }

        return lst;
    }
}
