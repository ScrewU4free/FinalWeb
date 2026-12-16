package modelo.jbs;
import modelo.Estadistica;
import java.io.Serializable;
import java.util.Collection;
import jakarta.inject.Named;
import jakarta.enterprise.context.RequestScoped;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;

@Named("oEstadisticas")
@RequestScoped
public class EstadisticasJB implements Serializable{

    private Estadistica oEstadistica = null;

    private Estadistica calcula() {
        if(oEstadistica == null) {
            try{
                Estadistica oEst = new Estadistica();
                oEst.calcular();
                oEstadistica = oEst;
            } catch(Exception e){
                e.printStackTrace();
            }
        }
        return oEstadistica;
    }

    private String aJson(Collection<?> col) {
        JsonArrayBuilder oArr = Json.createArrayBuilder();

        for (Object o : col) {
            if (o instanceof Integer)
                oArr.add(((Integer)o).intValue());
            else if (o instanceof Double)
                oArr.add(((Double)o).doubleValue());
            else
                oArr.add(String.valueOf(o));
        }
        return oArr.build().toString();
    }

    public Estadistica getEstadistica() {
        return calcula();
    }

    public String getTiposJson() {
        return calcula() == null ? "[]" : aJson(oEstadistica.getTipos());
    }

    public String getArticulosPorTipoJson() {
        return calcula() == null ? "[]" : aJson(oEstadistica.getArticulosPorTipo());
    }

    public String getValorPorTipoJson() {
        return calcula() == null ? "[]" : aJson(oEstadistica.getValorPorTipo());
    }

    public String getNombresJson() {
        return calcula() == null ? "[]" : aJson(oEstadistica.getNombres());
    }

    public String getExistenciasJson() {
        return calcula() == null ? "[]" : aJson(oEstadistica.getExistencias());
    }
}
