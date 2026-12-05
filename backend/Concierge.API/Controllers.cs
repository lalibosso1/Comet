using System.ComponentModel.DataAnnotations;
using System.Security.Claims;
using Concierge.Application;
using Concierge.Domain;
using Concierge.Infrastructure;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Identity;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;

namespace Concierge.API;

[ApiController, Route("api/auth")]
public class AuthController : ControllerBase
{
	private readonly ITokenIssuer tokens;
	private readonly IPasswordHasher<User> passwords;
	private readonly ConciergeDbContext db;

	public AuthController(
		IPasswordHasher<User> passwords,
		ITokenIssuer tokens,
		ConciergeDbContext db
	)
	{
		this.passwords = passwords;
		this.tokens = tokens;
		this.db = db;
	}

	[HttpPost("register")]
	public async Task<IActionResult> Register(
		[FromBody] RegisterRequest request,
		CancellationToken ct
	)
	{
		var email = request.Email.Trim().ToLowerInvariant();
		if (await db.Users.AnyAsync(x => x.Email == email, ct))
			return Conflict(new { error = "Este e-mail ja esta cadastrado." });

		var user = new User
		{
			Email = email,
			Name = request.Name.Trim(),
			Preference = new UserPreference(),
		};
		user.PasswordHash = passwords.HashPassword(user, request.Password);
		db.Users.Add(user);
		try
		{
			await db.SaveChangesAsync(ct);
		}
		catch (DbUpdateException)
		{
			if (await db.Users.AsNoTracking().AnyAsync(x => x.Email == email, ct))
				return Conflict(new { error = "Este e-mail ja esta cadastrado." });
			throw;
		}
		return Ok(AuthResult(user));
	}

	[HttpPost("login")]
	public async Task<IActionResult> Login([FromBody] LoginRequest request, CancellationToken ct)
	{
		var email = request.Email.Trim().ToLowerInvariant();
		var user = await db.Users.SingleOrDefaultAsync(x => x.Email == email, ct);
		if (user is null || string.IsNullOrWhiteSpace(user.PasswordHash))
			return Unauthorized(new { error = "E-mail ou senha invalidos." });
		var verification = passwords.VerifyHashedPassword(
			user,
			user.PasswordHash,
			request.Password
		);
		if (verification == PasswordVerificationResult.Failed)
			return Unauthorized(new { error = "E-mail ou senha invalidos." });
		if (verification == PasswordVerificationResult.SuccessRehashNeeded)
		{
			user.PasswordHash = passwords.HashPassword(user, request.Password);
			await db.SaveChangesAsync(ct);
		}
		return Ok(AuthResult(user));
	}

	[Authorize, HttpGet("me")]
	public async Task<IActionResult> Me(CancellationToken ct)
	{
		var id = UserId();
		var user = await db
			.Users.Include(x => x.Preference)
			.SingleOrDefaultAsync(x => x.Id == id, ct);
		return user is null
			? NotFound()
			: Ok(
				new
				{
					user.Id,
					user.Email,
					user.Name,
					preferences = user.Preference is null
						? null
						: new
						{
							user.Preference.Budget,
							user.Preference.AccommodationCategory,
							user.Preference.TransportPreference,
							user.Preference.ActivityPreferences,
						},
				}
			);
	}

	[Authorize, HttpPut("preferences")]
	public async Task<IActionResult> Preferences(
		[FromBody] PreferenceRequest request,
		CancellationToken ct
	)
	{
		var user = await db.Users.Include(x => x.Preference).SingleAsync(x => x.Id == UserId(), ct);
		user.Preference ??= new UserPreference { UserId = user.Id };
		user.Preference.Budget = request.Budget;
		user.Preference.AccommodationCategory = request.AccommodationCategory;
		user.Preference.TransportPreference = request.TransportPreference;
		user.Preference.ActivityPreferences = request.ActivityPreferences;
		await db.SaveChangesAsync(ct);
		return Ok(
			new
			{
				user.Preference.Budget,
				user.Preference.AccommodationCategory,
				user.Preference.TransportPreference,
				user.Preference.ActivityPreferences,
			}
		);
	}

	private Guid UserId() => Guid.Parse(User.FindFirstValue(ClaimTypes.NameIdentifier)!);

	private object AuthResult(User user) =>
		new
		{
			accessToken = tokens.Issue(user),
			user = new
			{
				id = user.Id,
				user.Email,
				user.Name,
			},
		};
}

public class RegisterRequest
{
	[Required, EmailAddress, StringLength(254)]
	public string Email { get; set; } = "";

	[Required, StringLength(100, MinimumLength = 2)]
	public string Name { get; set; } = "";

	[Required, StringLength(128, MinimumLength = 8)]
	public string Password { get; set; } = "";
}

public class LoginRequest
{
	[Required, EmailAddress, StringLength(254)]
	public string Email { get; set; } = "";

	[Required, StringLength(128, MinimumLength = 8)]
	public string Password { get; set; } = "";
}

