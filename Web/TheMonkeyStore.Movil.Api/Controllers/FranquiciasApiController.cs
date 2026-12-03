using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using TheMonkeyStore.Movil.Api.Data;
using TheMonkeyStore.Movil.Api.Models;

namespace TheMonkeyStore.Movil.Api.Controllers;

/// <summary>Franquicia del catálogo 1 tal como la consume la app móvil.</summary>
public record FranquiciaDto(int Id, string Nombre, string Tipo, int Productos, bool Activa);

/// <summary>Catálogo 1 de The Monkey Store: franquicias (público, solo lectura).</summary>
[ApiController]
[Route("api/franquicias")]
[Produces("application/json")]
public class FranquiciasApiController : ControllerBase
{
    private readonly ApplicationDbContext _db;

    public FranquiciasApiController(ApplicationDbContext db) => _db = db;

    /// <summary>Lista las franquicias activas con la cantidad de productos de cada una.</summary>
    /// <response code="200">Arreglo JSON de franquicias.</response>
    [HttpGet]
    [ProducesResponseType(typeof(IEnumerable<FranquiciaDto>), StatusCodes.Status200OK)]
    public async Task<ActionResult<IEnumerable<FranquiciaDto>>> Listar()
    {
        var franquicias = await _db.Franquicias.AsNoTracking()
            .Where(f => f.Activa)
            .Select(f => new { f.Id, f.Nombre, f.Tipo, Productos = f.Productos.Count, f.Activa })
            .ToListAsync();
        return Ok(franquicias
            .OrderBy(f => f.Nombre)
            .Select(f => new FranquiciaDto(f.Id, f.Nombre, f.Tipo.Mostrar(), f.Productos, f.Activa)));
    }
}
