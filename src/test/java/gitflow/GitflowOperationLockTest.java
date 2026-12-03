package gitflow;

import org.junit.After;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class GitflowOperationLockTest {

    private static final String REPO = "/tmp/repo-one";
    private static final String OTHER_REPO = "/tmp/repo-two";

    @After
    public void releaseLocks() {
        GitflowOperationLock.release(REPO);
        GitflowOperationLock.release(OTHER_REPO);
    }

    @Test
    public void secondOperationOnSameRepositoryIsRejected() {
        assertTrue(GitflowOperationLock.tryAcquire(REPO));
        assertTrue(GitflowOperationLock.isBusy(REPO));
        assertFalse(GitflowOperationLock.tryAcquire(REPO));
    }

    @Test
    public void differentRepositoriesDoNotBlockEachOther() {
        assertTrue(GitflowOperationLock.tryAcquire(REPO));
        assertTrue(GitflowOperationLock.tryAcquire(OTHER_REPO));
    }

    @Test
    public void releaseAllowsTheNextOperation() {
        assertTrue(GitflowOperationLock.tryAcquire(REPO));
        GitflowOperationLock.release(REPO);
        assertFalse(GitflowOperationLock.isBusy(REPO));
        assertTrue(GitflowOperationLock.tryAcquire(REPO));
    }
}
