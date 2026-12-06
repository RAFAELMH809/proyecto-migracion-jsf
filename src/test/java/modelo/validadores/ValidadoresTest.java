package modelo.validadores;

import jakarta.faces.validator.ValidatorException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidadoresTest {
    private final ValidarUsuarioNombre validadorNombre = new ValidarUsuarioNombre();
    private final ValidarUsuarioPsswd validadorPassword = new ValidarUsuarioPsswd();

    @Test
    void validaNombreDentroDelRangoYRechazaValoresFueraDelFormato() {
        assertDoesNotThrow(() -> validadorNombre.validate(null, null, "abc"));
        assertDoesNotThrow(() -> validadorNombre.validate(null, null, "Nombre123456789012"));
        assertThrows(ValidatorException.class,
                () -> validadorNombre.validate(null, null, "ab"));
        assertThrows(ValidatorException.class,
                () -> validadorNombre.validate(null, null, "nombre invalido"));
        assertThrows(ValidatorException.class,
                () -> validadorNombre.validate(null, null, null));
    }

    @Test
    void validaPasswordDentroDelRangoYRechazaValoresFueraDelFormato() {
        assertDoesNotThrow(() -> validadorPassword.validate(null, null, "abc123"));
        assertDoesNotThrow(() -> validadorPassword.validate(null, null, "Abc123456789"));
        assertThrows(ValidatorException.class,
                () -> validadorPassword.validate(null, null, "abc12"));
        assertThrows(ValidatorException.class,
                () -> validadorPassword.validate(null, null, "password!"));
        assertThrows(ValidatorException.class,
                () -> validadorPassword.validate(null, null, null));
    }
}
