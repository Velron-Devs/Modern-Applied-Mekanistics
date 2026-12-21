package velrondevs.appmek.pattern.terminal;

import net.minecraft.core.Direction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import io.netty.buffer.ByteBuf;
import velrondevs.appmek.pattern.PatternFaces;

import appeng.menu.guisync.ClientActionKey;

/**
 * Constants and helpers shared by the Pattern Encoding Terminal mixins (logic, menu and screen).
 */
public final class PatternFacesTerminal {

    /**
     * Same as {@code AEProcessingPattern.MAX_INPUT_SLOTS} (9 x 9).
     */
    public static final int SLOTS = 9 * 9;

    /** Id of the {@code @GuiSync} fields added to the menu (kept far away from AE2's own ids). */
    public static final int SYNC_FACES = 4821;
    public static final int SYNC_MEKANISTIC = 4822;

    public static final ClientActionKey<Void> ACTION_SET_MEKANISTIC = new ClientActionKey<>("appmekSetMekanistic");
    public static final ClientActionKey<Integer> ACTION_SET_FACE = new ClientActionKey<>("appmekSetFace");
    public static final StreamCodec<ByteBuf, Integer> FACE_CODEC = ByteBufCodecs.VAR_INT;

    /** Order used when cycling: none, then the 6 directions by their 3D data value. */
    public static final int FACE_COUNT = 7;

    private PatternFacesTerminal() {
    }

    public static int pack(int slot, int face) {
        return slot * 8 + (face + 1);
    }

    public static int unpackSlot(int packed) {
        return packed >> 3;
    }

    public static int unpackFace(int packed) {
        return (packed & 7) - 1;
    }

    public static int[] emptyFaces() {
        var faces = new int[SLOTS];
        java.util.Arrays.fill(faces, PatternFaces.NONE);
        return faces;
    }

    public static boolean isValidSlot(int slot) {
        return slot >= 0 && slot < SLOTS;
    }

    public static boolean isValidFace(int face) {
        return face >= PatternFaces.NONE && face < 6;
    }

    /** Next face in the cycle NONE -> DOWN -> UP -> NORTH -> SOUTH -> WEST -> EAST -> NONE (or backwards). */
    public static int cycle(int face, boolean backwards) {
        var index = face + 1; // 0..6
        index = (index + (backwards ? FACE_COUNT - 1 : 1)) % FACE_COUNT;
        return index - 1;
    }

    public static String pack(int[] faces) {
        var chars = new char[faces.length];
        for (int i = 0; i < faces.length; i++) {
            chars[i] = (char) ('0' + faces[i] + 1);
        }
        return new String(chars);
    }

    public static int unpackChar(String packed, int slot) {
        if (slot < 0 || slot >= packed.length()) {
            return PatternFaces.NONE;
        }
        var face = packed.charAt(slot) - '0' - 1;
        return isValidFace(face) ? face : PatternFaces.NONE;
    }

    public static Direction direction(int face) {
        return Direction.from3DDataValue(face);
    }
}
