package velrondevs.appmek.mixin;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

import velrondevs.appmek.AMComponents;
import velrondevs.appmek.pattern.PatternFaces;
import velrondevs.appmek.pattern.provider.FaceTargetCache;
import velrondevs.appmek.pattern.provider.FacedInput;
import velrondevs.appmek.pattern.provider.MekanisticPatternProviderHost;

import appeng.api.config.Actionable;
import appeng.api.config.LockCraftingMode;
import appeng.api.crafting.IPatternDetails;
import appeng.api.implementations.blockentities.ICraftingMachine;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import appeng.crafting.pattern.AEProcessingPattern;
import appeng.helpers.patternprovider.PatternProviderLogic;
import appeng.helpers.patternprovider.PatternProviderLogicHost;
import appeng.helpers.patternprovider.PatternProviderTarget;

/**
 * Makes the Mekanistic Pattern Provider insert each input of a processing pattern through the machine face stored in
 * the pattern's {@link AMComponents#PATTERN_FACES} component (equivalent of AdvancedAE's
 * {@code pushInputsDirectionally}). Only active when the host is a {@link MekanisticPatternProviderHost} and the pattern
 * has at least one face assigned; in every other case AE2's code runs untouched.
 */
@Mixin(PatternProviderLogic.class)
public abstract class PatternProviderLogicMixin {

    @Shadow
    @Final
    private PatternProviderLogicHost host;
    @Shadow
    @Final
    private IManagedGridNode mainNode;
    @Shadow
    @Final
    private IActionSource actionSource;
    @Shadow
    @Final
    private List<GenericStack> sendList;
    @Shadow
    @Final
    private List<IPatternDetails> patterns;
    @Shadow
    @Final
    private Set<AEKey> patternInputs;
    @Shadow
    private Direction sendDirection;
    @Shadow
    private int roundRobinIndex;

    @Shadow
    public abstract LockCraftingMode getCraftingLockedReason();

    @Shadow
    public abstract boolean isBlocking();

    @Shadow
    protected abstract Set<Direction> getActiveSides();

    @Shadow
    protected abstract <T> void rearrangeRoundRobin(List<T> list);

    @Shadow
    protected abstract void onPushPatternSuccess(IPatternDetails pattern);

    @Shadow
    protected abstract PatternProviderTarget findAdapter(Direction side);

    @Shadow
    protected abstract boolean sendStacksOut();

    /**
     * Face (3D data value, or {@link PatternFaces#NONE}) through which each entry of {@code sendList} has to be
     * delivered. Always empty or exactly as long as {@code sendList}.
     */
    @Unique
    private final List<Integer> appmek$sendFaces = new ArrayList<>();

    /** Target caches indexed by {@code pushSide * 6 + machineFace}. */
    @Unique
    private final FaceTargetCache[] appmek$faceCaches = new FaceTargetCache[36];

    @Unique
    private static final String APPMEK_NBT_SEND_FACES = "appmekSendFaces";

    @Inject(method = "pushPattern", at = @At("HEAD"), cancellable = true)
    private void appmek$pushPattern(IPatternDetails details, KeyCounter[] inputHolder,
            CallbackInfoReturnable<Boolean> cir) {
        if (!(host instanceof MekanisticPatternProviderHost) || !(details instanceof AEProcessingPattern processing)) {
            return;
        }

        var faces = details.getDefinition().get(AMComponents.PATTERN_FACES.get());
        if (faces == null || faces.isEmpty()) {
            return;
        }

        cir.setReturnValue(appmek$pushFaced(details, processing, faces, inputHolder));
    }

    @Unique
    private boolean appmek$pushFaced(IPatternDetails details, AEProcessingPattern processing, PatternFaces faces,
            KeyCounter[] inputHolder) {
        if (!sendList.isEmpty() || !mainNode.isActive() || !patterns.contains(details)) {
            return false;
        }

        if (getCraftingLockedReason() != LockCraftingMode.NONE) {
            return false;
        }

        // Match every sparse input of the pattern with the face assigned to it
        var allInputs = new KeyCounter();
        for (var counter : inputHolder) {
            allInputs.addAll(counter);
        }
        var inputs = new ArrayList<FacedInput>();
        var sparseInputs = processing.getSparseInputs();
        for (int i = 0; i < sparseInputs.size(); i++) {
            var sparse = sparseInputs.get(i);
            if (sparse == null) {
                continue;
            }
            if (allInputs.get(sparse.what()) < sparse.amount()) {
                return false;
            }
            allInputs.remove(sparse.what(), sparse.amount());
            inputs.add(new FacedInput(sparse.what(), sparse.amount(), faces.get(i)));
        }

        var be = host.getBlockEntity();
        var level = be.getLevel();

        var possibleSides = new ArrayList<Direction>();

        // Dedicated crafting machines first, exactly like AE2
        for (var direction : getActiveSides()) {
            var adjPos = be.getBlockPos().relative(direction);
            var adjBeSide = direction.getOpposite();

            var craftingMachine = ICraftingMachine.of(level, adjPos, adjBeSide);
            if (craftingMachine != null && craftingMachine.acceptsPlans()) {
                if (craftingMachine.pushPattern(details, inputHolder, adjBeSide)) {
                    onPushPatternSuccess(details);
                    return true;
                }
                continue;
            }

            possibleSides.add(direction);
        }

        if (!details.supportsPushInputsToExternalInventory()) {
            return false;
        }

        rearrangeRoundRobin(possibleSides);

        for (int i = 0; i < possibleSides.size(); ++i) {
            var direction = possibleSides.get(i);

            // Every input needs a target on its own face (or on the default face if it has none)
            var targets = new PatternProviderTarget[inputs.size()];
            boolean allFound = true;
            for (int j = 0; j < targets.length; j++) {
                var face = inputs.get(j).face();
                targets[j] = face == null ? findAdapter(direction) : appmek$findFaceAdapter(direction, face);
                if (targets[j] == null) {
                    allFound = false;
                    break;
                }
            }
            if (!allFound) {
                continue;
            }

            if (isBlocking() && appmek$anyContainsPatternInput(targets)) {
                continue;
            }

            if (!appmek$acceptsAll(targets, inputs)) {
                continue;
            }

            for (int j = 0; j < targets.length; j++) {
                var input = inputs.get(j);
                var inserted = targets[j].insert(input.what(), input.amount(), Actionable.MODULATE);
                if (inserted < input.amount()) {
                    appmek$addToSendList(input.what(), input.amount() - inserted, input.face());
                }
            }

            onPushPatternSuccess(details);
            this.sendDirection = direction;
            sendStacksOut();
            roundRobinIndex += i + 1;
            return true;
        }

        return false;
    }

