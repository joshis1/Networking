package com.shri.api_playground.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.shri.api_playground.model.TemperatureModel;
import com.shri.api_playground.service.TemperatureService;
import com.shri.api_playground.dto.ErrorResponseRecord;

@RestController
public class TemperatureController {

    private final TemperatureService tempService;

    public TemperatureController(TemperatureService temp) {
        this.tempService = temp;
    }

    @GetMapping("/api/v1/temperatures/fahrenheit")
    public double convert(@RequestParam double celsius) {
        return (celsius * 9 / 5) + 32;
    }

    @GetMapping("/api/v1/sensors/{sensorId}/readings/latest")
    public ResponseEntity<TemperatureModel> getTemperature(
            @PathVariable String sensorId) {
        var val = this.tempService.getTemperature(sensorId);
        if (val != null) {
            return ResponseEntity.ok(val);
        }
        return ResponseEntity.notFound().build();

    }

    @PutMapping("/api/v1/sensors/{sensorId}/readings/latest")
    public ResponseEntity<?> saveTemperature(@PathVariable String sensorId,
            @RequestBody TemperatureModel reading) {
        if (!sensorId.equals(reading.sensorId())) {
            return ResponseEntity.badRequest().body(new ErrorResponseRecord(1001, "Sensor Id mismatch"));
        }

        this.tempService.saveTemperature(reading);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/api/v1/sensors/{sensorId}/readings/latest")
    public ResponseEntity<TemperatureModel> deleteTemperature(@PathVariable String sensorId) {

        var val = tempService.deleteTemperature(sensorId);
        if (val == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(val);
    }

}
