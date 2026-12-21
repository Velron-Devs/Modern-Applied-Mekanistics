package velrondevs.appmek.pattern.provider;

import appeng.helpers.patternprovider.PatternProviderLogicHost;

/**
 * Marker for the pattern provider hosts (block entity and cable part) of the Mekanistic Pattern Provider. The mixin
 * on {@code PatternProviderLogic} only changes the way patterns are pushed when its host implements this interface.
 */
public interface MekanisticPatternProviderHost extends PatternProviderLogicHost {
}
