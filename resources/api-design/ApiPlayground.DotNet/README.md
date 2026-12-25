# API Playground — ASP.NET Core temperature conversion

Convert Celsius to Fahrenheit with one stateless HTTP GET. The same calculation as
[my Spring Boot API Playground](https://github.com/joshis1/Networking/tree/master/resources/api-design/api-playground)
makes it easier to compare how the two frameworks route a request, bind input and supply a service.

## REST API

```http
GET /api/v1/temperatures/fahrenheit?celsius=20 HTTP/1.1
Host: localhost:9090
```

**Expected response:** HTTP 200 with the number `68`. The service calculates
`celsius * 9 / 5 + 32`. No sensor readings are stored.

| Manual check | Result | When verified |
|---|---|---|
| Start on port 9090 | Kestrel logged `Now listening on: http://localhost:9090` | Local development run |
| `?celsius=20` | Returned `68` | After constructor injection |
| `?celsius=abc` | HTTP 400 with a field error for `celsius` | Before the service refactor; repeat below for the final version |

These were manual checks, not an automated test suite. The endpoint does not implement
sensor storage, a database or physical temperature bounds.

## Running the Application

From the directory containing `ApiPlayground.DotNet.csproj`, use the .NET 10 SDK.
The Windows lab targeted `net10.0`. No separate web server is needed.

```powershell
dotnet --version
dotnet run -- --urls http://localhost:9090
```

Leave the process running. In a second PowerShell window, use `curl.exe` to see the
HTTP status and body. Use `curl` on Linux or macOS.

```powershell
curl.exe -i "http://localhost:9090/api/v1/temperatures/fahrenheit?celsius=20"
curl.exe -i "http://localhost:9090/api/v1/temperatures/fahrenheit?celsius=abc"
```

Expect **200** and **400**, respectively. Stop the server with **Ctrl+C**.
The first `--` separates CLI options from application arguments. The explicit URL
overrode the launch profile's port in this run.

## Architecture

```text
GET /api/v1/temperatures/fahrenheit?celsius=20
    → Kestrel
    → ASP.NET Core routing and MVC model binding
    → TemperatureController.Convert(double celsius)
    → TemperatureService.Convert(double celsius)
    → 68
```

The controller owns the HTTP contract. The service owns the arithmetic.
The calculation needs no HTTP request, database or mutable state.

### Constructor injection

In `Program.cs`, register the service before `builder.Build()`:

```csharp
builder.Services.AddSingleton<TemperatureService>();
```

In `TemperatureController`, receive it through the constructor:

```csharp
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
```

The container creates and reuses the service. Each controller holds an instance
reference to it. A `readonly` field prevents reassignment after construction; it
does not make the referenced object immutable or thread-safe.

### Choosing a lifetime

| Registration | Instance reuse | Spring analogy | Decision |
|---|---|---|---|
| `AddSingleton` | One per root DI container for this registration | Default singleton bean | Used here. The converter has no mutable state. |
| `AddScoped` | One per scope, normally one HTTP request | `@RequestScope` in a web app | Typical for an EF Core `DbContext`. Do not share one context across concurrent operations. |
| `AddTransient` | A new instance on each resolution | Prototype bean | Suitable for independent, short-lived objects. It does not mean in-memory storage. |

A singleton is not shared across application replicas. Each running instance
would have its own in-memory state. The conversion endpoint avoids that problem
because the result depends only on the input.

## Java / Spring Boot equivalents

These are working analogies, not one-to-one framework implementations.

| Java / Spring Boot | C# / ASP.NET Core |
|---|---|
| JDK, JVM | .NET SDK, Common Language Runtime (CLR) |
| Maven `pom.xml`, Maven Central | MSBuild `.csproj`, NuGet.org |
| `<dependencies>` / `<dependency>` | `<ItemGroup>` / `<PackageReference>`; an item group can also hold other build items |
| Spring Initializr with Spring Web | `dotnet new webapi --use-controllers` |
| Spring Boot web starter | Web SDK and the implicit ASP.NET Core shared framework reference |
| `SpringApplication.run(...)` | `CreateBuilder(args)` → register services → `Build()` → configure pipeline → `Run()` |
| `application.properties`, profile overrides | `appsettings.json`, `appsettings.Development.json` |
| Embedded Tomcat | Kestrel |
| `@RestController` | `[ApiController]` with `ControllerBase` and attribute routing |
| `@RequestMapping`, `@GetMapping`, `@RequestParam` | `[Route]`, `[HttpGet]`, `[FromQuery]` |
| `@Service` with component scanning | Plain class registered explicitly in `builder.Services` |
| `private final` field and constructor injection | `private readonly` field and constructor injection |
| `Iterable<T>` / `IntStream.rangeClosed(1, 5)` | `IEnumerable<T>` / `Enumerable.Range(1, 5)` (start, count) |
| `.\\mvnw.cmd spring-boot:run` | `dotnet run` |

The Java example listens on **8080** and the .NET command above uses **9090**.
Both return the same numeric result for 20°C. The Java example displays `68.0`;
the .NET response displays `68`.

## Key Learnings

### Route tokens, names and templates

In `[Route("[controller]")]`, the outer brackets declare a C# attribute.
The inner `[controller]` is a replacement token. For `TemperatureController`
it becomes `Temperature`, not the literal word `controller`.
The actual controller uses **`[Route("api/v1/temperatures")]`**.
Wrapping that literal path in another pair of brackets would request an unknown token.

With this controller prefix, compare these alternatives:

| Action attribute | GET path | Interpretation |
|---|---|---|
| `[HttpGet(Name = "fahrenheit")]` | `/api/v1/temperatures` | Names the route for link generation. |
| `[HttpGet("fahrenheit")]` | `/api/v1/temperatures/fahrenheit` | Appends a path segment. This is the implementation. |

The action name `Convert` does not add a URL segment. The HTTP verb is **GET**;
the query string supplies the input, not another route segment.

### Why invalid input returned 400

MVC could not bind `abc` to a `double`. That made model state invalid.
With `[ApiController]`, MVC returned a validation problem response **before**
the action ran. No manual parsing or local `try/catch` was needed.
Spring MVC also normally returns 400 for an invalid numeric `@RequestParam`.

Example with the same error structure (request-specific fields omitted):

```json
{
  "title": "One or more validation errors occurred.",
  "status": 400,
  "errors": {
    "celsius": ["The value 'abc' is not valid."]
  }
}
```

Type conversion is not domain validation. A value such as `-500` is numeric
even though it is below absolute zero. Also, an omitted query parameter is
not the same as an invalid one: this non-nullable `double` defaults to zero
under the default binding rules. These are code-based expectations, not recorded tests.

### Kestrel and reverse proxies

Kestrel is the HTTP server, like embedded Tomcat in the Java project. The local
request goes straight to Kestrel. A reverse proxy is optional, not a prerequisite.

| Role | Represents | Example |
|---|---|---|
| Forward proxy | A client making outbound requests | A corporate browser proxy applies outbound access rules. |
| Reverse proxy | A server accepting inbound requests | An AWS Application Load Balancer (ALB) routes a request to a healthy backend. |

A proxy forwards a request. An HTTP redirect instead asks the client to make a
new request. For example, `UseHttpsRedirection()` can return a redirect when an
HTTPS destination is configured.

For a hypothetical three-instance deployment, an ALB can terminate TLS and send
traffic directly to Kestrel on a healthy instance. Nginx could provide a specific
capability such as response caching, but adding it to every instance also adds
configuration, monitoring and patching. Neither proxy is part of this lab.

## Design Decisions

| Decision | Why |
|---|---|
| GET with a versioned path | Matches the Java contract for a read-only calculation. |
| Controller rather than Minimal API | Makes Spring MVC comparisons direct. |
| Explicit route instead of `[controller]` | Renaming the class does not change the public path. |
| Inject a concrete service | Separates conversion from HTTP handling without an extra interface or a hand-written singleton. |

## Environment Setup

### Creating the original project

For reference only. **Do not run this inside an existing checkout.** From a parent
directory, the following creates the controller-based starter, not the custom endpoint:

```powershell
dotnet new webapi --use-controllers -o ApiPlayground.DotNet
cd ApiPlayground.DotNet
code .
```

The last command is optional. In an existing checkout, `dotnet run` normally
restores dependencies and builds automatically. To isolate a build problem,
run `dotnet restore` and then `dotnet build --no-restore`.

### Windows: PowerShell cannot find dotnet

The full executable path worked when the short command failed. Check the SDK
before reinstalling anything:

```powershell
Get-Command dotnet -ErrorAction SilentlyContinue
& "C:\Program Files\dotnet\dotnet.exe" --version
```

If the full path prints an SDK version, the executable is present. The following
fix worked for the current PowerShell process and its children:

```powershell
$env:Path += ";C:\Program Files\dotnet"
dotnet --version
```

For a lasting fix, check both the **User** and **System** Path entries first.
If the directory is missing from both, add `C:\Program Files\dotnet` to the
user Path without replacing other entries. Fully quit the terminal host or
VS Code, reopen it and run `dotnet --list-sdks` in a fresh terminal.
The session workaround was verified; persistence was not.
If the executable is absent, check the install location or install the
[.NET 10 SDK](https://dotnet.microsoft.com/download/dotnet/10.0), not only the runtime.

### HTTPS warning on the HTTP-only run

The message `Failed to determine the https port for redirect` came from
HTTPS redirection middleware. It could not select an HTTPS destination.
Kestrel still served the local HTTP request. This is not evidence of working TLS.

## Learning Journal

### 25 December 2026

**What I demonstrated independently**

- I predicted which port the command-line argument would select, then checked the startup log.
- I recognised the project XML, connected C# attributes with Java annotations
  and identified the GET mapping, inheritance and namespace.
- I wrote the conversion method and recognised that numeric binding alone
  cannot enforce a physical temperature limit.
- I explained why concurrent use of one mutable database context is unsafe
  and why serialising all requests behind one lock would reduce throughput.
- I distinguished a client-side corporate proxy from a server-side ALB.

**What I corrected with guidance**

- I first treated a route token as literal text and a route name as a path.
  The working URL comes from the two route templates, with the value in the query string.
- I initially tried a static field and manual lazy construction. Constructor
  injection let the container own the singleton. I reran the conversion after the change.
- I corrected my interpretation of scoped and transient lifetimes: the boundary
  is a DI scope or a resolution, not a file or a choice of storage.
- I learned to distinguish automatic binding errors from business rules and
  to require a specific reason before adding another reverse proxy.

## References

- [Spring Boot API Playground — README](https://github.com/joshis1/Networking/blob/master/resources/api-design/api-playground/README.md)
- [Controller routing and token replacement](https://learn.microsoft.com/aspnet/core/mvc/controllers/routing?view=aspnetcore-10.0)
- [Model binding and type conversion](https://learn.microsoft.com/aspnet/core/mvc/models/model-binding?view=aspnetcore-10.0)
- [Automatic HTTP 400 responses](https://learn.microsoft.com/aspnet/core/web-api/?view=aspnetcore-10.0#automatic-http-400-responses)
- [Service lifetimes](https://learn.microsoft.com/dotnet/core/extensions/dependency-injection/service-lifetimes)
- [When to use a reverse proxy with Kestrel](https://learn.microsoft.com/aspnet/core/fundamentals/servers/kestrel/when-to-use-a-reverse-proxy?view=aspnetcore-10.0)
