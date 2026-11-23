using System.Security.Claims;
using Concierge.Application;
using Concierge.Domain;
using Concierge.Infrastructure;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
namespace Concierge.API;

[ApiController,Route("api/auth")]
public class AuthController:ControllerBase
{
 private readonly IGoogleIdentityVerifier google; private readonly ITokenIssuer tokens; private readonly ConciergeDbContext db;
 public AuthController(IGoogleIdentityVerifier google,ITokenIssuer tokens,ConciergeDbContext db){this.google=google;this.tokens=tokens;this.db=db;}
 [HttpPost("google")] public async Task<IActionResult> Google([FromBody]GoogleRequest request,CancellationToken ct){if(string.IsNullOrWhiteSpace(request.IdToken))return BadRequest(new{error="ID token obrigatório."});var identity=await google.VerifyAsync(request.IdToken,ct);if(identity is null)return Unauthorized(new{error="ID token Google inválido ou GOOGLE_CLIENT_ID não configurado."});var user=await db.Users.Include(x=>x.Preference).SingleOrDefaultAsync(x=>x.GoogleSubject==identity.Subject,ct);if(user is null){user=new User{GoogleSubject=identity.Subject,Email=identity.Email,Name=identity.Name,PictureUrl=identity.Picture,Preference=new UserPreference()};db.Users.Add(user);}else{user.Email=identity.Email;user.Name=identity.Name;user.PictureUrl=identity.Picture;}await db.SaveChangesAsync(ct);return Ok(new{accessToken=tokens.Issue(user),user=new{user.Id,user.Email,user.Name,user.PictureUrl}});}
 [Authorize,HttpGet("me")] public async Task<IActionResult> Me(CancellationToken ct){var id=UserId();var u=await db.Users.Include(x=>x.Preference).SingleOrDefaultAsync(x=>x.Id==id,ct);return u is null?NotFound():Ok(new{u.Id,u.Email,u.Name,u.PictureUrl,preferences=u.Preference is null?null:new{u.Preference.Budget,u.Preference.AccommodationCategory,u.Preference.TransportPreference,u.Preference.ActivityPreferences}});}
 [Authorize,HttpPut("preferences")] public async Task<IActionResult> Preferences([FromBody]PreferenceRequest r,CancellationToken ct){var u=await db.Users.Include(x=>x.Preference).SingleAsync(x=>x.Id==UserId(),ct);u.Preference??=new UserPreference{UserId=u.Id};u.Preference.Budget=r.Budget;u.Preference.AccommodationCategory=r.AccommodationCategory;u.Preference.TransportPreference=r.TransportPreference;u.Preference.ActivityPreferences=r.ActivityPreferences;await db.SaveChangesAsync(ct);return Ok(new{u.Preference.Budget,u.Preference.AccommodationCategory,u.Preference.TransportPreference,u.Preference.ActivityPreferences});}
 private Guid UserId()=>Guid.Parse(User.FindFirstValue(ClaimTypes.NameIdentifier)!);
}
public record GoogleRequest(string IdToken); public record PreferenceRequest(decimal? Budget,string AccommodationCategory,string TransportPreference,string ActivityPreferences);

