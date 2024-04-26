package fantasticmassage.com;

import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Paint;
import android.os.Bundle;
import android.preference.PreferenceManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import java.math.BigDecimal;
import java.util.ArrayList;

import androidx.fragment.app.Fragment;

import de.hdodenhof.circleimageview.CircleImageView;
import DAO.ProductItem;
import utility.SharedPreferencesExtension;

/**
 * Created by mien.nguyen on 9/30/2017.
 */

public class MapProductFragment extends Fragment {
    // Store instance variables for a product in the fragment
    private int page;
    private ProductItem productItem;
    public int productCk;
    String productCat;
    String productType;
    String productTypeSup;
    int productPhotoId;
    byte[] productPhoto;
    String productDesc;
    BigDecimal productPrice;
    BigDecimal productPromotion;
    BigDecimal productFinalPrice;
    // This is to indicate if the fragment/product is selected
    Boolean isProductSelected = false;
    ArrayList selectedProductsList = new ArrayList<Integer>();
    SharedPreferences prefs;
    // Store constants
    public static final String BUNDLE_PRODUCTITEM = "PRODUCTITEM";
    public static final String BUNDLE_PAGE = "PAGE";
    public static final String BUNDLE_PRODUCT_CK = "PRODUCT_CK";
    public static final String BUNDLE_PRODUCT_CAT = "PRODUCT_CAT";
    public static final String BUNDLE_PRODUCT_TYPE = "PRODUCT_TYPE";
    public static final String BUNDLE_PRODUCT_TYPE_SUP = "PRODUCT_TYPE_SUP";
    public static final String BUNDLE_PRODUCT_PHOTO_ID = "PRODUCT_PHOTO_ID";
    public static final String BUNDLE_PRODUCT_PHOTO = "PRODUCT_PHOTO";
    public static final String BUNDLE_PRODUCT_DESC = "PRODUCT_DESC";
    public static final String BUNDLE_PRODUCT_PRICE = "PRODUCT_PRICE";
    public static final String BUNDLE_PRODUCT_PROMOTION = "PRODUCT_PROMOTION";
    public static final String BUNDLE_PRODUCT_FINAL_PRICE = "PRODUCT_FINAL_PRICE";
    public static final String BUNDLE_PRODUCT_IS_SELECTED = "PRODUCT_IS_SELECTED";
    // newInstance constructor for creating fragment with arguments
    public static MapProductFragment newInstance(int page, ProductItem item) {
        MapProductFragment mapProductFragment = new MapProductFragment();
        Bundle args = new Bundle();
        args.putInt(BUNDLE_PAGE, page);
        //Note 09/30: Since the Serializable doesn't work, I have to go around by injecting each property of a product
        //args.putSerializable("productitem", (Serializable) productItem);
        args.putSerializable(BUNDLE_PRODUCTITEM, item);
        args.putInt(BUNDLE_PRODUCT_CK, item.getProductCk());
        args.putString(BUNDLE_PRODUCT_CAT, item.getProductCat());
        args.putString(BUNDLE_PRODUCT_TYPE, item.getProductType());
        args.putString(BUNDLE_PRODUCT_TYPE_SUP, item.getProductTypeSup());
        args.putInt(BUNDLE_PRODUCT_PHOTO_ID, item.getProductPhotoId());
        args.putByteArray(BUNDLE_PRODUCT_PHOTO, item.getProductPhoto());
        args.putString(BUNDLE_PRODUCT_DESC, item.getProductDesc());
        Double price = (item.getProductPrice()!= null)? item.getProductPrice().doubleValue() : 0.0;
        args.putDouble(BUNDLE_PRODUCT_PRICE, price);
        Double promotionAmt = (item.getProductPromotionPercentage()!= null)? item.getProductPromotionPercentage().doubleValue() : 0.0;
        args.putDouble(BUNDLE_PRODUCT_PROMOTION, promotionAmt);
        Double finalPrice = (item.getProductPriceFinal()!= null)? item.getProductPriceFinal().doubleValue() : 0.0;
        args.putDouble(BUNDLE_PRODUCT_FINAL_PRICE, finalPrice);
        args.putBoolean(BUNDLE_PRODUCT_IS_SELECTED, false);
        mapProductFragment.setArguments(args);
        return mapProductFragment;
    }
    // Store instance variables based on arguments passed
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = PreferenceManager.getDefaultSharedPreferences(this.getContext());
        page = getArguments().getInt(BUNDLE_PAGE);
        productItem = (ProductItem) getArguments().getSerializable(BUNDLE_PRODUCTITEM);
        productCk = getArguments().getInt(BUNDLE_PRODUCT_CK);
        productCat = getArguments().getString(BUNDLE_PRODUCT_CAT);
        productType = getArguments().getString(BUNDLE_PRODUCT_TYPE);
        productTypeSup = getArguments().getString(BUNDLE_PRODUCT_TYPE_SUP);
        productPhotoId = getArguments().getInt(BUNDLE_PRODUCT_PHOTO_ID);
        productPhoto = getArguments().getByteArray(BUNDLE_PRODUCT_PHOTO);
        productDesc = getArguments().getString(BUNDLE_PRODUCT_DESC);
        productPrice = BigDecimal.valueOf(getArguments().getDouble(BUNDLE_PRODUCT_PRICE));
        productPromotion = BigDecimal.valueOf(getArguments().getDouble(BUNDLE_PRODUCT_PROMOTION));
        productFinalPrice = BigDecimal.valueOf(getArguments().getDouble(BUNDLE_PRODUCT_FINAL_PRICE));

