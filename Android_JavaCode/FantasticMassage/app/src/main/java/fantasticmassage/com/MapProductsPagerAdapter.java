package fantasticmassage.com;

import android.content.Context;

import java.util.List;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.viewpager.widget.PagerAdapter;
import DAO.ProductItem;
import utility.SmartFragmentStatePagerAdapter;

/**
 * Created by mien.nguyen on 9/30/2017.
 */

public class MapProductsPagerAdapter extends SmartFragmentStatePagerAdapter {//FragmentStatePagerAdapter {
    protected Context mContext;
    List<ProductItem> productsList;
    public MapProductsPagerAdapter(FragmentManager fm, Context mContext,
                                   List<ProductItem> productsList){
        super(fm);
        this.mContext = mContext;
        this.productsList = productsList;
    }
    @Override
    // This method returns the fragment associated with
    // the specified position.
    //
    // It is called when the Adapter needs a fragment
    // and it does not exists.
    public Fragment getItem(int position) {
        ProductItem item = productsList.get(position);
        System.out.println("Inside MapProductsPagerAdapter, getItem, position: " + position + ", product item: " + item.getProductCk() + ", product final price: " + item.getProductPriceFinal());
        if (position < productsList.size()) {
            return MapProductFragment.newInstance(position, item);
        } else
            return null;
    }
    @Override
    public int getItemPosition(Object object){
        return PagerAdapter.POSITION_NONE;
    }
    @Override
    public int getCount() {
        return productsList.size();
    }
    @Override
    public CharSequence getPageTitle(int position) {
        return "Product " + (position + 1);
    }
}
