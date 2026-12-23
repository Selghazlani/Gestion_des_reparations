package service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidateurCodeTest {

    @Test
    void codeValide() throws CodeInvalideException {
        assertEquals("REP-A1B2C3", ValidateurCode.normaliserEtValider("REP-A1B2C3"));
    }

    @Test
    void minusculesEtEspacesSontNormalises() throws CodeInvalideException {
        assertEquals("REP-A1B2C3", ValidateurCode.normaliserEtValider("rep-a1b2c3"));
        assertEquals("REP-A1B2C3", ValidateurCode.normaliserEtValider("  rep-a1b2c3  "));
    }

    @Test
    void codeTropCourt() {
        CodeInvalideException e = assertThrows(CodeInvalideException.class,
                () -> ValidateurCode.normaliserEtValider("REP-A1B2"));
        assertFalse(e.getMessage().isBlank());
    }

    @Test
    void codeVide() {
        assertThrows(CodeInvalideException.class, () -> ValidateurCode.normaliserEtValider(""));
        assertThrows(CodeInvalideException.class, () -> ValidateurCode.normaliserEtValider("   "));
    }

    @Test
    void codeNull() {
        assertThrows(CodeInvalideException.class, () -> ValidateurCode.normaliserEtValider(null));
    }

    @Test
    void codeTropLongOuCaracteresInterdits() {
        assertThrows(CodeInvalideException.class, () -> ValidateurCode.normaliserEtValider("REP-A1B2C3D"));
        assertThrows(CodeInvalideException.class, () -> ValidateurCode.normaliserEtValider("REP-A1B2C!"));
        assertThrows(CodeInvalideException.class, () -> ValidateurCode.normaliserEtValider("XYZ-A1B2C3"));
    }
}
