package com.shri.api_playground.model;

/**
 * TemperatureModel
 * 
 * @param sensorId
 * @param temperature
 * @param timestamp
 */
public record TemperatureModel(String sensorId, double temperature, long timestamp) {

}