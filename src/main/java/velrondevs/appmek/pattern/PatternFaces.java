package velrondevs.appmek.pattern;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.Codec;

import net.minecraft.core.Direction;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Face of the target machine through which each input of a processing pattern is inserted by the Mekanistic Pattern
 * Provider. The list is indexed like the sparse inputs of the pattern; {@link #NONE} means "no preference" (the face
 * that looks at the provider is used, as a normal pattern provider does).
 */
public record PatternFaces(List<Integer> faces) {

    public static final int NONE = -1;

    public static final Codec<PatternFaces> CODEC = Codec.INT.listOf().xmap(PatternFaces::new, PatternFaces::faces);

    public static final StreamCodec<ByteBuf, PatternFaces> STREAM_CODEC = ByteBufCodecs.INT
            .apply(ByteBufCodecs.list()).map(PatternFaces::new, PatternFaces::faces);

    public PatternFaces {
        faces = List.copyOf(faces);
    }

    public boolean isEmpty() {
        return faces.stream().allMatch(face -> face == NONE);
    }

    /**
     * @return the face assigned to the sparse input at the given index, or null for "no preference".
     */
    @Nullable
    public Direction get(int sparseIndex) {
        if (sparseIndex < 0 || sparseIndex >= faces.size()) {
            return null;
        }
        var value = faces.get(sparseIndex);
        return value == NONE ? null : Direction.from3DDataValue(value);
    }

    public static int toValue(@Nullable Direction direction) {
        return direction == null ? NONE : direction.get3DDataValue();
    }
}
