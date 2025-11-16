package ma.projet.restclient;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;

import ma.projet.restclient.adapter.CompteAdapter;
import ma.projet.restclient.entities.Compte;
import ma.projet.restclient.repository.CompteRepository;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity
        implements CompteAdapter.OnDeleteClickListener, CompteAdapter.OnUpdateClickListener {

    private RecyclerView recyclerView;
    private CompteAdapter adapter;
    private RadioGroup formatGroup;
    private FloatingActionButton addbtn;

    // 🔹 JSON ou XML selon les radio buttons
    private String currentFormat = "JSON";

    @Override

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupRecyclerView();
        setupFormatSelection();
        setupAddButton();

        // ⛔ On désactive l'appel API pour l'instant
        // loadData();

        // ✅ Données de test pour vérifier l'affichage
        java.util.List<Compte> fake = new java.util.ArrayList<>();
        fake.add(new Compte(1L, 1000.0, "COURANT", "2025-11-16"));
        fake.add(new Compte(2L, 5000.0, "EPARGNE", "2025-11-15"));

        adapter.updateData(fake);
    }


    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        formatGroup = findViewById(R.id.formatGroup);
        addbtn = findViewById(R.id.fabAdd);
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CompteAdapter(this, this);
        recyclerView.setAdapter(adapter);
    }

    private void setupFormatSelection() {
        formatGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioJson) {
                currentFormat = "JSON";
            } else {
                currentFormat = "XML";
            }
            loadData();   // 🔥 recharge avec le bon format
        });
    }

    private void setupAddButton() {
        addbtn.setOnClickListener(v -> showAddCompteDialog());
    }

    // =========================
    //  AJOUT D'UN COMPTE
    // =========================
    private void showAddCompteDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_compte, null);

        EditText etSolde = dialogView.findViewById(R.id.etSolde);
        RadioGroup typeGroup = dialogView.findViewById(R.id.typeGroup);

        builder.setView(dialogView)
                .setTitle("Ajouter un compte")
                .setPositiveButton("Ajouter", null)
                .setNegativeButton("Annuler", null);

        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(d -> {
            Button btn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btn.setOnClickListener(v -> {
                String soldeStr = etSolde.getText().toString().trim();

                if (soldeStr.isEmpty()) {
                    etSolde.setError("Saisir un solde");
                    return;
                }

                double soldeVal;
                try {
                    soldeVal = Double.parseDouble(soldeStr);
                } catch (NumberFormatException e) {
                    etSolde.setError("Solde invalide");
                    return;
                }

                int checkedId = typeGroup.getCheckedRadioButtonId();
                if (checkedId == -1) {
                    showToast("Choisir un type");
                    return;
                }

                String type = checkedId == R.id.radioCourant ? "COURANT" : "EPARGNE";
                String formattedDate = getCurrentDateFormatted();

                Compte compte = new Compte(null, soldeVal, type, formattedDate);
                addCompte(compte);

                dialog.dismiss();
            });
        });

        dialog.show();
    }

    private String getCurrentDateFormatted() {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        return formatter.format(calendar.getTime());
    }

    private void addCompte(Compte compte) {
        // 🔹 Utilise le même format que la liste (JSON ou XML)
        CompteRepository compteRepository = new CompteRepository(currentFormat);
        compteRepository.addCompte(compte, new Callback<Compte>() {
            @Override
            public void onResponse(Call<Compte> call, Response<Compte> response) {
                if (response.isSuccessful()) {
                    showToast("Compte ajouté (" + currentFormat + ")");
                    loadData();   // 🔥 recharge la liste
                } else {
                    showToast("Erreur ajout HTTP " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Compte> call, Throwable t) {
                showToast("Erreur lors de l'ajout : " + t.getMessage());
            }
        });
    }

    // =========================
    //  CHARGEMENT DES DONNÉES
    // =========================
    private void loadData() {
        CompteRepository compteRepository = new CompteRepository(currentFormat);
        compteRepository.getAllCompte(new Callback<List<Compte>>() {
            @Override
            public void onResponse(Call<List<Compte>> call, Response<List<Compte>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Compte> comptes = response.body();
                    runOnUiThread(() -> {
                        adapter.updateData(comptes);
                        showToast("Chargé " + comptes.size() + " comptes en " + currentFormat);
                    });
                } else {
                    showToast("Erreur chargement HTTP " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Compte>> call, Throwable t) {
                showToast("Erreur de chargement : " + t.getMessage());
            }
        });
    }

    // =========================
    //  MISE À JOUR
    // =========================
    @Override
    public void onUpdateClick(Compte compte) {
        showUpdateCompteDialog(compte);
    }

    private void showUpdateCompteDialog(Compte compte) {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_compte, null);

        EditText etSolde = dialogView.findViewById(R.id.etSolde);
        RadioGroup typeGroup = dialogView.findViewById(R.id.typeGroup);

        etSolde.setText(String.valueOf(compte.getSolde()));
        if ("COURANT".equalsIgnoreCase(compte.getType())) {
            typeGroup.check(R.id.radioCourant);
        } else {
            typeGroup.check(R.id.radioEpargne);
        }

        builder.setView(dialogView)
                .setTitle("Modifier un compte")
                .setPositiveButton("Modifier", null)
                .setNegativeButton("Annuler", null);

        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(d -> {
            Button btn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btn.setOnClickListener(v -> {
                String soldeStr = etSolde.getText().toString().trim();

                if (soldeStr.isEmpty()) {
                    etSolde.setError("Saisir un solde");
                    return;
                }

                double soldeVal;
                try {
                    soldeVal = Double.parseDouble(soldeStr);
                } catch (NumberFormatException e) {
                    etSolde.setError("Solde invalide");
                    return;
                }

                int checkedId = typeGroup.getCheckedRadioButtonId();
                if (checkedId == -1) {
                    showToast("Choisir un type");
                    return;
                }

                String type = checkedId == R.id.radioCourant ? "COURANT" : "EPARGNE";

                compte.setSolde(soldeVal);
                compte.setType(type);

                updateCompte(compte);
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    private void updateCompte(Compte compte) {
        CompteRepository compteRepository = new CompteRepository(currentFormat);
        compteRepository.updateCompte(compte.getId(), compte, new Callback<Compte>() {
            @Override
            public void onResponse(Call<Compte> call, Response<Compte> response) {
                if (response.isSuccessful()) {
                    showToast("Compte modifié");
                    loadData();
                } else {
                    showToast("Erreur modification HTTP " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Compte> call, Throwable t) {
                showToast("Erreur lors de la modification : " + t.getMessage());
            }
        });
    }

    // =========================
    //  SUPPRESSION
    // =========================
    @Override
    public void onDeleteClick(Compte compte) {
        showDeleteConfirmationDialog(compte);
    }

    private void showDeleteConfirmationDialog(Compte compte) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmation")
                .setMessage("Voulez-vous vraiment supprimer ce compte ?")
                .setPositiveButton("Oui", (dialog, which) -> deleteCompte(compte))
                .setNegativeButton("Non", null)
                .show();
    }

    private void deleteCompte(Compte compte) {
        CompteRepository compteRepository = new CompteRepository(currentFormat);
        compteRepository.deleteCompte(compte.getId(), new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    showToast("Compte supprimé");
                    loadData();
                } else {
                    showToast("Erreur suppression HTTP " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                showToast("Erreur lors de la suppression : " + t.getMessage());
            }
        });
    }

    // =========================
    //  UTILITAIRE
    // =========================
    private void showToast(String message) {
        runOnUiThread(() ->
                Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show()
        );
    }
}
