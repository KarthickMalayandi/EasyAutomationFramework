package genericLib;

import java.util.HashMap;
import java.util.Map;

/**
 * Thread-safe in-memory tracker that records:
 *   - which locator index succeeded  (successMap)
 *   - which locator indices failed   (failureMap  — bitmask of 1-based indices)
 *
 * Key format:  sheetName|sno|eleName|eleType
 */
public class LocatorUsageTracker {

    // Stores the 1-based index of the locator that worked (lowest index = keep)
    private static final Map<String, Integer> successMap = new HashMap<>();

    // Stores a bitmask of failed locator indices (bit N set → loc(N+1) failed)
    private static final Map<String, Long>    failureMap = new HashMap<>();

    // -------------------------------------------------------------------------

    /** Call this when a locator attempt SUCCEEDS. */
    public static synchronized void recordSuccess(
            String sheetName, String sno,
            String eleName,   String eleType,
            int locatorIndex) {

        String key = buildKey(sheetName, sno, eleName, eleType);

        // Keep only the earliest (lowest index) success — that's the best locator
        if (!successMap.containsKey(key) || locatorIndex < successMap.get(key)) {
            successMap.put(key, locatorIndex);
        }
    }

    /** Call this when a locator attempt FAILS. */
    public static synchronized void recordFailure(
            String sheetName, String sno,
            String eleName,   String eleType,
            int locatorIndex) {

        String key = buildKey(sheetName, sno, eleName, eleType);
        long   bits = failureMap.getOrDefault(key, 0L);
        bits |= (1L << (locatorIndex - 1));   // mark this index as failed
        failureMap.put(key, bits);
    }

    // -------------------------------------------------------------------------
    // Accessors used by LocatorPriorityUpdater
    // -------------------------------------------------------------------------

    public static synchronized Map<String, Integer> getSuccessMap() {
        return new HashMap<>(successMap);
    }

    public static synchronized Map<String, Long> getFailureMap() {
        return new HashMap<>(failureMap);
    }

    public static synchronized void clear() {
        successMap.clear();
        failureMap.clear();
    }

    // -------------------------------------------------------------------------

    private static String buildKey(
            String sheetName, String sno,
            String eleName,   String eleType) {
        return sheetName + "|" + sno + "|" + eleName + "|" + eleType;
    }
}