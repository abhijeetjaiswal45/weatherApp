package com.project.Weather_App.service;

import com.project.Weather_App.dto.*;
//import com.project.Weather_App.dto.WeatherResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
public class WeatherService {

    @Value("${weather.api.key}")
    private String apikey;

    @Value("${weather.api.url}")
    private String apiUrl;

    @Value("${weather.api.forecast.url}")
    private String apiForcastUrl;

    private RestTemplate template=new RestTemplate();

    public String test() {
        return "good";
    }

    public WeatherResponse getData(String city) {
        String url=apiUrl+"?key="+apikey+"&q="+city;
         Root response= template.getForObject(url, Root.class);
        WeatherResponse weatherResponse=new WeatherResponse();

        weatherResponse.setCity(response.getLocation().name);
        weatherResponse.setRegion(response.getLocation().region);
        weatherResponse.setCountry(response.getLocation().country);
       String condition = response.getCurrent().getCondition().getText();
       weatherResponse.setCondition(condition);
        weatherResponse.setTemperature(response.getCurrent().getTemp_c());

        return weatherResponse;
    }


    public WeatherForeCast getForCast(String city,int days) {

        WeatherForeCast weatherForeCast=new WeatherForeCast();
        WeatherResponse weatherResponse=getData(city);
        WeatherForeCast response = new WeatherForeCast();
        response.setWeatherResponse(weatherResponse);

        List<DayTemp> DayList = new ArrayList<>();
        String url=apiForcastUrl+"?key="+apikey+"&q="+city+"&days="+days;
        Root apiResponse = template.getForObject(url, Root.class);
        Forecast forecast = apiResponse.getForecast();
        ArrayList<Forecastday> forecastday = forecast.getForecastday();

        for(Forecastday day: forecastday) {
            DayTemp d = new DayTemp();
            d.setDate(day.getDate());
            d.setMinTemp(day.getDay().mintemp_c);
            d.setAvgtemp(day.getDay().avgtemp_c);
            d.setMaxTemp(day.getDay().maxtemp_c);
            DayList.add(d);
        }

        response.setDayTemp(DayList);

            return response;
        }

    }
