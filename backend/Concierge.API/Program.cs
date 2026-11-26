using System.Text;
using Concierge.API;
using Concierge.Application;
using Concierge.Domain;
using Concierge.Infrastructure;
using Microsoft.AspNetCore.Authentication.JwtBearer;
using Microsoft.AspNetCore.Identity;
using Microsoft.EntityFrameworkCore;
using Microsoft.IdentityModel.Tokens;

var builder = WebApplication.CreateBuilder(args);
builder.Services.AddControllers();
builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen();
var key =
    builder.Configuration["JWT:SigningKey"]
    ?? throw new InvalidOperationException(
        "JWT:SigningKey must be configured through environment variables."
    );
if (
    Encoding.UTF8.GetByteCount(key) < 32
    || key.StartsWith("replace-with", StringComparison.OrdinalIgnoreCase)
)
    throw new InvalidOperationException("Configure a random JWT signing key of at least 32 bytes.");
builder
    .Services.AddAuthentication(JwtBearerDefaults.AuthenticationScheme)
    .AddJwtBearer(o =>
    {
        o.TokenValidationParameters = new()
        {
            ValidateIssuer = true,
            ValidIssuer = builder.Configuration["JWT:Issuer"] ?? "Concierge.API",
            ValidateAudience = true,
            ValidAudience = builder.Configuration["JWT:Audience"] ?? "Concierge.Mobile",
            ValidateIssuerSigningKey = true,
            IssuerSigningKey = new SymmetricSecurityKey(Encoding.UTF8.GetBytes(key)),
            ValidateLifetime = true,
            ClockSkew = TimeSpan.FromMinutes(1),
        };
    });
builder.Services.AddAuthorization();
var connection =
    builder.Configuration.GetConnectionString("Default")
    ?? throw new InvalidOperationException(
        "ConnectionStrings:Default must be configured through environment variables."
    );
builder.Services.AddDbContext<ConciergeDbContext>(o => o.UseNpgsql(connection));
builder.Services.AddScoped<ITripRepository, EfTripRepository>();
builder.Services.AddScoped<IPasswordHasher<User>, PasswordHasher<User>>();
builder.Services.AddScoped<ITokenIssuer, JwtTokenIssuer>();
builder.Services.AddSingleton<IPlanner, RuleBasedPlanner>();
var origins = (builder.Configuration["CORS_ORIGINS"] ?? "").Split(
    ',',
    StringSplitOptions.RemoveEmptyEntries | StringSplitOptions.TrimEntries
);
if (origins.Length > 0)
    builder.Services.AddCors(o =>
        o.AddDefaultPolicy(p => p.WithOrigins(origins).AllowAnyHeader().AllowAnyMethod())
    );
var app = builder.Build();
if (app.Environment.IsDevelopment())
{
    app.UseSwagger();
    app.UseSwaggerUI();
}
app.UseHttpsRedirection();
if (origins.Length > 0)
    app.UseCors();
app.UseAuthentication();
app.UseAuthorization();
app.Use(
    async (ctx, next) =>
    {
        try
        {
            await next();
        }
        catch (ArgumentException ex)
        {
            ctx.Response.StatusCode = 400;
            await ctx.Response.WriteAsJsonAsync(new { error = ex.Message });
        }
        catch (Exception)
        {
            app.Logger.LogError("Unhandled request failure {TraceId}", ctx.TraceIdentifier);
            ctx.Response.StatusCode = 500;
            await ctx.Response.WriteAsJsonAsync(
                new { error = "Erro interno.", traceId = ctx.TraceIdentifier }
            );
        }
    }
);
app.MapControllers();
if (app.Configuration.GetValue<bool>("AUTO_MIGRATE"))
{
    using var scope = app.Services.CreateScope();
    var db = scope.ServiceProvider.GetRequiredService<ConciergeDbContext>();
    await db.Database.MigrateAsync();
}
app.Run();

public partial class Program { }
