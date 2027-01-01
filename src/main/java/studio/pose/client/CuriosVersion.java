package studio.pose.client;

import net.minecraftforge.fml.ModList;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;

public final class CuriosVersion {
    private CuriosVersion() {}

    public static boolean available() {
        return ModList.get().getModContainerById("curios")
            .map(mod -> supported(mod.getModInfo().getVersion().toString())).orElse(false);
    }

    static boolean supported(String version) {
        // Maven's numeric getters return zero for e.g. 5.14.1+1.20.1.
        int suffix = version.indexOf('+');
        var v = new DefaultArtifactVersion(suffix<0 ? version : version.substring(0,suffix));
        return v.getMajorVersion()==5 && v.compareTo(new DefaultArtifactVersion("5.14.1"))>=0;
    }
}
