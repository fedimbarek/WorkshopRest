package ressourcesRest;

import entities.Module;
import entities.UniteEnseignement;
import metiers.ModuleBusiness;
import metiers.UniteEnseignementBusiness;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Path("modules")
public class ModuleRessources {

    private static ModuleBusiness moduleBusiness = new ModuleBusiness();
    private static UniteEnseignementBusiness ueBusiness = new UniteEnseignementBusiness();

    // 🔹 1️⃣ Ajouter un module
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response ajouterModule(Module module) {
        boolean added = moduleBusiness.addModule(module);
        if (added)
            return Response.status(Response.Status.CREATED).entity(moduleBusiness.getAllModules()).build();
        return Response.status(Response.Status.NOT_ACCEPTABLE)
                .entity("Unité d’enseignement introuvable pour le module " + module.getMatricule())
                .build();
    }

    // 🔹 2️⃣ Lister tous les modules
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllModules(@QueryParam("codeUE") Integer codeUE) {
        List<Module> modules;
        if (codeUE != null) {
            UniteEnseignement ue = ueBusiness.getUEByCode(codeUE);
            if (ue == null)
                return Response.status(Response.Status.NOT_FOUND).entity("UE non trouvée").build();

            modules = moduleBusiness.getModulesByUE(ue);
            if (modules.isEmpty())
                return Response.status(Response.Status.NO_CONTENT).build();

            return Response.ok(modules).build();
        }

        modules = moduleBusiness.getAllModules();
        if (modules.isEmpty())
            return Response.status(Response.Status.NO_CONTENT).build();

        return Response.ok(modules).build();
    }

    // 🔹 3️⃣ Récupérer un module par matricule
    @GET
    @Path("{matricule}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getModuleByMatricule(@PathParam("matricule") String matricule) {
        Module module = moduleBusiness.getModuleByMatricule(matricule);
        if (module == null)
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Module " + matricule + " introuvable").build();
        return Response.ok(module).build();
    }

    // 🔹 4️⃣ Modifier un module
    @PUT
    @Path("{matricule}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response updateModule(@PathParam("matricule") String matricule, Module updatedModule) {
        boolean updated = moduleBusiness.updateModule(matricule, updatedModule);
        if (updated)
            return Response.ok().entity("Module " + matricule + " modifié avec succès").build();
        return Response.status(Response.Status.NOT_FOUND)
                .entity("Module " + matricule + " introuvable").build();
    }

    // 🔹 5️⃣ Supprimer un module
    @DELETE
    @Path("{matricule}")
    public Response deleteModule(@PathParam("matricule") String matricule) {
        boolean deleted = moduleBusiness.deleteModule(matricule);
        if (deleted)
            return Response.ok().entity("Module " + matricule + " supprimé").build();
        return Response.status(Response.Status.NOT_FOUND)
                .entity("Module " + matricule + " introuvable").build();
    }
}
