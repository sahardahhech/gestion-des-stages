package spring.stages;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Test du socle : verification que la classe de demarrage existe.
 */
class GestionStagesApplicationTests {

    @Test
    void laClasseDeDemarrageExiste() {
        assertEquals("spring.stages.GestionStagesApplication",
                GestionStagesApplication.class.getName());
    }
}
