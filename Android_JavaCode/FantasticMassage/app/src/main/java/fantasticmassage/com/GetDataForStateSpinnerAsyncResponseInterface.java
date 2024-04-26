package fantasticmassage.com;

import java.util.ArrayList;

import DAO.State;

/**
 * Created by Mien on 1/1/2018.
 */

public interface GetDataForStateSpinnerAsyncResponseInterface {
    void setDataForStateSpinner(ArrayList<State> stateList, Boolean isStateSelected, String stateName, String mCityName);
}
