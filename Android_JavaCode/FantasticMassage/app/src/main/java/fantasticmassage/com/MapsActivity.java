package fantasticmassage.com;

/** Created by Mien Nguyen 05/19/2017
 ** Modified by Mien Nguyen on 6/2/2023: Changed from storing/retrieving from a local drive to S3
 **/

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.location.LocationManager;
import android.location.LocationListener;
import android.provider.Settings;
import android.os.Bundle;

import android.view.Gravity;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.GoogleMap.OnCameraMoveStartedListener;
import com.google.android.gms.maps.GoogleMap.OnCameraMoveListener;
import com.google.android.gms.maps.GoogleMap.OnCameraIdleListener;
import com.google.android.gms.maps.GoogleMap.OnCameraMoveCanceledListener;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.viewpager.widget.ViewPager;

import DAO.FileItem;
import DAO.ProductItem;
import DAO.User;
import DAO.Artist;
import DAO.Customer;
import utility.Params;
import utility.SharedPreferencesExtension;

import static android.Manifest.permission.ACCESS_COARSE_LOCATION;
import static android.Manifest.permission.ACCESS_FINE_LOCATION;

public class MapsActivity extends AppCompatActivity implements
        OnMapReadyCallback,
        ArtistAsyncResponseInterface,
        SaveProductPhotoAsyncResponseInterface,
        OnCameraMoveStartedListener,
        OnCameraMoveListener,
        OnCameraMoveCanceledListener,
        OnCameraIdleListener,
        LoadCustomerAsyncResponseInterface,
        LoadCustPhotoProfileAsyncResponseInterface,
        GoogleMap.OnMarkerClickListener,
        GoogleMap.OnMapLoadedCallback, LoadProductsAsync_ByUserIdResponseInterface {

    private static String DEFAULT_MARKER = "";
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
    private static final BigDecimal INIT_PROD_END_PRICE = new BigDecimal(1000, MathContext.DECIMAL64);
    private static final BigDecimal INIT_DISTANCE_FROM_CURRENT = new BigDecimal(50, MathContext.DECIMAL64);

    private static final int DEFAULT_ZOOM = 10;
    private static final int REGISTER_ACCOUNT_REQUEST = 0;
    private static final int UPDATE_ACCOUNT_REQUEST = 1;
    private static final int UPDATE_SETTINGS_REQUEST = 2;
    //The number of OffScreenLimit for ViewPage
    private static final int OFF_SCREEN_LIMIT = 10;
    private static final int ACCESS_FINE_LOCATION_REQUEST_CODE = 1001;
    private static final int ACCESS_COARSE_LOCATION_REQUEST_CODE = 1002;
    private static final String ACCESS_LOCATION_PERMISSION_REQUIRED = "The map is unavailable, the system needs access permission to show services near you.";
    // The Map Object
    private GoogleMap mMap;
    private static String MAP_MARKER_ARTIST = "";
    // Current best device location
    private Location mLocation;
    // Current camera position on the map
    private CameraPosition mCameraPosition;
    // Current camera zoom level
    private float mZoom;
    // Reference to the LocationManager and LocationListener
    private LocationManager mLocationManager;
    private LocationListener mLocationListener;
    // NorthEast and SouthWest of the current view bound
    private LatLngBounds mBounds;
    private LatLng mNorthEast, mSouthWest;
    private Double mNELat, mNELng, mSWLat, mSWLng;
    private int mReason = OnCameraMoveStartedListener.REASON_DEVELOPER_ANIMATION;
    private boolean isGpsEnabled = false;
    private boolean isNetworkEnabled = false;
    // List of artists on the map
    private List<Artist> artistOnMap = new ArrayList<Artist>();
    // Profile Photo for the customer
    private ImageView activity_map_profile_imgPhoto;
    // The Map footer - the order placing screen
    private RelativeLayout activity_map_footer;
    //The product fragment that is being active
    private MapProductFragment activeFragment;
    //The page in the ViewPager that is being active
    private int currentPage = 0;
    // User and Customer parameters
    private String mUserId;
    private byte[] mProfilePhoto = new byte[0];
    private Customer mCustomer;
    private User mUser;
    private Artist mArtist;
    private Boolean isProfilePhoto;

    @Override
    protected void onSaveInstanceState(Bundle InstanceState) {
        super.onSaveInstanceState(InstanceState);
        InstanceState.clear();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        //Overlay mode of the action bar allows your activity to be fullscreen but still show an actionbar
        //supportRequestWindowFeature(Window.FEATURE_ACTION_BAR_OVERLAY); //This is for action bar
        //requestWindowFeature(WindowCompat.FEATURE_ACTION_BAR_OVERLAY);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        //Hide the map_footer fragment_menu_orders_second. The map footer will be displayed when user choose a Therapist to place an order
        activity_map_footer = (RelativeLayout) findViewById(R.id.activity_map_footer);
        activity_map_footer.setVisibility(View.GONE);
        //Obtain the username from the previous screen
        getUserProfileFromPreviousActivity();
        //Mien 08/21/2020: By default the isProfilePhoto = true to indicate that the loading photo is for the customer profile.
        //isProfilePhoto = false to indicate the loading photo is for the artist profile.
        isProfilePhoto = true;
        loadCustomerProfile();
        //createActionBar();
        createToolBar();
        // Acquire reference to the LocationManager
        mLocationManager = (LocationManager) getSystemService(this.LOCATION_SERVICE);
        notifyGPSOrNetworkNotAvailable();
        //requestAccessLocationPermission();
        mLocation = bestLastKnownLocation(MIN_LAST_READ_ACCURACY, FIVE_MIN);
        System.out.println("Inside onCreate, mLocation: " + mLocation);
        setLocationListener();
        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
    }
    @Override
    protected void onResume() {
        super.onResume();
        // Register for gps or network location updates
        registerLocationUpdates();
        //Obtain the best LastKnowmLocation
        //mBestReading = bestLastKnownLocation(MIN_LAST_READ_ACCURACY, FIVE_MIN);
    }
    // Unregister location listeners
    @Override
    protected void onPause() {
        super.onPause();
        mLocationManager.removeUpdates(mLocationListener);
    }
    //This is for both menu and toolbar
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.map_menu, menu);
        return true;
    }
    //This is for both menu and toolbar
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case R.id.map_mnuPayment:
                displayPayment();
                return true;
            case R.id.map_mnuSettings:
                displaySettings(mUser, mCustomer, mProfilePhoto);
                return true;
            case R.id.map_mnuOrders:
                displayOrdersList();
                return true;
            case R.id.map_mnuHelp:
                //showHelp();
                return true;
            case R.id.map_mnuExit:
                logOut();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    private void getUserProfileFromPreviousActivity() {
        Bundle bundle = getIntent().getExtras();
        String strData = bundle.getString(Params.EXTRA);
        if (strData.equals(Params.EXTRA_FROM_LOGIN)) {
            mUserId = bundle.getString(Params.EXTRA_EMAIL);
            mUser = (User) getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
        }
        if (strData.equals(Params.EXTRA_FROM_WELCOMEBACK)) {
            mUserId = bundle.getString(Params.EXTRA_EMAIL);
            mUser = (User) getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
        }

    }
    private void notifyGPSOrNetworkNotAvailable() {
        if (mLocationManager == null)
            finish();
        //Notify user if network and gps aren't available
        try {
            isGpsEnabled = mLocationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
            isNetworkEnabled = mLocationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
        } catch (Exception ex) {
        }
        if (!isGpsEnabled && !isNetworkEnabled) {
            System.out.println("Inside onCreate, !gps_enabled && !network_enabled");
            // notify user
            AlertDialogFragment mAlertDialog = new AlertDialogFragment();
            String errorMsg = this.getApplicationContext().getResources().getString(R.string.gps_network_not_enabled);
            mAlertDialog.getConfirmDialog(MapsActivity.this, "Display Therapists", errorMsg, "YES", "NO", false, new AlertInterface() {
                public void positiveMethod(DialogInterface dialog, int id) {
                    Intent myIntent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                    MapsActivity.this.startActivity(myIntent);
                }
                public void negativeMethod(DialogInterface dialog, int id) {
                    dialog.dismiss();
                }
            });
        }
    }
    private void registerLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(this, ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            // Register for network location updates
            if (null != mLocationManager.getProvider(LocationManager.NETWORK_PROVIDER)) {
                mLocationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, POLLING_FREQ, MIN_DISTANCE, mLocationListener);
            }
            // Register for GPS location updates
            if (null != mLocationManager.getProvider(LocationManager.GPS_PROVIDER)) {
                mLocationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, POLLING_FREQ, MIN_DISTANCE, mLocationListener);
            }
        }
    }
    /*
    private void requestAccessLocationPermission(){
        if (ActivityCompat.checkSelfPermission(this, ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED){
            if (ActivityCompat.shouldShowRequestPermissionRationale(this, ACCESS_COARSE_LOCATION)) {
            } else {
                ActivityCompat.requestPermissions(this, new String[]{ACCESS_COARSE_LOCATION}, ACCESS_COARSE_LOCATION_REQUEST_CODE);
            }
        }
    }
    */

    // Get the last known location from all providers
    // return best reading that is as accurate as minAccuracy and
    // was taken no longer then minAge milliseconds ago. If none, return null.
    private Location bestLastKnownLocation(float minAccuracy, long maxAge) {
        Location bestResult = null;
        float bestAccuracy = Float.MAX_VALUE;
        long bestAge = Long.MIN_VALUE;
        List<String> matchingProviders = mLocationManager.getAllProviders();
        //Get best last location measurement

        if (ActivityCompat.checkSelfPermission(this, ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION}, ACCESS_FINE_LOCATION_REQUEST_CODE);
        } else {
            System.out.println("Inside bestLastKnownLocation, permission is granted.");
            for (String provider : matchingProviders) {
                System.out.println("Inside bestLastKnownLocation, provider: " + provider);
                Location location = mLocationManager.getLastKnownLocation(provider);
                System.out.println("Inside bestLastKnownLocation, location: " + location);
                if (location != null) {
                    float accuracy = location.getAccuracy();
                    long time = location.getTime();

                    System.out.println("Inside bestLastKnownLocation, accuracy: " + accuracy);
                    System.out.println("Inside bestLastKnownLocation, time: " + time);
                    if (accuracy < bestAccuracy) {
                        bestResult = location;
                        bestAccuracy = accuracy;
                        bestAge = time;
                    }
                }
            }
        }

        System.out.println("Inside bestLastKnownLocation, bestResult: " + bestResult);
        // Return best reading or null
        if (bestAccuracy > minAccuracy || (System.currentTimeMillis() - bestAge) > maxAge) {
            return null;
        } else {
            return bestResult;
        }
    }
    @Override
    public void onRequestPermissionsResult(final int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case ACCESS_COARSE_LOCATION_REQUEST_CODE:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    mLocation = bestLastKnownLocation(MIN_LAST_READ_ACCURACY, FIVE_MIN);
                    System.out.println("Inside onRequestPermissionsResult, mLocation: " + mLocation);
                } else {
                    Toast.makeText(this, ACCESS_LOCATION_PERMISSION_REQUIRED, Toast.LENGTH_LONG).show();
                    mLocation = null;
                    break;
                }
                return;
        }
    }
    private void setLocationListener(){
        mLocationListener = new LocationListener() {
            // Called back when location changes
            public void onLocationChanged(Location location) {
                //ensureColor();
                // Determine whether new location is better than current best estimate
                if (null == mLocation                                                               // The location has not been determined
                        || (null != mLocation && location.getAccuracy() < mLocation.getAccuracy())  // The location accuracy has been changed
                        || (null != mLocation && location.getLatitude() != mLocation.getLatitude()) // The location coordinates has been changed
                        || (null != mLocation && location.getLongitude() != mLocation.getLongitude())) {
                    System.out.println("Inside onLocationChanged, Inside if, mBestReading: " + mLocation);
                    // Update best estimate
                    mLocation = location;
                }
            }
            public void onStatusChanged(String provider, int status, Bundle extras) {
            }
            public void onProviderEnabled(String provider) {
            }
            public void onProviderDisabled(String provider) {
            }
        };
    }
    //Mien Note 08/10/2022: Moved LoadCustomerAsync_ByUserId out of createToolBar() method
    private void loadCustomerProfile(){
        LoadCustomerAsync_ByUserId loadCustomerAsyncByUserId = new LoadCustomerAsync_ByUserId(this);
        loadCustomerAsyncByUserId.delegate = this;
        loadCustomerAsyncByUserId.execute(mUserId);
    }
    //Mien Note 06/30/2020: If the Customer does NOT have a photo, the MapActivity crashed when user clicks the photo. FIXED
    //Mien Note 07/04/2020: If the Customer does NOT have a photo, system redirects him to the RegisterCustomerActivity. There is an error here.
    //After coming back from the RegisterCustomerActivity, if user chooses to go to Settings where it requires the mCustomer profile, system crashed.
    //NEED TO FIX - FIXED
    private void createToolBar() {
        Toolbar myToolbar = (Toolbar) findViewById(R.id.activity_map_toolbar);
        setSupportActionBar(myToolbar);
        Drawable drawable = ContextCompat.getDrawable(getApplicationContext(),R.drawable.fms_icon_toolbar_black);
        myToolbar.setOverflowIcon(drawable);
        activity_map_profile_imgPhoto = (ImageView) myToolbar.findViewById(R.id.activity_map_profile_imgPhoto);
        activity_map_profile_imgPhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editAccountInfo(mUser, mCustomer, mProfilePhoto);
            }
        });
    }
    //Callback method for LoadCustomerAsync
    @Override
    public void processLoadCustomerFinish(final Customer output) {
        //Save the output to global variable
        if (output!=null && output.getCustomerCk()!=0){
            mCustomer = output;
            displayCustomerInfo(mCustomer);
        }else {
            mCustomer = null;
        }
    }
    private void displayCustomerInfo(Customer customer){
        int fileCk = customer.getPhotoId();
        LoadCustPhotoProfileAsync loadCustPhotoProfileAsync = new LoadCustPhotoProfileAsync(this);
        loadCustPhotoProfileAsync.delegate = this;
        loadCustPhotoProfileAsync.execute(fileCk);
    }
    @Override
    public void processLoadCustPhotoProfileFinish(FileItem fileItem){
        if (fileItem == null)
                return;
        else {
            if (isProfilePhoto) {
                //mProfilePhoto = AndroidFileUtils.getByteArray(fileItem, this);
                ArrayList<String> params = new ArrayList();
                params.add(0, String.valueOf(fileItem.getFileCk()));
                params.add(1, fileItem.getFileExtension());
                params.add(2, Params.IMAGE_DIR);
                params.add(3,Params.AWS_S3_BUCKET);
                AWS_LoadFileFromS3BucketAsync aws_loadFileFromS3BucketAsync = new AWS_LoadFileFromS3BucketAsync(this);
                //LoadPhotoFileFromServerAsync loadPhotoFileFromServerAsync = new LoadPhotoFileFromServerAsync(this);
                try {
                    mProfilePhoto = aws_loadFileFromS3BucketAsync.execute(params).get();
                    //mProfilePhoto = loadPhotoFileFromServerAsync.execute(params).get();
                } catch (ExecutionException e) {
                    e.printStackTrace();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                if (mProfilePhoto != null) {
                    Bitmap bitmap = BitmapFactory.decodeByteArray(mProfilePhoto, 0, mProfilePhoto.length);
                    activity_map_profile_imgPhoto.setImageBitmap(bitmap);
                }
            } else {//The FileItem is NOT the customer profile photo

            }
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
        //Get the map ready
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setMapToolbarEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(true);
        // Initialize mCameraPosition, mZoom
        mCameraPosition = mMap.getCameraPosition();
        mZoom = DEFAULT_ZOOM;
        // Move camera to the current location
        if (mLocation != null) {
            System.out.println("Inside onMapReady, mBestReading:" + mLocation);
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(mLocation.getLatitude(), mLocation.getLongitude()), mZoom));
        }
        //Call back onMapLoaded() to fix rge issue of mBound =(0,0)(0,0) at the beginning.
        mMap.setOnMapLoadedCallback(this);
        mMap.setOnCameraIdleListener(this);
        mMap.setOnCameraMoveStartedListener(this);
        mMap.setOnCameraMoveListener(this);
        mMap.setOnCameraMoveCanceledListener(this);
    }
    @Override
    public void onMapLoaded() {
        //NOTE MIEN 11/07/2019: When the map getReady the first time, mBounds is always 0.0,0.0, loadArtistsWithinBounds return null, need to check
        //FIXED by move it to onMapLoaded()
        //Get the current screen's bounds
        mBounds = mMap.getProjection().getVisibleRegion().latLngBounds;
        System.out.println("Inside onMapLoaded, mBounds: " + mBounds);
        // Display Therapists within bounds
        if(mBounds!=null){
            loadArtistsWithinBounds(mBounds.northeast.latitude, mBounds.northeast.longitude, mBounds.southwest.latitude, mBounds.southwest.longitude);
        }else{
            Toast.makeText(this,"The current boundary is undefined, please contact Administrator", Toast.LENGTH_LONG).show();
        }
    }
    @Override
    public void onCameraMoveStarted(int reason) {
        if (reason == OnCameraMoveStartedListener.REASON_GESTURE) {
            mReason = OnCameraMoveStartedListener.REASON_GESTURE;

        } else if (reason == OnCameraMoveStartedListener
                .REASON_API_ANIMATION) {
            mReason = OnCameraMoveStartedListener.REASON_API_ANIMATION;
        } else if (reason == OnCameraMoveStartedListener
                .REASON_DEVELOPER_ANIMATION) {
            mReason = OnCameraMoveStartedListener.REASON_DEVELOPER_ANIMATION;
        }
        mBounds     = mMap.getProjection().getVisibleRegion().latLngBounds;
        mNorthEast  = mBounds.northeast;
        mSouthWest  = mBounds.southwest;
        mNELat      = mNorthEast.latitude;
        mNELng      = mNorthEast.longitude;
        mSWLat      = mSouthWest.latitude;
        mSWLng      = mSouthWest.longitude;
        mCameraPosition = mMap.getCameraPosition();
        mZoom       = mCameraPosition.zoom;
    }
    @Override
    public void onCameraMove() {
    }
    @Override
    public void onCameraMoveCanceled() {
    }
    @Override
    //Fires after the last frame rendered before the map enters an "idle" state
    public void onCameraIdle() {
        // If user moved the map OR zoomed the map
        if (mReason==OnCameraMoveStartedListener.REASON_GESTURE ||mReason==OnCameraMoveStartedListener.REASON_API_ANIMATION) {
            LatLngBounds bounds = mMap.getProjection().getVisibleRegion().latLngBounds;
            if (mMap != null && bounds != null) {
                LatLng ne = bounds.northeast;
                LatLng sw = bounds.southwest;
                if (mNELat != ne.latitude && mNELng != ne.longitude && mSWLat != sw.latitude && mSWLng != sw.longitude) {
                    mNELat = ne.latitude;
                    mNELng = ne.longitude;
                    mSWLat = sw.latitude;
                    mSWLng = sw.longitude;
                    System.out.println("Inside onCameraIdle, starting download Therapists, NE lat/long: " + mNELat + "/" + mNELng + ", SW lat/lng: " + mSWLat + "/" + mSWLng);
                    // Load Therapists within bounds
                    loadArtistsWithinBounds(mNELat, mNELng, mSWLat, mSWLng);
                    // Store the current camera position to the global variable
                    mCameraPosition = mMap.getCameraPosition();
                }
                if (mZoom!=mCameraPosition.zoom) {
                    // Store the current camera zoom level to the global variable
                    mZoom = mCameraPosition.zoom;
                }
            }
        }
    }
    private void loadArtistsWithinBounds(Double neLat, Double neLng, Double swLat, Double swLng){
        System.out.println("Inside loadTherapistsWithinBounds, NE lat/long: " + neLat + "/" + neLng + ", SW lat/lng: " + swLat + "/" + swLng);
        ArrayList param = new ArrayList<>();
        param.add(Artist.ART_WITHIN_BOUNDS_PRODUCT_CAT,INIT_PROD_CAT);
        param.add(Artist.ART_WITHIN_BOUNDS_BEGIN_PRICE,INIT_PROD_START_PRICE);
        param.add(Artist.ART_WITHIN_BOUNDS_END_PRICE,INIT_PROD_END_PRICE);
        if (neLat!=null && neLng!=null && swLat!=null && swLng!=null) {
            param.add(Artist.ART_WITHIN_BOUNDS_NE_LAT, neLat);
            param.add(Artist.ART_WITHIN_BOUNDS_NE_LNG, neLng);
            param.add(Artist.ART_WITHIN_BOUNDS_SW_LAT, swLat);
            param.add(Artist.ART_WITHIN_BOUNDS_SW_LNG, swLng);
        } else {
            Toast.makeText(this, "The system couldn't locate the current bounds, please contact Administrator", Toast.LENGTH_LONG).show();
        }
        LoadArtistsAsync_WithinBounds loadArtistsAsync_withinBounds = new LoadArtistsAsync_WithinBounds(this);
        loadArtistsAsync_withinBounds.delegate = this;
        loadArtistsAsync_withinBounds.execute(param);
    }
    @Override
    public void processLoadArtistsFinish(List<Artist> artistList) {
        // Create markers for each artists on the map
        addMarkersForArtistsOnMap(artistList, mMap);
        // Set the map's camera position to the current location of the device.
        if (mCameraPosition!=null && mCameraPosition.target.latitude!= 0 && mCameraPosition.target.longitude!=0) {
            System.out.println("Inside processLoadArtistFinish, mCameraPosition is NOT null:" + mCameraPosition);
            mMap.moveCamera(CameraUpdateFactory.newCameraPosition(mCameraPosition));
        } else if (mLocation != null) {
            System.out.println("Inside processLoadArtistFinish, mCameraPosition is null, mBestReading:" + mLocation);
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(mLocation.getLatitude(), mLocation.getLongitude()), mZoom));
        } else {
            System.out.println ("The current location is not defined, please check if your GPS or Network or Passive provider service is on.");
            //mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(mDefaultLocation, DEFAULT_ZOOM));
            mMap.getUiSettings().setMyLocationButtonEnabled(false);
        }
    }
    private void addMarkersForArtistsOnMap(List<Artist> artistList, GoogleMap googleMap){
        Marker marker = null;
        for (Artist artist : artistList) {
            if (artist.getCustomer().getLat()!=null && artist.getCustomer().getLng()!=null) {
                String title = artist.getCustomer().getFirstName() + "/" + artist.getProduct().getProductCat().trim() + "/" + artist.getProduct().getProductPriceFinal();
                //If there are some artists on Map and if the artists downloaded from server are different from the artists on the map
                //Add a new marker for each downloaded artist and collect him to the list of artists on map
                MAP_MARKER_ARTIST = getString(R.string.fms_map_marker);
                if (artistOnMap.size() != 0) {
                    boolean skip = false;
                    for (int i = 0; i<artistOnMap.size(); i++) {
                        if (artist.getArtistCk() == artistOnMap.get(i).getArtistCk()) {
                            skip = true;
                            break;
                        }
                    }
                    if(!skip){
                        marker = googleMap.addMarker(new MarkerOptions()
                                .position(new LatLng(artist.getCustomer().getLat(), artist.getCustomer().getLng()))
                                .title(title)
                                .icon(BitmapDescriptorFactory.fromResource(R.drawable.fms_icon_marker2)));
                        googleMap.setOnMarkerClickListener(this);
                        artistOnMap.add(artist);
                        marker.setTag(artist);
                        break;
                    }
                }
                // Else, there is no artist on the map yet, simply add a new marker for each downloaded artist and put him to the list of artists on map
                else {
                    // Add a new marker for this artist
                    marker = googleMap.addMarker(new MarkerOptions()
                            // Set the Marker's position
                            .position(new LatLng(artist.getCustomer().getLat(), artist.getCustomer().getLng()))
                            // Set the title of the Marker's information window
                            .title(title)
                            // Set the color for the Marker
                            .icon(BitmapDescriptorFactory.fromResource(R.drawable.fms_icon_marker2)));

                    googleMap.setOnMarkerClickListener(this);
                    System.out.println("Inside main activity processGetLatLngFromPlaceFinish, no artist on map yet, googleMap.addMarker for " + artist.getArtistCk() + " successes");
                    artistOnMap.add(artist);
                    //Attach the artist record to the marker
                    marker.setTag(artist);
                }
            } else {
                System.out.println("Artist Lattitude or Longtitude is null, please contact Admin!");
                // Mien 05/19/2017: It needs to export the list of artists who have null Lat and Lng
            }
        }
    }
    @Override
    public void processSaveCustLatLngFinish(List<Artist> artistList){
    }
    @Override
    public boolean onMarkerClick(Marker marker) {
        //Mien 08/21/2020: isProfilePhoto = false indicates that the user is clicking on the Artist photo
        isProfilePhoto = false;
        Artist artist = (Artist) marker.getTag();
        //Clear the SharedPreference which holds the currentselectedProductList
        SharedPreferencesExtension.removeFavoriteProductsList(MapsActivity.this);
        displayPlaceOrderScreen(artist);
        return true;
    }
    /************Order activities*************************************************/
    private void displayPlaceOrderScreen(Artist artist){
        boolean isBottom = true;
        activity_map_footer.setBackgroundResource(R.color.FMSWhite);
        if (isBottom) {
            utility.Anim.SlideToAbove(activity_map_footer);
            isBottom = false;
        } else {
            utility.Anim.SlideToDown(activity_map_footer);
            isBottom = true;
        }
        populatePlaceOrderScreen(artist);
    }
    private void populatePlaceOrderScreen(Artist artist){
        //Save artist to the global variable to process order later on
        mArtist = artist;
        populateOrderArtist(mArtist.getCustomer());
        //ARTS_CK is the primary key on ARTS table, each artist icon (ARTS_CK) on the map associating with a USUS_ID and a PDPD_CK.
        //It means many artist icons can have the same USUS_ID (for many PDPD_CKs)
        //We need to show all PDPD_CKs for the USUS_ID when user selects an artist icons
        //Note 10/02/2017: The displayProductsListForTherapist(userId) is used in both RegisterProductManagerActivity and here
        //It needs to be generalized
        displayProductsListForArtist(mArtist.getCustomer().getUserId());
    }
    private void populateOrderArtist(Customer customer){
        int artistPhotoId = customer.getPhotoId();
        String customerFullName = customer.getFirstName()+" "+customer.getLastName();
        TextView activity_map_footer_txtArtistName = (TextView) activity_map_footer.findViewById(R.id.activity_map_footer_txtArtistName);
        activity_map_footer_txtArtistName.setText(customerFullName);

        LoadCustPhotoProfileAsync loadCustPhotoProfileAsync = new LoadCustPhotoProfileAsync(this);
        loadCustPhotoProfileAsync.delegate = this;
        loadCustPhotoProfileAsync.execute(artistPhotoId);
    }
    @Override
    public void processLoadArtistPhotoProfileFinish(FileItem fileItem){
        //Convert profilePhoto to byte[] and show it to the screen
        Bitmap bitmap;
        byte[] mArtistPhoto = null;
        if(fileItem!=null){
            ArrayList<String> params = new ArrayList();
            params.add(0, String.valueOf(fileItem.getFileCk()));
            params.add(1, fileItem.getFileExtension());
            params.add(2, Params.IMAGE_DIR);
            params.add(3,Params.AWS_S3_BUCKET);
            AWS_LoadFileFromS3BucketAsync aws_loadFileFromS3BucketAsync = new AWS_LoadFileFromS3BucketAsync(this);
            //LoadPhotoFileFromServerAsync loadPhotoFileFromServerAsync = new LoadPhotoFileFromServerAsync(this);
            try {
                mArtistPhoto = aws_loadFileFromS3BucketAsync.execute(params).get();
                //mArtistPhoto = loadPhotoFileFromServerAsync.execute(params).get();
            } catch (ExecutionException e) {
                e.printStackTrace();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        if (mArtistPhoto!=null) {
            bitmap = BitmapFactory.decodeByteArray(mArtistPhoto, 0, mArtistPhoto.length);
            ImageView activity_map_footer_imgArtistPhoto = (ImageView) activity_map_footer.findViewById(R.id.activity_map_footer_imgArtistPhoto);
            activity_map_footer_imgArtistPhoto.setImageBitmap(bitmap);
        }
    }
    private void displayProductsListForArtist(String artistId){
        LoadProductsAsync_ByUserId loadProductsAsyncByUserId = new LoadProductsAsync_ByUserId(this);
        loadProductsAsyncByUserId.delegate = this;
        loadProductsAsyncByUserId.execute(artistId);
    }

    @Override
    public void processLoadProductsFinish(List<ProductItem> productList){
        // Input: List of products, without product photo
        // Output: List of products with product photo from storage
        // Process: We need to manipulate this product list to update product photo field for each product
        // Load photo from storage and populate to each product item in the list
        LoadProductListPhotoProfileAsync loadProductListPhotoProfile = new LoadProductListPhotoProfileAsync(this);
        loadProductListPhotoProfile.delegate=this;
        loadProductListPhotoProfile.execute(productList);
    }
    @Override
    public ArrayList<ProductItem> processLoadProductListPhotoProfileFinish(List<ProductItem> productList){
        //Input: List of products with photo files
        //Process: Display the products list of the selected artist to the ViewPager, allow actor to:
        // + Swipe
        // + Select a product
        // + Place an order
        //Output: List of products with photo byte array
        //1. Obtain the ByteArray for each photo (if any) in the products list
        productList = getProductListPhotoByteArray(productList);
        //2. After obtaining the list of product for the selected Therapist on map, display them on the screen using ViewPager and PagerAdapter
        Button activity_map_footer_btnPlaceOrder;
        ImageButton activity_map_footer_btnExit;
        activity_map_footer_btnPlaceOrder = (Button) activity_map_footer.findViewById(R.id.activity_map_footer_btnPlaceOrder);
        activity_map_footer_btnPlaceOrder.setPadding(0, 10, 0, 0);
        activity_map_footer_btnExit = (ImageButton) activity_map_footer.findViewById(R.id.activity_map_footer_btnExit);
        final MapProductsPagerAdapter mapProductsPagerAdapter = new MapProductsPagerAdapter(getSupportFragmentManager(), this, productList);
        final ViewPager viewPager = (ViewPager) activity_map_footer.findViewById(R.id.activity_map_footer_productPager);
        viewPager.setOffscreenPageLimit(OFF_SCREEN_LIMIT);
        viewPager.setAdapter(mapProductsPagerAdapter);
        //Initialize the current page
        currentPage = viewPager.getCurrentItem();
         //Returns current Fragment item displayed within the pager
        activeFragment = (MapProductFragment) mapProductsPagerAdapter.getRegisteredFragment(currentPage);
        // Attach the page change listener inside the activity
        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageSelected(int position) {
                currentPage = position;
                //Returns current Fragment item displayed within the pager
                activeFragment = (MapProductFragment) mapProductsPagerAdapter.getRegisteredFragment(currentPage);
                mapProductsPagerAdapter.notifyDataSetChanged();
            }

            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }
            // Called when the scroll state changes:SCROLL_STATE_IDLE, SCROLL _STATE_DRAGGING, SCROLL_STATE_SETTLING
            @Override
            public void onPageScrollStateChanged(int state) {
            }
        });
        /**********************PLACE AN ORDER**************************************/
        //If user chooses to order the product, invoke the placeOrder() method with selected products
        activity_map_footer_btnPlaceOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                displayOrderPayment(mCustomer, mArtist);
                //placeOrder(mCustomer, mArtist);
                //Clear the SharedPreference
                SharedPreferencesExtension.removeFavoriteProductsList(MapsActivity.this);
                utility.Anim.SlideToDown(activity_map_footer);
            }
        });
        activity_map_footer_btnExit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //Clear the SharedPreference
                SharedPreferencesExtension.removeFavoriteProductsList(MapsActivity.this);
                utility.Anim.SlideToDown(activity_map_footer);
            }
        });
        return (ArrayList<ProductItem>) productList;
    }
    @Override
    public void processSavePhotoFinish(ArrayList<ProductItem> output){

    }
    private void displayOrderPayment(Customer customer, Artist artist){
        String selectedList = SharedPreferencesExtension.getFavoriteProductsList_Json(MapsActivity.this);
        Intent addAddPayment = new Intent(MapsActivity.this, OrderPaymentActivity.class);
        if(mUser!=null){
            addAddPayment.putExtra(Params.EXTRA_USERPROFILE, (Serializable) mUser);
        }
        if(mCustomer!=null){
            addAddPayment.putExtra(Params.EXTRA_CUSTOMERPROFILE, (Serializable) mCustomer);
        }
        if(mArtist!=null){
            addAddPayment.putExtra(Params.EXTRA_ARTIST_PROFILE, (Serializable) mArtist);
        }
        if(selectedList!=null){
            addAddPayment.putExtra(Params.EXTRA_SELECTED_PRODUCT_ITEMS, selectedList);
        }
        //This key to identify the Extra is from the MapActivity
        addAddPayment.putExtra(Params.EXTRA,Params.EXTRA_FROM_MAP);
        //Clear the SharedPreference
        SharedPreferencesExtension.removeFavoriteProductsList(MapsActivity.this);
        startActivity(addAddPayment);
    }
    /********************MENU BAR ACTIVITIES**************************/
    private void displayPayment(){
        //Invoke Braintree payment method
        Intent addMenuPayment = new Intent(MapsActivity.this, MenuPaymentActivity.class);
        if (mUser!=null){
            addMenuPayment.putExtra(Params.EXTRA_USERPROFILE, (Serializable) mUser);
        }
        if(mCustomer!=null){
            addMenuPayment.putExtra(Params.EXTRA_CUSTOMERPROFILE, (Serializable) mCustomer);
        }
        //This key to identify the Extra is from the MapActivity
        addMenuPayment.putExtra(Params.EXTRA,Params.EXTRA_FROM_MAP);
        startActivity(addMenuPayment);
    }
    //10/06/2019 - Mien - NOTE: If the profile photo is big, the system scratches, need to fix
    //08/03/2022 - Mien - NOTE: Still an issue, Need to fix
    //08/06/2022 - Mien - NOTE: If the photo is big, instead of binding the byte[] profilePhoto to the intent, binding the image path. FIXED.
    private void editAccountInfo(User user, Customer customer, byte[] profilePhoto){
        if (user!=null && customer!=null) {//If user has both user account and customer account, display EditAccountActivity
            Intent editAccountIntent = new Intent(MapsActivity.this, EditAccountActivity.class);
            editAccountIntent.putExtra(Params.EXTRA_CUSTOMERPROFILE, (Serializable) customer);
            editAccountIntent.putExtra(Params.EXTRA_USERPROFILE, (Serializable) user);
            if (profilePhoto != null) {
            //if(!profilePhoto.equals(null)){
                if (profilePhoto.length < Params.PARAM_FMS_IMAGE_LIMIT_SIZE) {
                    editAccountIntent.putExtra(Params.EXTRA_CUSTOMERPHOTO, profilePhoto);
                } else {
                    System.out.println("Inside editAccountInfo, profilePhoto is more than 1B");
                    profilePhoto = null;
                }
            }
            editAccountIntent.putExtra(Params.EXTRA,Params.EXTRA_FROM_MAP);
            startActivityForResult(editAccountIntent, UPDATE_ACCOUNT_REQUEST);
        }
        else {//If user only has a User account, No customer account, display RegisterCustomerActivity
            Intent registerCustomerIntent = new Intent(MapsActivity.this, RegisterCustomerActivity_Customer.class);
            registerCustomerIntent.putExtra(Params.EXTRA_USERPROFILE, (Serializable) user);
            registerCustomerIntent.putExtra(Params.EXTRA,Params.EXTRA_FROM_MAP);
            startActivityForResult(registerCustomerIntent, REGISTER_ACCOUNT_REQUEST);
        }
    }
    private void displaySettings(User user, Customer customer, byte[] profilePhoto){
        if (user!=null && customer!=null) {
            Intent settingsIntent = new Intent(MapsActivity.this, MenuSettingsActivity.class);
            settingsIntent.putExtra(Params.EXTRA_CUSTOMERPROFILE, (Serializable) customer);
            settingsIntent.putExtra(Params.EXTRA_USERPROFILE, (Serializable) user);
            if (profilePhoto != null) {
                if (profilePhoto.length < Params.PARAM_FMS_IMAGE_LIMIT_SIZE) {
                    settingsIntent.putExtra(Params.EXTRA_CUSTOMERPHOTO, profilePhoto);
                } else {
                    System.out.println("Inside editAccountInfo, profilePhoto is more than 1B");
                    profilePhoto = null;
                }
            }
            settingsIntent.putExtra(Params.EXTRA, Params.EXTRA_FROM_MAP);
            startActivityForResult(settingsIntent, UPDATE_SETTINGS_REQUEST);
        }
        else {
            Intent registerCustomerIntent = new Intent(MapsActivity.this, RegisterCustomerActivity_Customer.class);
            registerCustomerIntent.putExtra(Params.EXTRA_USERPROFILE, (Serializable) user);
            registerCustomerIntent.putExtra(Params.EXTRA,Params.EXTRA_FROM_MAP);
            startActivityForResult(registerCustomerIntent, REGISTER_ACCOUNT_REQUEST);
        }
    }
    //Mien Note 08/10/2022: If mProfilePhoto is sent null from other activities (due to the photo size is too big), load the photo directly from server
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data){
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REGISTER_ACCOUNT_REQUEST && resultCode == RESULT_OK && data != null) {
            mCustomer = (Customer) data.getSerializableExtra(Params.EXTRA_CUSTOMERPROFILE);
            mUser = (User) data.getSerializableExtra(Params.EXTRA_USERPROFILE);
            mProfilePhoto = (byte[]) data.getByteArrayExtra(Params.EXTRA_CUSTOMERPHOTO);
            if (mProfilePhoto!=null) {
                activity_map_profile_imgPhoto.setImageBitmap(BitmapFactory.decodeByteArray(mProfilePhoto, 0, mProfilePhoto.length));
            } else{
                System.out.println("Inside MapsActivity, onActivityResult, mProfilePhoto == null, loading photo directly from server");
                int fileCk = mCustomer.getPhotoId();
                LoadCustPhotoProfileAsync loadCustPhotoProfileAsync = new LoadCustPhotoProfileAsync(this);
                loadCustPhotoProfileAsync.delegate = this;
                loadCustPhotoProfileAsync.execute(fileCk);
            }
        }
        if (requestCode == UPDATE_ACCOUNT_REQUEST && resultCode == RESULT_OK && data != null) {
            mCustomer = (Customer) data.getSerializableExtra(Params.EXTRA_CUSTOMERPROFILE);
            mUser = (User) data.getSerializableExtra(Params.EXTRA_USERPROFILE);
            mProfilePhoto = (byte[]) data.getByteArrayExtra(Params.EXTRA_CUSTOMERPHOTO);
            if (mProfilePhoto!=null) {
                activity_map_profile_imgPhoto.setImageBitmap(BitmapFactory.decodeByteArray(mProfilePhoto, 0, mProfilePhoto.length));
            } else{
                System.out.println("Inside MapsActivity, onActivityResult, mProfilePhoto == null, loading photo directly from server");
                int fileCk = mCustomer.getPhotoId();
                LoadCustPhotoProfileAsync loadCustPhotoProfileAsync = new LoadCustPhotoProfileAsync(this);
                loadCustPhotoProfileAsync.delegate = this;
                loadCustPhotoProfileAsync.execute(fileCk);
            }
        }
        if (requestCode == UPDATE_SETTINGS_REQUEST && resultCode == RESULT_OK && data != null) {
            mCustomer = (Customer) data.getSerializableExtra(Params.EXTRA_CUSTOMERPROFILE);
            mUser = (User) data.getSerializableExtra(Params.EXTRA_USERPROFILE);
            mProfilePhoto = (byte[]) data.getByteArrayExtra(Params.EXTRA_CUSTOMERPHOTO);
            if (mProfilePhoto!=null) {
                activity_map_profile_imgPhoto.setImageBitmap(BitmapFactory.decodeByteArray(mProfilePhoto, 0, mProfilePhoto.length));
            } else{
                System.out.println("Inside MapsActivity, onActivityResult, mProfilePhoto == null, loading photo directly from server");
                int fileCk = mCustomer.getPhotoId();
                LoadCustPhotoProfileAsync loadCustPhotoProfileAsync = new LoadCustPhotoProfileAsync(this);
                loadCustPhotoProfileAsync.delegate = this;
                loadCustPhotoProfileAsync.execute(fileCk);
            }
        }
    }
    private void displayOrdersList(){
        Intent ordersIntent = new Intent(MapsActivity.this, MenuOrderActivity.class);
        //Send mUser and mCustomer to the MenuOrder screen
        ordersIntent.putExtra(Params.EXTRA_CUSTOMERPROFILE, (Serializable) mCustomer);
        ordersIntent.putExtra(Params.EXTRA_USERPROFILE, (Serializable) mUser);
        if (mProfilePhoto!=null){
            ordersIntent.putExtra(Params.EXTRA_CUSTOMERPHOTO, mProfilePhoto);
        }
        ordersIntent.putExtra(Params.EXTRA,Params.EXTRA_FROM_MAP);
        startActivity(ordersIntent);
    }
    private List<ProductItem> getProductListPhotoByteArray(List<ProductItem> productList){

        //1. Get the byte[] for each product photo
        FileItem fileItem = null;
        java.math.BigDecimal productPromotionPercentage = new java.math.BigDecimal(0, MathContext.DECIMAL64);
        for (ProductItem product : productList) {
            fileItem = product.getProductPhotoFile();
            if (fileItem != null) {
                product.setProductPhotoFile(fileItem);
                product.setProductPhotoId(fileItem.getFileCk());
                product.setProductPhotoFileName(fileItem.getFileName());
                product.setProductPhotoFileExtension(fileItem.getFileExtension());
                ArrayList<String> params = new ArrayList();
                params.add(0, String.valueOf(fileItem.getFileCk()));
                params.add(1, fileItem.getFileExtension());
                params.add(2, Params.IMAGE_DIR);
                params.add(3,Params.AWS_S3_BUCKET);
                AWS_LoadFileFromS3BucketAsync aws_loadFileFromS3BucketAsync = new AWS_LoadFileFromS3BucketAsync(this);
                //LoadPhotoFileFromServerAsync loadPhotoFileFromServerAsync = new LoadPhotoFileFromServerAsync(this);
                try {
                    byte[] temp = aws_loadFileFromS3BucketAsync.execute(params).get();
                    //byte[] temp = loadPhotoFileFromServerAsync.execute(params).get();
                    product.setProductPhoto(temp);
                } catch (ExecutionException e) {
                    e.printStackTrace();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
        return productList;
    }
    private void logOut(){
        SharedPreferences myPrefs = getSharedPreferences("SelfTrip", MODE_PRIVATE);
        SharedPreferences.Editor editor = myPrefs.edit();
        editor.clear();
        editor.commit();
        Intent loginIntent = new Intent(MapsActivity.this, LoginActivity.class);
        loginIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(loginIntent);
    }
    /*END MENU BAR activities*/
    /*BEGIN ACTION BAR*/
    private void createActionBar() {
        ActionBar actionBar = getSupportActionBar();
        actionBar.setDisplayShowTitleEnabled(false);
        actionBar.setDisplayShowCustomEnabled(true);
        actionBar.setDisplayOptions(ActionBar.DISPLAY_SHOW_CUSTOM);
        // These will make the Action Bar background transparent, along with supportRequestWindowFeature(Window.FEATURE_ACTION_BAR_OVERLAY);
        actionBar.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        //Center the textview in the ActionBar !
        ActionBar.LayoutParams params = new ActionBar.LayoutParams(
                ActionBar.LayoutParams.MATCH_PARENT,
                ActionBar.LayoutParams.MATCH_PARENT,
                Gravity.CENTER);
        View viewActionBar = MapsActivity.this.getLayoutInflater().inflate(R.layout.activity_map_action_bar, null);
        actionBar.setCustomView(viewActionBar, params);

        final ImageView activity_map_action_bar_imgPhoto = (ImageView) viewActionBar.findViewById(R.id.activity_map_action_bar_imgPhoto);
        activity_map_action_bar_imgPhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPopup(v);
            }
        });
    }
    private void showPopup(View v) {
        PopupMenu popup = new PopupMenu(this, v);
        MenuInflater inflater = popup.getMenuInflater();
        inflater.inflate(R.menu.map_menu, popup.getMenu());
        popup.show();
        popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            public boolean onMenuItemClick(MenuItem item) {
                switch (item.getItemId()) {
                    case R.id.map_mnuPayment:
                        displayPayment();
                        return true;
                    case R.id.map_mnuSettings:
                        displaySettings(mUser, mCustomer, mProfilePhoto);
                        return true;
                    case R.id.map_mnuOrders:
                        displayOrdersList();
                        return true;
                    case R.id.map_mnuHelp:
                        //showHelp();
                        return true;
                    case R.id.map_mnuExit:
                        logOut();
                        return true;
                }
                return true;
            }
        });
    }

    /*END ACTION BAR*/
}
