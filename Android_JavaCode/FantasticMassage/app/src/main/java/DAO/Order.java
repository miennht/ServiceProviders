package DAO;

import android.content.Context;
import android.os.Build;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.annotations.SerializedName;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

import androidx.annotation.RequiresApi;
import fantasticmassage.com.LoadOrderDetailsAsync;
import fantasticmassage.com.LoadProductAsync_ByProductCk;
import fantasticmassage.com.LoadPromotionsAsync_ByPromotionCk;
import utility.Utils;

/**
 * Created by mien.nguyen on 11/8/2017.
 */

public class Order implements Serializable {
    //Order's properties
    @SerializedName("orderCk")
    private int orderCk;
    @SerializedName("customerCk")
    private int customerCk;
    @SerializedName("orderPlacedDt")
    private Date orderPlacedDt;
    @SerializedName("orderPlacedAddress")
    private String orderDeliveredAddress;
    @SerializedName("orderTotalAmt")
    private BigDecimal orderTotalAmt;
    @SerializedName("orderStatus")
    private String orderStatus;
    @SerializedName("orderPaidDt")
    private Date orderPaidDt;
    @SerializedName("orderDeliveredDt")
    private Date orderDeliveredDt;
    @SerializedName("orderActualDeliveredDt")
    private Date orderActualDeliveredDt;
    @SerializedName("orderComments")
    private String orderComments;

    public Order(){}

