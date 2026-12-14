package es.ugr.dss.dssshop;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import org.maplibre.android.MapLibre;
import org.maplibre.android.annotations.Marker;
import org.maplibre.android.annotations.MarkerOptions;
import org.maplibre.android.camera.CameraPosition;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.maps.MapLibreMap;
import org.maplibre.android.maps.MapView;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;

import org.maplibre.android.annotations.Icon;
import org.maplibre.android.annotations.IconFactory;

public class MapsActivity extends AppCompatActivity {

    private MapView mapView;
    private MapLibreMap map;
    private LocationManager locationManager;
    private Marker userMarker;
    private Marker storeMarker;

    //Coordenadas de la tienda
    private static final double STORE_LATITUDE = 37.196972;
    private static final double STORE_LONGITUDE = -3.624254;

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> {
                        boolean granted = Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION))
                                        || Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_COARSE_LOCATION));

                        if (granted) {
                            showUserLocation();
                        } else {
                            Toast.makeText(this,
                                    "Location permission denied",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
            );

    private void showUserLocation(){

        locationManager= (LocationManager) getSystemService(LOCATION_SERVICE);

        boolean finePermission = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;

        String provider = finePermission ? LocationManager.GPS_PROVIDER : LocationManager.NETWORK_PROVIDER;

        try{
            if(!locationManager.isProviderEnabled(provider)) {
                Toast.makeText(this,
                        "Location provider is disabled",
                        Toast.LENGTH_LONG).show();
                return;
            }

            Location lastLocation= locationManager.getLastKnownLocation(provider);

            if (lastLocation == null) {
                Toast.makeText(this,
                        "No last known location available",
                        Toast.LENGTH_LONG).show();
            } else {
                updateUserMarker(lastLocation);
            }

            if(lastLocation != null){
                updateUserMarker(lastLocation);
            }

            locationManager.requestLocationUpdates(
                    provider,
                    5000,
                    5,
                    locationListener,
                    Looper.getMainLooper()
            );
        } catch (SecurityException e){
            Toast.makeText(this,
                    "Unable to get location",
                    Toast.LENGTH_SHORT).show();
        }

    }

    private final LocationListener locationListener= location -> updateUserMarker(location);

    private void updateUserMarker(Location location){

        if (map == null) {
            return;
        }

        LatLng userLocation= new LatLng(location.getLatitude(), location.getLongitude());

        if(userMarker!=null){
            map.removeMarker(userMarker);
        }

        // Obtener el bitmap del marcador por defecto de MapLibre
        Icon defaultIcon = IconFactory.getInstance(this).defaultMarker();
        Bitmap defaultBitmap = defaultIcon.getBitmap();

        //Crear una copia teñida de azul
        Bitmap blueBitmap = Bitmap.createBitmap(
                defaultBitmap.getWidth(),
                defaultBitmap.getHeight(),
                Bitmap.Config.ARGB_8888
        );
        Canvas canvas = new Canvas(blueBitmap);
        Paint paint = new Paint();
        paint.setColorFilter(new PorterDuffColorFilter(Color.BLUE, PorterDuff.Mode.SRC_IN));
        canvas.drawBitmap(defaultBitmap, 0, 0, paint);

        Icon blueIcon = IconFactory.getInstance(this).fromBitmap(blueBitmap);

        userMarker= map.addMarker(
          new MarkerOptions()
                  .position(userLocation)
                  .title("Your location")
                  .snippet("You are here")
                  .icon(blueIcon)
        );

    }

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);

        //Inicializar MapLibre antes de cargar el MapView
        MapLibre.getInstance(this);

        setContentView(R.layout.activity_maps);

        TextView btnBack= findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        mapView= findViewById(R.id.mapView);
        mapView.onCreate(savedInstanceState);

        mapView.getMapAsync(map -> {

            this.map = map;

            //Cargar el estilo del mapa
            map.setStyle(
              "https://tiles.openfreemap.org/styles/liberty",
                    style -> {
                        //Centrar el mapa en la tienda
                        LatLng storeLocation = new LatLng(
                                STORE_LATITUDE,
                                STORE_LONGITUDE
                        );

                        map.setCameraPosition(
                                new CameraPosition.Builder()
                                        .target(storeLocation)
                                        .zoom(15)
                                        .build()
                        );

                        //Añadir marcador de la tienda
                        storeMarker= map.addMarker(
                                new MarkerOptions()
                                        .position(storeLocation)
                                        .title("DSS SHOP")
                                        .snippet("Store Location")
                        );

                        map.setOnMarkerClickListener(marker -> {
                            if(storeMarker != null && storeMarker.equals(marker)){
                                showStoreInfo();
                                return true;
                            }

                            return false;
                        });

                        requestLocationPermission();

                    }
            );
        });

    }

    private void showStoreInfo(){

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_store_info, null);

        new AlertDialog.Builder(this)
                .setTitle("DSS SHOP")
                .setView(dialogView)
                .setNegativeButton("Cerrar",null)
                .setPositiveButton("Cómo llegar", (dialog, which) -> {

            String url = "https://www.google.com/maps/dir/?api=1"
                    + "&destination="
                    + STORE_LATITUDE + ","
                    + STORE_LONGITUDE;

            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(url)
            );

            startActivity(intent);
        }).show();

    }

    private void requestLocationPermission(){

        boolean finePermission = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;

        boolean coarsePermission = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;

        if(finePermission || coarsePermission){
            showUserLocation();
        }else{
            locationPermissionLauncher.launch(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }

    }

    @Override
    protected void onStart(){
        super.onStart();
        mapView.onStart();
    }

    @Override
    protected void onResume(){
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause(){
        mapView.onPause();
        super.onPause();
    }

    @Override
    protected void onStop() {
        mapView.onStop();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        mapView.onDestroy();
        super.onDestroy();
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        mapView.onLowMemory();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        mapView.onSaveInstanceState(outState);
    }

}
