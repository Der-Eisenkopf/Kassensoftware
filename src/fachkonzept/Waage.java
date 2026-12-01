package fachkonzept;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.json.JSONException;
import org.json.JSONObject;

public class Waage 
{
    private final URI uri;
    private final HttpClient client;

    public Waage(String pUrl) 
    {
        uri = URI.create(pUrl);
        client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
    }

    public double getGewicht() throws IOException, InterruptedException 
    {
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(2)).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200)
        {
            throw new IOException("Waage antwortet mit HTTP " + response.statusCode());
        }

        try
        {
            JSONObject json = new JSONObject(response.body());
            if (!json.has("weight") || json.isNull("weight"))
            {
                throw new IOException("Die Waage schickt kein Gewicht.");
            }
            return json.getDouble("weight") / 1000.0;
        }
        catch (JSONException e)
        {
            throw new IOException("Antwort der Waage nicht lesbar: " + e.getMessage(), e);
        }
    }
}