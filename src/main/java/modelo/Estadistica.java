package modelo;

import java.util.Vector;

public class Estadistica implements java.io.Serializable {
    private int totalArticulos;
    private int totalBajas;
    private int totalExistencias;
    private int agotados;
    private int proximos;
    private double valorInventario;
    private Vector<String> tipos = new Vector<String>();
    private Vector<Integer> articulosPorTipo = new Vector<Integer>();
    private Vector<Double> valorPorTipo = new Vector<Double>();
    private Vector<String> nombres = new Vector<String>();
    private Vector<Integer> existencias = new Vector<Integer>();

    transient AccesoDatos oAD = null;

    public int getTotalArticulos() { return this.totalArticulos; }
    public int getTotalBajas() { return this.totalBajas; }
    public int getTotalExistencias() { return this.totalExistencias; }
    public int getAgotados() { return this.agotados; }
    public int getProximos() { return this.proximos; }
    public double getValorInventario() { return this.valorInventario; }
    public Vector<String> getTipos() { return this.tipos; }
    public Vector<Integer> getArticulosPorTipo() { return this.articulosPorTipo; }
    public Vector<Double> getValorPorTipo() { return this.valorPorTipo; }
    public Vector<String> getNombres() { return this.nombres; }
    public Vector<Integer> getExistencias() { return this.existencias; }

    // Calcula los totales y los datos agrupados del catálogo
    public void calcular() throws Exception {
        Vector<Object> rstResumen = null, rstTipos = null, rstExistencias = null;
        String sQuery = "";
        int i = 0;

        if (oAD == null)
            oAD = new AccesoDatos();
        oAD.conectar();
        try {
            sQuery = "select count(*) filter (where bajalogica=0)::int4," +
                    " count(*) filter (where bajalogica=1)::int4," +
                    " coalesce(sum(existencia) filter (where bajalogica=0),0)::int4," +
                    " count(*) filter (where bajalogica=0 and existencia=0)::int4," +
                    " count(*) filter (where bajalogica=0 and fechasalida > current_date)::int4," +
                    " coalesce(sum(precio*existencia) filter (where bajalogica=0),0)::float8" +
                    " from articulo;";
            rstResumen = oAD.ejecutarConsulta(sQuery);

            sQuery = "select tipo, count(*)::int4, coalesce(sum(precio*existencia),0)::float8" +
                    " from articulo where bajalogica=0 group by tipo order by tipo;";
            rstTipos = oAD.ejecutarConsulta(sQuery);

            sQuery = "select nombre, existencia from articulo where bajalogica=0 order by nombre;";
            rstExistencias = oAD.ejecutarConsulta(sQuery);
        } finally {
            oAD.desconectar();
            oAD = null;
        }

        if (rstResumen != null && rstResumen.size() == 1) {
            Vector<Object> vRowTemp = (Vector)rstResumen.elementAt(0);
            totalArticulos = ((Long)vRowTemp.elementAt(0)).intValue();
            totalBajas = ((Long)vRowTemp.elementAt(1)).intValue();
            totalExistencias = ((Long)vRowTemp.elementAt(2)).intValue();
            agotados = ((Long)vRowTemp.elementAt(3)).intValue();
            proximos = ((Long)vRowTemp.elementAt(4)).intValue();
            valorInventario = ((Double)vRowTemp.elementAt(5)).doubleValue();
        }
        if (rstTipos != null) {
            for (i = 0; i < rstTipos.size(); i++) {
                Vector<Object> vRowTemp = (Vector)rstTipos.elementAt(i);
                tipos.add((String)vRowTemp.elementAt(0));
                articulosPorTipo.add(((Long)vRowTemp.elementAt(1)).intValue());
                valorPorTipo.add(((Double)vRowTemp.elementAt(2)).doubleValue());
            }
        }
        if (rstExistencias != null) {
            for (i = 0; i < rstExistencias.size(); i++) {
                Vector<Object> vRowTemp = (Vector)rstExistencias.elementAt(i);
                nombres.add((String)vRowTemp.elementAt(0));
                existencias.add(((Long)vRowTemp.elementAt(1)).intValue());
            }
        }
    }
}
