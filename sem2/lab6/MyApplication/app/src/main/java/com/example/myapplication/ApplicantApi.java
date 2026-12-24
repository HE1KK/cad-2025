package com.example.myapplication;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;

public interface ApplicantApi {
    @GET("/api")
    Call<List<Applicant>> getApplicants(@Header("Authorization") String authHeader);
}