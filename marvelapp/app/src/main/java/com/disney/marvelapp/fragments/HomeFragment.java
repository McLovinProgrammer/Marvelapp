package com.disney.marvelapp.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.disney.marvelapp.R;
import com.disney.marvelapp.activities.HeroDetailActivity;
import com.disney.marvelapp.adapters.HeroAdapter;
import com.disney.marvelapp.models.Hero;
import com.disney.marvelapp.utils.VolleyManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private static final String TAG = "HomeFragment";
    private RecyclerView rvHeroes;
    private EditText etSearchHero;
    private ProgressBar progressBar;
    private HeroAdapter heroAdapter;
    private List<Hero> heroList;

    // SuperHero API con tu Access Token
    private static final String API_KEY = "4ef8e001b84dc2770e1f1e15dae0fc0c";
    private static final String BASE_URL = "https://superheroapi.com/api/" + API_KEY;

    // Lista de IDs de superhéroes populares para cargar inicialmente
    private final String[] POPULAR_HERO_IDS = {
            "620", // Spider-Man
            "346", // Iron Man
            "149", // Captain America
            "659", // Thor
            "332", // Hulk
            "107", // Black Widow
            "226", // Hawkeye
            "106", // Black Panther
            "213", // Deadpool
            "717", // Wolverine
            "69",  // Batman
            "644", // Superman
            "720", // Wonder Woman
            "263", // Flash
            "38",  // Aquaman
            "313", // Green Lantern
            "189", // Cyborg
            "370", // Joker
            "309", // Harley Quinn
            "655"  // Thanos
    };

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        initializeViews(view);
        setupRecyclerView();
        setupSearchFilter();
        loadPopularHeroes();

        return view;
    }

    private void initializeViews(View view) {
        rvHeroes = view.findViewById(R.id.rvHeroes);
        etSearchHero = view.findViewById(R.id.etSearchHero);
        progressBar = view.findViewById(R.id.progressBar);

        heroList = new ArrayList<>();
    }

    private void setupRecyclerView() {
        // CORREGIDO: Constructor correcto del adapter
        heroAdapter = new HeroAdapter(getContext(), heroList, new HeroAdapter.OnHeroClickListener() {
            @Override
            public void onHeroClick(Hero hero) {
                Intent intent = new Intent(getActivity(), HeroDetailActivity.class);
                // CORREGIDO: Sin el parámetro "name"
                intent.putExtra("heroId", hero.getId());
                intent.putExtra("heroName", hero.getName());
                intent.putExtra("heroDescription", hero.getGeneratedDescription());
                intent.putExtra("heroImage", hero.getImageUrl());
                startActivity(intent);
            }
        });

        GridLayoutManager layoutManager = new GridLayoutManager(getContext(), 2); // CORREGIDO
        rvHeroes.setLayoutManager(layoutManager);
        rvHeroes.setAdapter(heroAdapter);
    }

    private void setupSearchFilter() {
        etSearchHero.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (query.length() >= 3) {
                    searchHeroes(query);
                } else if (query.isEmpty()) {
                    loadPopularHeroes();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadPopularHeroes() {
        progressBar.setVisibility(View.VISIBLE);
        heroList.clear();
        heroAdapter.notifyDataSetChanged();

        int count = Math.min(20, POPULAR_HERO_IDS.length);

        for (int i = 0; i < count; i++) {
            loadHeroById(POPULAR_HERO_IDS[i], i == count - 1);
        }
    }

    private void loadHeroById(String heroId, boolean isLast) {
        String url = BASE_URL + "/" + heroId;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        if (response.getString("response").equals("success")) {
                            Hero hero = parseHero(response);
                            heroList.add(hero);

                            if (isLast) {
                                progressBar.setVisibility(View.GONE);
                                heroAdapter.updateList(heroList);
                            }
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing hero data", e); // CORREGIDO: Reemplazado printStackTrace
                    }
                },
                error -> {
                    Log.e(TAG, "Error loading hero: " + error.toString());
                    if (isLast) {
                        progressBar.setVisibility(View.GONE);
                        if (heroList.isEmpty()) {
                            loadDemoHeroes();
                        } else {
                            heroAdapter.updateList(heroList);
                        }
                    }
                }
        );

        request.setTag(TAG);
        VolleyManager.getInstance(getContext()).addToRequestQueue(request);
    }

    private void searchHeroes(String query) {
        progressBar.setVisibility(View.VISIBLE);

        String url = BASE_URL + "/search/" + query;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    handleSearchResponse(response);
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    Log.e(TAG, "Search error: " + error.toString());
                    Toast.makeText(getContext(), "Error al buscar", Toast.LENGTH_SHORT).show();
                }
        );

        request.setTag(TAG);
        VolleyManager.getInstance(getContext()).addToRequestQueue(request);
    }

    private void handleSearchResponse(JSONObject response) {
        try {
            String responseStatus = response.getString("response");

            if (responseStatus.equals("success")) {
                JSONArray results = response.getJSONArray("results");
                List<Hero> searchResults = new ArrayList<>();

                for (int i = 0; i < results.length(); i++) {
                    JSONObject heroJson = results.getJSONObject(i);
                    Hero hero = parseHero(heroJson);
                    searchResults.add(hero);
                }

                heroList.clear();
                heroList.addAll(searchResults);
                heroAdapter.updateList(heroList);

                if (searchResults.isEmpty()) {
                    Toast.makeText(getContext(), "No se encontraron resultados", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(getContext(), "No se encontraron héroes", Toast.LENGTH_SHORT).show();
            }

        } catch (JSONException e) {
            Log.e(TAG, "Error processing search results", e); // CORREGIDO
            Toast.makeText(getContext(), "Error al procesar datos", Toast.LENGTH_SHORT).show();
        }
    }

    private Hero parseHero(JSONObject heroJson) throws JSONException {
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

    private void loadDemoHeroes() {
        List<Hero> demoHeroes = new ArrayList<>();
        demoHeroes.add(new Hero("1", "Spider-Man", "Peter Parker", ""));
        demoHeroes.add(new Hero("2", "Iron Man", "Tony Stark", ""));
        demoHeroes.add(new Hero("3", "Captain America", "Steve Rogers", ""));
        demoHeroes.add(new Hero("4", "Thor", "Thor Odinson", ""));

        heroList.clear();
        heroList.addAll(demoHeroes);
        heroAdapter.updateList(heroList);

        Toast.makeText(getContext(), "Datos de prueba cargados", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onStop() {
        super.onStop();
        VolleyManager.getInstance(getContext()).cancelAll(TAG);
    }
}