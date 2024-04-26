package fantasticmassage.com;

import java.util.ArrayList;
import java.util.List;

import DAO.ProductItem;

/**
 * Created by mien.nguyen on 6/22/2017.
 */

public interface SaveProductPhotoAsyncResponseInterface {
    void processSavePhotoFinish(ArrayList<ProductItem> output);

}
