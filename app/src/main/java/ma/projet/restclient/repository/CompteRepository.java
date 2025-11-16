// ma/projet/restclient/repository/CompteRepository.java
package ma.projet.restclient.repository;

import java.util.List;

import ma.projet.restclient.api.CompteService;
import ma.projet.restclient.config.RetrofitClient;
import ma.projet.restclient.entities.Compte;
import retrofit2.Call;
import retrofit2.Callback;

public class CompteRepository {

    private final CompteService service;

    public CompteRepository(String format) {
        service = RetrofitClient.getClient(format).create(CompteService.class);
    }

    public void getAllCompte(Callback<List<Compte>> callback) {
        service.getAllCompte().enqueue(callback);
    }

    public void addCompte(Compte compte, Callback<Compte> callback) {
        service.addCompte(compte).enqueue(callback);
    }

    public void updateCompte(Long id, Compte compte, Callback<Compte> callback) {
        service.updateCompte(id, compte).enqueue(callback);
    }

    public void deleteCompte(Long id, Callback<Void> callback) {
        service.deleteCompte(id).enqueue(callback);
    }
}
