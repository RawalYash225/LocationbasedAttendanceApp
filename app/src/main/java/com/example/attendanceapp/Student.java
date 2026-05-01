package com.example.attendanceapp;

import android.util.Log;

import androidx.annotation.NonNull;

class Student {

    String EnrollNum;

    String Status;
    String latitude;
    String longitude;

    public Student(String enrollNum, String status, String latitude, String longitude) {
        EnrollNum = enrollNum;
        Status = status;
        this.latitude = latitude;
        this.longitude = longitude;
    }


    public String getEnrollNum() {
        return EnrollNum;
    }

    public String getLatitude() {
        return latitude;
    }

    public String getLongitude() {
        return longitude;
    }

    public String getStatus() {
        return Status;
    }

    @NonNull
    @Override
    public String toString() {
        Log.e("Student class" , this.EnrollNum);
        return this.EnrollNum;
    }
}

