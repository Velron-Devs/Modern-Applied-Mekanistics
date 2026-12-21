package velrondevs.appmek.pattern.provider;

import appeng.block.crafting.PatternProviderBlock;

/**
 * Block of the Mekanistic Pattern Provider. Behaves exactly like AE2's pattern provider (push direction, wrench
 * rotation, menu); the difference is its block entity, which hosts a logic that inserts every input through the machine
 * face stored in the pattern.
 */
public class MekanisticPatternProviderBlock extends PatternProviderBlock {

    public MekanisticPatternProviderBlock(Properties properties) {
        super(properties);
    }
}
