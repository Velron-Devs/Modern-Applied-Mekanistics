package velrondevs.appmek.pattern.terminal;

/**
 * Duck interface implemented (by mixin) by AE2's {@code PatternEncodingLogic}: the per-input faces chosen in the
 * Pattern Encoding Terminal and the "Mekanistic" flag.
 */
public interface PatternFacesLogic {

    /**
     * @return the face value (see {@link velrondevs.appmek.pattern.PatternFaces}) of the given input slot.
     */
    int appmek$getFace(int slot);

    void appmek$setFace(int slot, int face);

    /**
     * @return whether the terminal is in "Mekanistic" mode (processing mode + faces).
     */
    boolean appmek$isMekanistic();

    void appmek$setMekanistic(boolean mekanistic);

    /**
     * @return all faces packed as a string (one char per input slot), used for server -> client sync.
     */
    String appmek$packFaces();
}
