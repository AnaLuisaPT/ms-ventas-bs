package cl.duoc.ms_ventas_bs;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Service
public class BancoCentralService {

    @Autowired
    private RestTemplate restTemplate;

    private final String URL_INDICADOR = "https://mindicador.cl/api/dolar";

    public Double obtenerValorDolar() {
        try {
            Map<String, Object> respuesta = restTemplate.getForObject(URL_INDICADOR, Map.class);
            java.util.List<Map<String, Object>> serie = (java.util.List<Map<String, Object>>) respuesta.get("serie");
            return Double.parseDouble(String.valueOf(serie.get(0).get("valor")));
        } catch (Exception e) {
            System.out.println("Error al consultar divisa, usando valor por defecto");
            return 950.0;
        }
    }
}