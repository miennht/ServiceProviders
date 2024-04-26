package fantasticmassage.com;

import java.util.ArrayList;

import DAO.City;

/**
 * Created by Mien on 1/4/2018.
 */

public interface GetDataForCitySpinnerAsyncResponseInterface {
    void setDataForCitySpinner(ArrayList<City> cityList, Boolean isCitySelected, String cityName);
}
