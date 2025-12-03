package com.disney.marvelapp.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.disney.marvelapp.R;
import com.disney.marvelapp.models.Comic;
import com.disney.marvelapp.utils.VolleyManager;
import com.google.android.material.button.MaterialButton;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class SolicitarFragment extends Fragment {

    private static final String TAG = "SolicitarFragment";

    private static final String API_KEY = "4ef8e001b84dc2770e1f1e15dae0fc0c";
    private static final String BASE_URL = "https://superheroapi.com/api/" + API_KEY;

    private Spinner spinnerComics;
    private MaterialButton btnSolicitar;
    private ProgressBar progressBar;

    private List<Comic> comicList;
    private Comic selectedComic;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_solicitar, container, false);

        initializeViews(view);
        setupSpinner();
        setupButtonListener();

        loadPopularHeroesForSpinner();

        return view;
    }

    private void initializeViews(View view) {
        spinnerComics = view.findViewById(R.id.spinnerComics);
        btnSolicitar = view.findViewById(R.id.btnSolicitar);
        progressBar = view.findViewById(R.id.progressBar);

        comicList = new ArrayList<>();
    }

    private void setupSpinner() {
        ArrayAdapter<Comic> adapter = new ArrayAdapter<Comic>(
                getContext(),
                android.R.layout.simple_spinner_item,
                new ArrayList<Comic>()
        ) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                return view;
            }
        };

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerComics.setAdapter(adapter);

        spinnerComics.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0 && comicList.size() > position - 1) {
                    selectedComic = comicList.get(position - 1);
                } else {
                    selectedComic = null;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedComic = null;
            }
        });
    }

    private void setupButtonListener() {
        btnSolicitar.setOnClickListener(v -> {
            if (selectedComic != null) {
                solicitarComic(selectedComic);
            } else {
                Toast.makeText(getContext(), "Por favor selecciona un cómic", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadPopularHeroesForSpinner() {
        progressBar.setVisibility(View.VISIBLE);

        // IDs de héroes populares para mostrar en el spinner
        String[] popularHeroIds = {
                "620", // Spider-Man
                "346", // Iron Man
                "149", // Captain America
                "659", // Thor
                "332", // Hulk
                "69",  // Batman
                "644", // Superman
                "720"  // Wonder Woman
        };

        int totalRequests = popularHeroIds.length;
        final int[] completedRequests = {0};

        for (String heroId : popularHeroIds) {
            loadHeroForSpinner(heroId, totalRequests, completedRequests);
        }
    }

    private void loadHeroForSpinner(String heroId, int totalRequests, int[] completedRequests) {
        String url = BASE_URL + "/" + heroId;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        if (response.getString("response").equals("success")) {
                            Comic comic = parseHeroAsComic(response);
                            comicList.add(comic);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    } finally {
                        completedRequests[0]++;
                        checkAllSpinnerRequestsCompleted(totalRequests, completedRequests[0]);
                    }
                },
                error -> {
                    completedRequests[0]++;
                    checkAllSpinnerRequestsCompleted(totalRequests, completedRequests[0]);
                }
        );

        VolleyManager.getInstance(getContext()).addToRequestQueue(request);
    }

    private void checkAllSpinnerRequestsCompleted(int totalRequests, int completedRequests) {
        if (completedRequests >= totalRequests) {
            progressBar.setVisibility(View.GONE);
            updateSpinnerWithComics();

            if (comicList.isEmpty()) {
                Toast.makeText(getContext(), "No se pudieron cargar los cómics", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void updateSpinnerWithComics() {
        ArrayAdapter<Comic> adapter = (ArrayAdapter<Comic>) spinnerComics.getAdapter();
        adapter.clear();

        adapter.add(new Comic(0, "Selecciona un cómic", "", "", ""));

        adapter.addAll(comicList);
        adapter.notifyDataSetChanged();
    }

    private Comic parseHeroAsComic(JSONObject heroJson) throws JSONException {
        String heroName = heroJson.getString("name");
        String imageUrl = "";

        if (heroJson.has("image")) {
            JSONObject image = heroJson.getJSONObject("image");
            imageUrl = image.optString("url", "");
        }

        String fullName = "-";
        String publisher = "-";
        String firstAppearance = "-";

        if (heroJson.has("biography")) {
            JSONObject biography = heroJson.getJSONObject("biography");
            fullName = biography.optString("full-name", "-");
            publisher = biography.optString("publisher", "-");
            firstAppearance = biography.optString("first-appearance", "-");
        }

        String description = buildHeroDescription(fullName, publisher);

        return new Comic(
                Integer.parseInt(heroJson.getString("id")),
                heroName,
                imageUrl,
                description,
                "Primera aparición: " + firstAppearance
        );
    }

    private String buildHeroDescription(String fullName, String publisher) {
        StringBuilder description = new StringBuilder();

        if (!fullName.equals("-") && !fullName.equals("null")) {
            description.append("Identidad: ").append(fullName);
        }

        if (!publisher.equals("-") && !publisher.equals("null")) {
            if (description.length() > 0) {
                description.append(" • ");
            }
            description.append("Editorial: ").append(publisher);
        }

        if (description.length() == 0) {
            description.append("Superhéroe legendario");
        }

        return description.toString();
    }

    private void solicitarComic(Comic comic) {
        progressBar.setVisibility(View.VISIBLE);

        btnSolicitar.postDelayed(() -> {
            progressBar.setVisibility(View.GONE);

            String mensaje = "¡Solicitud enviada!\n" +
                    "Cómic: " + comic.getTitle() + "\n" +
                    "ID: " + comic.getId();

            Toast.makeText(getContext(), mensaje, Toast.LENGTH_LONG).show();



        }, 1500);
    }

    @Override
    public void onStop() {
        super.onStop();
        VolleyManager.getInstance(getContext()).cancelAll(TAG);
    }
}