    public Order(int orderCk, int customerCk, Date orderPlacedDt,
                 String orderDeliveredAddress, BigDecimal orderTotalAmt, String orderStatus,
                 Date orderPaidDt, Date orderDeliveredDt, String orderComments){
        this.orderCk        = orderCk;
        this.customerCk     = customerCk;
        this.orderPlacedDt  = orderPlacedDt;
        this.orderDeliveredAddress = orderDeliveredAddress;
        this.orderTotalAmt  = orderTotalAmt;
        this.orderStatus    = orderStatus;
        this.orderPaidDt    = orderPaidDt;
        this.orderDeliveredDt   = orderDeliveredDt;
        this.orderComments  = orderComments;
    }
    public int getOrderCk(){
        return orderCk;
    }
    public void setOrderCk(int ck){
        orderCk = ck;
    }
    public int getCustomerCk(){
        return customerCk;
    }
    public void setCustomerCk(int ck){
        customerCk = ck;
    }
    public Date getOrderPlacedDt(){
        return orderPlacedDt;
    }
    public void setOrderPlacedDt(Date date){
        orderPlacedDt = date;
    }
    public String getOrderDeliveredAddress(){
        return orderDeliveredAddress;
    }
    public void setOrderDeliveredAddress(String address){
        orderDeliveredAddress = address;
    }
    public BigDecimal getOrderTotalAmt(){
        return orderTotalAmt;
    }
    public void setOrderTotalAmt(BigDecimal amount){
        orderTotalAmt = amount;
    }
    public String getOrderStatus(){
        return orderStatus;
    }
    public void setOrderStatus(String status){
        orderStatus = status;
    }
    public Date getOrderPaidDt(){
        return orderPaidDt;
    }
    public void setOrderPaidDt(Date date){
        orderPaidDt = date;
    }
    public Date getOrderDeliveredDt(){
        return orderDeliveredDt;
    }
    public void setOrderDeliveredDt(Date date){
        orderDeliveredDt = date;
    }
    public Date getOrderActualDeliveredDt(){
        return orderDeliveredDt;
    }
    public void setOrderActualDeliveredDt(Date date){
        orderDeliveredDt = date;
    }
    public String getOrderComments(){
        return orderComments;
    }
    public void setOrderComments(String comments){
        orderComments = comments;
    }
    public static List<Order> fromJsonToJava(String orderList) throws Exception {
        List<Order> lst;
        Gson gson = new Gson();
        String strDt = null;
        Date javaDt = null;
        try{
            JsonParser parser = new JsonParser();
            JsonArray array = parser.parse(orderList).getAsJsonArray();
            lst =  new ArrayList<Order>();
            if(array.size()!=0) {//This if condition doesn't work. If the array is [], it'll throw exception
                //Value is not null
                for (final JsonElement json : array) {
                    JSONObject jsonObject = new JSONObject(String.valueOf(json));
                    strDt = (String) jsonObject.get("orderPlacedDt");
                    javaDt = Utils.JAVA_SDF_WITH_TIME2.parse(strDt);//("MMM dd, yyyy hh:mm:ss aa");//("MMM dd, yyyy hh:mm:ss aa");
                    jsonObject.put("orderPlacedDt", (Utils.JAVA_SDF_WITH_TIME2.format(javaDt)));

                    strDt = (String) jsonObject.get("orderDeliveredDt");
                    javaDt = Utils.JAVA_SDF_WITH_TIME2.parse(strDt);
                    jsonObject.put("orderDeliveredDt", (Utils.JAVA_SDF_WITH_TIME2.format(javaDt)));

                    strDt = (String) jsonObject.get("orderPaidDt");
                    javaDt = Utils.JAVA_SDF_WITHOUT_TIME1.parse(strDt);//("MMM dd, yyyy");
                    jsonObject.put("orderPaidDt", (Utils.JAVA_SDF_WITHOUT_TIME2.format(javaDt)));//("yyyy-MM-dd")

                    Order entity = gson.fromJson(String.valueOf(jsonObject), Order.class);
                    lst.add(entity);
                }
            }
        }catch(Exception e){
            throw new Exception("Convert json to java error [fromJasonToJava()]", e);
        }
        return lst;
    }
    public static BigDecimal getOrderPromotionAmount(Context context, List<ProductItem> productItemList){
        BigDecimal promotionAmt             = new BigDecimal(0.0, MathContext.DECIMAL64);
        ArrayList<Promotion> promotionList  = new ArrayList<Promotion>();
        //ArrayList<Integer> promotionCkList  = new ArrayList<Integer>();
        if (productItemList!= null) {
            for (ProductItem item : productItemList) {
                LoadPromotionsAsync_ByPromotionCk loadPromotionAsync = new LoadPromotionsAsync_ByPromotionCk(context);
                try {
                    promotionList = (ArrayList<Promotion>) loadPromotionAsync.execute(item.getProductPromotionCk()).get();
                } catch (ExecutionException e) {
                    e.printStackTrace();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                for (Promotion promotion : promotionList) {
                    BigDecimal productPromotionPercentage = promotion.getPromotionPercentage();
                    item.setProductPromotionPercentage(productPromotionPercentage);
                    item.setProductPromotion(promotion);
                }
                //Convert the promotion percentage to a flat amount
                BigDecimal hundred = new BigDecimal(100, MathContext.DECIMAL64);
                BigDecimal productPromotionPercentage = item.getProductPromotionPercentage().divide(hundred, 2, RoundingMode.CEILING);
                BigDecimal productPromotionFlatAmount = item.getProductPrice().multiply(productPromotionPercentage);
                promotionAmt = (BigDecimal) promotionAmt.add(productPromotionFlatAmount);
            }
        }
        System.out.println("promotionAmt: " + promotionAmt);
        return promotionAmt;
    }
    public static BigDecimal getOrderPromotionAmount(Context context, ArrayList<OrderDetails> orderDetailsList) {
        BigDecimal promotionAmt = new BigDecimal(0.0, MathContext.DECIMAL64);
        List<ProductItem> productItemList = new ArrayList<ProductItem>();
        for (OrderDetails item : orderDetailsList) {
            LoadProductAsync_ByProductCk loadProductAsync_byProductCk = new LoadProductAsync_ByProductCk(context);
            try {
                ProductItem productItem = loadProductAsync_byProductCk.execute(item.getProductCk()).get();
                productItemList.add(productItem);
            } catch (ExecutionException e) {
                e.printStackTrace();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        promotionAmt = getOrderPromotionAmount(context, productItemList);
        return promotionAmt;
    }
    public static List<ProductItem> getOrderProductList(String selectedProductItems){
        JSONArray jsonArray;
        List<ProductItem> list = null;
        try {
            jsonArray = new JSONArray(selectedProductItems);
            list = ProductItem.fromJsonToJava(jsonArray.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
    public static ArrayList<OrderDetails> getOrderDetailsList(Context context, int orderCk){
        ArrayList<OrderDetails> orderDetailsList = new ArrayList<>();
        LoadOrderDetailsAsync loadOrderDetailsAsync;
        loadOrderDetailsAsync = new LoadOrderDetailsAsync(context);
        try {
            orderDetailsList=loadOrderDetailsAsync.execute(orderCk).get();
        } catch (InterruptedException e) {
            e.printStackTrace();
        } catch (ExecutionException e) {
            e.printStackTrace();
        }

        return orderDetailsList;
    }
    public static BigDecimal getOrderSubTotalAmount(ArrayList<OrderDetails> orderDetailsList){
        BigDecimal totalAmt = new BigDecimal(0.0, MathContext.DECIMAL64);
        for(OrderDetails orderDetails:orderDetailsList){
            totalAmt = (BigDecimal)totalAmt.add(orderDetails.getOrderDetailsTotal());
        }
        return totalAmt;
    }
    @RequiresApi(api = Build.VERSION_CODES.N)
    public static List<Order> filterOrdersByDeliveredDt(ArrayList<Order> orderList, String fromDt, String toDt) throws ParseException {
        List<Order> result = new ArrayList<Order>();
        SimpleDateFormat JAVA_SDF_WITHOUT_TIME = new SimpleDateFormat("MM/dd/yyyy");//08-02-2019
        Date javaFromDt = JAVA_SDF_WITHOUT_TIME.parse(fromDt);
        Date javaToDt = JAVA_SDF_WITHOUT_TIME.parse(toDt);
        result = orderList.stream()
                .filter(order -> order.getOrderDeliveredDt().after(javaFromDt) && order.getOrderDeliveredDt().before(javaToDt))
                .collect(Collectors.toList());
        return result;
    }
}