    @Unique
    private boolean appmek$anyContainsPatternInput(PatternProviderTarget[] targets) {
        for (var target : targets) {
            if (target.containsPatternInput(patternInputs)) {
                return true;
            }
        }
        return false;
    }

    @Unique
    private static boolean appmek$acceptsAll(PatternProviderTarget[] targets, List<FacedInput> inputs) {
        for (int j = 0; j < targets.length; j++) {
            var input = inputs.get(j);
            if (targets[j].insert(input.what(), input.amount(), Actionable.SIMULATE) == 0) {
                return false;
            }
        }
        return true;
    }

    @Unique
    private void appmek$addToSendList(AEKey what, long amount, Direction face) {
        if (amount > 0) {
            this.sendList.add(new GenericStack(what, amount));
            this.appmek$sendFaces.add(PatternFaces.toValue(face));
            this.mainNode.ifPresent((grid, node) -> grid.getTickManager().alertDevice(node));
        }
    }

    @Unique
    private PatternProviderTarget appmek$findFaceAdapter(Direction side, Direction face) {
        var index = side.get3DDataValue() * 6 + face.get3DDataValue();
        if (appmek$faceCaches[index] == null) {
            var thisBe = host.getBlockEntity();
            appmek$faceCaches[index] = new FaceTargetCache((ServerLevel) thisBe.getLevel(),
                    thisBe.getBlockPos().relative(side), face, actionSource);
        }
        return appmek$faceCaches[index].find();
    }

    /**
     * Delivers the leftovers of a faced push through the face recorded for each of them. Replaces AE2's version only
     * while there are faces recorded; otherwise AE2's code runs.
     */
    @Inject(method = "sendStacksOut", at = @At("HEAD"), cancellable = true)
    private void appmek$sendStacksOut(CallbackInfoReturnable<Boolean> cir) {
        if (appmek$sendFaces.isEmpty()) {
            return;
        }
        if (appmek$sendFaces.size() != sendList.size() || sendDirection == null) {
            // Inconsistent state (e.g. old save): fall back to AE2's behavior
            appmek$sendFaces.clear();
            return;
        }

        boolean didSomething = false;

        for (int i = 0; i < sendList.size();) {
            var stack = sendList.get(i);
            var what = stack.what();
            long amount = stack.amount();

            var faceValue = appmek$sendFaces.get(i);
            var adapter = faceValue == PatternFaces.NONE
                    ? findAdapter(sendDirection)
                    : appmek$findFaceAdapter(sendDirection, Direction.from3DDataValue(faceValue));
            if (adapter == null) {
                i++;
                continue;
            }

            var inserted = adapter.insert(what, amount, Actionable.MODULATE);
            if (inserted >= amount) {
                sendList.remove(i);
                appmek$sendFaces.remove(i);
                didSomething = true;
            } else {
                if (inserted > 0) {
                    sendList.set(i, new GenericStack(what, amount - inserted));
                    didSomething = true;
                }
                i++;
            }
        }

        if (sendList.isEmpty()) {
            sendDirection = null;
            appmek$sendFaces.clear();
        }

        cir.setReturnValue(didSomething);
    }

    @Inject(method = "clearContent", at = @At("TAIL"))
    private void appmek$clearContent(CallbackInfo ci) {
        appmek$sendFaces.clear();
    }

    @Inject(method = "writeToNBT", at = @At("TAIL"))
    private void appmek$writeToNBT(CompoundTag output, HolderLookup.Provider registries, CallbackInfo ci) {
        if (!appmek$sendFaces.isEmpty()) {
            output.putIntArray(APPMEK_NBT_SEND_FACES, appmek$sendFaces.stream().mapToInt(Integer::intValue).toArray());
        }
    }

    @Inject(method = "readFromNBT", at = @At("TAIL"))
    private void appmek$readFromNBT(CompoundTag input, HolderLookup.Provider registries, CallbackInfo ci) {
        appmek$sendFaces.clear();
        if (input.contains(APPMEK_NBT_SEND_FACES)) {
            for (int face : input.getIntArray(APPMEK_NBT_SEND_FACES)) {
                appmek$sendFaces.add(face);
            }
        }
        if (appmek$sendFaces.size() != sendList.size()) {
            appmek$sendFaces.clear();
        }
    }
}