public record PreferenceRequest(
	decimal? Budget,
	string AccommodationCategory,
	string TransportPreference,
	string ActivityPreferences
);

[ApiController, Authorize, Route("api/trips")]
public class TripsController : ControllerBase
{
	private readonly ITripRepository trips;
	private readonly IPlanner planner;
	private readonly ConciergeDbContext db;

	public TripsController(ITripRepository trips, IPlanner planner, ConciergeDbContext db)
	{
		this.trips = trips;
		this.planner = planner;
		this.db = db;
	}

	Guid UserId() => Guid.Parse(User.FindFirstValue(ClaimTypes.NameIdentifier)!);

	[HttpGet]
	public async Task<IActionResult> List(CancellationToken ct) =>
		Ok((await trips.ListAsync(UserId(), ct)).Select(Map));

	[HttpGet("{id:guid}")]
	public async Task<IActionResult> Get(Guid id, CancellationToken ct)
	{
		var t = await trips.GetAsync(UserId(), id, ct);
		return t is null ? NotFound() : Ok(Map(t));
	}

	[HttpPost]
	public async Task<IActionResult> Create([FromBody] CreateTripInput r, CancellationToken ct)
	{
		if (
			string.IsNullOrWhiteSpace(r.OriginCity)
			|| string.IsNullOrWhiteSpace(r.Destination)
			|| r.StayDays is < 1 or > 30
			|| r.ReturnDate < r.ArrivalDate
			|| r.ReturnDate.DayNumber - r.ArrivalDate.DayNumber + 1 != r.StayDays
			|| r.Commitments is null
			|| r.Commitments.Any(c =>
				string.IsNullOrWhiteSpace(c.Title)
				|| string.IsNullOrWhiteSpace(c.Address)
				|| c.DurationMinutes is < 1 or > 1440
			)
		)
			return BadRequest(new { error = "Confira origem, destino, período e compromissos." });
		var t = new Trip
		{
			UserId = UserId(),
			OriginCity = r.OriginCity.Trim(),
			Destination = r.Destination.Trim(),
			ArrivalDate = r.ArrivalDate,
			ReturnDate = r.ReturnDate,
			StayDays = r.StayDays,
			Budget = r.Budget,
			AccommodationPreference = r.AccommodationPreference,
			TransportPreference = r.TransportPreference,
			ActivityPreferences = r.ActivityPreferences,
			AdditionalNeeds = r.AdditionalNeeds,
			Commitments = r
				.Commitments.Select(c => new Commitment
				{
					Title = c.Title,
					Address = c.Address,
					StartsAt = c.StartsAt,
					DurationMinutes = c.DurationMinutes,
				})
				.ToList(),
		};
		await trips.AddAsync(t, ct);
		await trips.SaveAsync(ct);
		return CreatedAtAction(nameof(Get), new { id = t.Id }, Map(t));
	}

	[HttpPut("{id:guid}")]
	public async Task<IActionResult> Update(
		Guid id,
		[FromBody] CreateTripInput r,
		CancellationToken ct
	)
	{
		var t = await trips.GetAsync(UserId(), id, ct);
		if (t is null)
			return NotFound();
		if (
			string.IsNullOrWhiteSpace(r.OriginCity)
			|| string.IsNullOrWhiteSpace(r.Destination)
			|| r.StayDays is < 1 or > 30
			|| r.ReturnDate < r.ArrivalDate
			|| r.ReturnDate.DayNumber - r.ArrivalDate.DayNumber + 1 != r.StayDays
			|| r.Commitments is null
			|| r.Commitments.Any(c =>
				string.IsNullOrWhiteSpace(c.Title)
				|| string.IsNullOrWhiteSpace(c.Address)
				|| c.DurationMinutes is < 1 or > 1440
			)
		)
			return BadRequest(new { error = "Confira origem, destino, período e compromissos." });
		t.OriginCity = r.OriginCity.Trim();
		t.Destination = r.Destination.Trim();
		t.ArrivalDate = r.ArrivalDate;
		t.ReturnDate = r.ReturnDate;
		t.StayDays = r.StayDays;
		t.Budget = r.Budget;
		t.AccommodationPreference = r.AccommodationPreference;
		t.TransportPreference = r.TransportPreference;
		t.ActivityPreferences = r.ActivityPreferences;
		t.AdditionalNeeds = r.AdditionalNeeds;
		var existingCommitments = t.Commitments.ToList();
		for (var i = 0; i < r.Commitments.Count; i++)
		{
			var input = r.Commitments[i];
			if (i < existingCommitments.Count)
			{
				var commitment = existingCommitments[i];
				commitment.Title = input.Title;
				commitment.Address = input.Address;
				commitment.StartsAt = input.StartsAt;
				commitment.DurationMinutes = input.DurationMinutes;
				continue;
			}

			t.Commitments.Add(
				new Commitment
				{
					TripId = t.Id,
					Title = input.Title,
					Address = input.Address,
					StartsAt = input.StartsAt,
					DurationMinutes = input.DurationMinutes,
				}
			);
		}

		if (existingCommitments.Count > r.Commitments.Count)
		{
			var removedCommitments = existingCommitments.Skip(r.Commitments.Count).ToList();
			db.Commitments.RemoveRange(removedCommitments);
			foreach (var commitment in removedCommitments)
				t.Commitments.Remove(commitment);
		}
		t.UpdatedAt = DateTime.UtcNow;
		await trips.SaveAsync(ct);
		return Ok(Map(t));
	}

