package itamio.allmobshatesun;

/** Shared decision core: the exact conditions under which a hostile mob is ignited. */
public final class SunRules {
    /** Eight seconds of fire, matching the reference implementation (igniteForSeconds(8)). */
    public static final int IGNITE_TICKS = 160;

    private SunRules() {
    }

    /**
     * @param sunUp          the level's own daylight predicate says the sun is up
     * @param wet            the mob is in water or exposed to rain
     * @param snow           the mob is in (or was in) powder snow
     * @param alreadyBurning the mob already has fire ticks
     * @param seesSky        the mob's position can see the sky
     */
    public static boolean shouldIgnite(boolean sunUp, boolean wet, boolean snow,
                                       boolean alreadyBurning, boolean seesSky) {
        if (!sunUp) {
            return false;
        }
        if (wet) {
            return false;
        }
        if (snow) {
            return false;
        }
        if (alreadyBurning) {
            return false;
        }
        return seesSky;
    }
}
