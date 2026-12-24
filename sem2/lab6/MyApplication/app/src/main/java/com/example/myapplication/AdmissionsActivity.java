package com.example.myapplication;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class AdmissionsActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private ApplicantAdapter applicantAdapter;
    private String authHeader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admissions);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        Button refreshButton = findViewById(R.id.refreshButton);
        refreshButton.setOnClickListener(v -> loadApplicants());

        authHeader = getIntent().getStringExtra("authHeader");
        loadApplicants();
    }

    private void loadApplicants() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:8080/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ApplicantApi applicantApi = retrofit.create(ApplicantApi.class);
        Call<List<Applicant>> call = applicantApi.getApplicants("Basic " + authHeader);

        call.enqueue(new Callback<List<Applicant>>() {
            @Override
            public void onResponse(Call<List<Applicant>> call, Response<List<Applicant>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Applicant> applicants = response.body();
                    applicantAdapter = new ApplicantAdapter(applicants);
                    recyclerView.setAdapter(applicantAdapter);
                } else if (response.code() == 401) {
                    Toast.makeText(AdmissionsActivity.this,
                            "Неверный логин или пароль (401)", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(AdmissionsActivity.this,
                            "Ошибка загрузки заявлений (код " + response.code() + ")", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Applicant>> call, Throwable t) {
                Log.e("AdmissionsActivity", "Ошибка загрузки", t);
                Toast.makeText(AdmissionsActivity.this,
                        "Не удалось подключиться к серверу", Toast.LENGTH_SHORT).show();
            }
        });
    }
}