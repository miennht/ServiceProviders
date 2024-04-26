package fantasticmassage.com;

import java.util.ArrayList;

import DAO.Country;

/**
 * Created by Mien on 1/1/2018.
 */

public interface GetDataForCountrySpinnerAsyncResponseInterface {
    void setDataForCountrySpinner(ArrayList<Country> countryList, Boolean isCountrySelected, String countryName, String stateName, String cityName);
}
