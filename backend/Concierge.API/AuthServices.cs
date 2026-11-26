using System.IdentityModel.Tokens.Jwt;
using System.Security.Claims;
using System.Text;
using Concierge.Application;
using Concierge.Domain;
using Microsoft.IdentityModel.Tokens;

namespace Concierge.API;

public class JwtTokenIssuer : ITokenIssuer
{
    private readonly IConfiguration cfg;

    public JwtTokenIssuer(IConfiguration cfg)
    {
        this.cfg = cfg;
    }

    public string Issue(User user)
    {
        var key =
            cfg["JWT:SigningKey"]
            ?? throw new InvalidOperationException("JWT signing key missing.");
        if (Encoding.UTF8.GetByteCount(key) < 32)
            throw new InvalidOperationException("JWT signing key must be at least 32 bytes.");
        var creds = new SigningCredentials(
            new SymmetricSecurityKey(Encoding.UTF8.GetBytes(key)),
            SecurityAlgorithms.HmacSha256
        );
        var claims = new[]
        {
            new Claim(ClaimTypes.NameIdentifier, user.Id.ToString()),
            new Claim(ClaimTypes.Email, user.Email),
            new Claim(ClaimTypes.Name, user.Name),
        };
        var token = new JwtSecurityToken(
            cfg["JWT:Issuer"] ?? "Concierge.API",
            cfg["JWT:Audience"] ?? "Concierge.Mobile",
            claims,
            expires: DateTime.UtcNow.AddMinutes(
                double.TryParse(cfg["JWT:LifetimeMinutes"], out var m) ? m : 60
            ),
            signingCredentials: creds
        );
        return new JwtSecurityTokenHandler().WriteToken(token);
    }
}
