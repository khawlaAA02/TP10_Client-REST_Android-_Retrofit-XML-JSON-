// ma/projet/restclient/api/CompteService.java
package ma.projet.restclient.api;

import java.util.List;

import ma.projet.restclient.entities.Compte;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface CompteService {


    @GET("comptes")
    Call<List<Compte>> getAllCompte();

    @POST("comptes")
    Call<Compte> addCompte(@Body Compte compte);

    @PUT("comptes/{id}")
    Call<Compte> updateCompte(@Path("id") Long id, @Body Compte compte);

    @DELETE("comptes/{id}")
    Call<Void> deleteCompte(@Path("id") Long id);
}
