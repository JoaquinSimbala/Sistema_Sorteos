package com.sistema.sorteos.configuracion;

import com.sistema.sorteos.modelo.entidad.RolUsuario;
import com.sistema.sorteos.modelo.entidad.ImagenSorteo;
import com.sistema.sorteos.modelo.entidad.MetodoSorteo;
import com.sistema.sorteos.modelo.entidad.QrYape;
import com.sistema.sorteos.modelo.entidad.Sorteo;
import com.sistema.sorteos.modelo.entidad.Usuario;
import com.sistema.sorteos.repositorio.ImagenSorteoRepositorio;
import com.sistema.sorteos.repositorio.MetodoSorteoRepositorio;
import com.sistema.sorteos.repositorio.QrYapeRepositorio;
import com.sistema.sorteos.repositorio.SorteoRepositorio;
import com.sistema.sorteos.repositorio.UsuarioRepositorio;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Order(10)
public class InicializadorDatos implements CommandLineRunner {

    private final SorteoRepositorio sorteoRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final QrYapeRepositorio qrYapeRepositorio;
    private final ImagenSorteoRepositorio imagenSorteoRepositorio;
    private final MetodoSorteoRepositorio metodoSorteoRepositorio;
    private final PasswordEncoder passwordEncoder;

    public InicializadorDatos(
            SorteoRepositorio sorteoRepositorio,
            UsuarioRepositorio usuarioRepositorio,
            QrYapeRepositorio qrYapeRepositorio,
            ImagenSorteoRepositorio imagenSorteoRepositorio,
            MetodoSorteoRepositorio metodoSorteoRepositorio,
            PasswordEncoder passwordEncoder
    ) {
        this.sorteoRepositorio = sorteoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.qrYapeRepositorio = qrYapeRepositorio;
        this.imagenSorteoRepositorio = imagenSorteoRepositorio;
        this.metodoSorteoRepositorio = metodoSorteoRepositorio;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        inicializarAdmin();
        inicializarSorteos();
    }

    private void inicializarAdmin() {
        if (usuarioRepositorio.existsByDni("00000000")) {
            return;
        }

        Usuario admin = new Usuario();
        admin.setDni("00000000");
        admin.setNombres("Administrador");
        admin.setCelular("999999999");
        admin.setContrasena(passwordEncoder.encode("admin123"));
        admin.setRol(RolUsuario.ADMIN);
        admin.setActivo(true);
        usuarioRepositorio.save(admin);
    }

    private void inicializarSorteos() {
        QrYape qrAdmin = new QrYape();
        if (qrYapeRepositorio.count() == 0) {
            qrAdmin.setNombre("QR principal del administrador");
            qrAdmin.setUrlQr("https://dummyimage.com/600x600/062c43/ffffff.png&text=QR+YAPE");
            qrAdmin = qrYapeRepositorio.save(qrAdmin);
        } else {
            qrAdmin = qrYapeRepositorio.findAll().get(0);
        }

        MetodoSorteo metodoComun = obtenerOMCrearMetodoComun();

        if (sorteoRepositorio.count() == 0) {
            crearSorteosIniciales(qrAdmin, metodoComun);
        }

        List<Sorteo> sorteosExistentes = sorteoRepositorio.findAll();
        for (Sorteo sorteo : sorteosExistentes) {
            if (sorteo.getQrYape() == null) {
                sorteo.setQrYape(qrAdmin);
            }

            if (sorteo.getMetodoSorteo() == null) {
                sorteo.setMetodoSorteo(metodoComun);
            }

            if (sorteo.getHoraRealizacion() == null) {
                sorteo.setHoraRealizacion(java.time.LocalTime.of(20, 0));
            }

            sorteoRepositorio.save(sorteo);

            if (imagenSorteoRepositorio.findBySorteoIdOrderByOrdenAsc(sorteo.getId()).isEmpty()) {
                ImagenSorteo imagen = crearImagen(sorteo, sorteo.getFotoPremioUrl(), 1);
                imagenSorteoRepositorio.save(imagen);
            }
        }
    }

