package modelo.validadores;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.validator.FacesValidator;
import jakarta.faces.validator.Validator;
import jakarta.faces.validator.ValidatorException;

@FacesValidator(value = "modelo.ValidarUsuarioPsswd", managed = true)
public class ValidarUsuarioPsswd implements Validator<String> {
    @Override
    public void validate(FacesContext context, UIComponent component, String value)
            throws ValidatorException {
        Pattern p = Pattern.compile("[a-zA-Z0-9]{6,12}");
        Matcher m = p.matcher(value == null ? "" : value);
        if (!m.matches()) {
            FacesMessage mensaje = new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "contraseña incorrecta",
                    "Formato de contraseña incorrecto y sólo se permiten números y letras");
            throw new ValidatorException(mensaje);
        }
    }
}