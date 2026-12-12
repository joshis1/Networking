package com.shri.api_playground.service;

import com.shri.api_playground.model.TemperatureModel;

import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

@Service
public class TemperatureService {

  private final ConcurrentHashMap<String, TemperatureModel> readings = new ConcurrentHashMap<>();

  public void saveTemperature(TemperatureModel temp) {

    readings.compute(temp.sensorId(), (k, val) -> {
      if (val == null || val.timestamp() < temp.timestamp()) {
        return temp;
      }
      return val;
    });
  }

  public TemperatureModel getTemperature(String sensorId) {
    return readings.get(sensorId);
  }

  public TemperatureModel deleteTemperature(String sensorId) {
    return readings.remove(sensorId);
  }

}
