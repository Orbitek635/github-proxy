package pl.atipera.githubproxy;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GithubService {
    private final GithubClient githubClient;

    public GithubService(GithubClient githubClient) {
        this.githubClient = githubClient;
    }

    public List<Map<String, Object>> getUserRepos(String username) {

        final List<Map<String, Object>> reposOut = new ArrayList<>();


        List<Map<String, Object>> repos = githubClient.getUserRepos(username);

        for (Map<String, Object> repo : repos) {
            Boolean fork = (Boolean) repo.get("fork");
            if (Boolean.TRUE.equals(fork)) {
                continue;
            }
            final List<Map<String, Object>> branchesOut = new ArrayList<>();
            String repoName = (String) repo.get("name");


            Map<String, Object> owner = (Map<String, Object>) repo.get("owner");

            String ownerLogin = (String) owner.get("login");

            List<Map<String, Object>> branches = githubClient.getReposBranches(ownerLogin, repoName);


            for (Map<String, Object> branch : branches) {

                String name = (String) branch.get("name");

                Map<String, Object> commit = (Map<String, Object>) branch.get("commit");

                String lastCommitSha = (String) commit.get("sha");

                Map<String, Object> branchOut = new HashMap<>();
                branchOut.put("name", name);
                branchOut.put("lastCommitSha", lastCommitSha);
                branchesOut.add(branchOut);
            }
            Map<String, Object> repoOut = new HashMap<>();
            repoOut.put("repositoryName", repoName);
            repoOut.put("ownerLogin", ownerLogin);
            repoOut.put("branches", branchesOut);
            reposOut.add(repoOut);
        }
        return reposOut;
    }
}