[ApiController,Authorize,Route("api/trips")]
public class TripsController:ControllerBase
{
 private readonly ITripRepository trips; private readonly IPlanner planner; private readonly ConciergeDbContext db;
 public TripsController(ITripRepository trips,IPlanner planner,ConciergeDbContext db){this.trips=trips;this.planner=planner;this.db=db;}
 Guid UserId()=>Guid.Parse(User.FindFirstValue(ClaimTypes.NameIdentifier)!);
 [HttpGet] public async Task<IActionResult> List(CancellationToken ct)=>Ok((await trips.ListAsync(UserId(),ct)).Select(Map));
 [HttpGet("{id:guid}")] public async Task<IActionResult> Get(Guid id,CancellationToken ct){var t=await trips.GetAsync(UserId(),id,ct);return t is null?NotFound():Ok(Map(t));}
 [HttpPost] public async Task<IActionResult> Create([FromBody]CreateTripInput r,CancellationToken ct){if(string.IsNullOrWhiteSpace(r.OriginCity)||string.IsNullOrWhiteSpace(r.Destination)||r.StayDays is <1 or >30||r.ReturnDate<r.ArrivalDate||r.ReturnDate.DayNumber-r.ArrivalDate.DayNumber+1!=r.StayDays||r.Commitments is null||r.Commitments.Any(c=>string.IsNullOrWhiteSpace(c.Title)||string.IsNullOrWhiteSpace(c.Address)||c.DurationMinutes is <1 or >1440))return BadRequest(new{error="Confira origem, destino, período e compromissos."});var t=new Trip{UserId=UserId(),OriginCity=r.OriginCity.Trim(),Destination=r.Destination.Trim(),ArrivalDate=r.ArrivalDate,ReturnDate=r.ReturnDate,StayDays=r.StayDays,Budget=r.Budget,AccommodationPreference=r.AccommodationPreference,TransportPreference=r.TransportPreference,ActivityPreferences=r.ActivityPreferences,AdditionalNeeds=r.AdditionalNeeds,Commitments=r.Commitments.Select(c=>new Commitment{Title=c.Title,Address=c.Address,StartsAt=c.StartsAt,DurationMinutes=c.DurationMinutes}).ToList()};await trips.AddAsync(t,ct);await trips.SaveAsync(ct);return CreatedAtAction(nameof(Get),new{id=t.Id},Map(t));}
 [HttpPut("{id:guid}")] public async Task<IActionResult> Update(Guid id,[FromBody]CreateTripInput r,CancellationToken ct){var t=await trips.GetAsync(UserId(),id,ct);if(t is null)return NotFound();if(string.IsNullOrWhiteSpace(r.OriginCity)||string.IsNullOrWhiteSpace(r.Destination)||r.StayDays is <1 or >30||r.ReturnDate<r.ArrivalDate||r.ReturnDate.DayNumber-r.ArrivalDate.DayNumber+1!=r.StayDays||r.Commitments is null||r.Commitments.Any(c=>string.IsNullOrWhiteSpace(c.Title)||string.IsNullOrWhiteSpace(c.Address)||c.DurationMinutes is <1 or >1440))return BadRequest(new{error="Confira origem, destino, período e compromissos."});t.OriginCity=r.OriginCity.Trim();t.Destination=r.Destination.Trim();t.ArrivalDate=r.ArrivalDate;t.ReturnDate=r.ReturnDate;t.StayDays=r.StayDays;t.Budget=r.Budget;t.AccommodationPreference=r.AccommodationPreference;t.TransportPreference=r.TransportPreference;t.ActivityPreferences=r.ActivityPreferences;t.AdditionalNeeds=r.AdditionalNeeds;db.Commitments.RemoveRange(t.Commitments);t.Commitments=r.Commitments.Select(c=>new Commitment{TripId=t.Id,Title=c.Title,Address=c.Address,StartsAt=c.StartsAt,DurationMinutes=c.DurationMinutes}).ToList();t.UpdatedAt=DateTime.UtcNow;await trips.SaveAsync(ct);return Ok(Map(t));}
 [HttpDelete("{id:guid}")] public async Task<IActionResult> Delete(Guid id,CancellationToken ct){var t=await trips.GetAsync(UserId(),id,ct);if(t is null)return NotFound();await trips.DeleteAsync(t,ct);await trips.SaveAsync(ct);return NoContent();}
 [HttpPost("{id:guid}/plan")]
 public async Task<IActionResult> Plan(Guid id,CancellationToken ct)
 {
  var userId=UserId();
  var t=await trips.GetAsync(userId,id,ct);
  if(t is null)return NotFound();

  var p=planner.Generate(t);

  // Query existing suggestions from the database: the repository does not need
  // to load them just to replace them, and RemoveRange must target persisted rows.
  db.Transportation.RemoveRange(await db.Transportation.Where(x=>x.TripId==t.Id).ToListAsync(ct));
  db.Terminals.RemoveRange(await db.Terminals.Where(x=>x.TripId==t.Id).ToListAsync(ct));
  db.Accommodations.RemoveRange(await db.Accommodations.Where(x=>x.TripId==t.Id).ToListAsync(ct));

  t.TransportationOptions=p.Transportation;
  t.Terminals=p.Terminals;
  t.Accommodations=p.Accommodations;
  db.Transportation.AddRange(p.Transportation);
  db.Terminals.AddRange(p.Terminals);
  db.Accommodations.AddRange(p.Accommodations);

  var isNewItinerary=t.Itinerary is null;
  t.Itinerary??=new Itinerary{TripId=t.Id};
  var itinerary=t.Itinerary;
  itinerary.GeneratedAt=DateTime.UtcNow;
  if(isNewItinerary)db.Itineraries.Add(itinerary);

  db.ItineraryDays.RemoveRange(await db.ItineraryDays.Where(x=>x.ItineraryId==itinerary.Id).ToListAsync(ct));
  var newDays=p.Days.Select(d=>new ItineraryDay
  {
   ItineraryId=itinerary.Id,
   Date=d.Date,
   Activities=d.Activities.Select(a=>new ItineraryActivity
   {
    Title=a.Title,Description=a.Description,StartsAt=a.StartsAt,EndsAt=a.EndsAt,
    Category=a.Category,IsDemo=a.IsDemo
   }).ToList()
  }).ToList();
  itinerary.Days=newDays;
  db.ItineraryDays.AddRange(newDays);

  await db.SaveChangesAsync(ct);
  return Ok(Map(await trips.GetAsync(userId,id,ct)??t));
 }
 static object Map(Trip t)=>new{id=t.Id,t.OriginCity,t.Destination,t.ArrivalDate,t.ReturnDate,t.StayDays,t.Budget,t.AccommodationPreference,t.TransportPreference,t.ActivityPreferences,t.AdditionalNeeds,t.UpdatedAt,commitments=t.Commitments.Select(c=>new{id=c.Id,c.Title,c.Address,c.StartsAt,c.DurationMinutes}),transportation=t.TransportationOptions.Select(x=>new{x.Label,x.OriginTerminal,x.DestinationTerminal,x.SuggestedDeparture,x.SuggestedArrival,x.EstimatedCost,isDemo=x.IsDemo}),terminals=t.Terminals.Select(x=>new{x.Name,x.Address,x.DistanceKm,isDemo=x.IsDemo}),accommodations=t.Accommodations.Select(x=>new{x.Name,x.Address,x.DistanceToCommitmentKm,x.EstimatedTravelMinutes,x.EstimatedNightlyCost,x.Category,isDemo=x.IsDemo}),itinerary=t.Itinerary is null?null:new{generatedAt=t.Itinerary.GeneratedAt,days=t.Itinerary.Days.OrderBy(x=>x.Date).Select(d=>new{date=d.Date,activities=d.Activities.OrderBy(a=>a.StartsAt).Select(a=>new{a.Title,a.Description,a.StartsAt,a.EndsAt,a.Category,a.IsDemo})})}};
}
