package gitflow;

import com.intellij.openapi.project.Project;
import git4idea.GitLocalBranch;
import git4idea.GitRemoteBranch;
import git4idea.branch.GitBranchUtil;
import git4idea.repo.GitRemote;
import git4idea.repo.GitRepository;

import javax.swing.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

/**
 * In-memory view of the branches and git-flow configuration of one repository.
 *
 * <p>{@link #update()} only copies data from {@link GitRepository#getBranches()}
 * and from the last {@link GitflowProjectService} snapshot. It never runs a git
 * command, so it is safe to call on the EDT.</p>
 *
 * @author Opher Vishnia / opherv.com / opherv@gmail.com
 */
public class GitflowBranchUtil {

    Project myProject;
    GitRepository myRepo;

    private String currentBranchName = "";
    private String branchnameMaster;
    private String branchnameDevelop;
    private String prefixFeature;
    private String prefixRelease;
    private String prefixHotfix;
    private String prefixBugfix;
    private ArrayList<GitRemoteBranch> remoteBranches = new ArrayList<>();
    private ArrayList<String> remoteBranchNames = new ArrayList<>();
    private ArrayList<GitLocalBranch> localBranches = new ArrayList<>();
    private ArrayList<String> localBranchNames = new ArrayList<>();

    public GitflowBranchUtil(Project project, GitRepository repo) {
        myProject = project;
        myRepo = repo;
        update();
    }

    /**
     * Repopulates the in-memory branch data. No I/O is performed.
     */
    public void update() {
        if (myRepo == null) {
            currentBranchName = "";
            remoteBranches = new ArrayList<>();
            remoteBranchNames = new ArrayList<>();
            localBranches = new ArrayList<>();
            localBranchNames = new ArrayList<>();
            return;
        }

        currentBranchName = GitBranchUtil.getBranchNameOrRev(myRepo);
        if (currentBranchName == null) {
            currentBranchName = "";
        }

        GitflowConfigSnapshot snapshot = GitflowConfigSnapshot.EMPTY;
        if (myProject != null) {
            GitflowProjectService service = GitflowProjectService.getInstance(myProject);
            if (service != null) {
                GitflowConfigSnapshot loaded = service.getSnapshot(myRepo);
                if (loaded != null) {
                    snapshot = loaded;
                } else {
                    service.requestRefresh(myRepo);
                }
            }
        }

        branchnameMaster = snapshot.getMasterBranch();
        branchnameDevelop = snapshot.getDevelopBranch();
        prefixFeature = snapshot.getFeaturePrefix();
        prefixRelease = snapshot.getReleasePrefix();
        prefixHotfix = snapshot.getHotfixPrefix();
        prefixBugfix = snapshot.getBugfixPrefix();

        initRemoteBranches();
        initLocalBranchNames();
    }

    static GitflowBranchUtil empty() {
        return new GitflowBranchUtil(null, null);
    }

    public String getCurrentBranchName() {
        return currentBranchName;
    }

    public boolean hasGitflow() {
        return myRepo != null
                && branchnameMaster != null
                && branchnameDevelop != null
                && prefixFeature != null
                && prefixRelease != null
                && prefixHotfix != null
                && prefixBugfix != null;
    }

    public String getBranchnameMaster() {
        return branchnameMaster;
    }

    public String getBranchnameDevelop() {
        return branchnameDevelop;
    }

    public String getPrefixFeature() {
        return prefixFeature;
    }

    public String getPrefixRelease() {
        return prefixRelease;
    }

    public String getPrefixHotfix() {
        return prefixHotfix;
    }

    public String getPrefixBugfix() {
        return prefixBugfix;
    }

    public boolean isCurrentBranchMaster() {
        return branchnameMaster != null && currentBranchName.startsWith(branchnameMaster);
    }

    public boolean isCurrentBranchFeature() {
        return isBranchFeature(currentBranchName);
    }

    public boolean isCurrentBranchRelease() {
        return prefixRelease != null && currentBranchName.startsWith(prefixRelease);
    }

    public boolean isCurrentBranchHotfix() {
        return isBranchHotfix(currentBranchName);
    }

    public boolean isCurrentBranchBugfix() {
        return isBranchBugfix(currentBranchName);
    }

    //checks whether the current branch also exists on the remote
    public boolean isCurrentBranchPublished() {
        return !getRemoteBranchesWithPrefix(currentBranchName).isEmpty();
    }

    public boolean isBranchFeature(String branchName) {
        return branchName != null && prefixFeature != null && branchName.startsWith(prefixFeature);
    }

    public boolean isBranchHotfix(String branchName) {
        return branchName != null && prefixHotfix != null && branchName.startsWith(prefixHotfix);
    }

    public boolean isBranchBugfix(String branchName) {
        return branchName != null && prefixBugfix != null && branchName.startsWith(prefixBugfix);
    }

