package com.example.weatherforecastapp;

import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.*;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import org.json.JSONObject;
import org.json.JSONException;

public class MainActivity extends AppCompatActivity {
    EditText etCity;
    Button btnGetWeather;
    TextView weatherResult;

    //API KEY removed for privacy before commiting to github
    private final String API_KEY = "YOUR API KEY";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etCity = findViewById(R.id.etCity);
        btnGetWeather = findViewById(R.id.btnGetWeather);
        weatherResult = findViewById(R.id.weatherResult);

        btnGetWeather.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String city = etCity.getText().toString();
                if (city.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Please enter the name of a city", Toast.LENGTH_SHORT).show();
                } else {
                    getWeatherData(city);
                }
            }
        });
    }

    public void getWeatherData(String city) {
        String url = "https://api.openweathermap.org/data/2.5/weather?q="
                +city+"&units=metric&appid="+API_KEY;
        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject jsonObject = new JSONObject(response);
                            String cod = jsonObject.get("cod").toString();
                            if (!cod.equals("200")){
                                String message = jsonObject.has("message")?jsonObject.getString("message"):"unknown error";
                                Toast.makeText(MainActivity.this,"API error"+message,Toast.LENGTH_SHORT).show();
                                return;
                            }
                            String cityName = jsonObject.getString("name");
                            JSONObject main = jsonObject.getJSONObject("main");
                            double temp = main.getDouble("temp");
                            int humidity = main.getInt("humidity");

                            JSONObject weather = jsonObject
                                    .getJSONArray("weather")
                                    .getJSONObject(0);

                            String description = weather.getString("description");

                            weatherResult.setText(
                                    "City: " + cityName +
                                            "\nTemperature: " + temp + "°C" +
                                            "\nHumidity: " + humidity + "%" +
                                            "\nCondition: " + description
                            );


                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(MainActivity.this, "Error parsing data", Toast.LENGTH_SHORT).show();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError volleyError) {
                String message = "Unknown Error!";
                if(volleyError.networkResponse != null){
                    message = "Error code: " +volleyError.networkResponse.statusCode;

                    try {
                        String responseBody = new String(volleyError.networkResponse.data,"utf-8");
                        message+="\nResponse: "+responseBody;
                    }catch (Exception e){
                        e.printStackTrace();
                    }
                }
                Toast.makeText(MainActivity.this, "City not found or Network error", Toast.LENGTH_SHORT).show();
            }
        });
        queue.add(stringRequest);
    }
}
