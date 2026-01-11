package pl.atipera.githubproxy;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Component
public class GithubClient {

    private final RestClient restClient;

    public GithubClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public List<Map<String, Object>> getUserRepos(String username) {
        try {
            var request = restClient.get()
                    .uri("/users/{username}/repos", username);

            return request
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {
                    });
        }
        catch (HttpClientErrorException.NotFound er) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND , "User not found", er);
            }
    }
    public List<Map<String, Object>> getReposBranches(String owner, String repo) {
        var request = restClient.get()
                .uri("/repos/{owner}/{repo}/branches", owner, repo);
        return request
                .retrieve()
                .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {});               }
    }
