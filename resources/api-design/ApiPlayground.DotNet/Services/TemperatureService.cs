namespace ApiPlayground.DotNet.Services;

public class TemperatureService
{
    public double Convert(double celsius)
    {
        return celsius * 9 / 5 + 32;
    }

}