        isProductSelected = getArguments().getBoolean(BUNDLE_PRODUCT_IS_SELECTED);
    }
    // Inflate the view for the fragment based on fragment_menu_orders_second XML
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View productView = inflater.inflate(R.layout.fragment_map_activity_product, container, false);
        TextView activity_map_footer_txtProdName = (TextView) productView.findViewById(R.id.activity_map_footer_txtProdName);
        TextView activity_map_footer_txtProdDesc = (TextView) productView.findViewById(R.id.activity_map_footer_txtProdDesc);
        TextView activity_map_footer_txtProdPrice = (TextView) productView.findViewById(R.id.activity_map_footer_txtProdPrice);
        activity_map_footer_txtProdPrice.setPaintFlags(activity_map_footer_txtProdPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        TextView activity_map_footer_txtProdFinalPrice = (TextView) productView.findViewById(R.id.activity_map_footer_txtProdFinalPrice);
        CircleImageView activity_map_footer_imgProdPhoto = (CircleImageView) productView.findViewById(R.id.activity_map_footer_imgProdPhoto);
        Bitmap bitmap;
        activity_map_footer_txtProdName.setText(productCat.trim()+"/"+productTypeSup+"/"+productType);
        activity_map_footer_txtProdDesc.setText(productDesc);
        activity_map_footer_txtProdPrice.setText("$"+productPrice.toString());
        activity_map_footer_txtProdFinalPrice.setText("$"+productFinalPrice.toString());

        if (productPhoto!=null) {
            bitmap = BitmapFactory.decodeByteArray(productPhoto, 0, productPhoto.length);
            activity_map_footer_imgProdPhoto.setImageBitmap(bitmap);
        }
        CheckBox activity_map_footer_ckbProdSelected = (CheckBox) productView.findViewById(R.id.activity_map_footer_ckbProdSelected);
        //If the actor selects a product item then add the item to SharedPreferrences
        activity_map_footer_ckbProdSelected.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                CheckBox checkBox = (CheckBox) v;
                /*11/08/2019 Mien Note: Since the productItem has productPhoto which is a byteArray,
                when converting to json, the byteArray is too long, make system crashed, I temporarily set the photo to null instead of encode it
                byte[] bytes = getByteArr();
                String base64String = Base64.encodeBase64String(bytes);
                byte[] backToBytes = Base64.decodeBase64(base64String);
                */
                productItem.setProductPhoto(null);
                if (checkBox.isChecked())
                {
                    isProductSelected = true;
                    SharedPreferencesExtension.addFavoriteObject(getActivity(), productItem);
                }
                else{
                    isProductSelected = false;
                    SharedPreferencesExtension.removeFavoriteObject(getActivity(), productItem);
                }
            }
        });

        return productView ;
    }

}
