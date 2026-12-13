package org.brahypno.maledict.compat.goety;

import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public final class GoetyPlugin implements IMixinConfigPlugin {
    public static final String VERSION = "[2.5.57.0,2.5.61.1]";

    public static boolean supports(String version) {
        return net.minecraftforge.forgespi.language.MavenVersionAdapter.createFromVersionSpec(VERSION)
                .containsVersion(new org.apache.maven.artifact.versioning.DefaultArtifactVersion(version));
    }

    @Override
    public boolean shouldApplyMixin(String target, String mixin) {
        return LoadingModList.get().getMods().stream()
                .anyMatch(mod -> mod.getModId().equals("goety") && supports(mod.getVersion().toString()));
    }

    @Override public void onLoad(String name) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String name, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String name, ClassNode node, String mixin, IMixinInfo info) {}
}
