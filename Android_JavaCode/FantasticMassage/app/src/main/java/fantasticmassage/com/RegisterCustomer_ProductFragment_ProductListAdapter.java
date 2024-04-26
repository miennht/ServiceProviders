package fantasticmassage.com;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import DAO.ProductItem;
import utility.Params;

/**
 * Created by mien.nguyen on 4/4/2017.
 * Updated by mien.nguyen on 8/23/2022
 * Modified by Mien Nguyen on 6/2/2023: Changed from storing/retrieving from a local drive to S3
 */

public class RegisterCustomer_ProductFragment_ProductListAdapter extends BaseAdapter {
    private final List<ProductItem> mItems  = new ArrayList<ProductItem>();
    private final Context mContext;

    public RegisterCustomer_ProductFragment_ProductListAdapter(Context context){
        mContext = context;
    }
    public void add(ProductItem item) {
        mItems.add(item);
        notifyDataSetChanged();
    }
    public void deleteItem(int pos) {
        ProductItem productItem = getItem(pos);
        //If product was saved, call the WS to delete the product for the therapist
        if (productItem!=null){
            int productCk = productItem.getProductCk();
            DeleteProductItemAsync deleteProductItemAsync = new DeleteProductItemAsync();
            deleteProductItemAsync.execute(productCk);
        }
        // ALso remove product from the Adapter
        mItems.remove(pos);
        notifyDataSetChanged();
    }
    public void clear() {
        mItems.clear();
        notifyDataSetChanged();
    }
    //Note: The getView wasn't called because because getCount() returned zero. The number you return in getCount() is the times the getView() will be called.
    @Override
    public int getCount(){
        return mItems.size();
    }
    @Override
    public long getItemId(int pos) {
        return pos;
    }
    @Override
    public ProductItem getItem(int pos) {
        return mItems.get(pos);
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent){
        ProductItem productItem = (ProductItem)getItem(position);
        Bitmap bitmap           = null;
        if (convertView == null){
            LayoutInflater inflater = (LayoutInflater) mContext.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = (LinearLayout) inflater.inflate(R.layout.activity_register_product_item, null);
        }
        final TextView serviceName = (TextView) convertView.findViewById(R.id.register_product_item_txtServiceName);
        String productTypeSup = (Utility.isNotNull(productItem.getProductTypeSup()))? productItem.getProductTypeSup():"";
        String productType = (Utility.isNotNull(productItem.getProductType()))? productItem.getProductType():"";
        String productCategory = (Utility.isNotNull(productItem.getProductCat().trim()))? productItem.getProductCat():"";
        serviceName.setText(productCategory+"/"+productTypeSup+"/"+productType);

        final ImageView servicePhoto = (ImageView) convertView.findViewById(R.id.register_product_item_imgPhoto);
        byte[] productItemPhoto = productItem.getProductPhoto();
        //String productPhotoFileName = productItem.getProductPhotoFileName();
        int productPhotoID = productItem.getProductPhotoId();
        String productPhotoFileExtension = productItem.getProductPhotoFileExtension();
        if (productItemPhoto!=null) {
            bitmap = BitmapFactory.decodeByteArray(productItemPhoto, 0, productItemPhoto.length);
            servicePhoto.setImageBitmap(bitmap);
        }
        //Mien Note 08/17/2022: If productPhoto is null (possible, because the photo was too big to pack to the intent), load the photo from server.
        else if (productItemPhoto==null && productPhotoID > 0) {
            System.out.println("Inside RegisterProductListAdapter, productItemPhoto: " + productItemPhoto + ", productPhotoFileId: " + productPhotoID);
            ArrayList<String> params = new ArrayList();
            //params.add(0, String.valueOf(fileItem.getFileCk()));
            params.add(0, String.valueOf(productPhotoID));
            params.add(1, productPhotoFileExtension);
            params.add(2, Params.IMAGE_DIR);
            params.add(3,Params.AWS_S3_BUCKET);
            AWS_LoadFileFromS3BucketAsync aws_loadFileFromS3BucketAsync = new AWS_LoadFileFromS3BucketAsync(mContext);
            //LoadPhotoFileFromServerAsync loadPhotoFileFromServerAsync = new LoadPhotoFileFromServerAsync(mContext);
            try {
                productItemPhoto = aws_loadFileFromS3BucketAsync.execute(params).get();
                //productItemPhoto = loadPhotoFileFromServerAsync.execute(params).get();
            } catch (ExecutionException|InterruptedException e) {
                e.printStackTrace();
            }
            bitmap = BitmapFactory.decodeByteArray(productItemPhoto, 0, productItemPhoto.length);
            servicePhoto.setImageBitmap(bitmap);
        }
        else{
            servicePhoto.setImageResource(0);
        }

        final TextView serviceDesc = (TextView) convertView.findViewById(R.id.register_product_item_txtDesc);
        serviceDesc.setText(productItem.getProductDesc());
        final TextView servicePrice = (TextView) convertView.findViewById(R.id.register_product_item_txtPrice);
        servicePrice.setText("$"+String.valueOf(productItem.getProductPrice()));
        //10/13/2019 - Mien - Note: Currently, it returns promotionCk, it should be promotionFlatAmt. FIXED in 2020
        final TextView servicePromotion = (TextView) convertView.findViewById(R.id.register_product_item_txtPromotion);
        BigDecimal productPromotionPercentage = productItem.getProductPromotionPercentage();
        servicePromotion.setText(String.valueOf(productPromotionPercentage));

        final TextView servicePriceFinal = (TextView) convertView.findViewById(R.id.register_product_item_txtFinalPrice);
        servicePriceFinal.setText("$"+String.valueOf(productItem.getProductPriceFinal()));

        final Button btnDeleteItem = (Button) convertView.findViewById(R.id.register_product_item_btnDelete);
        // Cache row position inside the button using `setTag`
        btnDeleteItem.setTag(position);
        btnDeleteItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int position = (Integer) v.getTag();
                deleteItem(position);
            }
        });
        return convertView;
    }
}
