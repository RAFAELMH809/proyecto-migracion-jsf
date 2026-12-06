package modelo.validadores;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.validator.FacesValidator;
import jakarta.faces.validator.Validator;
import jakarta.faces.validator.ValidatorException;

@FacesValidator(value = "modelo.ValidarUsuarioNombre", managed = true)
public class ValidarUsuarioNombre implements Validator<String> {
    @Override
    public void validate(FacesContext context, UIComponent component, String value)
            throws ValidatorException {
        Pattern p = Pattern.compile("[a-zA-Z0-9]{3,20}");
        Matcher m = p.matcher(value == null ? "" : value);
        if (!m.matches()) {
            FacesMessage mensaje = new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "nombre incorrecto",
                    "Formato de nombre incorrecto y sólo se permiten números y letras");
            throw new ValidatorException(mensaje);
        }
    }
}