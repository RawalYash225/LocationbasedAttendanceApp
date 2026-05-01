package com.example.attendanceapp;

import android.Manifest;

import android.annotation.SuppressLint;

import android.content.Context;

import android.content.Intent;

import android.content.pm.PackageManager;

import android.location.Location;


import android.location.LocationManager;

import android.os.Bundle;

import android.os.Handler;
import android.os.Looper;

import android.provider.Settings;

import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import android.widget.Toast;


import androidx.annotation.NonNull;

import androidx.appcompat.app.AppCompatActivity;

import androidx.core.app.ActivityCompat;


import com.example.attendanceapp.R;
import com.google.android.gms.location.FusedLocationProviderClient;

import com.google.android.gms.location.LocationCallback;

import com.google.android.gms.location.LocationRequest;

import com.google.android.gms.location.LocationResult;

import com.google.android.gms.location.LocationServices;

import com.google.android.gms.tasks.OnCompleteListener;

import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;


public class MainActivity extends AppCompatActivity {


    // initializing

    // FusedLocationProviderClient

    // object

    FusedLocationProviderClient mFusedLocationClient;


    // Initializing other items

    // from layout file

    TextView latitudeTextView, longitTextView;
    EditText username;
    Button button;
    double current_latitude;
    double current_longitude;

    int PERMISSION_ID = 44;
    private Handler handler;
    boolean requestingLocationUpdates=true;
    Runnable runnable;
    int delay = 5000;
    public static double LATITUDE_min = 21.1641;
    public static double LATITUDE_max = 21.1657;

    public static double LONGITUDE_min = 72.78;
    public static double LONGITUDE_max = 72.7833;
    FirebaseDatabase database;
    DatabaseReference myRef;



    @Override

    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);
        handler = new Handler();

        database = FirebaseDatabase.getInstance();
        myRef = database.getReference();


        latitudeTextView = findViewById(R.id.latTextView);

        longitTextView = findViewById(R.id.lonTextView);
        button=findViewById(R.id.button);
        username=findViewById(R.id.rollno);


        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this);


        // method to get the location

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                getLastLocation();
                if (check_valid_location()) {
                    String enrollment = username.getText().toString();
                    if(enrollment.isEmpty())
                    {
                        Toast.makeText(MainActivity.this, "please enter enrollment nos", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String latitude = ((latitudeTextView.getText().toString()));
                    String longitude = (longitTextView.getText().toString());
                   // double latitude=;
                   // double longitude=0;

                    Student student = new Student(enrollment, "Present", latitude, longitude);

                    myRef.child(enrollment).setValue(student);

                    Toast.makeText(MainActivity.this, "Present", Toast.LENGTH_SHORT).show();
                } else {
                    String enrollment = username.getText().toString();
                    String latitude = (latitudeTextView.getText().toString());
                    String longitude = (longitTextView.getText().toString());

                    Student student = new Student(enrollment, "Absent", latitude, longitude);

                    myRef.child(enrollment).setValue(student);

                    Toast.makeText(MainActivity.this, "Absent", Toast.LENGTH_SHORT).show();
                }
            }
        });

        getLastLocation();

    }
        @Override
    protected void onResume() {

        handler.postDelayed(runnable = new Runnable() {
            public void run() {
                //getLastLocation();
                requestNewLocationData();
                handler.postDelayed(runnable, delay);

               // requestNewLocationData();

            }
        }, delay);
            super.onResume();

    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(runnable); //stop handler when activity not visible super.onPause();
    }


    @SuppressLint("MissingPermission")

    private void getLastLocation() {

        // check if permissions are given

        if (checkPermissions()) {


            // check if location is enabled

            if (isLocationEnabled()) {


                // getting last

                // location from

                // FusedLocationClient

                // object

                mFusedLocationClient.getLastLocation().addOnCompleteListener(new OnCompleteListener<Location>() {

                    @Override

                    public void onComplete(@NonNull Task<Location> task) {

                        Location location = task.getResult();

                        if (location == null) {

                            requestNewLocationData();
                            Toast.makeText(MainActivity.this, "null", Toast.LENGTH_SHORT).show();

                        } else {

                            latitudeTextView.setText("Latitude: "+location.getLatitude() + "");

                            longitTextView.setText("Longitude: " +location.getLongitude() + "");
                            current_longitude = location.getLongitude();
                            current_latitude = location.getLatitude();
                            Toast.makeText(MainActivity.this, "ook", Toast.LENGTH_SHORT).show();

                        }

                    }

                });

            } else {

                Toast.makeText(this, "Please turn on" + " your location...", Toast.LENGTH_LONG).show();

                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);

                startActivity(intent);

            }

        } else {

            // if permissions aren't available,

            // request for permissions

            requestPermissions();

        }

    }



    @SuppressLint("MissingPermission")

    private void requestNewLocationData() {


        // Initializing LocationRequest

        // object with appropriate methods

        LocationRequest mLocationRequest = new LocationRequest();

        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);

        mLocationRequest.setInterval(5);

        mLocationRequest.setFastestInterval(0);

        mLocationRequest.setNumUpdates(1);


        // setting LocationRequest

        // on FusedLocationClient

        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        mFusedLocationClient.requestLocationUpdates(mLocationRequest, mLocationCallback, Looper.myLooper());

    }


    private LocationCallback mLocationCallback = new LocationCallback() {


        @Override

        public void onLocationResult(LocationResult locationResult) {

            Location mLastLocation = locationResult.getLastLocation();

            latitudeTextView.setText("Latitude: " + mLastLocation.getLatitude() + "");

            longitTextView.setText("Longitude: " + mLastLocation.getLongitude() + "");
            current_longitude = mLastLocation.getLongitude();
            current_latitude = mLastLocation.getLatitude();
            Toast.makeText(MainActivity.this, "this is updated", Toast.LENGTH_SHORT).show();

        }

    };


    // method to check for permissions

    private boolean checkPermissions() {

        return ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;


        // If we want background location

        // on Android 10.0 and higher,

        // use:

        // ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_BACKGROUND_LOCATION) == PackageManager.PERMISSION_GRANTED

    }


    // method to request for permissions

    private void requestPermissions() {

        ActivityCompat.requestPermissions(this, new String[]{

                Manifest.permission.ACCESS_COARSE_LOCATION,

                Manifest.permission.ACCESS_FINE_LOCATION}, PERMISSION_ID);

    }


    // method to check

    // if location is enabled

    private boolean isLocationEnabled() {

        LocationManager locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) || locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);

    }

    boolean check_valid_location()
    {
        if((current_latitude >= LATITUDE_min) && (current_latitude <= LATITUDE_max) && (current_longitude >= LONGITUDE_min) && (current_longitude <= LONGITUDE_max))
        {
            return true;
        }
        return false;
    }


    // If everything is alright then

    @Override

    public void

    onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);


        if (requestCode == PERMISSION_ID) {

            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                getLastLocation();

            }

        }

    }


//    @Override
//
//    public void onResume() {
//
//        super.onResume();
//
//        if (checkPermissions()) {
//
//            getLastLocation();
//            }
//        }
//
//        }
//
//
//}
}