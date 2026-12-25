using Microsoft.AspNetCore.Mvc;

using ApiPlayground.DotNet.Services;
namespace ApiPlayground.DotNet.Controllers;


[ApiController]
[Route("api/v1/temperatures")]
public class TemperatureController : ControllerBase
{
    private readonly TemperatureService converter;
    public TemperatureController(TemperatureService converter)
    {
        this.converter = converter;
    }

    [HttpGet("fahrenheit")]
    public double Convert([FromQuery] double celsius)
    {
        return converter.Convert(celsius);
    }
}
