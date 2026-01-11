package pl.atipera.githubproxy;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class GithubController {
    private final GithubService githubService;

    public GithubController(GithubService githubService) {
        this.githubService = githubService;

    }
    @GetMapping("/users/{username}")
        public List<Map<String, Object>> getUserRepos(@PathVariable String username) {
        return githubService.getUserRepos(username);
    }
}