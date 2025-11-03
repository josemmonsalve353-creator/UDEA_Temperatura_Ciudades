package servicios;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Comparator;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.Map;


import entidades.TemperaturasCiudades;

public class TemperaturasCiudadesServicio {

        public static List<TemperaturasCiudades> getDatos(String nombreArchivo) {
        DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("yyyy-MM-d");
        try {
                Stream<String> lineas = Files.lines(Paths.get(nombreArchivo));

                return lineas.skip(1)
                .map(linea -> linea.split(","))
                .map(textos -> new TemperaturasCiudades(textos[0],
                        LocalDate.parse(textos[1], formatoFecha),
                        Double.parseDouble(textos[2])))
                .collect(Collectors.toList());

        } catch (Exception ex) {
                System.out.println(ex);
                return Collections.emptyList();
        }
        }

        public static List<String> getCiudades(List<TemperaturasCiudades> temperaturas) {
                return temperaturas.stream()
                        .map(TemperaturasCiudades::getCiudad)
                        .distinct()
                        .sorted()
                        .collect(Collectors.toList());
        }

        public static Map<String, Double> getPromedioCiudades(List<TemperaturasCiudades> temperaturas) {
                return temperaturas.stream()
                        .collect(Collectors.groupingBy(
                                TemperaturasCiudades::getCiudad,
                                Collectors.averagingDouble(TemperaturasCiudades::getTemperatura)
                ));
        }

        public static Map<String, Double> getPromedioCiudadesPorFecha(List<TemperaturasCiudades> temperaturas, LocalDate fechaDesde, LocalDate fechaHasta) {
                return temperaturas.stream()
                        .filter(item -> !item.getFecha().isBefore(fechaDesde) && !item.getFecha().isAfter(fechaHasta))
                        .collect(Collectors.groupingBy(
                                TemperaturasCiudades::getCiudad,
                                Collectors.averagingDouble(TemperaturasCiudades::getTemperatura)
                ));
        }


        public static TemperaturasCiudades getTemperaturaMaxima(List<TemperaturasCiudades> temperaturas, LocalDate fecha) {
                return temperaturas.stream()
                        .filter(item -> item.getFecha().equals(fecha))
                        .max(Comparator.comparingDouble(TemperaturasCiudades::getTemperatura))
                        .orElse(null); //Si no hay datos es nulo
        }

        public static TemperaturasCiudades getTemperaturaMinima(List<TemperaturasCiudades> temperaturas, LocalDate fecha) {
                return temperaturas.stream()
                        .filter(item -> item.getFecha().equals(fecha))
                        .min(Comparator.comparingDouble(TemperaturasCiudades::getTemperatura))
                        .orElse(null); //Si no hay datos es nulo
        }


}
