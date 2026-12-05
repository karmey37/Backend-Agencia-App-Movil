package cl.duoc.agencia.config;

import cl.duoc.agencia.model.Organizacion;
import cl.duoc.agencia.model.Usuario;
import cl.duoc.agencia.repository.OrganizacionRepository;
import cl.duoc.agencia.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner cargarDatosDemo(OrganizacionRepository organizacionRepository,
                                      UsuarioRepository usuarioRepository) {
        return args -> {
            if (organizacionRepository.count() == 0) {
                Organizacion org1 = new Organizacion(null, "Retail Andino S.A.", "EMPRESA", "Retail",
                        "Santiago", "https://www.ejemplo-demo.cl", "Trabajadores y familias", "");
                Organizacion org2 = new Organizacion(null, "Municipalidad de Puente Alto", "MUNICIPALIDAD", "Gobierno local",
                        "Puente Alto", "https://www.ejemplo-demo.cl", "Vecinos de la comuna", "");
                Organizacion org3 = new Organizacion(null, "Centro Comercial Plaza Sur", "CENTRO_COMERCIAL", "Comercio",
                        "San Bernardo", "https://www.ejemplo-demo.cl", "Visitantes y locatarios", "");

                organizacionRepository.saveAll(List.of(org1, org2, org3));
            }

            // Las mismas cuentas de prueba que muestra la app en la pantalla de login (una por rol).
            // Se revisa cuenta por cuenta, así una base que ya existía recibe las cuentas nuevas.
            List<Usuario> cuentasDemo = List.of(
                    new Usuario(null, "Camila Rojas", "ejecutivo1@agencia.cl", "Ejec1234", "EJECUTIVO", "Zona Centro", null),
                    new Usuario(null, "Diego Fuentes", "ejecutivo2@agencia.cl", "Ejec1234", "EJECUTIVO", "Zona Norte", null),
                    new Usuario(null, "Valentina Mora", "ejecutivo3@agencia.cl", "Ejec1234", "EJECUTIVO", "Zona Sur", null),
                    new Usuario(null, "Andrés Paredes", "supervisor@agencia.cl", "Super1234", "SUPERVISOR", "Nacional", null),
                    new Usuario(null, "Rodrigo Salinas", "gerente@agencia.cl", "Geren1234", "GERENTE", "Nacional", null),
                    new Usuario(null, "Javiera Muñoz", "coordinador@agencia.cl", "Coord1234", "COORDINADOR", "Zona Centro", null)
            );
            for (Usuario cuenta : cuentasDemo) {
                if (!usuarioRepository.existsByCorreoIgnoreCase(cuenta.getCorreo())) {
                    usuarioRepository.save(cuenta);
                }
            }
        };
    }
}
