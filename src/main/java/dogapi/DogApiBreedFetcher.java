package dogapi;

import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.*;

/**
 * BreedFetcher implementation that relies on the dog.ceo API.
 * Note that all failures get reported as BreedNotFoundException
 * exceptions to align with the requirements of the BreedFetcher interface.
 */
public class DogApiBreedFetcher implements BreedFetcher {
    private final OkHttpClient client = new OkHttpClient();

    /**
     * Fetch the list of sub breeds for the given breed from the dog.ceo API.
     *
     * @param breed the breed to fetch sub breeds for
     * @return list of sub breeds for the given breed
     * @throws BreedNotFoundException if the breed does not exist (or if the API call fails for any reason)
     */
    @Override
    public List<String> getSubBreeds(String breed) throws BreedFetcher.BreedNotFoundException {
        if (breed == null || breed.isBlank()) {
            throw new IllegalArgumentException("breed must not be null/blank");
        }
        String key = breed.trim().toLowerCase(Locale.ROOT);

        HttpUrl url = new HttpUrl.Builder()
                .scheme("https")
                .host("dog.ceo")
                .addPathSegment("api")
                .addPathSegment("breed")
                .addPathSegment(key)
                .addPathSegment("list")
                .build();

        Request req = new Request.Builder().url(url).get().build();

        try (Response resp = client.newCall(req).execute()) {
            if (!resp.isSuccessful() || resp.body() == null) {
                throw new BreedNotFoundException(key);
            }
            String body = resp.body().string();
            JSONObject json = new JSONObject(body);
            if (!"success".equalsIgnoreCase(json.optString("status", ""))) {
                throw new BreedNotFoundException(key);
            }
            JSONArray arr = json.optJSONArray("message");
            List<String> out = new ArrayList<>();
            if (arr != null) {
                for (int i = 0; i < arr.length(); i++) out.add(arr.getString(i));
            }
            return out;
        } catch (IOException e) {
            // network/IO failures are reported as breed-not-found per spec
            throw new BreedNotFoundException(key);
        }
    }
}