    private void initRemoteBranches() {
        remoteBranches = new ArrayList<>(myRepo.getBranches().getRemoteBranches());
        remoteBranchNames = new ArrayList<>();

        for (Iterator<GitRemoteBranch> i = remoteBranches.iterator(); i.hasNext(); ) {
            GitRemoteBranch branch = i.next();
            remoteBranchNames.add(branch.getName());
        }
    }

    private void initLocalBranchNames() {
        localBranches = new ArrayList<>(myRepo.getBranches().getLocalBranches());
        localBranchNames = new ArrayList<>();

        for (Iterator<GitLocalBranch> i = localBranches.iterator(); i.hasNext(); ) {
            GitLocalBranch branch = i.next();
            localBranchNames.add(branch.getName());
        }
    }

    //if no prefix specified, returns all remote branches
    public ArrayList<String> getRemoteBranchesWithPrefix(String prefix) {
        if (prefix == null) {
            return new ArrayList<>(remoteBranchNames);
        }
        ArrayList<String> selectedBranches = new ArrayList<>();

        for (Iterator<String> i = remoteBranchNames.iterator(); i.hasNext(); ) {
            String branch = i.next();
            if (branch.contains(prefix)) {
                selectedBranches.add(branch);
            }
        }

        return selectedBranches;
    }

    public ArrayList<String> filterBranchListByPrefix(Collection<String> inputBranches, String prefix) {
        ArrayList<String> outputBranches = new ArrayList<>();
        if (inputBranches == null || prefix == null) {
            return outputBranches;
        }

        for (Iterator<String> i = inputBranches.iterator(); i.hasNext(); ) {
            String branch = i.next();
            if (branch.contains(prefix)) {
                outputBranches.add(branch);
            }
        }

        return outputBranches;
    }

    public ArrayList<String> getRemoteBranchNames() {
        return remoteBranchNames;
    }

    public ArrayList<String> getLocalBranchNames() {
        return localBranchNames;
    }

    public GitRemote getRemoteByBranch(String branchName) {
        GitRemote remote = null;

        for (Iterator<GitRemoteBranch> i = remoteBranches.iterator(); i.hasNext(); ) {
            GitRemoteBranch branch = i.next();
            if (branch.getName().equals(branchName)) {
                remote = branch.getRemote();
                break;
            }
        }

        return remote;
    }

    public boolean areAllBranchesTracked(String prefix) {
        ArrayList<String> localBranches = filterBranchListByPrefix(getLocalBranchNames(), prefix);

        //to avoid a vacuous truth value. That is, when no branches at all exist, they shouldn't be
        //considered as "all pulled"
        if (localBranches.isEmpty()) {
            return false;
        }

        ArrayList<String> remoteBranches = getRemoteBranchNames();

        //check that every local branch has a matching remote branch
        for (Iterator<String> i = localBranches.iterator(); i.hasNext(); ) {
            String localBranch = i.next();
            boolean hasMatchingRemoteBranch = false;

            for (Iterator<String> j = remoteBranches.iterator(); j.hasNext(); ) {
                String remoteBranch = j.next();

                if (remoteBranch.contains(localBranch)) {
                    hasMatchingRemoteBranch = true;
                    break;
                }
            }

            //at least one matching branch wasn't found
            if (!hasMatchingRemoteBranch) {
                return false;
            }
        }

        return true;
    }

    public ComboBoxModel createBranchComboModel(String defaultBranch) {
        final List<String> branchList = new ArrayList<>(this.getLocalBranchNames());
        branchList.remove(defaultBranch);

        ComboEntry[] entries = new ComboEntry[branchList.size() + 1];
        entries[0] = new ComboEntry(defaultBranch, defaultBranch + " (default)");
        for (int i = 1; i <= branchList.size(); i++) {
            String branchName = branchList.get(i - 1);
            entries[i] = new ComboEntry(branchName, branchName);
        }

        return new DefaultComboBoxModel(entries);
    }

    /**
     * Strip a full branch name from its gitflow prefix
     *
     * @param fullBranchName full name of the branch (e.g. 'feature/hello');
     * @return the branch name, prefix free (e.g. 'hello')
     */
    public String stripFullBranchName(String fullBranchName) {
        if (fullBranchName == null) {
            return null;
        }
        if (prefixFeature != null && fullBranchName.startsWith(prefixFeature)) {
            return fullBranchName.substring(prefixFeature.length());
        } else if (prefixHotfix != null && fullBranchName.startsWith(prefixHotfix)) {
            return fullBranchName.substring(prefixHotfix.length());
        } else if (prefixBugfix != null && fullBranchName.startsWith(prefixBugfix)) {
            return fullBranchName.substring(prefixBugfix.length());
        } else {
            return null;
        }
    }

    /**
     * An entry for the branch selection dropdown/combo.
     */
    public static class ComboEntry {
        private String branchName, label;

        public ComboEntry(String branchName, String label) {
            this.branchName = branchName;
            this.label = label;
        }

        public String getBranchName() {
            return branchName;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
