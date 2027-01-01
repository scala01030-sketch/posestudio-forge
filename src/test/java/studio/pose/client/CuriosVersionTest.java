package studio.pose.client;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CuriosVersionTest {
    @Test void recognizesForgeBuildMetadata() {
        assertTrue(CuriosVersion.supported("5.14.1+1.20.1"));
        assertTrue(CuriosVersion.supported("5.15.0+1.20.1"));
        assertFalse(CuriosVersion.supported("5.14.0+1.20.1"));
        assertFalse(CuriosVersion.supported("6.0.0"));
    }
}
