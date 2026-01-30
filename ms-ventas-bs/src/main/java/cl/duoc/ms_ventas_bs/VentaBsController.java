package cl.duoc.ms_ventas_bs;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/bs/ventas")
public class VentaBsController {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private BancoCentralService bancoCentralService;



    private final String URL_DB = "http://localhost:8001/db/ventas";


    private final String URL_WEBPAY = "http://localhost:8003/transbank/init";

    @PostMapping("/generar")
    public Map<String, Object> generarVenta(@RequestBody Map<String, Object> venta) {

        Integer montoCLP = Integer.parseInt(String.valueOf(venta.get("total")));

        // 1. Consulta valor del dólar
        Double valorDolar = bancoCentralService.obtenerValorDolar();
        Double montoUSD = montoCLP / valorDolar;

        // 2. Llamar a Base de Datos para guardar
        Map<String, Object> ventaGuardada = restTemplate.postForObject(URL_DB, venta, Map.class);

        // 3. Llamar a WebPay
        Map<String, Object> requestWp = new HashMap<>();
        requestWp.put("monto", montoCLP);
        requestWp.put("orden_compra", ventaGuardada.get("id"));
        Map<String, Object> respuestaWp = restTemplate.postForObject(URL_WEBPAY, requestWp, Map.class);

        // 4. Respuesta Final de los llamados y consultas
        Map<String, Object> respuestaFinal = new HashMap<>();
        respuestaFinal.put("venta", ventaGuardada);
        respuestaFinal.put("pago", respuestaWp);
        respuestaFinal.put("conversion_extranjera", Map.of(
                "moneda", "USD",
                "valor_cambio", valorDolar,
                "total_dolares", Math.round(montoUSD * 100.0) / 100.0
        ));

        return respuestaFinal;
    }

    @GetMapping
    public Object[] listarVentas() {
        return restTemplate.getForObject(URL_DB, Object[].class);
    }
}