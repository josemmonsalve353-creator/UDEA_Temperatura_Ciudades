import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;


import datechooser.beans.DateChooserCombo;
import entidades.TemperaturasCiudades;
import servicios.TemperaturasCiudadesServicio;

public class frm_Temperaturas extends JFrame {

  DateTimeFormatter formatoFechas = DateTimeFormatter.ofPattern("yyyy/MM/dd");

  private DateChooserCombo dcc_fechaDesde, dcc_fechaHasta, dcc_fechaEstadistica;
  private JTabbedPane tp_temperaturas;
  private JPanel pnl_graficaTemperatura;
  private JPanel pnl_estadisticasTemperatura;


  private List<TemperaturasCiudades> temperaturas;

  public frm_Temperaturas(){

    //Propiedades de la primer pantalla
    setTitle("Temperaturas de Algunas Ciudades de Colombia");
    setSize(700, 500);
    setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

    JToolBar tb = new JToolBar();

    JButton btn_graficarTemperaturas = new JButton();
    btn_graficarTemperaturas.setIcon(new ImageIcon(getClass().getResource("/iconos/Grafica.png")));
    btn_graficarTemperaturas.setToolTipText("Grafica de Temperaturas Ciudades de Colombia");
    btn_graficarTemperaturas.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent evt) {
            btn_graficarTemperaturasClick();
        }
    });
    tb.add(btn_graficarTemperaturas);

    JButton btn_calcularEstadisticaTemperatura = new JButton();
    btn_calcularEstadisticaTemperatura.setIcon(new ImageIcon(getClass().getResource("/iconos/Datos.png")));
    btn_calcularEstadisticaTemperatura.setToolTipText("Estadísticas de la moneda seleccionada");
    btn_calcularEstadisticaTemperatura.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent evt) {
            btn_calcularEstadisticaTemperaturaClick();
        }
    });
    tb.add(btn_calcularEstadisticaTemperatura);

    // Contenedor con BoxLayout (vertical)
    JPanel pnl_temperaturas = new JPanel();
    pnl_temperaturas.setLayout(new BoxLayout(pnl_temperaturas, BoxLayout.Y_AXIS));

    JPanel pnl_datosProceso = new JPanel();
    pnl_datosProceso.setPreferredSize(new Dimension(pnl_datosProceso.getWidth(), 80));
    pnl_datosProceso.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
    pnl_datosProceso.setLayout(null);

    //-----------Opciones (Grafica o Estadistica)
    JLabel lbl_tipoVisualizacion = new JLabel("Tipo:");
    lbl_tipoVisualizacion.setBounds(10, 10, 100, 25);
    pnl_datosProceso.add(lbl_tipoVisualizacion);

    String[] opciones = {"Gráfica", "Estadística"};
    JComboBox<String> cmb_tipo = new JComboBox<>(opciones);
    cmb_tipo.setBounds(110, 10, 100, 25);
    pnl_datosProceso.add(cmb_tipo);

    //------Seleccion de Fechas para la grafica
    JLabel lbl_fechaDesde = new JLabel("Fecha Desde:");
    lbl_fechaDesde.setBounds(10, 50, 100, 25);
    pnl_datosProceso.add(lbl_fechaDesde);

    dcc_fechaDesde = new DateChooserCombo();
    dcc_fechaDesde.setBounds(110, 50, 100, 25);
    pnl_datosProceso.add(dcc_fechaDesde);

    JLabel lbl_fechaHasta = new JLabel("Fecha Hasta:");
    lbl_fechaHasta.setBounds(220, 50, 100, 25);
    pnl_datosProceso.add(lbl_fechaHasta);

    dcc_fechaHasta = new DateChooserCombo();
    dcc_fechaHasta.setBounds(320, 50, 100, 25);
    pnl_datosProceso.add(dcc_fechaHasta);

    //------Seleccion de Fecha para la Estadistica
    JLabel lbl_fechaEstadistica = new JLabel("Fecha:");
    lbl_fechaEstadistica.setBounds(10, 50, 100, 25);
    pnl_datosProceso.add(lbl_fechaEstadistica);

    dcc_fechaEstadistica = new DateChooserCombo();
    dcc_fechaEstadistica.setBounds(110, 50, 100, 25);
    pnl_datosProceso.add(dcc_fechaEstadistica);

    //-------Paneles (grafica y estadistica)
    pnl_graficaTemperatura = new JPanel();
    JScrollPane sp_graficaTemperatura = new JScrollPane(pnl_graficaTemperatura);

    pnl_estadisticasTemperatura = new JPanel();

    tp_temperaturas = new JTabbedPane();
    tp_temperaturas.addTab("Gráfica", sp_graficaTemperatura);
    tp_temperaturas.addTab("Estadísticas", pnl_estadisticasTemperatura);

    //-------Agregar componentes
    pnl_temperaturas.add(pnl_datosProceso);
    pnl_temperaturas.add(tp_temperaturas);

    getContentPane().add(tb, BorderLayout.NORTH);
    getContentPane().add(pnl_temperaturas, BorderLayout.CENTER);


    cargarDatos();

    //-----------Accion de ComboBox
    cmb_tipo.addActionListener(e -> {
      String seleccion = (String) cmb_tipo.getSelectedItem();

      boolean eleccion_Grafica = seleccion.equals("Gráfica");

      // Mostrar/ocultar según selección
      lbl_fechaDesde.setVisible(eleccion_Grafica);
      dcc_fechaDesde.setVisible(eleccion_Grafica);
      lbl_fechaHasta.setVisible(eleccion_Grafica);
      dcc_fechaHasta.setVisible(eleccion_Grafica);

      lbl_fechaEstadistica.setVisible(!eleccion_Grafica);
      lbl_fechaEstadistica.setVisible(!eleccion_Grafica);
    });


  }

  private void cargarDatos() {
      String nombreArchivo = System.getProperty("user.dir") + "/src/datos/temperaturas_colombia_2024.csv";
      temperaturas = TemperaturasCiudadesServicio.getDatos(nombreArchivo);
      //var ciudades = TemperaturasCiudadesServicio.getCiudades(temperaturas);

    // Imprimir los promedios
    var promedios = TemperaturasCiudadesServicio.getPromedioCiudades(temperaturas);

    promedios.forEach((ciudad, promedio) ->
      System.out.println(ciudad + " → Promedio: " + String.format("%.2f°C", promedio))
    );

  }



  //----------------------------------Funciones de Bototnes------------------------

  private void btn_graficarTemperaturasClick(){

    //Obtenemos las fechas
    LocalDate fecha_desde = dcc_fechaDesde.getSelectedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    LocalDate fecha_hasta = dcc_fechaHasta.getSelectedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

    System.out.println(fecha_desde);
    System.out.println(fecha_desde.isAfter(fecha_hasta));

    if (fecha_desde.isAfter(fecha_hasta)) {
      JOptionPane.showMessageDialog(null, "Datos no válidos, La fecha Desde no puede ser mayor a la fecha Hasta.");
      return;
    }

    //Obtener Promedio de las Ciudades
    var promedios = TemperaturasCiudadesServicio.getPromedioCiudadesPorFecha(temperaturas,fecha_desde,fecha_hasta);
    promedios.forEach((ciudad, promedio) ->
      System.out.println(ciudad + " → Promedio: " + String.format("%.2f°C", promedio))
    );

    DefaultCategoryDataset series = new DefaultCategoryDataset();
    for (var entry : promedios.entrySet()) {
        series.addValue(entry.getValue(), "Temperatura Promedio", entry.getKey());
    }

    // Crear gráfico
    JFreeChart jfc_graficadorTemperaturas = ChartFactory.createBarChart(
        "Promedio de Temperaturas por Ciudad (" + fecha_desde + " a " + fecha_hasta + ")",
        "Ciudad",
        "Temperatura (°C)",
        series,
        PlotOrientation.VERTICAL,
        false,
        true,
        false
    );

    ChartPanel pnlGraficador = new ChartPanel(jfc_graficadorTemperaturas);
    pnlGraficador.setPreferredSize(new Dimension(600, 400));

    pnl_graficaTemperatura.removeAll();
    pnl_graficaTemperatura.setLayout(new BorderLayout());
    pnl_graficaTemperatura.add(pnlGraficador, BorderLayout.CENTER);
    pnl_graficaTemperatura.revalidate();
    pnl_graficaTemperatura.repaint();

    // Cambiar a la pestaña de Grafica
    tp_temperaturas.setSelectedIndex(0);

  }


  private void btn_calcularEstadisticaTemperaturaClick(){
    
    LocalDate fecha = dcc_fechaEstadistica.getSelectedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

    pnl_estadisticasTemperatura.removeAll();
    pnl_estadisticasTemperatura.setLayout(new GridBagLayout());


    var temp_maximo = TemperaturasCiudadesServicio.getTemperaturaMaxima(temperaturas, fecha);
    var temp_minimo = TemperaturasCiudadesServicio.getTemperaturaMinima(temperaturas, fecha);
    

    if (temp_maximo != null && temp_minimo != null){
      System.out.println("Maximo: " + temp_maximo.getCiudad() + ", Temperatura:" + String.format("%.2f°C", temp_maximo.getTemperatura()));
      System.out.println("Minimo: " + temp_minimo.getCiudad() + ", Temperatura:" + String.format("%.2f°C", temp_minimo.getTemperatura()));
      
      GridBagConstraints gbc = new GridBagConstraints();
      gbc.gridx = 0;
      gbc.gridy = 0;
      gbc.anchor = GridBagConstraints.CENTER;

      pnl_estadisticasTemperatura.add(new JLabel("Ciudad con Temperatura máxima: " + temp_maximo.getCiudad()), gbc);
      gbc.gridy++;
      pnl_estadisticasTemperatura.add(new JLabel("Temperatura máxima: " + String.format("%.2f°C", temp_maximo.getTemperatura())), gbc);
      gbc.gridy++;
      pnl_estadisticasTemperatura.add(new JLabel("Ciudad con Temperatura mínima: " + temp_minimo.getCiudad()), gbc);
      gbc.gridy++;
      pnl_estadisticasTemperatura.add(new JLabel("Temperatura mínima: " + String.format("%.2f°C", temp_minimo.getTemperatura())), gbc);
    }else{
      GridBagConstraints gbc = new GridBagConstraints();
      gbc.gridx = 0;
      gbc.gridy = 0;
      gbc.anchor = GridBagConstraints.CENTER;
      pnl_estadisticasTemperatura.add(new JLabel("No se encontraron datos para la fecha: " + fecha), gbc);
    }
    
    //Cambiar a la pestaña de Estadistica
    //Nota: para poder que refresque la pestaña primero nos dirigimos a la anterior y volvemos a la que necesitamos
    tp_temperaturas.setSelectedIndex(0);
    tp_temperaturas.setSelectedIndex(1);

  }


}