    private MetodoSorteo obtenerOMCrearMetodoComun() {
        return metodoSorteoRepositorio.findFirstByOrderByIdAsc()
                .orElseGet(() -> {
                    MetodoSorteo metodo = new MetodoSorteo();
                    metodo.setDescripcionMetodo("Transmisión en vivo por TikTok. Se anunciará el ganador en directo y se mostrará el proceso completo del sorteo.");
                    return metodoSorteoRepositorio.save(metodo);
                });
    }

    private void crearSorteosIniciales(QrYape qrAdmin, MetodoSorteo metodoComun) {
        Sorteo s1 = new Sorteo();
        s1.setTitulo("Sorteo TV 65 pulgadas");
        s1.setDescripcion("Participa por una Smart TV 4K de 65 pulgadas.");
        s1.setPrecio(new BigDecimal("10.00"));
        s1.setFotoPremioUrl("https://images.unsplash.com/photo-1593359677879-a4bb92f829d1");
        s1.setQrYape(qrAdmin);
        s1.setMetodoSorteo(metodoComun);
        s1.setHoraRealizacion(java.time.LocalTime.of(20, 0));
        s1.setFechaSorteo(LocalDate.now().plusDays(14));

        Sorteo s2 = new Sorteo();
        s2.setTitulo("Sorteo Laptop Gamer");
        s2.setDescripcion("Participa por una laptop gamer de alto rendimiento.");
        s2.setPrecio(new BigDecimal("15.00"));
        s2.setFotoPremioUrl("https://images.unsplash.com/photo-1517336714739-489689fd1ca8");
        s2.setQrYape(qrAdmin);
        s2.setMetodoSorteo(metodoComun);
        s2.setHoraRealizacion(java.time.LocalTime.of(20, 0));
        s2.setFechaSorteo(LocalDate.now().plusDays(21));

        Sorteo s3 = new Sorteo();
        s3.setTitulo("Sorteo Smartphone Premium");
        s3.setDescripcion("Participa por un smartphone de ultima generacion.");
        s3.setPrecio(new BigDecimal("12.00"));
        s3.setFotoPremioUrl("https://images.unsplash.com/photo-1511707171634-5f897ff02aa9");
        s3.setQrYape(qrAdmin);
        s3.setMetodoSorteo(metodoComun);
        s3.setHoraRealizacion(java.time.LocalTime.of(20, 0));
        s3.setFechaSorteo(LocalDate.now().plusDays(28));

        Sorteo s4 = new Sorteo();
        s4.setTitulo("Sorteo Refri Samsung 25 Pies");
        s4.setDescripcion("Gana un refrigerador Samsung con tecnologia inverter.");
        s4.setPrecio(new BigDecimal("8.50"));
        s4.setFotoPremioUrl("https://images.unsplash.com/photo-1584568694244-14fbbc83bd30");
        s4.setQrYape(qrAdmin);
        s4.setMetodoSorteo(metodoComun);
        s4.setHoraRealizacion(java.time.LocalTime.of(20, 0));
        s4.setFechaSorteo(LocalDate.now().plusDays(35));

        Sorteo s5 = new Sorteo();
        s5.setTitulo("Sorteo Airpods Pro Max");
        s5.setDescripcion("Participa por los mejores audifonos inalambricos del mercado.");
        s5.setPrecio(new BigDecimal("20.00"));
        s5.setFotoPremioUrl("https://images.unsplash.com/photo-1505740420928-5e560c06d30e");
        s5.setQrYape(qrAdmin);
        s5.setMetodoSorteo(metodoComun);
        s5.setHoraRealizacion(java.time.LocalTime.of(20, 0));
        s5.setFechaSorteo(LocalDate.now().plusDays(42));

        Sorteo s6 = new Sorteo();
        s6.setTitulo("Sorteo PlayStation 5");
        s6.setDescripcion("Gana la consola gaming mas esperada del año.");
        s6.setPrecio(new BigDecimal("25.00"));
        s6.setFotoPremioUrl("https://images.unsplash.com/photo-1606841836934-ffe82ba28e97");
        s6.setQrYape(qrAdmin);
        s6.setMetodoSorteo(metodoComun);
        s6.setHoraRealizacion(java.time.LocalTime.of(20, 0));
        s6.setFechaSorteo(LocalDate.now().plusDays(49));

        Sorteo s7 = new Sorteo();
        s7.setTitulo("Sorteo Tablet iPad Air 11\"");
        s7.setDescripcion("Participa por una tablet de ultima generacion.");
        s7.setPrecio(new BigDecimal("18.00"));
        s7.setFotoPremioUrl("https://images.unsplash.com/photo-1526241749133-3886695e60ea");
        s7.setQrYape(qrAdmin);
        s7.setMetodoSorteo(metodoComun);
        s7.setHoraRealizacion(java.time.LocalTime.of(20, 0));
        s7.setFechaSorteo(LocalDate.now().plusDays(56));

        Sorteo s8 = new Sorteo();
        s8.setTitulo("Sorteo Smartwatch Apple Watch Ultra");
        s8.setDescripcion("Gana el reloj inteligente mas robusto y resistente.");
        s8.setPrecio(new BigDecimal("22.00"));
        s8.setFotoPremioUrl("https://images.unsplash.com/photo-1523275335684-37898b6baf30");
        s8.setQrYape(qrAdmin);
        s8.setMetodoSorteo(metodoComun);
        s8.setHoraRealizacion(java.time.LocalTime.of(20, 0));
        s8.setFechaSorteo(LocalDate.now().plusDays(63));

        Sorteo s9 = new Sorteo();
        s9.setTitulo("Sorteo Camara Canon EOS R6");
        s9.setDescripcion("Participa por una camara profesional de fotografia.");
        s9.setPrecio(new BigDecimal("30.00"));
        s9.setFotoPremioUrl("https://images.unsplash.com/photo-1612198188060-c7c2a3b66eae");
        s9.setQrYape(qrAdmin);
        s9.setMetodoSorteo(metodoComun);
        s9.setHoraRealizacion(java.time.LocalTime.of(20, 0));
        s9.setFechaSorteo(LocalDate.now().plusDays(70));

        Sorteo s10 = new Sorteo();
        s10.setTitulo("Sorteo Drone DJI Air 3S");
        s10.setDescripcion("Gana un drone de alta resolucion para fotografia aerea.");
        s10.setPrecio(new BigDecimal("28.00"));
        s10.setFotoPremioUrl("https://images.unsplash.com/photo-1496886171773-74ef14790e0d");
        s10.setQrYape(qrAdmin);
        s10.setMetodoSorteo(metodoComun);
        s10.setHoraRealizacion(java.time.LocalTime.of(20, 0));
        s10.setFechaSorteo(LocalDate.now().plusDays(77));

        Sorteo s11 = new Sorteo();
        s11.setTitulo("Sorteo Monitor Gaming 4K 144Hz");
        s11.setDescripcion("Participa por el mejor monitor para gaming profesional.");
        s11.setPrecio(new BigDecimal("16.00"));
        s11.setFotoPremioUrl("https://images.unsplash.com/photo-1593642632823-8f785ba67e45");
        s11.setQrYape(qrAdmin);
        s11.setMetodoSorteo(metodoComun);
        s11.setHoraRealizacion(java.time.LocalTime.of(20, 0));
        s11.setFechaSorteo(LocalDate.now().plusDays(84));

        Sorteo s12 = new Sorteo();
        s12.setTitulo("Sorteo Teclado Mecanico RGB");
        s12.setDescripcion("Gana un teclado mecanico con luces RGB personalizables.");
        s12.setPrecio(new BigDecimal("12.00"));
        s12.setFotoPremioUrl("https://images.unsplash.com/photo-1587829191301-dc798b83add3");
        s12.setQrYape(qrAdmin);
        s12.setMetodoSorteo(metodoComun);
        s12.setHoraRealizacion(java.time.LocalTime.of(20, 0));
        s12.setFechaSorteo(LocalDate.now().plusDays(91));

        Sorteo s13 = new Sorteo();
        s13.setTitulo("Sorteo Mouse Logitech MX Master 3S");
        s13.setDescripcion("Participa por el mejor mouse inalambrico del mercado.");
        s13.setPrecio(new BigDecimal("11.00"));
        s13.setFotoPremioUrl("https://images.unsplash.com/photo-1527814050087-3793815479db");
        s13.setQrYape(qrAdmin);
        s13.setMetodoSorteo(metodoComun);
        s13.setHoraRealizacion(java.time.LocalTime.of(20, 0));
        s13.setFechaSorteo(LocalDate.now().plusDays(98));

        Sorteo s14 = new Sorteo();
        s14.setTitulo("Sorteo Auriculares Sony WH-1000XM5");
        s14.setDescripcion("Gana los mejores auriculares con cancelacion de ruido.");
        s14.setPrecio(new BigDecimal("19.00"));
        s14.setFotoPremioUrl("https://images.unsplash.com/photo-1487215078519-e21cc028cb29");
        s14.setQrYape(qrAdmin);
        s14.setMetodoSorteo(metodoComun);
        s14.setHoraRealizacion(java.time.LocalTime.of(20, 0));
        s14.setFechaSorteo(LocalDate.now().plusDays(105));

        Sorteo s15 = new Sorteo();
        s15.setTitulo("Sorteo Bicicleta Electrica");
        s15.setDescripcion("Participa por una bicicleta electrica de lujo.");
        s15.setPrecio(new BigDecimal("24.00"));
        s15.setFotoPremioUrl("https://images.unsplash.com/photo-1558618666-fcd25c85cd64");
        s15.setQrYape(qrAdmin);
        s15.setMetodoSorteo(metodoComun);
        s15.setHoraRealizacion(java.time.LocalTime.of(20, 0));
        s15.setFechaSorteo(LocalDate.now().plusDays(112));

        Sorteo s16 = new Sorteo();
        s16.setTitulo("Sorteo Reloj Inteligente Garmin");
        s16.setDescripcion("Gana un reloj inteligente ideal para deportistas.");
        s16.setPrecio(new BigDecimal("17.00"));
        s16.setFotoPremioUrl("https://images.unsplash.com/photo-1523275335684-37898b6baf30");
        s16.setQrYape(qrAdmin);
        s16.setMetodoSorteo(metodoComun);
        s16.setHoraRealizacion(java.time.LocalTime.of(20, 0));
        s16.setFechaSorteo(LocalDate.now().plusDays(119));

        Sorteo s17 = new Sorteo();
        s17.setTitulo("Sorteo Proyector 4K Epson");
        s17.setDescripcion("Participa por un proyector 4K para cine en casa.");
        s17.setPrecio(new BigDecimal("26.00"));
        s17.setFotoPremioUrl("https://images.unsplash.com/photo-1535016120754-fd58615ccbfd");
        s17.setQrYape(qrAdmin);
        s17.setMetodoSorteo(metodoComun);
        s17.setHoraRealizacion(java.time.LocalTime.of(20, 0));
        s17.setFechaSorteo(LocalDate.now().plusDays(126));

        Sorteo s18 = new Sorteo();
        s18.setTitulo("Sorteo Barra Sonido Samsung HW-Q90C");
        s18.setDescripcion("Gana una barra de sonido premium para tu hogar.");
        s18.setPrecio(new BigDecimal("14.00"));
        s18.setFotoPremioUrl("https://images.unsplash.com/photo-1589003077984-894e133da26d");
        s18.setQrYape(qrAdmin);
        s18.setMetodoSorteo(metodoComun);
        s18.setHoraRealizacion(java.time.LocalTime.of(20, 0));
        s18.setFechaSorteo(LocalDate.now().plusDays(133));

        List<Sorteo> sorteos = List.of(s1, s2, s3, s4, s5, s6, s7, s8, s9, s10, s11, s12, s13, s14, s15, s16, s17, s18);
        List<ImagenSorteo> imagenes = new ArrayList<>();

        for (Sorteo sorteo : sorteos) {
            Sorteo sorteoGuardado = sorteoRepositorio.save(sorteo);
            imagenes.add(crearImagen(sorteoGuardado, sorteoGuardado.getFotoPremioUrl(), 1));
            imagenes.add(crearImagen(sorteoGuardado, sorteoGuardado.getFotoPremioUrl() + "?variant=2", 2));
        }

        imagenSorteoRepositorio.saveAll(imagenes);
    }

    private ImagenSorteo crearImagen(Sorteo sorteo, String url, int orden) {
        ImagenSorteo imagen = new ImagenSorteo();
        imagen.setSorteo(sorteo);
        imagen.setUrlImagen(url);
        imagen.setOrden(orden);
        return imagen;
    }
}
