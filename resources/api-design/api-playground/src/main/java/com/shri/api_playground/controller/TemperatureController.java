package com.shri.api_playground.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class TemperatureController {

    @GetMapping("/api/v1/temperatures/fahrenheit")
    public double convert(@RequestParam double celsius)
    {
        return (celsius * 9/5) + 32;
    }
    
}
