package com.disney.marvelapp.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.disney.marvelapp.R;
import com.disney.marvelapp.models.Hero;
import com.disney.marvelapp.utils.VolleyManager;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.squareup.picasso.Picasso;

import org.json.JSONException;
import org.json.JSONObject;

public class HeroDetailActivity extends AppCompatActivity {

    private static final String TAG = "HeroDetailActivity";
    private static final String API_KEY = "4ef8e001b84dc2770e1f1e15dae0fc0c";
    private static final String BASE_URL = "https://superheroapi.com/api/" + API_KEY;

    private ImageView ivHeroImage;
    private ProgressBar progressBar;
    private CollapsingToolbarLayout collapsingToolbar;
    private Toolbar toolbar;

    private TextView tvHeroDescription;
    private TextView tvPowerstats;
    private TextView tvBiography;
    private TextView tvAppearance;
    private TextView tvWork;
    private TextView tvConnections;


    private CardView cardPowerstats, cardBiography, cardAppearance, cardWork, cardConnections;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hero_detail);

        initializeViews();
        setupToolbar();

        String heroId = getIntent().getStringExtra("heroId");
        if (heroId != null) {
            loadHeroDetails(heroId);
        } else {
            Toast.makeText(this, "Error: ID de héroe no disponible", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initializeViews() {

        ivHeroImage = findViewById(R.id.ivHeroImage);
        progressBar = findViewById(R.id.progressBar);
        collapsingToolbar = findViewById(R.id.collapsingToolbar);
        toolbar = findViewById(R.id.toolbar);


        tvHeroDescription = findViewById(R.id.tvHeroDescription);
        tvPowerstats = findViewById(R.id.tvPowerstats);
        tvBiography = findViewById(R.id.tvBiography);
        tvAppearance = findViewById(R.id.tvAppearance);
        tvWork = findViewById(R.id.tvWork);
        tvConnections = findViewById(R.id.tvConnections);


        cardPowerstats = findViewById(R.id.cardPowerstats);
        cardBiography = findViewById(R.id.cardBiography);
        cardAppearance = findViewById(R.id.cardAppearance);
        cardWork = findViewById(R.id.cardWork);
        cardConnections = findViewById(R.id.cardConnections);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void loadHeroDetails(String heroId) {
        progressBar.setVisibility(View.VISIBLE);
        String url = BASE_URL + "/" + heroId;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    try {
                        if (response.getString("response").equals("success")) {
                            displayHeroDetails(response);
                        } else {
                            Toast.makeText(this, "Error al cargar detalles del héroe", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error procesando datos del héroe", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Error de conexión. Verifica tu internet.", Toast.LENGTH_SHORT).show();
                    finish();
                }
        );

        VolleyManager.getInstance(this).addToRequestQueue(request);
    }

    private void displayHeroDetails(JSONObject heroJson) throws JSONException {
        Hero hero = parseHeroDetails(heroJson);


        collapsingToolbar.setTitle(hero.getName());


        if (hero.getImageUrl() != null && !hero.getImageUrl().isEmpty()) {
            Picasso.get()
                    .load(hero.getImageUrl())
                    .placeholder(R.drawable.placeholder_hero)
                    .error(R.drawable.placeholder_hero)
                    .into(ivHeroImage);
        }


        fillDescriptionCard(hero);
        fillPowerstatsCard(hero);
        fillBiographyCard(hero);
        fillWorkCard(hero);
        fillConnectionsCard(hero);
    }

    private void fillDescriptionCard(Hero hero) {
        String description = hero.getGeneratedDescription();
        if (description != null && !description.isEmpty()) {
            tvHeroDescription.setText(description);
        } else {
            tvHeroDescription.setText("Descripción no disponible para este héroe.");
        }
    }

    private void fillPowerstatsCard(Hero hero) {
        StringBuilder powerstatsText = new StringBuilder();

        if (!hero.getIntelligence().equals("0")) {
            powerstatsText.append("🧠 Inteligencia: ").append(hero.getIntelligence()).append("\n");
        }
        if (!hero.getStrength().equals("0")) {
            powerstatsText.append("💪 Fuerza: ").append(hero.getStrength()).append("\n");
        }
        if (!hero.getSpeed().equals("0")) {
            powerstatsText.append("⚡ Velocidad: ").append(hero.getSpeed()).append("\n");
        }
        if (!hero.getDurability().equals("0")) {
            powerstatsText.append("🛡️ Durabilidad: ").append(hero.getDurability()).append("\n");
        }
        if (!hero.getPower().equals("0")) {
            powerstatsText.append("🔥 Poder: ").append(hero.getPower()).append("\n");
        }
        if (!hero.getCombat().equals("0")) {
            powerstatsText.append("⚔️ Combate: ").append(hero.getCombat()).append("\n");
        }


        int totalPower = hero.getTotalPower();
        powerstatsText.append("\n🌟 Poder Total: ").append(totalPower);

        if (powerstatsText.length() > 0) {
            tvPowerstats.setText(powerstatsText.toString());
            cardPowerstats.setVisibility(View.VISIBLE);
        } else {
            cardPowerstats.setVisibility(View.GONE);
        }
    }

    private void fillBiographyCard(Hero hero) {
        StringBuilder biographyText = new StringBuilder();

        if (hero.getFullName() != null && !hero.getFullName().equals("-") && !hero.getFullName().equals("null")) {
            biographyText.append("👤 Nombre completo: ").append(hero.getFullName()).append("\n\n");
        }
        if (hero.getPlaceOfBirth() != null && !hero.getPlaceOfBirth().equals("-") && !hero.getPlaceOfBirth().equals("null")) {
            biographyText.append("📍 Lugar de nacimiento: ").append(hero.getPlaceOfBirth()).append("\n\n");
        }
        if (hero.getFirstAppearance() != null && !hero.getFirstAppearance().equals("-") && !hero.getFirstAppearance().equals("null")) {
            biographyText.append("📅 Primera aparición: ").append(hero.getFirstAppearance()).append("\n\n");
        }
        if (hero.getPublisher() != null && !hero.getPublisher().equals("-") && !hero.getPublisher().equals("null")) {
            biographyText.append("🏢 Editorial: ").append(hero.getPublisher());
        }

        if (biographyText.length() > 0) {
            tvBiography.setText(biographyText.toString());
            cardBiography.setVisibility(View.VISIBLE);
        } else {
            cardBiography.setVisibility(View.GONE);
        }
    }

    private void fillWorkCard(Hero hero) {
        StringBuilder workText = new StringBuilder();

        if (hero.getOccupation() != null && !hero.getOccupation().equals("-") && !hero.getOccupation().equals("null")) {
            workText.append("💼 Ocupación: ").append(hero.getOccupation()).append("\n\n");
        }
        if (hero.getBase() != null && !hero.getBase().equals("-") && !hero.getBase().equals("null")) {
            workText.append("🏠 Base: ").append(hero.getBase());
        }

        if (workText.length() > 0) {
            tvWork.setText(workText.toString());
            cardWork.setVisibility(View.VISIBLE);
        } else {
            cardWork.setVisibility(View.GONE);
        }
    }

    private void fillConnectionsCard(Hero hero) {
        if (hero.getGroupAffiliation() != null && !hero.getGroupAffiliation().equals("-") && !hero.getGroupAffiliation().equals("null")) {
            String connectionsText = "🤝 Afiliación grupal: " + hero.getGroupAffiliation();
            tvConnections.setText(connectionsText);
            cardConnections.setVisibility(View.VISIBLE);
        } else {
            cardConnections.setVisibility(View.GONE);
        }
    }

    private Hero parseHeroDetails(JSONObject heroJson) throws JSONException {
        Hero hero = new Hero();

        hero.setId(heroJson.getString("id"));
        hero.setName(heroJson.getString("name"));

        if (heroJson.has("biography")) {
            JSONObject biography = heroJson.getJSONObject("biography");
            hero.setFullName(biography.optString("full-name", "-"));
            hero.setPlaceOfBirth(biography.optString("place-of-birth", "-"));
            hero.setFirstAppearance(biography.optString("first-appearance", "-"));
            hero.setPublisher(biography.optString("publisher", "-"));
        }

        if (heroJson.has("powerstats")) {
            JSONObject powerstats = heroJson.getJSONObject("powerstats");
            hero.setIntelligence(powerstats.optString("intelligence", "0"));
            hero.setStrength(powerstats.optString("strength", "0"));
            hero.setSpeed(powerstats.optString("speed", "0"));
            hero.setDurability(powerstats.optString("durability", "0"));
            hero.setPower(powerstats.optString("power", "0"));
            hero.setCombat(powerstats.optString("combat", "0"));
        }

        if (heroJson.has("work")) {
            JSONObject work = heroJson.getJSONObject("work");
            hero.setOccupation(work.optString("occupation", "-"));
            hero.setBase(work.optString("base", "-"));
        }

        if (heroJson.has("connections")) {
            JSONObject connections = heroJson.getJSONObject("connections");
            hero.setGroupAffiliation(connections.optString("group-affiliation", "-"));
        }

        if (heroJson.has("image")) {
            JSONObject image = heroJson.getJSONObject("image");
            hero.setImageUrl(image.optString("url", ""));
        }

        return hero;
    }

    @Override
    protected void onStop() {
        super.onStop();
        VolleyManager.getInstance(this).cancelAll(TAG);
    }
}