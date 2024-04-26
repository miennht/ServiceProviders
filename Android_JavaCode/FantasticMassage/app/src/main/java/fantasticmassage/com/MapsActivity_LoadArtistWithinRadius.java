package fantasticmassage.com;

/**
 * Created by mien.nguyen on 6/8/2017.
 */

import android.content.DialogInterface;
import android.content.Intent;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Toast;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;

import androidx.fragment.app.FragmentActivity;
import DAO.Artist;

public class MapsActivity_LoadArtistWithinRadius extends FragmentActivity implements
        OnMapReadyCallback,
        ArtistAsyncResponseInterface,
        GoogleMap.OnCameraMoveStartedListener,
        GoogleMap.OnCameraMoveListener,
        GoogleMap.OnCameraMoveCanceledListener,
        GoogleMap.OnCameraIdleListener {
    private static final long ONE_MIN = 1000 * 60;
    private static final long TWO_MIN = ONE_MIN * 2;
    private static final long FIVE_MIN = ONE_MIN * 5;
    private static final long MEASURE_TIME = 1000 * 60;//60 seconds
    private static final long POLLING_FREQ = 1000 * 10;
    private static final float MIN_ACCURACY = 25.0f;
    private static final float MIN_LAST_READ_ACCURACY = 500.0f;
    private static final float MIN_DISTANCE = 10.0f;
    private static final String INIT_PROD_CAT = "";
    private static final BigDecimal INIT_PROD_START_PRICE = new BigDecimal(-1, MathContext.DECIMAL64);
    private static final BigDecimal INIT_PROD_END_PRICE = new BigDecimal(-1, MathContext.DECIMAL64);
    private static final BigDecimal INIT_DISTANCE_FROM_CURRENT = new BigDecimal(50, MathContext.DECIMAL64);
    private static final int DEFAULT_ZOOM = 10;
    // The Map Object
    private GoogleMap mMap;
    // Current best device location
    private Location mBestReading;
    // Current camera position on the map
    private CameraPosition mCameraPosition;
    // Reference to the LocationManager and LocationListener
    private LocationManager mLocationManager;
    private LocationListener mLocationListener;
    // NorthEast and SouthWest of the current view bound
    private LatLngBounds mBounds;
    private LatLng mNorthEast, mSouthWest;
    private Double mNELat, mNELng, mSWLat, mSWLng;
    private Timer t;
    private int mReason = GoogleMap.OnCameraMoveStartedListener.REASON_DEVELOPER_ANIMATION;
    private boolean gps_enabled = false;
    private boolean network_enabled = false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);
        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        // Acquire reference to the LocationManager
        if (null == (mLocationManager = (LocationManager) getSystemService(this.LOCATION_SERVICE)))
            finish();
        //Notify user if network and gps aren't available
        try {
            gps_enabled = mLocationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        } catch(Exception ex) {}

        try {
            network_enabled = mLocationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
        } catch(Exception ex) {}

        if(!gps_enabled && !network_enabled) {
            System.out.println("Inside onCreate, !gps_enabled && !network_enabled");
            // notify user
            AlertDialogFragment mAlertDialog = new AlertDialogFragment();
            String errorMsg = this.getApplicationContext().getResources().getString(R.string.gps_network_not_enabled);
            mAlertDialog.getConfirmDialog(MapsActivity_LoadArtistWithinRadius.this, "Display Therapists", errorMsg, "YES", "NO", false, new AlertInterface(){
                public void positiveMethod(DialogInterface dialog, int id){
                    //Return to the previous screen
                    //Toast.makeText(RegisterActivity.this, "Return to previous screen", Toast.LENGTH_LONG).show();
                    //finish();
                    Intent myIntent = new Intent( Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                    MapsActivity_LoadArtistWithinRadius.this.startActivity(myIntent);
                }
                public void negativeMethod(DialogInterface dialog, int id){
                    dialog.dismiss();
                }
            });
        }
        // Get best last location measurement
        mBestReading = bestLastKnownLocation(MIN_LAST_READ_ACCURACY, FIVE_MIN);
        System.out.println("Inside onCreate, mBestReading: " + mBestReading) ;
        // Display last reading information
        // moveCameraToLocation(mBestReading, mMap);

        mLocationListener = new LocationListener() {

            // Called back when location changes

            public void onLocationChanged(Location location) {

                System.out.println("Inside onLocationChanged");
                //ensureColor();

                // Determine whether new location is better than current best
                // estimate

                if (null == mBestReading                                        // The location has not been determined
                        || (null != mBestReading && location.getAccuracy() < mBestReading.getAccuracy())  // The location accuracy has been changed
                        || (null != mBestReading && location.getLatitude() != mBestReading.getLatitude()) // The location coordinates has been changed
                        || (null != mBestReading && location.getLongitude() != mBestReading.getLongitude())) {
                    System.out.println("Inside onLocationChanged, Inside if, mBestReading: " + mBestReading );
                    // Update best estimate
                    mBestReading = location;
                    // Move camera to the new location
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(
                            new LatLng(mBestReading.getLatitude(),
                                    mBestReading.getLongitude()), DEFAULT_ZOOM));
                    // Retrieve Therapists around current location
                    loadTherapistsFromCurrentLocation(mBestReading.getLatitude(), mBestReading.getLongitude());

                    /*// Stop listening to LocationListener once the current location is the most accurate
                    if (mBestReading.getAccuracy() < MIN_ACCURACY) {
                        mLocationManager.removeUpdates(mLocationListener);
                        System.out.println("Inside onLocationChanged, Inside if, mBestReading.getAccuracy() < MIN_ACCURACY, mLocationManager.removeUpdates(mLocationListener)");
                    }
                    */
                }
            }

            public void onStatusChanged(String provider, int status,
                                        Bundle extras) {
                // NA
            }

            public void onProviderEnabled(String provider) {
                // NA
            }

            public void onProviderDisabled(String provider) {
                // NA
            }
        };
        //Get the map ready
        mapFragment.getMapAsync(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        System.out.println("Inside onResume");
        // Register for network location updates
        if (null != mLocationManager
                .getProvider(LocationManager.NETWORK_PROVIDER)) {
            mLocationManager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,POLLING_FREQ,
                    MIN_DISTANCE, mLocationListener);

        }

        // Register for GPS location updates
        if (null != mLocationManager
                .getProvider(LocationManager.GPS_PROVIDER)) {
            mLocationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER, POLLING_FREQ,
                    MIN_DISTANCE, mLocationListener);
        }
    }

    // Unregister location listeners
    @Override
    protected void onPause() {
        super.onPause();
        mLocationManager.removeUpdates(mLocationListener);
    }
    // Get the last known location from all providers
    // return best reading that is as accurate as minAccuracy and
    // was taken no longer then minAge milliseconds ago. If none,
    // return null.
    private Location bestLastKnownLocation(float minAccuracy, long maxAge) {

        Location bestResult = null;
        float bestAccuracy = Float.MAX_VALUE;
        long bestAge = Long.MIN_VALUE;

        List<String> matchingProviders = mLocationManager.getAllProviders();
        System.out.println("Inside bestLastKnownLocation, mBestReading: " + mBestReading);
        System.out.println("Inside bestLastKnownLocation, matchingProviders: " + matchingProviders);
        for (String provider : matchingProviders) {
            System.out.println("Inside bestLastKnownLocation, provider: " + provider);
            Location location = mLocationManager.getLastKnownLocation(provider);
            System.out.println("Inside bestLastKnownLocation, location: " + location);
            if (location != null) {

                float accuracy = location.getAccuracy();
                long time = location.getTime();

                if (accuracy < bestAccuracy) {

                    bestResult = location;
                    bestAccuracy = accuracy;
                    bestAge = time;

                }
            }
        }

        System.out.println("Inside bestLastKnownLocation, bestResult1: " + bestResult);

        // Return best reading or null
        if (bestAccuracy > minAccuracy
                || (System.currentTimeMillis() - bestAge) > maxAge) {
            return null;
        } else {
            System.out.println("Inside bestLastKnownLocation, bestResult2: " + bestResult);
            return bestResult;
        }


    }
    /**
     * Manipulates the map once available.
     * This callback is triggered when the map is ready to be used.
     * This is where we can add markers or lines, add listeners or move the camera. In this case,
     * we just add a marker near Sydney, Australia.
     * If Google Play services is not installed on the device, the user will be prompted to install
     * it inside the SupportMapFragment. This method will only be triggered once the user has
     * installed Google Play services and returned to the app.
     */
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setMapToolbarEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(true);
        if (mBestReading!=null){
            loadTherapistsFromCurrentLocation(mBestReading.getLatitude(), mBestReading.getLongitude());
        }else{
            Toast.makeText(this,"The current location is undefined, please contact Administrator", Toast.LENGTH_LONG).show();
        }
        mMap.setOnCameraIdleListener(this);
        mMap.setOnCameraMoveStartedListener(this);
        mMap.setOnCameraMoveListener(this);
        mMap.setOnCameraMoveCanceledListener(this);
    }
    @Override
    public void onCameraMoveStarted(int reason) {

        if (reason == GoogleMap.OnCameraMoveStartedListener.REASON_GESTURE) {
            Toast.makeText(this, "The user gestured on the map.",
                    Toast.LENGTH_SHORT).show();
            mReason = GoogleMap.OnCameraMoveStartedListener.REASON_GESTURE;
            System.out.println("Inside onCameraMoveStarted, mMap.getCameraPosition().toString(): " + mMap.getCameraPosition().target);

        } else if (reason == GoogleMap.OnCameraMoveStartedListener
                .REASON_API_ANIMATION) {
            Toast.makeText(this, "The user tapped something on the map.",
                    Toast.LENGTH_SHORT).show();
            mReason = GoogleMap.OnCameraMoveStartedListener.REASON_API_ANIMATION;
        } else if (reason == GoogleMap.OnCameraMoveStartedListener
                .REASON_DEVELOPER_ANIMATION) {
            Toast.makeText(this, "The app moved the camera.",
                    Toast.LENGTH_SHORT).show();
            mReason = GoogleMap.OnCameraMoveStartedListener.REASON_DEVELOPER_ANIMATION;
        }
        mBounds = mMap.getProjection().getVisibleRegion().latLngBounds;
        mNorthEast = mBounds.northeast;
        mSouthWest = mBounds.southwest;
        mNELat = mNorthEast.latitude;
        mNELng = mNorthEast.longitude;
        mSWLat = mSouthWest.latitude;
        mSWLng = mSouthWest.longitude;
        System.out.println("Inside onCameraMoveStarted, mBounds: " + mBounds);

    }

    @Override
    public void onCameraMove() {
        Toast.makeText(this, "The camera is moving.",
                Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onCameraMoveCanceled() {
        Toast.makeText(this, "Camera movement canceled.",
                Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onCameraIdle() {
        Toast.makeText(this, "The camera has stopped moving.",
                Toast.LENGTH_SHORT).show();
        if (mReason== GoogleMap.OnCameraMoveStartedListener.REASON_GESTURE) {
            LatLngBounds bounds = mMap.getProjection().getVisibleRegion().latLngBounds;
            System.out.println("Inside onCameraIdle, bounds: " + bounds);
            if (mMap != null && bounds != null) {

                LatLng ne = bounds.northeast;
                LatLng sw = bounds.southwest;
                if (mNELat != ne.latitude && mNELng != ne.longitude && mSWLat != sw.latitude && mSWLng != sw.longitude) {
                    mNELat = ne.latitude;
                    mNELng = ne.longitude;
                    mSWLat = sw.latitude;
                    mSWLng = sw.longitude;

                    System.out.println("Inside onCameraIdle, starting download Therapists");
                    System.out.println("Inside onCameraIdle, mMap.getCameraPosition():" + mMap.getCameraPosition().toString());
                    mCameraPosition = mMap.getCameraPosition();
                    loadTherapistsFromCurrentLocation(mCameraPosition.target.latitude, mCameraPosition.target.longitude);
                } else {
                    mNELat = ne.latitude;
                    mNELng = ne.longitude;
                    mSWLat = sw.latitude;
                    mSWLng = sw.longitude;
                }
            }
        }
    }
    private void loadTherapistsFromCurrentLocation(Double lat, Double lng){
        System.out.println("Inside loadTherapistFromCurrentLocation, lat/long: " + lat + "/" + lng);
        ArrayList param = new ArrayList<>();
        param.add(Artist.ARR_PRODUCT_CAT,INIT_PROD_CAT);
        param.add(Artist.ARR_BEGIN_PRICE,INIT_PROD_START_PRICE);
        param.add(Artist.ARR_END_PRICE,INIT_PROD_END_PRICE);
        if (lat!=null && lng!=null) {
            param.add(Artist.ARR_CURRENT_LAT, lat);
            param.add(Artist.ARR_CURRENT_LNG, lng);
        } else {
            Toast.makeText(this, "The system couldn't locate the current location, please contact Administrator", Toast.LENGTH_LONG).show();
        }
        param.add(Artist.ARR_DISTANCE,INIT_DISTANCE_FROM_CURRENT);

        LoadArtistsAsync_WithinRadius loadArtistsAsync_withDistance = new LoadArtistsAsync_WithinRadius(this);
        // This to set delegate/listener back to this class
        loadArtistsAsync_withDistance.delegate = this;
        // Execute the async task. This will call back processLoadArtistsFinish()
        loadArtistsAsync_withDistance.execute(param);
    }
    @Override
    public void processLoadArtistsFinish(List<Artist> artistList) {
        // Create markers for each artists on the map
        addMarkersForArtistsOnMap(artistList, mMap);
        System.out.println("Inside processLoadArtistFinish, addMarkersForArtistsOnMap finished");
        // Set the map's camera position to the current location of the device.
        if (mCameraPosition!=null && mCameraPosition.target.latitude!= 0 && mCameraPosition.target.longitude!=0) {
            System.out.println("Inside processLoadArtistFinish, mCameraPosition is NOT null:" + mCameraPosition);
            mMap.moveCamera(CameraUpdateFactory.newCameraPosition(mCameraPosition));
        } else if (mBestReading != null) {
            System.out.println("Inside processLoadArtistFinish, mCameraPosition is null, mBestReading:" + mBestReading);
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(
                    new LatLng(mBestReading.getLatitude(),
                            mBestReading.getLongitude()), DEFAULT_ZOOM));
        } else {
            System.out.println ("The current location is not defined, please check if your GPS or Network or Passive provider service is on.");
            //mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(mDefaultLocation, DEFAULT_ZOOM));
            mMap.getUiSettings().setMyLocationButtonEnabled(false);
        }
    }
    private void addMarkersForArtistsOnMap(List<Artist> artistList, GoogleMap mMap){
        for (Artist rec : artistList) {
            System.out.println("Inside processLoadArtistsFinish, artist: " + rec);
            if (rec.getCustomer().getLat()!=null && rec.getCustomer().getLng()!=null) {
                System.out.println("Lat of " + rec.getArtistCk() + " : " + rec.getCustomer().getLat());
                System.out.println("Lng of " + rec.getArtistCk() + " : " + rec.getCustomer().getLng());
                String title = rec.getCustomer().getFirstName() + "/" + rec.getProduct().getProductCat().trim() + "/" + rec.getProduct().getProductPriceFinal();
                System.out.println("Title of " + rec.getArtistCk() + " : " + title);

                // Add a new marker for this artist
                mMap.addMarker(new MarkerOptions()

                        // Set the Marker's position
                        .position(new LatLng(rec.getCustomer().getLat(), rec.getCustomer().getLng()))

                        // Set the title of the Marker's information window
                        .title(title)

                        // Set the color for the Marker
                        .icon(BitmapDescriptorFactory.defaultMarker()));
                System.out.println("Inside main activity processGetLatLngFromPlaceFinish, mMap.addMarker successes");
            } else {
                System.out.println("Artist Lattitude or Longtitude is null, please contact Admin!");
                // Mien 05/19/2017: It needs to export the list of artists who have null Lat and Lng
            }

        }

    }

    @Override
    public void processSaveCustLatLngFinish(List<Artist> artistList){
    }
}