	[HttpDelete("{id:guid}")]
	public async Task<IActionResult> Delete(Guid id, CancellationToken ct)
	{
		var t = await trips.GetAsync(UserId(), id, ct);
		if (t is null)
			return NotFound();
		await trips.DeleteAsync(t, ct);
		await trips.SaveAsync(ct);
		return NoContent();
	}

	[HttpPost("{id:guid}/plan")]
	public async Task<IActionResult> Plan(Guid id, CancellationToken ct)
	{
		var userId = UserId();
		var t = await trips.GetAsync(userId, id, ct);
		if (t is null)
			return NotFound();

		var p = planner.Generate(t);

		// Query existing suggestions from the database: the repository does not need
		// to load them just to replace them, and RemoveRange must target persisted rows.
		db.Transportation.RemoveRange(
			await db.Transportation.Where(x => x.TripId == t.Id).ToListAsync(ct)
		);
		db.Terminals.RemoveRange(await db.Terminals.Where(x => x.TripId == t.Id).ToListAsync(ct));
		db.Accommodations.RemoveRange(
			await db.Accommodations.Where(x => x.TripId == t.Id).ToListAsync(ct)
		);

		t.TransportationOptions = p.Transportation;
		t.Terminals = p.Terminals;
		t.Accommodations = p.Accommodations;
		db.Transportation.AddRange(p.Transportation);
		db.Terminals.AddRange(p.Terminals);
		db.Accommodations.AddRange(p.Accommodations);

		var isNewItinerary = t.Itinerary is null;
		t.Itinerary ??= new Itinerary { TripId = t.Id };
		var itinerary = t.Itinerary;
		itinerary.GeneratedAt = DateTime.UtcNow;
		if (isNewItinerary)
			db.Itineraries.Add(itinerary);

		db.ItineraryDays.RemoveRange(
			await db.ItineraryDays.Where(x => x.ItineraryId == itinerary.Id).ToListAsync(ct)
		);
		var newDays = p
			.Days.Select(d => new ItineraryDay
			{
				ItineraryId = itinerary.Id,
				Date = d.Date,
				Activities = d
					.Activities.Select(a => new ItineraryActivity
					{
						Title = a.Title,
						Description = a.Description,
						StartsAt = a.StartsAt,
						EndsAt = a.EndsAt,
						Category = a.Category,
						IsDemo = a.IsDemo,
					})
					.ToList(),
			})
			.ToList();
		itinerary.Days = newDays;
		db.ItineraryDays.AddRange(newDays);

		await db.SaveChangesAsync(ct);
		return Ok(Map(await trips.GetAsync(userId, id, ct) ?? t));
	}

	static object Map(Trip t) =>
		new
		{
			id = t.Id,
			t.OriginCity,
			t.Destination,
			t.ArrivalDate,
			t.ReturnDate,
			t.StayDays,
			t.Budget,
			t.AccommodationPreference,
			t.TransportPreference,
			t.ActivityPreferences,
			t.AdditionalNeeds,
			t.UpdatedAt,
			commitments = t.Commitments.Select(c => new
			{
				id = c.Id,
				c.Title,
				c.Address,
				c.StartsAt,
				c.DurationMinutes,
			}),
			transportation = t.TransportationOptions.Select(x => new
			{
				x.Label,
				x.OriginTerminal,
				x.DestinationTerminal,
				x.SuggestedDeparture,
				x.SuggestedArrival,
				x.EstimatedCost,
				isDemo = x.IsDemo,
			}),
			terminals = t.Terminals.Select(x => new
			{
				x.Name,
				x.Address,
				x.DistanceKm,
				isDemo = x.IsDemo,
			}),
			accommodations = t.Accommodations.Select(x => new
			{
				x.Name,
				x.Address,
				x.DistanceToCommitmentKm,
				x.EstimatedTravelMinutes,
				x.EstimatedNightlyCost,
				x.Category,
				isDemo = x.IsDemo,
			}),
			itinerary = t.Itinerary is null
				? null
				: new
				{
					generatedAt = t.Itinerary.GeneratedAt,
					days = t
						.Itinerary.Days.OrderBy(x => x.Date)
						.Select(d => new
						{
							date = d.Date,
							activities = d
								.Activities.OrderBy(a => a.StartsAt)
								.Select(a => new
								{
									a.Title,
									a.Description,
									a.StartsAt,
									a.EndsAt,
									a.Category,
									a.IsDemo,
								}),
						}),
				},
		};
}
