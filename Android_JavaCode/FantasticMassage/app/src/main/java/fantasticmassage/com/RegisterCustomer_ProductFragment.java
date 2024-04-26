package fantasticmassage.com;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import DAO.FileItem;
import DAO.ProductItem;
import DAO.Promotion;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.ListFragment;
import utility.Params;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;

import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * Created by mien.nguyen on 5/1/2021
 * Updated by mien.nguyen on 8/23/2022
 * Modified by Mien Nguyen on 6/2/2023: Changed from storing/retrieving from a local drive to S3
 */
public class RegisterCustomer_ProductFragment extends ListFragment implements
                                                                        LoadProductsAsync_ByUserIdResponseInterface {
    private static final String ARG_PARAM1 = "param1";
    private static final int ADD_PRODUCT_ITEM_REQUEST = 0;
    private static Context mContext;
    private static Bundle mBundle;
    private static ProductItem productItem;
    private static RegisterCustomer_ProductFragment_ProductListAdapter mAdapter;
    private static String mUserId;
    public RegisterCustomer_ProductFragment() {

    }
    public static RegisterCustomer_ProductFragment newInstance(Context context, Bundle bundle) {
        RegisterCustomer_ProductFragment fragment = new RegisterCustomer_ProductFragment();
        mContext = context;
        Bundle args = new Bundle();
        args.putBundle(ARG_PARAM1, bundle);
        fragment.setArguments(args);
        return fragment;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mBundle = getArguments().getBundle(ARG_PARAM1);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        View rootView = inflater.inflate(R.layout.fragment_register_customer_product, container, false);
        return rootView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        declareAndInitializeData(view);
    }

    private void declareAndInitializeData(View rootView){
        mAdapter = new RegisterCustomer_ProductFragment_ProductListAdapter(mContext);
        getListView().setAdapter(mAdapter);

        String strData = mBundle.getString(Params.EXTRA);
        if (strData.equals(Params.EXTRA_FROM_CUST)) {
            mUserId = mBundle.getString(Params.EXTRA_EMAIL);
        }
        if (strData.equals(Params.EXTRA_FROM_LOGIN)) {
            mUserId = mBundle.getString(Params.EXTRA_EMAIL);
        }
        if (strData.equals(Params.EXTRA_FROM_WELCOMEBACK)) {
            mUserId = mBundle.getString(Params.EXTRA_EMAIL);
        }
        Button btnAddProduct = null;
        btnAddProduct = (Button) rootView.findViewById(R.id.register_product_header_btnAddProduct);
        btnAddProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent addProductIntent = new Intent(mContext, RegisterCustomer_ProductFragment_AddProductActivity.class);
                if (mUserId != null) {
                    addProductIntent.putExtra(Params.EXTRA_EMAIL, mUserId);
                }
                addProductIntent.putExtra(Params.EXTRA,Params.EXTRA_FROM_PRODUCTMANAGER);
                startActivityForResult(addProductIntent, ADD_PRODUCT_ITEM_REQUEST);
            }
        });
        //Go back
        ImageButton register_product_header_btnBack = (ImageButton) rootView.findViewById(R.id.register_product_header_btnBack);
        register_product_header_btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getActivity().finish();
            }
        });
    }
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data){
        if (requestCode == ADD_PRODUCT_ITEM_REQUEST && resultCode == Activity.RESULT_OK){
            ProductItem productItem = new ProductItem(data, mContext);
            //10-27-2019, Mien, DONE. Incorporate the promotion percentage to the productItem
            mAdapter.add(productItem);
        }
    }

    @Override
    public void onResume(){
        super.onResume();
        if (mAdapter.getCount() ==0)
            loadProductItems();
    }
    //Note 04/24/2017:
    //Issue 1: Whenever user gets off this RegisterProductManagerActivity screen, ex: Clicking Add New Product
    //System performs the saveProductItems() for each item in the Adapter. In fact the only last item in the list is being saved, others item were saved before, It is not necessary to perform saveProductItems() for these items, plus causing a performance issue.
    //Issue 2: When performing the saveProductItems() for each item in the Adapter, if any item exists in the DB, system informs user, if item doesn't exist, system also informs user. This cause a tangled business
    //Solution 1: Perform saveProductItems() when user clicks SAVE the list. Issue 1 will be resolved. For Issue 2: All of products have not been saved yet so messages can be customized.
    //Solution 2: Perform saveProductItems() after adding product to the Adapter. This saves user one click but I don't know the hidden consequences yet
    //Note 08/23/2022: Switch from Solution 1 to Solution 2 - save product to the DB right after user chooses to submit product. This is to save product's big photo file to server.
    @Override
    public void onPause(){
        super.onPause();
        if (mAdapter!=null && mAdapter.getCount()>0){
            //saveProductItemsInAdapter(mAdapter);
            //saveProductItems();
        }
    }
    //This method is to retrieve list of products for the current/logged in user
    private void loadProductItems(){
        Bundle bundle = getActivity().getIntent().getExtras();
        String userID = bundle.getString(Params.EXTRA_EMAIL);
        LoadProductsAsync_ByUserId loadProductsAsyncByUserId = new LoadProductsAsync_ByUserId(mContext);
        loadProductsAsyncByUserId.delegate = this;
        loadProductsAsyncByUserId.execute(userID);
    }


    // Input: List of products, WITHOUT product photo
    // Output: List of products with product photo from storage
    // Process: We need to manipulate the input product list to update product photo field for each product
    // Load photo from storage and populate to each product item in the list
    @Override
    public void processLoadProductsFinish(List<ProductItem> productList){
        LoadProductListPhotoProfileAsync loadProductListPhoto = new LoadProductListPhotoProfileAsync(mContext);
        loadProductListPhoto.delegate=this;
        loadProductListPhoto.execute(productList);
    }
    //Input: list of products, WITH product photo file
    //Output: Same productList
    //Process: For each product, get the relevant photo and promotion to populate mAdapter
    //Note: parsing from json to java is errored.
    @Override
    public ArrayList<ProductItem> processLoadProductListPhotoProfileFinish(List<ProductItem> productList){
        int productCk = 0;
        FileItem fileItem = null;
        java.math.BigDecimal productPromotionPercentage = new java.math.BigDecimal(0, MathContext.DECIMAL64);
        for (ProductItem productItem : productList) {
            productCk = productItem.getProductCk();
            //1.Get relevant photo file for each product in the list
            fileItem = productItem.getProductPhotoFile();
            if (fileItem!=null){
                productItem.setProductPhotoFile(fileItem);//Mien Note 06/28/2020: fileItem includes the fileName, fileExtension, filePhoto.
                // However, we can populate fileName, fileExtension, filePhoto to avoid an extra step of decompose the fileItem
                productItem.setProductPhotoId(fileItem.getFileCk());
                productItem.setProductPhotoFileName(fileItem.getFileName());
                productItem.setProductPhotoFileExtension(fileItem.getFileExtension());
                //byte[] temp = AndroidFileUtils.getByteArray(fileItem, this.getApplicationContext());
                ArrayList<String> params = new ArrayList();
                params.add(0, String.valueOf(fileItem.getFileCk()));
                params.add(1, fileItem.getFileExtension());
                params.add(2, Params.IMAGE_DIR);
                params.add(3,Params.AWS_S3_BUCKET);
                AWS_LoadFileFromS3BucketAsync aws_loadFileFromS3BucketAsync = new AWS_LoadFileFromS3BucketAsync(mContext);
                //LoadPhotoFileFromServerAsync loadPhotoFileFromServerAsync = new LoadPhotoFileFromServerAsync(mContext);
                try {
                    byte[] temp = aws_loadFileFromS3BucketAsync.execute(params).get();
                    // byte[] temp = loadPhotoFileFromServerAsync.execute(params).get();
                    productItem.setProductPhoto(temp);
                } catch (ExecutionException e) {
                    e.printStackTrace();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            //2.Get relevant promotion for each product in the list
            LoadPromotionsAsync_ByPromotionCk loadPromotionsAsyncByProductCk = new LoadPromotionsAsync_ByPromotionCk(mContext);
            ArrayList<Promotion> promotionList = null;
            try {
                promotionList = (ArrayList<Promotion>) loadPromotionsAsyncByProductCk.execute(productCk).get();
            } catch (ExecutionException e) {
                e.printStackTrace();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            for(Promotion promotion: promotionList) {
                productPromotionPercentage = promotion.getPromotionPercentage();
                productItem.setProductPromotionPercentage(productPromotionPercentage);
                productItem.setProductPromotion(promotion);
            }
            //3.Add the product with photo and promotion to the adapter
            mAdapter.add(productItem);
        }
        return (ArrayList<ProductItem>) productList;
    }
}