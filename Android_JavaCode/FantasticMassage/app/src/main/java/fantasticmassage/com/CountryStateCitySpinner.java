package fantasticmassage.com;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.concurrent.ExecutionException;

import android.app.Activity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import DAO.City;
import DAO.Country;
import DAO.State;

public class CountryStateCitySpinner extends Activity implements GetDataForCountrySpinnerAsyncResponseInterface,
                                                                    GetDataForStateSpinnerAsyncResponseInterface,
																	GetDataForCitySpinnerAsyncResponseInterface{
	private static int COUNTRY_ID_USA = 230;
	private static int STATE_ID_USA = 0;
	private static int CITY_ID_USA = 0;
	private WeakReference<Activity> mParent;
	private CustomSpinner spnCountry, spnState, spnCity;
	protected ArrayList<Country> countries;
	protected ArrayAdapter<Country> spnCountryAdapter;
	protected boolean isCountryStandardalone;
	private ArrayList<State> states;
	private ArrayAdapter<State> spnStateAdapter;
	private ArrayList<City> cities;
	private ArrayAdapter<City> spnCityAdapter;
	private boolean userIsInteractingCountry;
	private boolean userIsInteractingState;
	@Override
	public void onUserInteraction() {
		super.onUserInteraction();
		userIsInteractingCountry = true;
		userIsInteractingState = true;
	}
	public CountryStateCitySpinner(){

	}
	public CountryStateCitySpinner(CustomSpinner spnCountry, CustomSpinner spnState, CustomSpinner spnCity, Activity parent){
		this.mParent = new WeakReference<Activity>(parent);
		this.spnCountry = spnCountry;
		this.spnState = spnState;
		this.spnCity = spnCity;
	}
	//Mien Note 06/10/2020: This method is to populate initial data for country, state, city spinner
	public void getInitialDataSpinners(){
		getDataForCountrySpinner(false,"", "", "");
	}
    //Mien Note 06/10/2020: This method is used to populate the country spinner with available data from the logged in customer when actor chooses to view/update the customer.
    //The idea is to highlight the country in the list of countries which are available
    public void setDataForSpinners(String countryName, String stateName, String cityName){
        getDataForCountrySpinner(true, countryName, stateName, cityName);
    }
	public void getDataForCountrySpinner(Boolean isCountrySelected, String countryName, String stateName, String cityName){
		GetDataForCountrySpinnerAsync getDataForCountrySpinnerAsync = new GetDataForCountrySpinnerAsync(
		        this,countries, isCountrySelected, countryName, stateName, cityName);
        getDataForCountrySpinnerAsync.delegate = this;
        try {
            countries = getDataForCountrySpinnerAsync.execute().get();
        } catch (InterruptedException e) {
            e.printStackTrace();
        } catch (ExecutionException e) {
            e.printStackTrace();
        }
	}
	protected void getDataForStateSpinner(Country country, Boolean isStateSelected, String stateName, String cityName){
		if (country!=null){
			int countryID = country.getCountryID();
            if (countryID>=0) {
                GetDataForStateSpinnerAsync getDataForStateSpinnerAsync = new GetDataForStateSpinnerAsync(
                		this, states, isStateSelected, stateName, cityName);
				getDataForStateSpinnerAsync.delegate = this;
                try {
                    states = getDataForStateSpinnerAsync.execute(countryID).get();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                } catch (ExecutionException e) {
                    e.printStackTrace();
                }
            } else Toast.makeText(mParent.get(), "Can not get CountryID", Toast.LENGTH_LONG).show();
		}
	}
	protected void getDataForCitySpinner(State state, Boolean isCitySelected, String cityName){
		int stateID = state.getStateID();
		if (stateID>=0) {
			GetDataForCitySpinnerAsync getDataForCitySpinnerAsync = new GetDataForCitySpinnerAsync(
					this, cities, isCitySelected, cityName);
			getDataForCitySpinnerAsync.delegate = this;
			try {
				cities = getDataForCitySpinnerAsync.execute(stateID).get();
			} catch (InterruptedException e) {
				e.printStackTrace();
			} catch (ExecutionException e) {
				e.printStackTrace();
			}
		} else Toast.makeText(mParent.get(), "Can not get CountryID", Toast.LENGTH_LONG).show();
	}
	//Interface methods
    @Override
    public void setDataForCountrySpinner(ArrayList<Country> countryList, Boolean isCountrySelected, String countryName, String stateName, String cityName) {
	    //To display the entire countries list
		countries = countryList;
		if (countries!=null) {
			spnCountryAdapter = new ArrayAdapter<Country>(mParent.get(), android.R.layout.simple_spinner_dropdown_item, countries);
			spnCountryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			spnCountry.setAdapter(spnCountryAdapter);
			//If there was NOT a country selected, make the spinner default to USA and get the list of States for USA
			if (!isCountrySelected) {
				spnCountry.setSelection(COUNTRY_ID_USA);
				Country country = (Country) spnCountry.getSelectedItem();
				getDataForStateSpinner(country, false, "", "");
			} else {//If there was a country selected, highlight it. This is to load the customer's country. Continue to get the list of States for the selected country
				Country tempCountry = new Country();
				int spnCountryPosition = -1;
				tempCountry = tempCountry.getCountryFromList(countries, countryName);
				spnCountryPosition = spnCountryAdapter.getPosition(tempCountry);
				if (spnCountryPosition > -1) {
					spnCountry.setSelection(spnCountryPosition);
				} else {
					spnCountry.setSelection(COUNTRY_ID_USA);
				}
				Country country = (Country) spnCountry.getSelectedItem();
				getDataForStateSpinner(country, true, stateName, cityName);

			}
		}
    }
	@Override
    public void setDataForStateSpinner(ArrayList<State> stateList, Boolean isStateSelected, String stateName, String cityName) {
		states = stateList;
		if (states!=null) {
			spnStateAdapter = new ArrayAdapter<State>(mParent.get(), android.R.layout.simple_spinner_dropdown_item, states);
			spnStateAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			spnState.setAdapter(spnStateAdapter);
			if (!isStateSelected) {
				spnState.setSelection(STATE_ID_USA);
				State state = (State) spnState.getSelectedItem();
				getDataForCitySpinner(state, false, "");
			} else {
				if (states != null) {
					State tempState = new State();
					int spnStatePosition = -1;
					tempState = tempState.getStateFromList(states, stateName);
					spnStatePosition = spnStateAdapter.getPosition(tempState);
					//Mien NOTE 08/02/2022: Somehow the spnState does not show up the selected state, always show the first state in the list. NEED TO INVESTIGATE
					if (spnStatePosition > -1) {
						spnState.setSelection(spnStatePosition);
						System.out.println("Inside setDataForStateSpinner, spnState.getSelectedItem(): " + spnState.getSelectedItem());
					} else {
						spnState.setSelection(STATE_ID_USA);
					}

					State state = (State) spnState.getSelectedItem();
					getDataForCitySpinner(state, true, cityName);
				}
			}
		}
    }
	@Override
	public void setDataForCitySpinner(ArrayList<City> cityList, Boolean isCitySelected, String cityName) {
		cities = cityList;
		if (cities!=null){
			spnCityAdapter = new ArrayAdapter<City>(mParent.get(), android.R.layout.simple_spinner_dropdown_item, cities);
			spnCityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			spnCity.setAdapter(spnCityAdapter);
			if (!isCitySelected) {
				spnCity.setSelection(CITY_ID_USA);
			} else{
				City tempCity = new City();
				int spnCityPosition = -1;
				tempCity = tempCity.getCityFromList(cities, cityName);
				spnCityPosition = spnCityAdapter.getPosition(tempCity);
				if (spnCityPosition > -1) {
					spnCity.setSelection(spnCityPosition);
				} else {
					spnCity.setSelection(CITY_ID_USA);
				}
			}
		}
	}
	public void setOnItemSelectedListener(AdapterView.OnItemSelectedListener onItemSelectedListener){
		spnCountry.setOnItemSelectedListener(country_listener);
		spnState.setOnItemSelectedListener(state_listener);
		spnCity.setOnItemSelectedListener(city_listener);
	}
	private AdapterView.OnItemSelectedListener country_listener;
	{		country_listener = new AdapterView.OnItemSelectedListener() {
			@Override
			public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
				if (userIsInteractingCountry==false){
					userIsInteractingCountry = true;
				}
				//If user interacts on the Spinner then change the GUI
				else {
					if (position > 0) {
						final Country country = (Country) spnCountry.getItemAtPosition(position);
						int countryID = -1;
						countryID = country.getCountryID();
						if (countryID > -1) {
							GetDataForStateSpinnerAsync getDataForStateSpinnerAsync = new GetDataForStateSpinnerAsync(new GetDataForStateSpinnerAsyncResponseInterface() {
								@Override
								public void setDataForStateSpinner(ArrayList output, Boolean isStateSelected, String stateName, String cityName) {
								}
							},
							parent.getContext(),
							states);
							try {
								states = getDataForStateSpinnerAsync.execute(countryID).get();
							} catch (InterruptedException e) {
								e.printStackTrace();
							} catch (ExecutionException e) {
								e.printStackTrace();
							}
						} else
							Toast.makeText(mParent.get(), "Can not get CountryID", Toast.LENGTH_LONG).show();
						spnStateAdapter = new ArrayAdapter<State>(mParent.get(), android.R.layout.simple_spinner_dropdown_item, states);
						spnStateAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
						spnState.setAdapter(spnStateAdapter);
					}
				}
				spnCityAdapter = new ArrayAdapter<City>(mParent.get(), android.R.layout.simple_spinner_dropdown_item, new ArrayList<City>());
				spnCityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
				spnCity.setAdapter(spnCityAdapter);
			}
			@Override
			public void onNothingSelected(AdapterView<?> parent) {
			}
		};
	}
	private AdapterView.OnItemSelectedListener state_listener = new AdapterView.OnItemSelectedListener() {
		@Override
		public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
			if(userIsInteractingState == false){
				userIsInteractingState = true;
			}
			else{
				if (position > 0 ) {
					final State state = (State) spnState.getItemAtPosition(position);
					int stateID = -1;
					stateID = state.getStateID();
					if (stateID > -1) {
						GetDataForCitySpinnerAsync getDataForCitySpinnerAsync = new GetDataForCitySpinnerAsync(
								new GetDataForCitySpinnerAsyncResponseInterface() {
										@Override
										public void setDataForCitySpinner(ArrayList output, Boolean isCitySelected, String cityName) {
										}
									},
								parent.getContext(),
								cities);
						try {
							cities = getDataForCitySpinnerAsync.execute(stateID).get();
						} catch (InterruptedException e) {
							e.printStackTrace();
						} catch (ExecutionException e) {
							e.printStackTrace();
						}
					} else
						Toast.makeText(mParent.get(), "Can not get CountryID", Toast.LENGTH_LONG).show();
					spnCityAdapter = new ArrayAdapter<City>(mParent.get(), android.R.layout.simple_spinner_dropdown_item, cities);
					spnCityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
					spnCity.setAdapter(spnCityAdapter);
				}
			}
		}

		@Override
		public void onNothingSelected(AdapterView<?> parent) {
		}
	};
	private AdapterView.OnItemSelectedListener city_listener = new AdapterView.OnItemSelectedListener() {
		@Override
		public void onItemSelected(AdapterView<?> parent, View view,
				int position, long id) {
			// TODO Auto-generated method stub
		}

		@Override
		public void onNothingSelected(AdapterView<?> parent) {
			// TODO Auto-generated method stub
		}
	};
}