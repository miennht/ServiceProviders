package fantasticmassage.com;

import java.util.ArrayList;
import java.util.List;

import DAO.ProductItem;

public interface LoadProductsAsync_ByUserIdResponseInterface {
    void processLoadProductsFinish(List<ProductItem> list);
    ArrayList<ProductItem> processLoadProductListPhotoProfileFinish(List<ProductItem> list);
}
