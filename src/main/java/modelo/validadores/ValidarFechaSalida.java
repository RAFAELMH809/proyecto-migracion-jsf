package modelo.validadores;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Date;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.validator.FacesValidator;
import jakarta.faces.validator.Validator;
import jakarta.faces.validator.ValidatorException;

@FacesValidator(value = "modelo.ValidarFechaSalida", managed = true)
public class ValidarFechaSalida implements Validator<Date> {
    @Override
    public void validate(FacesContext context, UIComponent component, Date value)
            throws ValidatorException {
        String sFechaSalida = new java.text.SimpleDateFormat("yyyy-MM-dd").format(value);
        Pattern p = Pattern.compile("[0-9]{4}-[0-9]{2}-[0-9]{2}");
        Matcher m = p.matcher(sFechaSalida);
        if (!m.matches()) {
            FacesMessage mensaje = new FacesMessage(
                    FacesMessage.SEVERITY_ERROR, "fecha incorrecta", "La fecha no es correcta");
            throw new ValidatorException(mensaje);
        }
    }
}