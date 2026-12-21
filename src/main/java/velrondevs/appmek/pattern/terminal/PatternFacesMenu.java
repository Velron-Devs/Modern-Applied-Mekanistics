package velrondevs.appmek.pattern.terminal;

/**
 * Duck interface implemented (by mixin) by AE2's {@code PatternEncodingTermMenu}. On the client it reads the state
 * synchronized by the server and sends the change requests; on the server it reads the logic.
 */
public interface PatternFacesMenu {

    /**
     * @return whether the "Mekanistic" tab is active (synchronized from the server).
     */
    boolean appmek$isMekanistic();

    /**
     * @return the face value (see {@link velrondevs.appmek.pattern.PatternFaces}) of the given input slot.
     */
    int appmek$getFace(int slot);

    /**
     * Asks the server to activate the "Mekanistic" tab (processing mode + faces).
     */
    void appmek$requestMekanistic();

    /**
     * Asks the server to change the face of an input slot.
     */
    void appmek$requestFace(int slot, int face);
}
